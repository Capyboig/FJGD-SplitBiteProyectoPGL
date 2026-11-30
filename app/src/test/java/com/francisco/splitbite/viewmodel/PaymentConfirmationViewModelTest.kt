package com.francisco.splitbite.viewmodel

import com.francisco.splitbite.model.PaymentStatus
import com.francisco.splitbite.repository.InMemorySplitBiteRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PaymentConfirmationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun afterFirstPayment_showsConfirmationAndGroupProgress() {
        val repo = InMemorySplitBiteRepository()
        repo.confirmActiveParticipantPayment("2 oct · 22:18")

        val vm = PaymentConfirmationViewModelFactory(repo)
            .create(PaymentConfirmationViewModel::class.java)

        val state = vm.uiState.value
        assertEquals("La Mesa Verde", state.restaurantName)
        assertEquals("43,68 €", state.paidAmountText)
        assertNotNull(state.paymentRecord)
        assertEquals("43,68 € / 110,00 €", state.groupProgress.paidVsTotalText)
        assertEquals("1 de 4 personas ha pagado", state.groupProgress.paidCountLabel)
        assertFalse(state.groupProgress.isTableFullySettled)

        assertEquals(PaymentStatus.PAID, state.participantStatuses[0].status)
        assertEquals(PaymentStatus.PENDING, state.participantStatuses[1].status)
        assertTrue(state.shareReceiptText.contains("La Mesa Verde"))
        assertTrue(state.shareReceiptText.contains("43,68 €"))

        vm.onToggleReceiptDialog(true)
        assertTrue(vm.uiState.value.showReceiptDialog)
        vm.onToggleReceiptDialog(false)
        assertFalse(vm.uiState.value.showReceiptDialog)
    }

    @Test
    fun afterAllPay_marksTableFullySettled() {
        val repo = InMemorySplitBiteRepository()
        listOf("lucia", "diego", "marta", "alex").forEach { id ->
            repo.selectActiveParticipant(id)
            repo.confirmActiveParticipantPayment("2 oct · 22:20")
        }

        val vm = PaymentConfirmationViewModelFactory(repo)
            .create(PaymentConfirmationViewModel::class.java)

        val state = vm.uiState.value
        assertEquals("4 de 4 personas han pagado", state.groupProgress.paidCountLabel)
        assertTrue(state.groupProgress.isTableFullySettled)
        assertEquals(1.0f, state.groupProgress.progressFraction, 0.0001f)
    }
}
