package com.francisco.splitbite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.francisco.splitbite.model.GroupPaymentProgressUi
import com.francisco.splitbite.model.ParticipantPaymentStatusUi
import com.francisco.splitbite.model.PaymentConfirmationUiState
import com.francisco.splitbite.model.PaymentRecord
import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PaymentConfirmationScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleState() = PaymentConfirmationUiState(
        restaurantName = "La Mesa Verde",
        paidAmountText = "43,68 €",
        paymentRecord = PaymentRecord(
            reference = "MV-0210-LC84",
            methodLabel = "Visa •••• 4242",
            paidAmountCents = 4368L,
            timestampLabel = "2 oct · 22:18",
            restaurantName = "La Mesa Verde"
        ),
        groupProgress = GroupPaymentProgressUi(
            paidVsTotalText = "43,68 € / 110,00 €",
            paidCountLabel = "1 de 4 personas ha pagado",
            progressFraction = 0.397f,
            isTableFullySettled = false
        ),
        participantStatuses = listOf(
            ParticipantPaymentStatusUi("lucia", "Lucía · tú", "L", 0, "43,68 €", PaymentStatus.PAID),
            ParticipantPaymentStatusUi("diego", "Diego", "D", 1, "34,88 €", PaymentStatus.PENDING)
        ),
        showReceiptDialog = false,
        shareReceiptText = "Comprobante SplitBite"
    )

    @Test
    fun confirmationScreen_displaysDetailsAndBackToGroupAction() {
        var backClicked = false
        composeRule.setContent {
            SplitBiteTheme {
                PaymentConfirmationScreen(
                    uiState = sampleState(),
                    onToggleReceiptDialog = {},
                    onBackToGroup = { backClicked = true }
                )
            }
        }

        composeRule.onNodeWithText("¡Pago realizado!").assertIsDisplayed()
        composeRule.onNodeWithText("PAGO CONFIRMADO").assertIsDisplayed()
        composeRule.onNodeWithText("MV-0210-LC84").assertIsDisplayed()
        composeRule.onNodeWithText("1 de 4 personas ha pagado").assertIsDisplayed()
        composeRule.onNodeWithText("Volver al grupo").performClick()
        assertTrue(backClicked)
    }
}
