package com.francisco.splitbite.repository

import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.PaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitBiteRepositoryPaymentTest {

    @Test
    fun selectAndAddPaymentMethod_validatesLast4Digits() {
        val repo = InMemorySplitBiteRepository()
        repo.selectPaymentMethod("pm_mc")
        assertEquals("pm_mc", repo.billState.value.selectedPaymentMethodId)

        assertTrue(repo.addPaymentMethod("", "1234").isFailure)
        assertTrue(repo.addPaymentMethod("Amex", "12").isFailure)
        assertTrue(repo.addPaymentMethod("Amex", "12ab").isFailure)

        val added = repo.addPaymentMethod("Amex", "9876")
        assertTrue(added.isSuccess)
        assertEquals("Amex •••• 9876", repo.billState.value.selectedPaymentMethod()?.displayLabel)
    }

    @Test
    fun confirmActiveParticipantPayment_marksPaidPreventsDoublePayAndSettlesAll() {
        val repo = InMemorySplitBiteRepository()

        val firstPay = repo.confirmActiveParticipantPayment(timestampLabel = "2 oct · 22:18")
        assertTrue(firstPay.isSuccess)
        val record = firstPay.getOrThrow()
        assertEquals(4368L, record.paidAmountCents)
        assertEquals("Visa •••• 4242", record.methodLabel)
        assertEquals("La Mesa Verde", record.restaurantName)
        assertEquals(
            PaymentStatus.PAID,
            repo.billState.value.participants.first { it.id == "lucia" }.paymentStatus
        )

        // Prevent double payment
        assertTrue(repo.confirmActiveParticipantPayment("2 oct · 22:19").isFailure)

        // Pay remaining 3 participants
        listOf("diego", "marta", "alex").forEach { id ->
            repo.selectActiveParticipant(id)
            assertTrue(repo.confirmActiveParticipantPayment("2 oct · 22:20").isSuccess)
        }

        val progress = BillCalculator.calculateGroupPaymentProgress(repo.billState.value)
        assertTrue(progress.isFullySettled)
        assertEquals(4, progress.paidCount)
        assertEquals(11000L, progress.paidAmountCents)
    }

    @Test
    fun confirmPayment_failsWhenDishesAreUnassigned() {
        val repo = InMemorySplitBiteRepository()
        repo.updateDishAssignment("dish_pan", emptyList())

        val result = repo.confirmActiveParticipantPayment("2 oct · 22:18")
        assertTrue(result.isFailure)
    }

    @Test
    fun repositoryProvider_returnsSameSingletonInstance() {
        assertSame(SplitBiteRepositoryProvider.instance, SplitBiteRepositoryProvider.instance)
    }
}
