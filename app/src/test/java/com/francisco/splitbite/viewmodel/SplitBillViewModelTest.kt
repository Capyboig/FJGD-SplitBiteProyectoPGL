package com.francisco.splitbite.viewmodel

import androidx.lifecycle.ViewModel
import com.francisco.splitbite.repository.InMemorySplitBiteRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SplitBillViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private class DummyViewModel : ViewModel()

    @Test
    fun factory_createsSplitBillViewModelAndRejectsUnknownClass() {
        val repo = InMemorySplitBiteRepository()
        val factory = SplitBillViewModelFactory(repo)
        val vm = factory.create(SplitBillViewModel::class.java)
        assertNotNull(vm)

        var threw = false
        try {
            factory.create(DummyViewModel::class.java)
        } catch (_: IllegalArgumentException) {
            threw = true
        }
        assertTrue(threw)
    }

    @Test
    fun initialState_matchesMesaVerdeScreen1() {
        val repo = InMemorySplitBiteRepository()
        val vm = SplitBillViewModelFactory(repo).create(SplitBillViewModel::class.java)

        val state = vm.uiState.value
        assertEquals("La Mesa Verde", state.restaurantName)
        assertEquals("110,00 €", state.totalWithTipText)
        assertEquals("Subtotal 100,00 €", state.subtotalText)
        assertEquals("Propina 10% · 10,00 €", state.tipAmountText)
        assertEquals("4 personas · todo asignado", state.peopleAndStatusLabel)
        assertEquals("7 de 7 asignados", state.assignedCountLabel)
        assertTrue(state.allDishesAssigned)
        assertTrue(state.canProceedToPayment)
        assertEquals("43,68 €", state.activeParticipantTotalText)
        assertEquals("Tú", state.participants.first().displayName)
        assertEquals("TUYO", state.dishes.first { it.id == "dish_rigatoni" }.badgeText)
        assertEquals("COMPARTIDO", state.dishes.first { it.id == "dish_pan" }.badgeText)
    }

    @Test
    fun actions_updateParticipantsDishesAndTipCorrectly() {
        val repo = InMemorySplitBiteRepository()
        val vm = SplitBillViewModelFactory(repo).create(SplitBillViewModel::class.java)

        vm.onSelectParticipant("diego")
        assertEquals("34,88 €", vm.uiState.value.activeParticipantTotalText)

        vm.onAddParticipant("")
        assertNotNull(vm.uiState.value.errorMessage)
        vm.onDismissError()
        assertNull(vm.uiState.value.errorMessage)

        vm.onAddParticipant("Carlos")
        assertEquals(5, vm.uiState.value.participants.size)

        vm.onToggleDishParticipant("dish_rigatoni", "diego")
        val rigatoni = vm.uiState.value.dishes.first { it.id == "dish_rigatoni" }
        assertEquals("COMPARTIDO", rigatoni.badgeText)

        vm.onSetDishParticipants("dish_pan", emptyList())
        assertFalse(vm.uiState.value.allDishesAssigned)
        assertFalse(vm.uiState.value.canProceedToPayment)
        assertEquals("6 de 7 asignados", vm.uiState.value.assignedCountLabel)

        vm.onUpdateTipPercentage(15)
        assertEquals("115,00 €", vm.uiState.value.totalWithTipText)
        assertEquals("Propina 15% · 15,00 €", vm.uiState.value.tipAmountText)
    }
}
