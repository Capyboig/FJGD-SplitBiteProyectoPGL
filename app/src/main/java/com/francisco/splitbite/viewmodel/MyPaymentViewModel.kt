package com.francisco.splitbite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.ConsumedDishUi
import com.francisco.splitbite.model.MyPaymentUiState
import com.francisco.splitbite.model.ParticipantHeaderUi
import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.repository.SplitBiteRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyPaymentViewModel(
    private val repository: SplitBiteRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _paymentSucceededEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val paymentSucceededEvent: SharedFlow<Unit> = _paymentSucceededEvent.asSharedFlow()

    val uiState: StateFlow<MyPaymentUiState> = combine(
        repository.billState,
        _errorMessage
    ) { bill, error ->
        mapToUiState(bill, error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = mapToUiState(repository.billState.value, null)
    )

    fun onSelectPaymentMethod(methodId: String) {
        repository.selectPaymentMethod(methodId)
    }

    fun onAddPaymentMethod(brand: String, last4: String) {
        repository.addPaymentMethod(brand, last4)
            .onSuccess { _errorMessage.value = null }
            .onFailure { _errorMessage.value = it.message }
    }

    fun onConfirmPayment() {
        repository.confirmActiveParticipantPayment()
            .onSuccess {
                _errorMessage.value = null
                _paymentSucceededEvent.tryEmit(Unit)
            }
            .onFailure { _errorMessage.value = it.message }
    }

    fun onDismissError() {
        _errorMessage.value = null
    }

    private fun mapToUiState(bill: BillTable, error: String?): MyPaymentUiState {
        val active = bill.activeParticipant()
        val breakdown = BillCalculator.calculateParticipantBreakdowns(bill)
            .firstOrNull { it.participantId == bill.activeParticipantId }

        val consumedItems = breakdown?.consumedDishes.orEmpty().map { item ->
            val fractionText = if (item.splitCount == 1) {
                "1 unidad"
            } else {
                "${BillCalculator.formatFractionLabel(item.splitCount)} de ${BillCalculator.formatEuroCents(item.dish.totalCents)}"
            }
            ConsumedDishUi(
                dishId = item.dish.id,
                name = item.dish.name,
                category = item.dish.category,
                fractionDetailText = fractionText,
                shareAmountText = BillCalculator.formatEuroCents(item.shareCents)
            )
        }

        val itemCount = consumedItems.size
        val itemCountLabel = if (itemCount == 1) "1 artículo asignado" else "$itemCount artículos asignados"
        val isPaid = active?.paymentStatus == PaymentStatus.PAID
        val totalCents = breakdown?.totalCents ?: 0L
        val allDishesAssigned = bill.dishes.all { it.assignedParticipantIds.isNotEmpty() }

        return MyPaymentUiState(
            restaurantName = bill.restaurantName,
            occasionSubtitle = "${bill.restaurantName} · ${bill.occasionLabel.lowercase()}",
            header = ParticipantHeaderUi(
                id = active?.id ?: "",
                displayName = "${active?.name ?: "Comensal"} · tú",
                initial = active?.initial ?: "?",
                colorIndex = active?.colorIndex ?: 0,
                itemCountLabel = itemCountLabel,
                totalToPayText = BillCalculator.formatEuroCents(totalCents),
                isPaid = isPaid
            ),
            consumedItems = consumedItems,
            consumedSubtotalText = BillCalculator.formatEuroCents(breakdown?.consumedCents ?: 0L),
            tipLabel = "Propina · ${bill.tipPercentage}%",
            tipAmountText = BillCalculator.formatEuroCents(breakdown?.tipCents ?: 0L),
            ivaIncludedText = BillCalculator.formatEuroCents(breakdown?.ivaIncludedCents ?: 0L),
            selectedPaymentMethod = bill.selectedPaymentMethod(),
            availablePaymentMethods = bill.availablePaymentMethods,
            totalToPayText = BillCalculator.formatEuroCents(totalCents),
            canPay = !isPaid && allDishesAssigned && totalCents > 0L && bill.selectedPaymentMethod() != null,
            errorMessage = error
        )
    }
}

class MyPaymentViewModelFactory(
    private val repository: SplitBiteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MyPaymentViewModel::class.java)) {
            return MyPaymentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
