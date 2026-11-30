package com.francisco.splitbite.view

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.francisco.splitbite.MainActivity
import com.francisco.splitbite.repository.SplitBiteRepositoryProvider
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.TestRule

/**
 * E2E de Fase 6 — flujo dinámico de onboarding (Tarea 6.5).
 * El repositorio se limpia antes de lanzar la Activity para garantizar
 * que MainActivity arranca en SETUP.
 */
class SplitBiteEndToEndTest {

    @get:Rule(order = 0)
    val clearBillBeforeLaunch: TestRule = object : ExternalResource() {
        override fun before() {
            SplitBiteRepositoryProvider.instance.initBill("Mesa de prueba")
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fullDynamicFlow_setupToPayment() {
        // 1. Pantalla setup visible
        composeRule.onNodeWithText("Nombre del restaurante").assertIsDisplayed()

        // 2. Escribir restaurante y avanzar
        composeRule.onNodeWithText("Nombre del restaurante").performTextInput("El Bodegón")
        composeRule.onNodeWithText("Siguiente →").performClick()

        // 3. Paso B: añadir 2 comensales
        composeRule.onNodeWithContentDescription("Añadir participante").performClick()
        composeRule.onNodeWithText("Nombre").performTextInput("Ana")
        composeRule.onNodeWithText("Añadir").performClick()

        composeRule.onNodeWithContentDescription("Añadir participante").performClick()
        composeRule.onNodeWithText("Nombre").performTextInput("Carlos")
        composeRule.onNodeWithText("Añadir").performClick()

        // 4. Elegir "quién soy yo"
        composeRule.onNodeWithContentDescription("Seleccionar a Ana").performClick()

        // 5. Confirmar setup
        composeRule.onNodeWithText("¡Empezar a dividir!").performClick()

        // 6. SplitBillScreen visible con la mesa creada
        composeRule.onNodeWithText("El Bodegón").assertIsDisplayed()
    }
}

/**
 * E2E de Fase 5 conservado: mesa demo completa (La Mesa Verde).
 * Se siembra SampleBillData antes de lanzar la Activity para que el NavHost
 * arranque directamente en SPLIT_BILL.
 */
class SplitBiteDemoFlowTest {

    @get:Rule(order = 0)
    val seedDemoBill: TestRule = object : ExternalResource() {
        override fun before() {
            SplitBiteRepositoryProvider.instance.resetDemo()
        }
    }

    @get:Rule(order = 1)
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
