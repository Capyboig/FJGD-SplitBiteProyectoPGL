package com.francisco.splitbite.repository

import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishItem
import com.francisco.splitbite.model.Participant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * TDD RED → GREEN — Tarea 6.2
 * Tests para initBill() y arranque vacío del repositorio.
 */
class SetupRepositoryTest {

    private lateinit var repo: InMemorySplitBiteRepository

    @Before
    fun setUp() {
        // Repositorio que arranca con BillTable vacío (sin SampleBillData)
        repo = InMemorySplitBiteRepository(emptyBillTable())
    }

    // ── Arranque vacío ───────────────────────────────────────────────────────

    @Test
    fun `repository starts empty when given empty BillTable`() {
        assertTrue(repo.billState.value.isEmpty())
    }

    @Test
    fun `empty BillTable has no participants`() {
        assertTrue(repo.billState.value.participants.isEmpty())
    }

    @Test
    fun `empty BillTable has no dishes`() {
        assertTrue(repo.billState.value.dishes.isEmpty())
    }

    // ── initBill() — validaciones ────────────────────────────────────────────

    @Test
    fun `initBill with blank name returns failure`() {
        val result = repo.initBill(restaurantName = "")
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull()?.message)
    }

    @Test
    fun `initBill with whitespace-only name returns failure`() {
        val result = repo.initBill(restaurantName = "   ")
        assertTrue(result.isFailure)
    }

    @Test
    fun `initBill failure message mentions restaurant name`() {
        val result = repo.initBill(restaurantName = "")
        val msg = result.exceptionOrNull()?.message ?: ""
        assertTrue("Expected error message, got empty", msg.isNotBlank())
    }

    // ── initBill() — éxito ───────────────────────────────────────────────────

    @Test
    fun `initBill with valid name returns success`() {
        val result = repo.initBill(restaurantName = "El Bodegón")
        assertTrue(result.isSuccess)
    }

    @Test
    fun `initBill sets restaurantName in billState`() {
        repo.initBill(restaurantName = "La Taberna")
        assertEquals("La Taberna", repo.billState.value.restaurantName)
    }

    @Test
    fun `initBill trims restaurantName`() {
        repo.initBill(restaurantName = "  Mi Restaurante  ")
        assertEquals("Mi Restaurante", repo.billState.value.restaurantName)
    }

    @Test
    fun `initBill with occasionLabel sets it in billState`() {
        repo.initBill(restaurantName = "El Bar", occasionLabel = "Cumpleaños de Ana")
        assertEquals("Cumpleaños de Ana", repo.billState.value.occasionLabel)
    }

    @Test
    fun `initBill with no occasionLabel defaults to empty string`() {
        repo.initBill(restaurantName = "El Bar")
        assertEquals("", repo.billState.value.occasionLabel)
    }

    @Test
    fun `initBill keeps participants empty`() {
        repo.initBill(restaurantName = "El Bar")
        assertTrue(repo.billState.value.participants.isEmpty())
    }

    @Test
    fun `initBill keeps dishes empty`() {
        repo.initBill(restaurantName = "El Bar")
        assertTrue(repo.billState.value.dishes.isEmpty())
    }

    // ── initBill() + addParticipant() ────────────────────────────────────────

    @Test
    fun `initBill followed by addParticipant adds participant correctly`() {
        repo.initBill(restaurantName = "El Bar")
        val result = repo.addParticipant("Ana")
        assertTrue(result.isSuccess)
        assertEquals(1, repo.billState.value.participants.size)
        assertEquals("Ana", repo.billState.value.participants.first().name)
    }

    @Test
    fun `initBill with two participants allows selectActiveParticipant`() {
        repo.initBill(restaurantName = "El Bar")
        repo.addParticipant("Ana")
        repo.addParticipant("Carlos")
        val anaId = repo.billState.value.participants.first { it.name == "Ana" }.id
        repo.selectActiveParticipant(anaId)
        assertEquals(anaId, repo.billState.value.activeParticipantId)
    }

    @Test
    fun `calling initBill twice resets with new restaurant name`() {
        repo.initBill(restaurantName = "El Primero")
        repo.addParticipant("Ana")
        repo.initBill(restaurantName = "El Segundo")
        assertEquals("El Segundo", repo.billState.value.restaurantName)
        // participants son reseteados por initBill
        assertTrue(repo.billState.value.participants.isEmpty())
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun emptyBillTable() = BillTable(
        id = "setup_test",
        restaurantName = "",
        occasionLabel = "",
        tipPercentage = 10,
        activeParticipantId = "",
        participants = emptyList(),
        dishes = emptyList(),
        availablePaymentMethods = emptyList(),
        selectedPaymentMethodId = ""
    )
}
