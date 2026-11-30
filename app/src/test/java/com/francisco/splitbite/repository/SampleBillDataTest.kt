package com.francisco.splitbite.repository

import com.francisco.splitbite.model.BillCalculator
import com.francisco.splitbite.model.PaymentStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleBillDataTest {

    @Test
    fun createDefaultBill_matchesMesaVerdeScenario() {
        val bill = SampleBillData.createDefaultBill()

        assertEquals("La Mesa Verde", bill.restaurantName)
        assertEquals("Cena · viernes, 2 oct", bill.occasionLabel)
        assertEquals(10, bill.tipPercentage)
        assertEquals(10, bill.ivaPercentage)
        assertEquals(4, bill.participants.size)
        assertEquals(7, bill.dishes.size)
        assertTrue(bill.participants.all { it.paymentStatus == PaymentStatus.PENDING })
        assertTrue(bill.availablePaymentMethods.size >= 2)
        assertEquals("Visa •••• 4242", bill.selectedPaymentMethod()?.displayLabel)

        val breakdowns = BillCalculator.calculateParticipantBreakdowns(bill).associateBy { it.participantId }
        assertEquals(11000L, BillCalculator.calculateGrandTotalCents(bill))
        assertEquals(4368L, breakdowns.getValue("lucia").totalCents)
        assertEquals(3488L, breakdowns.getValue("diego").totalCents)
        assertEquals(2718L, breakdowns.getValue("marta").totalCents)
        assertEquals(426L, breakdowns.getValue("alex").totalCents)
    }
}
