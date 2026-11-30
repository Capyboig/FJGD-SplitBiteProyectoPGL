package com.francisco.splitbite.viewmodel

import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.SetupStep
import com.francisco.splitbite.repository.InMemorySplitBiteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * TDD RED → GREEN — Tarea 6.3
 * Tests para SetupViewModel y SetupViewModelFactory.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SetupViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repo: InMemorySplitBiteRepository
    private lateinit var viewModel: SetupViewModel

    @Before
    fun setUp() {
        repo = InMemorySplitBiteRepository(emptyBillTable())
        viewModel = SetupViewModel(repo)
    }

    // ── Estado inicial ───────────────────────────────────────────────────────

    @Test
    fun `initial step is RESTAURANT_INFO`() = runTest {
        advanceUntilIdle()
        assertEquals(SetupStep.RESTAURANT_INFO, viewModel.uiState.value.step)
    }

    @Test
    fun `initial restaurantName is empty`() = runTest {
        advanceUntilIdle()
        assertEquals("", viewModel.uiState.value.restaurantName)
    }

    @Test
    fun `initial canProceedFromRestaurant is false`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.canProceedFromRestaurant)
    }

    @Test
    fun `initial canProceedFromGuests is false`() = runTest {
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.canProceedFromGuests)
    }

    @Test
    fun `initial errorMessage is null`() = runTest {
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    // ── Paso A: nombre restaurante ───────────────────────────────────────────

    @Test
    fun `onRestaurantNameChanged updates restaurantName in state`() = runTest {
        viewModel.onRestaurantNameChanged("El Bodegón")
        advanceUntilIdle()
        assertEquals("El Bodegón", viewModel.uiState.value.restaurantName)
    }

    @Test
    fun `onRestaurantNameChanged to non-blank enables canProceedFromRestaurant`() = runTest {
        viewModel.onRestaurantNameChanged("La Taberna")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.canProceedFromRestaurant)
    }

    @Test
    fun `onRestaurantNameChanged to blank disables canProceedFromRestaurant`() = runTest {
        viewModel.onRestaurantNameChanged("La Taberna")
        viewModel.onRestaurantNameChanged("")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.canProceedFromRestaurant)
    }

    @Test
    fun `onOccasionLabelChanged updates occasionLabel in state`() = runTest {
        viewModel.onOccasionLabelChanged("Cumpleaños")
        advanceUntilIdle()
        assertEquals("Cumpleaños", viewModel.uiState.value.occasionLabel)
    }

    // ── onConfirmRestaurantInfo ───────────────────────────────────────────────

    @Test
    fun `onConfirmRestaurantInfo with blank name sets errorMessage and stays on step A`() = runTest {
        viewModel.onRestaurantNameChanged("")
        viewModel.onConfirmRestaurantInfo()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(SetupStep.RESTAURANT_INFO, viewModel.uiState.value.step)
    }

    @Test
    fun `onConfirmRestaurantInfo with valid name advances to ADD_GUESTS`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        advanceUntilIdle()
        assertEquals(SetupStep.ADD_GUESTS, viewModel.uiState.value.step)
    }

    @Test
    fun `onConfirmRestaurantInfo with valid name clears errorMessage`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onConfirmRestaurantInfo calls repo initBill`() = runTest {
        viewModel.onRestaurantNameChanged("Mi Restaurante")
        viewModel.onConfirmRestaurantInfo()
        advanceUntilIdle()
        assertEquals("Mi Restaurante", repo.billState.value.restaurantName)
    }

    // ── Paso B: comensales ───────────────────────────────────────────────────

    @Test
    fun `onAddParticipant adds participant to state`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        advanceUntilIdle()
        assertEquals(1, viewModel.uiState.value.participants.size)
        assertEquals("Ana", viewModel.uiState.value.participants.first().rawName)
    }

    @Test
    fun `onAddParticipant duplicate sets errorMessage`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        viewModel.onAddParticipant("Ana")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onAddParticipant blank name sets errorMessage`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("")
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onSelectSelf updates activeParticipantId in state`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        advanceUntilIdle()
        val anaId = viewModel.uiState.value.participants.first().id
        viewModel.onSelectSelf(anaId)
        advanceUntilIdle()
        assertEquals(anaId, viewModel.uiState.value.activeParticipantId)
    }

    // ── onConfirmSetup ───────────────────────────────────────────────────────

    @Test
    fun `onConfirmSetup with 1 participant returns false and sets errorMessage`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        advanceUntilIdle()
        val anaId = viewModel.uiState.value.participants.first().id
        viewModel.onSelectSelf(anaId)
        val result = viewModel.onConfirmSetup()
        advanceUntilIdle()
        assertFalse(result)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onConfirmSetup with 2+ participants but no self selected returns false`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        viewModel.onAddParticipant("Carlos")
        advanceUntilIdle()
        // No llamar onSelectSelf
        val result = viewModel.onConfirmSetup()
        advanceUntilIdle()
        assertFalse(result)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `onConfirmSetup with 2+ participants and self selected returns true`() = runTest {
        viewModel.onRestaurantNameChanged("El Bar")
        viewModel.onConfirmRestaurantInfo()
        viewModel.onAddParticipant("Ana")
        viewModel.onAddParticipant("Carlos")
        advanceUntilIdle()
        val anaId = viewModel.uiState.value.participants.first { it.rawName == "Ana" }.id
        viewModel.onSelectSelf(anaId)
        val result = viewModel.onConfirmSetup()
        advanceUntilIdle()
        assertTrue(result)
    }

    // ── onDismissError ───────────────────────────────────────────────────────

    @Test
    fun `onDismissError clears errorMessage`() = runTest {
        viewModel.onRestaurantNameChanged("")
        viewModel.onConfirmRestaurantInfo()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.errorMessage)
        viewModel.onDismissError()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.errorMessage)
    }

    // ── SetupViewModelFactory ────────────────────────────────────────────────

    @Test
    fun `SetupViewModelFactory creates SetupViewModel instance`() {
        val factory = SetupViewModelFactory(repo)
        val vm = factory.create(SetupViewModel::class.java)
        assertNotNull(vm)
        assertTrue(vm is SetupViewModel)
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
