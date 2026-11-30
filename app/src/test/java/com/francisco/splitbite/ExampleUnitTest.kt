package com.francisco.splitbite

import androidx.compose.ui.graphics.Color
import com.francisco.splitbite.ui.theme.AvatarPalette
import com.francisco.splitbite.ui.theme.CreamBackground
import com.francisco.splitbite.ui.theme.DarkHeroCard
import com.francisco.splitbite.ui.theme.SageGreen
import com.francisco.splitbite.ui.theme.TerracottaPrimary
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun coroutinesTestDependency_runsSuccessfully() = runTest {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun splitBiteThemePalette_exposesExpectedColors() {
        assertEquals(Color(0xFFF7F3EC), CreamBackground)
        assertEquals(Color(0xFF24231F), DarkHeroCard)
        assertEquals(Color(0xFFC85A38), TerracottaPrimary)
        assertEquals(Color(0xFF237A57), SageGreen)
        assertTrue(AvatarPalette.size >= 6)
    }
}
