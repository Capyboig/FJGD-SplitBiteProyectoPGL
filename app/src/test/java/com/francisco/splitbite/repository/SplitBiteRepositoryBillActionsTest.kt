package com.francisco.splitbite.repository

import com.francisco.splitbite.model.DishCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitBiteRepositoryBillActionsTest {

    @Test
    fun selectActiveParticipant_updatesOnlyWhenIdExists() {
        val repo = InMemorySplitBiteRepository()
        repo.selectActiveParticipant("diego")
        assertEquals("diego", repo.billState.value.activeParticipantId)

        repo.selectActiveParticipant("unknown")
        assertEquals("diego", repo.billState.value.activeParticipantId)
    }

    @Test
    fun addParticipant_validatesBlankAndDuplicateNames() {
        val repo = InMemorySplitBiteRepository()

        assertTrue(repo.addParticipant("   ").isFailure)
        assertTrue(repo.addParticipant("lucía").isFailure)

        val ok = repo.addParticipant("Carlos")
        assertTrue(ok.isSuccess)
        assertEquals(5, repo.billState.value.participants.size)
        val added = repo.billState.value.participants.last()
        assertEquals("Carlos", added.name)
        assertEquals("C", added.initial)
    }

    @Test
    fun addDish_andToggleAssignments_updateStateCorrectly() {
        val repo = InMemorySplitBiteRepository()

        assertTrue(repo.addDish("", 500L, DishCategory.OTHER, listOf("lucia")).isFailure)
        assertTrue(repo.addDish("Café", 0L, DishCategory.DRINK, listOf("lucia")).isFailure)

        val addResult = repo.addDish("Cafés", 600L, DishCategory.DRINK, listOf("lucia", "diego"))
        assertTrue(addResult.isSuccess)
        assertEquals(8, repo.billState.value.dishes.size)

        val rigatoniId = "dish_rigatoni"
        repo.toggleParticipantInDish(rigatoniId, "diego")
        val rigatoni = repo.billState.value.dishes.first { it.id == rigatoniId }
        assertTrue(rigatoni.assignedParticipantIds.containsAll(listOf("lucia", "diego")))

        repo.updateDishAssignment(rigatoniId, emptyList())
        val unassigned = repo.billState.value.dishes.first { it.id == rigatoniId }
        assertFalse(unassigned.assignedParticipantIds.isNotEmpty())
    }

    @Test
    fun updateTipPercentage_clampsBetween0And100_andResetRestoresDefault() {
        val repo = InMemorySplitBiteRepository()
        repo.updateTipPercentage(-5)
        assertEquals(0, repo.billState.value.tipPercentage)

        repo.updateTipPercentage(150)
        assertEquals(100, repo.billState.value.tipPercentage)

        repo.updateTipPercentage(15)
        assertEquals(15, repo.billState.value.tipPercentage)

        repo.resetDemo()
        assertEquals(10, repo.billState.value.tipPercentage)
        assertEquals(4, repo.billState.value.participants.size)
    }
}
