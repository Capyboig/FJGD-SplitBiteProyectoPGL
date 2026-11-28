package com.francisco.splitbite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.francisco.splitbite.model.AssignmentType
import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishItem
import com.francisco.splitbite.model.DishRowUi
import com.francisco.splitbite.model.DishShareResult
import com.francisco.splitbite.model.Participant
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.model.SplitBillUiState
import com.francisco.splitbite.repository.SplitBiteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class SplitBillViewModel(
    private val repository: SplitBiteRepository
) : ViewModel() {

    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SplitBillUiState> = combine(
        repository.billState,
        _errorMessage
    ) { bill, error ->
        mapToUiState(bill, error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = mapToUiState(repository.billState.value, null)
    )

    fun onSelectParticipant(participantId: String) {
        repository.selectActiveParticipant(participantId)
    }

    fun onAddParticipant(name: String) {
        repository.addParticipant(name)
            .onSuccess { _errorMessage.value = null }
            .onFailure { _errorMessage.value = it.message }
    }

    fun onToggleDishParticipant(dishId: String, participantId: String) {
        repository.toggleParticipantInDish(dishId, participantId)
    }

    fun onSetDishParticipants(dishId: String, participantIds: List<String>) {
        repository.updateDishAssignment(dishId, participantIds)
    }

    fun onAddDish(
        name: String,
        totalCents: Long,
        category: DishCategory,
        assignedParticipantIds: List<String>
    ) {
        repository.addDish(name, totalCents, category, assignedParticipantIds)
            .onSuccess { _errorMessage.value = null }
            .onFailure { _errorMessage.value = it.message }
    }

    fun onUpdateTipPercentage(tipPercentage: Int) {
        repository.updateTipPercentage(tipPercentage)
    }

    fun onResetTable() {
        repository.resetDemo()
        _errorMessage.value = null
    }

    fun onDismissError() {
        _errorMessage.value = null
    }

    private fun mapToUiState(bill: BillTable, error: String?): SplitBillUiState {
        val subtotalCents = BillCalculator.calculateSubtotalCents(bill)
        val tipCents = BillCalculator.calculateTipCents(subtotalCents, bill.tipPercentage)
        val grandTotalCents = subtotalCents + tipCents
        val breakdowns = BillCalculator.calculateParticipantBreakdowns(bill)
            .associateBy { it.participantId }
        val dishShares = BillCalculator.calculateDishShares(bill.dishes)
        val participantsById = bill.participants.associateBy { it.id }

        val assignedCount = bill.dishes.count { it.assignedParticipantIds.isNotEmpty() }
        val totalDishes = bill.dishes.size
        val allDishesAssigned = totalDishes > 0 && assignedCount == totalDishes

        val peopleStatusText = if (allDishesAssigned) {
            "${bill.participants.size} personas · todo asignado"
        } else {
            val missing = totalDishes - assignedCount
            "${bill.participants.size} personas · $missing sin asignar"
        }

        val participantChips = bill.participants.map { participant ->
            val breakdown = breakdowns[participant.id]
            val isActive = participant.id == bill.activeParticipantId
            ParticipantChipUi(
                id = participant.id,
                displayName = if (isActive) "Tú" else participant.name,
                rawName = participant.name,
                initial = participant.initial,
                colorIndex = participant.colorIndex,
                amountText = BillCalculator.formatEuroCents(breakdown?.totalCents ?: 0L),
                isActiveUser = isActive,
                isPaid = participant.paymentStatus == PaymentStatus.PAID
            )
        }

        val dishRows = bill.dishes.map { dish ->
            val shareResult = dishShares[dish.id]
            mapDishRow(dish, shareResult, bill.activeParticipantId, participantsById)
        }

        val activeParticipant = bill.activeParticipant()
        val activeBreakdown = breakdowns[bill.activeParticipantId]
        val activeTotalCents = activeBreakdown?.totalCents ?: 0L
        val activePaid = activeParticipant?.paymentStatus == PaymentStatus.PAID
        val progress = BillCalculator.calculateGroupPaymentProgress(bill)

        return SplitBillUiState(
            restaurantName = bill.restaurantName,
            occasionLabel = bill.occasionLabel,
            totalWithTipText = BillCalculator.formatEuroCents(grandTotalCents),
            subtotalText = "Subtotal ${BillCalculator.formatEuroCents(subtotalCents)}",
            tipPercentage = bill.tipPercentage,
            tipAmountText = "Propina ${bill.tipPercentage}% · ${BillCalculator.formatEuroCents(tipCents)}",
            peopleAndStatusLabel = peopleStatusText,
            assignedCountLabel = "$assignedCount de $totalDishes asignados",
            allDishesAssigned = allDishesAssigned,
            participants = participantChips,
            dishes = dishRows,
            activeParticipantId = bill.activeParticipantId,
            activeParticipantTotalText = BillCalculator.formatEuroCents(activeTotalCents),
            activeParticipantPaid = activePaid,
            canProceedToPayment = allDishesAssigned && activeTotalCents > 0L && !activePaid,
            isTableFullySettled = progress.isFullySettled,
            errorMessage = error
        )
    }

    private fun mapDishRow(
        dish: DishItem,
        shareResult: DishShareResult?,
        activeParticipantId: String,
        participantsById: Map<String, Participant>
    ): DishRowUi {
        val assignees = dish.assignedParticipantIds.mapNotNull { participantsById[it] }
        val assignmentType = dish.assignmentType()
        val badgeText = when {
            assignmentType == AssignmentType.UNASSIGNED -> "SIN ASIGNAR"
            dish.isSingleOwner(activeParticipantId) -> "TUYO"
            assignmentType == AssignmentType.PERSONAL -> assignees.firstOrNull()?.name?.uppercase() ?: "INDIVIDUAL"
            else -> "COMPARTIDO"
        }

        val subtitleText = when {
            assignees.isEmpty() -> "Toca para asignar comensales"
            assignees.size == 1 -> "${assignees.first().name} · ${dish.quantity} unidad"
            assignees.size == participantsById.size && participantsById.size > 2 -> {
                if (shareResult?.hasRemainderAdjustment == true) {
                    "${assignees.size} partes · reparto ajustado"
                } else {
                    val unitShare = shareResult?.sharesByParticipant?.values?.firstOrNull() ?: 0L
                    "${assignees.size} partes · ${BillCalculator.formatEuroCents(unitShare)} cada uno"
                }
            }
            else -> {
                val names = assignees.joinToString(" + ") { it.name }
                if (shareResult?.hasRemainderAdjustment == true) {
                    names
                } else {
                    val unitShare = shareResult?.sharesByParticipant?.values?.firstOrNull() ?: 0L
                    "$names · ${BillCalculator.formatEuroCents(unitShare)} c/u"
                }
            }
        }

        return DishRowUi(
            id = dish.id,
            name = dish.name,
            category = dish.category,
            assignmentType = assignmentType,
            badgeText = badgeText,
            subtitleText = subtitleText,
            totalPriceText = BillCalculator.formatEuroCents(dish.totalCents),
            assignedParticipantIds = dish.assignedParticipantIds
        )
    }
}

class SplitBillViewModelFactory(
    private val repository: SplitBiteRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SplitBillViewModel::class.java)) {
            return SplitBillViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
