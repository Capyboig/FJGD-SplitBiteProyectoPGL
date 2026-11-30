package com.francisco.splitbite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.francisco.splitbite.MainActivity
import org.junit.Rule
import org.junit.Test

class SplitBiteEndToEndTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fullMultiUserPaymentFlow_navigatesAcrossAllThreeScreens() {
        composeRule.onNodeWithText("La Mesa Verde").assertIsDisplayed()
        composeRule.onNodeWithText("110,00 €").assertIsDisplayed()

        composeRule.onNodeWithText("Revisar mi parte · 43,68 €").performClick()

        composeRule.onNodeWithText("Tu parte").assertIsDisplayed()
        composeRule.onNodeWithText("Pagar 43,68 €").performClick()

        composeRule.onNodeWithText("¡Pago realizado!").assertIsDisplayed()
        composeRule.onNodeWithText("1 de 4 personas ha pagado").assertIsDisplayed()

        composeRule.onNodeWithText("Volver al grupo").performClick()

        composeRule.onNodeWithText("La Mesa Verde").assertIsDisplayed()
        composeRule.onNodeWithText("Diego").performClick()
        composeRule.onNodeWithText("Revisar mi parte · 34,88 €").performClick()
        composeRule.onNodeWithText("Pagar 34,88 €").performClick()

        composeRule.onNodeWithText("2 de 4 personas han pagado").assertIsDisplayed()
    }
}
