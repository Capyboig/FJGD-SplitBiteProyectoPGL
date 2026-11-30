package com.francisco.splitbite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.francisco.splitbite.model.AssignmentType
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishRowUi
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.SplitBillUiState
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplitBillScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleState() = SplitBillUiState(
        restaurantName = "La Mesa Verde",
        occasionLabel = "Cena · viernes, 2 oct",
        totalWithTipText = "110,00 €",
        subtotalText = "Subtotal 100,00 €",
        tipPercentage = 10,
        tipAmountText = "Propina 10% · 10,00 €",
        peopleAndStatusLabel = "4 personas · todo asignado",
        assignedCountLabel = "7 de 7 asignados",
        allDishesAssigned = true,
        participants = listOf(
            ParticipantChipUi("lucia", "Tú", "Lucía", "L", 0, "43,68 €", true, false),
            ParticipantChipUi("diego", "Diego", "Diego", "D", 1, "34,88 €", false, false)
        ),
        dishes = listOf(
            DishRowUi(
                id = "dish_pan",
                name = "Pan de masa madre",
                category = DishCategory.BREAD,
                assignmentType = AssignmentType.SHARED,
                badgeText = "COMPARTIDO",
                subtitleText = "4 partes · 1,50 € cada uno",
                totalPriceText = "6,00 €",
                assignedParticipantIds = listOf("lucia", "diego")
            ),
            DishRowUi(
                id = "dish_rigatoni",
                name = "Rigatoni al ragú",
                category = DishCategory.PASTA,
                assignmentType = AssignmentType.PERSONAL,
                badgeText = "TUYO",
                subtitleText = "Lucía · 1 unidad",
                totalPriceText = "18,50 €",
                assignedParticipantIds = listOf("lucia")
            )
        ),
        activeParticipantId = "lucia",
        activeParticipantTotalText = "43,68 €",
        activeParticipantPaid = false,
        canProceedToPayment = true,
        isTableFullySettled = false
    )

    @Test
    fun splitBillScreen_displaysSummaryParticipantsDishesAndNavigates() {
        var proceeded = false
        composeRule.setContent {
            SplitBiteTheme {
                SplitBillScreen(
                    uiState = sampleState(),
                    onSelectParticipant = {},
                    onAddParticipant = {},
                    onSetDishParticipants = { _, _ -> },
                    onAddDish = { _, _, _, _ -> },
                    onUpdateTipPercentage = {},
                    onResetTable = {},
                    onDismissError = {},
                    onNavigateToMyPayment = { proceeded = true }
                )
            }
        }

        composeRule.onNodeWithText("La Mesa Verde").assertIsDisplayed()
        composeRule.onNodeWithText("110,00 €").assertIsDisplayed()
        composeRule.onNodeWithText("¿Quién comparte?").assertIsDisplayed()
        composeRule.onNodeWithText("Pan de masa madre").assertIsDisplayed()
        composeRule.onNodeWithText("Rigatoni al ragú").assertIsDisplayed()
        composeRule.onNodeWithText("Revisar mi parte · 43,68 €").performClick()
        assertTrue(proceeded)
    }
}
