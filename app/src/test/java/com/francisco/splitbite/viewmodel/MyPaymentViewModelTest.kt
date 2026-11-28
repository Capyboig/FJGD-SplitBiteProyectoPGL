package com.francisco.splitbite.viewmodel

import com.francisco.splitbite.repository.InMemorySplitBiteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MyPaymentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun initialState_matchesLuciaPaymentBreakdown() {
        val repo = InMemorySplitBiteRepository()
        val vm = MyPaymentViewModelFactory(repo).create(MyPaymentViewModel::class.java)

        val state = vm.uiState.value
        assertEquals("Lucía · tú", state.header.displayName)
        assertEquals("6 artículos asignados", state.header.itemCountLabel)
        assertEquals("43,68 €", state.header.totalToPayText)
        assertEquals(6, state.consumedItems.size)
        assertEquals("¼ de 6,00 €", state.consumedItems.first().fractionDetailText)
        assertEquals("1,50 €", state.consumedItems.first().shareAmountText)
        assertEquals("39,71 €", state.consumedSubtotalText)
        assertEquals("Propina · 10%", state.tipLabel)
        assertEquals("3,97 €", state.tipAmountText)
        assertEquals("3,61 €", state.ivaIncludedText)
        assertEquals("Visa •••• 4242", state.selectedPaymentMethod?.displayLabel)
        assertTrue(state.canPay)
    }

    @Test
    fun paymentMethodAndConfirmPayment_updateStateAndEmitNavigation() = runTest {
        val repo = InMemorySplitBiteRepository()
        val vm = MyPaymentViewModelFactory(repo).create(MyPaymentViewModel::class.java)

        vm.onSelectPaymentMethod("pm_mc")
        assertEquals("Mastercard •••• 8891", vm.uiState.value.selectedPaymentMethod?.displayLabel)

        vm.onAddPaymentMethod("Amex", "12")
        assertNotNull(vm.uiState.value.errorMessage)
        vm.onDismissError()

        vm.onAddPaymentMethod("Amex", "1234")
        assertEquals("Amex •••• 1234", vm.uiState.value.selectedPaymentMethod?.displayLabel)

        var navigated = false
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.paymentSucceededEvent.first()
            navigated = true
        }
        vm.onConfirmPayment()
        assertTrue(navigated)
        assertFalse(vm.uiState.value.canPay)
        assertTrue(vm.uiState.value.header.isPaid)
        job.cancel()
    }
}
