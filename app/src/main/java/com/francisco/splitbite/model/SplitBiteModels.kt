package com.francisco.splitbite.model

enum class DishCategory {
    BREAD,
    SALAD,
    PASTA,
    PIZZA,
    DRINK,
    WINE,
    DESSERT,
    OTHER
}

enum class PaymentStatus {
    PENDING,
    PAID
}

enum class AssignmentType {
    UNASSIGNED,
    PERSONAL,
    SHARED
}

data class PaymentMethod(
    val id: String,
    val brand: String,
    val last4: String
) {
    val displayLabel: String
        get() = "$brand •••• $last4"
}

data class PaymentRecord(
    val reference: String,
    val methodLabel: String,
    val paidAmountCents: Long,
    val timestampLabel: String,
    val restaurantName: String
)

data class Participant(
    val id: String,
    val name: String,
    val initial: String,
    val colorIndex: Int,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val paymentRecord: PaymentRecord? = null
)

data class DishItem(
    val id: String,
    val name: String,
    val quantity: Int = 1,
    val totalCents: Long,
    val category: DishCategory,
    val assignedParticipantIds: List<String>
) {
    fun assignmentType(): AssignmentType = when {
        assignedParticipantIds.isEmpty() -> AssignmentType.UNASSIGNED
        assignedParticipantIds.size == 1 -> AssignmentType.PERSONAL
        else -> AssignmentType.SHARED
    }

    fun isSingleOwner(participantId: String): Boolean =
        assignedParticipantIds.size == 1 && assignedParticipantIds.first() == participantId
}

data class BillTable(
    val id: String,
    val restaurantName: String,
    val occasionLabel: String,
    val tipPercentage: Int,
    val ivaPercentage: Int = 10,
    val activeParticipantId: String,
    val participants: List<Participant>,
    val dishes: List<DishItem>,
    val availablePaymentMethods: List<PaymentMethod>,
    val selectedPaymentMethodId: String
) {
    fun activeParticipant(): Participant? =
        participants.firstOrNull { it.id == activeParticipantId }

    fun selectedPaymentMethod(): PaymentMethod? =
        availablePaymentMethods.firstOrNull { it.id == selectedPaymentMethodId }

    fun isEmpty(): Boolean = participants.isEmpty() && dishes.isEmpty()
}
