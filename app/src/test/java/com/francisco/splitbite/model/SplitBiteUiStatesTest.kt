package com.francisco.splitbite.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitBiteUiStatesTest {

    @Test
    fun splitBillUiState_defaultsAndFlagsWorkCleanly() {
        val state = SplitBillUiState(
            restaurantName = "La Mesa Verde",
            occasionLabel = "Cena",
            totalWithTipText = "110,00 €",
            subtotalText = "Subtotal 100,00 €",
            tipPercentage = 10,
            tipAmountText = "Propina 10% · 10,00 €",
            peopleAndStatusLabel = "4 personas · todo asignado",
            assignedCountLabel = "7 de 7 asignados",
            allDishesAssigned = true,
            participants = emptyList(),
            dishes = emptyList(),
            activeParticipantId = "lucia",
            activeParticipantTotalText = "43,68 €",
            activeParticipantPaid = false,
            canProceedToPayment = true,
            isTableFullySettled = false
        )

        assertTrue(state.allDishesAssigned)
        assertTrue(state.canProceedToPayment)
        assertFalse(state.isTableFullySettled)
        assertNull(state.errorMessage)
    }

    @Test
    fun paymentConfirmationUiState_hasExpectedDefaults() {
        val state = PaymentConfirmationUiState(
            restaurantName = "La Mesa Verde",
            paidAmountText = "43,68 €",
            paymentRecord = null,
            groupProgress = GroupPaymentProgressUi(
                paidVsTotalText = "0,00 € / 110,00 €",
                paidCountLabel = "0 de 4 personas ha pagado",
                progressFraction = 0f,
                isTableFullySettled = false
            ),
            participantStatuses = emptyList()
        )

        assertEquals("SplitBite", state.appTitle)
        assertFalse(state.showReceiptDialog)
        assertEquals("", state.shareReceiptText)
    }
}
