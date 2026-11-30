package com.francisco.splitbite.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.francisco.splitbite.ui.theme.SplitBiteTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplitBiteComponentsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun avatarAndBadges_renderProperly() {
        composeRule.setContent {
            SplitBiteTheme {
                ParticipantAvatar(initial = "L", colorIndex = 0, isSelected = true)
                StatusPillBadge(text = "COMPARTIDO", style = PillStyle.TERRACOTTA)
                StatusPillBadge(text = "PAGADO", style = PillStyle.SAGE)
            }
        }

        composeRule.onNodeWithText("L").assertIsDisplayed()
        composeRule.onNodeWithText("COMPARTIDO").assertIsDisplayed()
        composeRule.onNodeWithText("PAGADO").assertIsDisplayed()
    }

    @Test
    fun primaryButton_handlesClickAndDisabledState() {
        var clicked = false
        composeRule.setContent {
            SplitBiteTheme {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryTerracottaButton(
                        text = "Revisar mi parte",
                        onClick = { clicked = true }
                    )
                    PrimaryTerracottaButton(
                        text = "Deshabilitado",
                        enabled = false,
                        onClick = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("Revisar mi parte").performClick()
        assertTrue(clicked)
        composeRule.onNodeWithText("Deshabilitado").assertIsNotEnabled()
    }
}
