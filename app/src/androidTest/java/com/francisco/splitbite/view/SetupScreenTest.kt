package com.francisco.splitbite.view

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.francisco.splitbite.model.ParticipantChipUi
import com.francisco.splitbite.model.SetupStep
import com.francisco.splitbite.model.SetupUiState
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * TDD RED → GREEN — Tarea 6.4
 * Tests de UI para SetupScreen (onboarding en 2 pasos).
 */
class SetupScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun setupScreen_startsOnStepA_withRestaurantFieldVisible() {
        setSetupContent(baseState())

        composeRule.onNodeWithText("Nombre del restaurante").assertIsDisplayed()
        composeRule.onNodeWithText("Ocasión (opcional)").assertIsDisplayed()
    }

    @Test
    fun nextButton_isDisabledWhenRestaurantNameIsEmpty() {
        setSetupContent(baseState(restaurantName = ""))

        composeRule.onNodeWithText("Siguiente →").assertIsNotEnabled()
    }

    @Test
    fun typingRestaurantName_enablesNextButton() {
        composeRule.setContent {
            var state by remember { mutableStateOf(baseState(restaurantName = "")) }
            SplitBiteTheme {
                SetupScreen(
                    uiState = state,
                    onRestaurantNameChanged = { state = state.copy(restaurantName = it) },
                    onOccasionLabelChanged = { state = state.copy(occasionLabel = it) },
                    onConfirmRestaurantInfo = {},
                    onAddParticipant = {},
                    onSelectSelf = {},
                    onConfirmSetup = {},
                    onDismissError = {}
                )
            }
        }

        composeRule.onNodeWithText("Siguiente →").assertIsNotEnabled()
        composeRule.onNodeWithText("Nombre del restaurante").performTextInput("El Bodegón")
        composeRule.onNodeWithText("Siguiente →").assertIsEnabled()
    }

    @Test
    fun pressingNext_callsOnConfirmRestaurantInfo() {
        var confirmed = false
        setSetupContent(
            baseState(restaurantName = "El Bodegón"),
            onConfirmRestaurantInfo = { confirmed = true }
        )

        composeRule.onNodeWithText("Siguiente →").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun stepB_startButton_isDisabledWithOnlyOneParticipant() {
        setSetupContent(
            baseState(
                step = SetupStep.ADD_GUESTS,
                participants = listOf(chip("p1", "Ana", colorIndex = 0))
            )
        )

        composeRule.onNodeWithText("¡Empezar a dividir!").assertIsNotEnabled()
    }

    @Test
    fun stepB_tappingAvatar_callsOnSelectSelfWithCorrectId() {
        var selectedId: String? = null
        setSetupContent(
            baseState(
                step = SetupStep.ADD_GUESTS,
                participants = listOf(
                    chip("p1", "Ana", colorIndex = 0),
                    chip("p2", "Carlos", colorIndex = 1)
                )
            ),
            onSelectSelf = { selectedId = it }
        )

        composeRule.onNodeWithContentDescription("Seleccionar a Carlos").performClick()
        assertEquals("p2", selectedId)
    }

    @Test
    fun stepB_startButton_isEnabledWithTwoParticipantsAndSelfSelected() {
        setSetupContent(
            baseState(
                step = SetupStep.ADD_GUESTS,
                participants = listOf(
                    chip("p1", "Ana", colorIndex = 0, isActive = true),
                    chip("p2", "Carlos", colorIndex = 1)
                ),
                activeParticipantId = "p1"
            )
        )

        composeRule.onNodeWithText("¡Empezar a dividir!").assertIsEnabled()
    }

    @Test
    fun errorMessage_isShownInSnackbar() {
        setSetupContent(
            baseState(
                step = SetupStep.ADD_GUESTS,
                participants = listOf(chip("p1", "Ana", colorIndex = 0)),
                errorMessage = "Ese comensal ya está en la mesa"
            )
        )

        composeRule.onNodeWithText("Ese comensal ya está en la mesa").assertIsDisplayed()
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun baseState(
        step: SetupStep = SetupStep.RESTAURANT_INFO,
        restaurantName: String = "",
        occasionLabel: String = "",
        participants: List<ParticipantChipUi> = emptyList(),
        activeParticipantId: String? = null,
        errorMessage: String? = null
    ) = SetupUiState(
        step = step,
        restaurantName = restaurantName,
        occasionLabel = occasionLabel,
        participants = participants,
        activeParticipantId = activeParticipantId,
        errorMessage = errorMessage
    )

    private fun chip(
        id: String,
        name: String,
        colorIndex: Int,
        isActive: Boolean = false
    ) = ParticipantChipUi(
        id = id,
        displayName = if (isActive) "Tú" else name,
        rawName = name,
        initial = name.first().uppercaseChar().toString(),
        colorIndex = colorIndex,
        amountText = "0,00 €",
        isActiveUser = isActive,
        isPaid = false
    )

    private fun setSetupContent(
        state: SetupUiState,
        onConfirmRestaurantInfo: () -> Unit = {},
        onSelectSelf: (String) -> Unit = {}
    ) {
        composeRule.setContent {
            SplitBiteTheme {
                SetupScreen(
                    uiState = state,
                    onRestaurantNameChanged = {},
                    onOccasionLabelChanged = {},
                    onConfirmRestaurantInfo = onConfirmRestaurantInfo,
                    onAddParticipant = {},
                    onSelectSelf = onSelectSelf,
                    onConfirmSetup = {},
                    onDismissError = {}
                )
            }
        }
    }
}
