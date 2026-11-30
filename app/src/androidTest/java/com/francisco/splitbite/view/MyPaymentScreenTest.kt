package com.francisco.splitbite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.francisco.splitbite.model.ConsumedDishUi
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.MyPaymentUiState
import com.francisco.splitbite.model.ParticipantHeaderUi
import com.francisco.splitbite.model.PaymentMethod
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MyPaymentScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleState() = MyPaymentUiState(
        restaurantName = "La Mesa Verde",
        occasionSubtitle = "La Mesa Verde · cena del viernes",
        header = ParticipantHeaderUi(
            id = "lucia",
            displayName = "Lucía · tú",
            initial = "L",
            colorIndex = 0,
            itemCountLabel = "6 artículos asignados",
            totalToPayText = "43,68 €",
            isPaid = false
        ),
        consumedItems = listOf(
            ConsumedDishUi(
                dishId = "dish_pan",
                name = "Pan de masa madre",
                category = DishCategory.BREAD,
                fractionDetailText = "¼ de 6,00 €",
                shareAmountText = "1,50 €"
            )
        ),
        consumedSubtotalText = "39,71 €",
        tipLabel = "Propina · 10%",
        tipAmountText = "3,97 €",
        ivaIncludedText = "3,61 €",
        selectedPaymentMethod = PaymentMethod("pm_visa", "Visa", "4242"),
        availablePaymentMethods = listOf(PaymentMethod("pm_visa", "Visa", "4242")),
        totalToPayText = "43,68 €",
        canPay = true
    )

    @Test
    fun myPaymentScreen_displaysBreakdownAndTriggersPay() {
        var paidClicked = false
        composeRule.setContent {
            SplitBiteTheme {
                MyPaymentScreen(
                    uiState = sampleState(),
                    onBack = {},
                    onSelectPaymentMethod = {},
                    onAddPaymentMethod = { _, _ -> },
                    onDismissError = {},
                    onConfirmPayment = { paidClicked = true }
                )
            }
        }

        composeRule.onNodeWithText("Tu parte").assertIsDisplayed()
        composeRule.onNodeWithText("Lucía · tú").assertIsDisplayed()
        composeRule.onNodeWithText("Pan de masa madre").assertIsDisplayed()
        composeRule.onNodeWithText("Visa •••• 4242").assertIsDisplayed()
        composeRule.onNodeWithText("Pagar 43,68 €").performClick()
        assertTrue(paidClicked)
    }
}
