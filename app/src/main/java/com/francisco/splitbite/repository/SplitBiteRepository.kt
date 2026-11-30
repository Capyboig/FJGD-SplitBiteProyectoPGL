package com.francisco.splitbite.repository

import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishItem
import com.francisco.splitbite.model.Participant
import com.francisco.splitbite.model.PaymentMethod
import com.francisco.splitbite.model.PaymentRecord
import com.francisco.splitbite.model.PaymentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

interface SplitBiteRepository {
    val billState: StateFlow<BillTable>
    fun initBill(restaurantName: String, occasionLabel: String = ""): Result<Unit>
    fun selectActiveParticipant(participantId: String)
    fun addParticipant(name: String): Result<Unit>
    fun addDish(
        name: String,
        totalCents: Long,
        category: DishCategory,
        assignedParticipantIds: List<String>
    ): Result<Unit>
    fun updateDishAssignment(dishId: String, participantIds: List<String>)
    fun toggleParticipantInDish(dishId: String, participantId: String)
    fun updateTipPercentage(tipPercentage: Int)
    fun selectPaymentMethod(methodId: String)
    fun addPaymentMethod(brand: String, last4: String): Result<Unit>
    fun confirmActiveParticipantPayment(timestampLabel: String = "2 oct · 22:18"): Result<PaymentRecord>
    fun resetDemo()
}

class InMemorySplitBiteRepository(
    initialBill: BillTable = SampleBillData.createDefaultBill()
) : SplitBiteRepository {

    private val _billState = MutableStateFlow(initialBill)
    override val billState: StateFlow<BillTable> = _billState.asStateFlow()

    private var paymentSequence = 84

    override fun initBill(restaurantName: String, occasionLabel: String): Result<Unit> {
        val trimmedName = restaurantName.trim()
        if (trimmedName.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre del restaurante es obligatorio"))
        }
        val trimmedOccasion = occasionLabel.trim()
        _billState.update { current ->
            current.copy(
                restaurantName = trimmedName,
                occasionLabel = trimmedOccasion,
                participants = emptyList(),
                dishes = emptyList(),
                activeParticipantId = "",
                selectedPaymentMethodId = current.selectedPaymentMethodId
            )
        }
        return Result.success(Unit)
    }

    override fun selectActiveParticipant(participantId: String) {
        _billState.update { current ->
            if (current.participants.any { it.id == participantId }) {
                current.copy(activeParticipantId = participantId)
            } else {
                current
            }
        }
    }

    override fun addParticipant(name: String): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre no puede estar vacío"))
        }
        val current = _billState.value
        val duplicate = current.participants.any {
            it.name.trim().equals(trimmed, ignoreCase = true)
        }
        if (duplicate) {
            return Result.failure(IllegalArgumentException("Ese comensal ya está en la mesa"))
        }

        val id = "p_${current.participants.size + 1}_${trimmed.lowercase(Locale.ROOT).replace(" ", "_")}"
        val initial = trimmed.first().uppercaseChar().toString()
        val newParticipant = Participant(
            id = id,
            name = trimmed,
            initial = initial,
            colorIndex = current.participants.size
        )
        _billState.update { bill ->
            bill.copy(participants = bill.participants + newParticipant)
        }
        return Result.success(Unit)
    }

    override fun addDish(
        name: String,
        totalCents: Long,
        category: DishCategory,
        assignedParticipantIds: List<String>
    ): Result<Unit> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("El nombre del plato es obligatorio"))
        }
        if (totalCents <= 0L) {
            return Result.failure(IllegalArgumentException("El precio debe ser mayor que cero"))
        }

        val current = _billState.value
        val validIds = current.participants.map { it.id }.toSet()
        val filteredAssignees = assignedParticipantIds.distinct().filter { it in validIds }
        val newDish = DishItem(
            id = "dish_${current.dishes.size + 1}_${System.nanoTime()}",
            name = trimmed,
            quantity = 1,
            totalCents = totalCents,
            category = category,
            assignedParticipantIds = filteredAssignees
        )
        _billState.update { bill ->
            bill.copy(dishes = bill.dishes + newDish)
        }
        return Result.success(Unit)
    }

    override fun updateDishAssignment(dishId: String, participantIds: List<String>) {
        _billState.update { bill ->
            val validIds = bill.participants.map { it.id }.toSet()
            val cleaned = participantIds.distinct().filter { it in validIds }
            bill.copy(
                dishes = bill.dishes.map { dish ->
                    if (dish.id == dishId) dish.copy(assignedParticipantIds = cleaned) else dish
                }
            )
        }
    }

    override fun toggleParticipantInDish(dishId: String, participantId: String) {
        _billState.update { bill ->
            if (bill.participants.none { it.id == participantId }) return@update bill
            bill.copy(
                dishes = bill.dishes.map { dish ->
                    if (dish.id != dishId) {
                        dish
                    } else {
                        val updated = if (participantId in dish.assignedParticipantIds) {
                            dish.assignedParticipantIds - participantId
                        } else {
                            dish.assignedParticipantIds + participantId
                        }
                        dish.copy(assignedParticipantIds = updated)
                    }
                }
            )
        }
    }

    override fun updateTipPercentage(tipPercentage: Int) {
        val clamped = tipPercentage.coerceIn(0, 100)
        _billState.update { bill ->
            bill.copy(tipPercentage = clamped)
        }
    }

    override fun selectPaymentMethod(methodId: String) {
        _billState.update { bill ->
            if (bill.availablePaymentMethods.any { it.id == methodId }) {
                bill.copy(selectedPaymentMethodId = methodId)
            } else {
                bill
            }
        }
    }

    override fun addPaymentMethod(brand: String, last4: String): Result<Unit> {
        val trimmedBrand = brand.trim()
        val trimmedLast4 = last4.trim()
        if (trimmedBrand.isEmpty()) {
            return Result.failure(IllegalArgumentException("Indica el tipo de tarjeta"))
        }
        if (!trimmedLast4.matches(Regex("^\\d{4}$"))) {
            return Result.failure(IllegalArgumentException("Introduce los últimos 4 dígitos numéricos"))
        }

        val newMethod = PaymentMethod(
            id = "pm_${_billState.value.availablePaymentMethods.size + 1}_$trimmedLast4",
            brand = trimmedBrand,
            last4 = trimmedLast4
        )
        _billState.update { bill ->
            bill.copy(
                availablePaymentMethods = bill.availablePaymentMethods + newMethod,
                selectedPaymentMethodId = newMethod.id
            )
        }
        return Result.success(Unit)
    }

    override fun confirmActiveParticipantPayment(timestampLabel: String): Result<PaymentRecord> {
        val current = _billState.value
        val active = current.activeParticipant()
            ?: return Result.failure(IllegalStateException("No hay comensal activo"))

        if (active.paymentStatus == PaymentStatus.PAID) {
            return Result.failure(IllegalStateException("Este comensal ya ha pagado su parte"))
        }
        if (current.dishes.any { it.assignedParticipantIds.isEmpty() }) {
            return Result.failure(IllegalStateException("Asigna todos los platos antes de pagar"))
        }

        val breakdown = BillCalculator.calculateParticipantBreakdowns(current)
            .firstOrNull { it.participantId == active.id }
        val amountCents = breakdown?.totalCents ?: 0L
        if (amountCents <= 0L) {
            return Result.failure(IllegalStateException("No tienes consumo asignado para pagar"))
        }

        val method = current.selectedPaymentMethod()
            ?: return Result.failure(IllegalStateException("Selecciona un método de pago"))

        val initialsCode = active.name.take(2).uppercase(Locale.ROOT)
        val seq = paymentSequence++
        val record = PaymentRecord(
            reference = "MV-0210-$initialsCode$seq",
            methodLabel = method.displayLabel,
            paidAmountCents = amountCents,
            timestampLabel = timestampLabel,
            restaurantName = current.restaurantName
        )

        _billState.update { bill ->
            bill.copy(
                participants = bill.participants.map { participant ->
                    if (participant.id == active.id) {
                        participant.copy(
                            paymentStatus = PaymentStatus.PAID,
                            paymentRecord = record
                        )
                    } else {
                        participant
                    }
                }
            )
        }
        return Result.success(record)
    }

    override fun resetDemo() {
        paymentSequence = 84
        _billState.value = SampleBillData.createDefaultBill()
    }
}

/**
 * Shared in-memory repository holder without Hilt.
 * Starts with an empty BillTable so the user goes through SetupScreen first.
 * Tests that need sample data should instantiate InMemorySplitBiteRepository(SampleBillData.createDefaultBill()) directly.
 */
object SplitBiteRepositoryProvider {
    val instance: SplitBiteRepository by lazy {
        InMemorySplitBiteRepository(
            initialBill = BillTable(
                id = "main_bill",
                restaurantName = "",
                occasionLabel = "",
                tipPercentage = 10,
                activeParticipantId = "",
                participants = emptyList(),
                dishes = emptyList(),
                availablePaymentMethods = emptyList(),
                selectedPaymentMethodId = ""
            )
        )
    }
}
