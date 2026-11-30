package com.francisco.splitbite.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * TDD RED → GREEN — Tarea 6.1
 * Tests para BillTable.isEmpty(), SetupStep y SetupUiState.
 */
class SetupModelTest {

    // ── BillTable.isEmpty() ──────────────────────────────────────────────────

    @Test
    fun `billTable with no participants and no dishes is empty`() {
        val bill = emptyBillTable()
        assertTrue(bill.isEmpty())
    }

    @Test
    fun `billTable with participants is not empty`() {
        val bill = emptyBillTable().copy(
            participants = listOf(
                Participant(id = "p1", name = "Ana", initial = "A", colorIndex = 0)
            )
        )
        assertFalse(bill.isEmpty())
    }

    @Test
    fun `billTable with dishes but no participants is not empty`() {
        val bill = emptyBillTable().copy(
            dishes = listOf(
                DishItem(
                    id = "d1", name = "Pizza", totalCents = 1000L,
                    category = DishCategory.PIZZA, assignedParticipantIds = emptyList()
                )
            )
        )
        assertFalse(bill.isEmpty())
    }

    // ── SetupStep enum ───────────────────────────────────────────────────────

    @Test
    fun `SetupStep has RESTAURANT_INFO and ADD_GUESTS values`() {
        val steps = SetupStep.values()
        assertTrue(steps.contains(SetupStep.RESTAURANT_INFO))
        assertTrue(steps.contains(SetupStep.ADD_GUESTS))
        assertEquals(2, steps.size)
    }

    // ── SetupUiState — canProceedFromRestaurant ──────────────────────────────

    @Test
    fun `canProceedFromRestaurant is false when restaurantName is blank`() {
        val state = SetupUiState(restaurantName = "")
        assertFalse(state.canProceedFromRestaurant)
    }

    @Test
    fun `canProceedFromRestaurant is false when restaurantName is only whitespace`() {
        val state = SetupUiState(restaurantName = "   ")
        assertFalse(state.canProceedFromRestaurant)
    }

    @Test
    fun `canProceedFromRestaurant is true when restaurantName has visible chars`() {
        val state = SetupUiState(restaurantName = "El Bodegón")
        assertTrue(state.canProceedFromRestaurant)
    }

    // ── SetupUiState — canProceedFromGuests ──────────────────────────────────

    @Test
    fun `canProceedFromGuests is false with zero participants`() {
        val state = SetupUiState(participants = emptyList(), activeParticipantId = null)
        assertFalse(state.canProceedFromGuests)
    }

    @Test
    fun `canProceedFromGuests is false with only one participant`() {
        val state = SetupUiState(
            participants = listOf(dummyChip("p1", "Ana")),
            activeParticipantId = "p1"
        )
        assertFalse(state.canProceedFromGuests)
    }

    @Test
    fun `canProceedFromGuests is false with two participants but no activeParticipantId`() {
        val state = SetupUiState(
            participants = listOf(dummyChip("p1", "Ana"), dummyChip("p2", "Carlos")),
            activeParticipantId = null
        )
        assertFalse(state.canProceedFromGuests)
    }

    @Test
    fun `canProceedFromGuests is true with two participants and activeParticipantId set`() {
        val state = SetupUiState(
            participants = listOf(dummyChip("p1", "Ana"), dummyChip("p2", "Carlos")),
            activeParticipantId = "p1"
        )
        assertTrue(state.canProceedFromGuests)
    }

    @Test
    fun `canProceedFromGuests is true with three participants and activeParticipantId set`() {
        val state = SetupUiState(
            participants = listOf(
                dummyChip("p1", "Ana"),
                dummyChip("p2", "Carlos"),
                dummyChip("p3", "Marta")
            ),
            activeParticipantId = "p2"
        )
        assertTrue(state.canProceedFromGuests)
    }

    // ── SetupUiState — estado inicial por defecto ────────────────────────────

    @Test
    fun `default SetupUiState starts on RESTAURANT_INFO step`() {
        val state = SetupUiState()
        assertEquals(SetupStep.RESTAURANT_INFO, state.step)
    }

    @Test
    fun `default SetupUiState has no error message`() {
        val state = SetupUiState()
        assertNull(state.errorMessage)
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun emptyBillTable() = BillTable(
        id = "test",
        restaurantName = "",
        occasionLabel = "",
        tipPercentage = 10,
        activeParticipantId = "",
        participants = emptyList(),
        dishes = emptyList(),
        availablePaymentMethods = emptyList(),
        selectedPaymentMethodId = ""
    )

    private fun dummyChip(id: String, name: String) = ParticipantChipUi(
        id = id,
        displayName = name,
        rawName = name,
        initial = name.first().uppercaseChar().toString(),
        colorIndex = 0,
        amountText = "0,00 €",
        isActiveUser = false,
        isPaid = false
    )
}
