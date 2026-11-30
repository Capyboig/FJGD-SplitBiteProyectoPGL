package com.francisco.splitbite.model

// ── Setup ─────────────────────────────────────────────────────────────────────

enum class SetupStep { RESTAURANT_INFO, ADD_GUESTS }

data class SetupUiState(
    val step: SetupStep = SetupStep.RESTAURANT_INFO,
    val restaurantName: String = "",
    val occasionLabel: String = "",
    val participants: List<ParticipantChipUi> = emptyList(),
    val activeParticipantId: String? = null,
    val errorMessage: String? = null
) {
    val canProceedFromRestaurant: Boolean
        get() = restaurantName.isNotBlank()

    val canProceedFromGuests: Boolean
        get() = participants.size >= 2 && activeParticipantId != null
}

data class ParticipantChipUi(
    val id: String,
    val displayName: String,
    val rawName: String,
    val initial: String,
    val colorIndex: Int,
    val amountText: String,
    val isActiveUser: Boolean,
    val isPaid: Boolean
)

data class DishRowUi(
    val id: String,
    val name: String,
    val category: DishCategory,
    val assignmentType: AssignmentType,
    val badgeText: String,
    val subtitleText: String,
    val totalPriceText: String,
    val assignedParticipantIds: List<String>
)

data class SplitBillUiState(
    val restaurantName: String,
    val occasionLabel: String,
    val totalWithTipText: String,
    val subtotalText: String,
    val tipPercentage: Int,
    val tipAmountText: String,
    val peopleAndStatusLabel: String,
    val assignedCountLabel: String,
    val allDishesAssigned: Boolean,
    val participants: List<ParticipantChipUi>,
    val dishes: List<DishRowUi>,
    val activeParticipantId: String,
    val activeParticipantTotalText: String,
    val activeParticipantPaid: Boolean,
    val canProceedToPayment: Boolean,
    val isTableFullySettled: Boolean,
    val errorMessage: String? = null
)

data class ParticipantHeaderUi(
    val id: String,
    val displayName: String,
    val initial: String,
    val colorIndex: Int,
    val itemCountLabel: String,
    val totalToPayText: String,
    val isPaid: Boolean
)

data class ConsumedDishUi(
    val dishId: String,
    val name: String,
    val category: DishCategory,
    val fractionDetailText: String,
    val shareAmountText: String
)

data class MyPaymentUiState(
    val restaurantName: String,
    val occasionSubtitle: String,
    val header: ParticipantHeaderUi,
    val consumedItems: List<ConsumedDishUi>,
    val consumedSubtotalText: String,
    val tipLabel: String,
    val tipAmountText: String,
    val ivaIncludedText: String,
    val selectedPaymentMethod: PaymentMethod?,
    val availablePaymentMethods: List<PaymentMethod>,
    val totalToPayText: String,
    val canPay: Boolean,
    val errorMessage: String? = null
)

data class GroupPaymentProgressUi(
    val paidVsTotalText: String,
    val paidCountLabel: String,
    val progressFraction: Float,
    val isTableFullySettled: Boolean
)

data class ParticipantPaymentStatusUi(
    val id: String,
    val displayName: String,
    val initial: String,
    val colorIndex: Int,
    val amountText: String,
    val status: PaymentStatus
)

data class PaymentConfirmationUiState(
    val appTitle: String = "SplitBite",
    val restaurantName: String,
    val paidAmountText: String,
    val paymentRecord: PaymentRecord?,
    val groupProgress: GroupPaymentProgressUi,
    val participantStatuses: List<ParticipantPaymentStatusUi>,
    val showReceiptDialog: Boolean = false,
    val shareReceiptText: String = ""
)
