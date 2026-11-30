package com.francisco.splitbite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.GroupPaymentProgressUi
import com.francisco.splitbite.model.ParticipantPaymentStatusUi
import com.francisco.splitbite.model.PaymentConfirmationUiState
import com.francisco.splitbite.repository.SplitBiteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class PaymentConfirmationViewModel(
    private val repository: SplitBiteRepository
) : ViewModel() {

    private val _showReceiptDialog = MutableStateFlow(false)

    val uiState: StateFlow<PaymentConfirmationUiState> = combine(
        repository.billState,
        _showReceiptDialog
    ) { bill, showReceipt ->
        mapToUiState(bill, showReceipt)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = mapToUiState(repository.billState.value, false)
    )

    fun onToggleReceiptDialog(visible: Boolean) {
        _showReceiptDialog.value = visible
    }

    private fun mapToUiState(bill: BillTable, showReceipt: Boolean): PaymentConfirmationUiState {
        val active = bill.activeParticipant()
        val breakdowns = BillCalculator.calculateParticipantBreakdowns(bill)
            .associateBy { it.participantId }
        val progress = BillCalculator.calculateGroupPaymentProgress(bill)
        val paidCents = active?.paymentRecord?.paidAmountCents
            ?: breakdowns[bill.activeParticipantId]?.totalCents
            ?: 0L
        val paidAmountText = BillCalculator.formatEuroCents(paidCents)

        val paidCountLabel = if (progress.paidCount == 1) {
            "1 de ${progress.totalCount} personas ha pagado"
        } else {
            "${progress.paidCount} de ${progress.totalCount} personas han pagado"
        }

        val participantStatuses = bill.participants.map { participant ->
            val isActive = participant.id == bill.activeParticipantId
            val amount = participant.paymentRecord?.paidAmountCents
                ?: breakdowns[participant.id]?.totalCents
                ?: 0L
            ParticipantPaymentStatusUi(
                id = participant.id,
                displayName = if (isActive) "${participant.name} · tú" else participant.name,
                initial = participant.initial,
                colorIndex = participant.colorIndex,
                amountText = BillCalculator.formatEuroCents(amount),
                status = participant.paymentStatus
            )
        }

        val ref = active?.paymentRecord?.reference ?: "-"
        val shareText = buildString {
            appendLine("SplitBite · Comprobante de pago")
            appendLine("Restaurante: ${bill.restaurantName}")
            appendLine("Comensal: ${active?.name ?: "-"}")
            appendLine("Importe abonado: $paidAmountText")
            appendLine("Referencia: $ref")
            append("Estado del grupo: $paidCountLabel")
        }

        return PaymentConfirmationUiState(
            appTitle = "SplitBite",
            restaurantName = bill.restaurantName,
            paidAmountText = paidAmountText,
            paymentRecord = active?.paymentRecord,
            groupProgress = GroupPaymentProgressUi(
                paidVsTotalText = "${BillCalculator.formatEuroCents(progress.paidAmountCents)} / ${BillCalculator.formatEuroCents(progress.totalAmountCents)}",
                paidCountLabel = paidCountLabel,
                progressFraction = progress.progressFraction,
                isTableFullySettled = progress.isFullySettled
            ),
            participantStatuses = participantStatuses,
            showReceiptDialog = showReceipt,
            shareReceiptText = shareText
        )
    }
}

class PaymentConfirmationViewModelFactory(
    private val repository: SplitBiteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PaymentConfirmationViewModel::class.java)) {
            return PaymentConfirmationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
