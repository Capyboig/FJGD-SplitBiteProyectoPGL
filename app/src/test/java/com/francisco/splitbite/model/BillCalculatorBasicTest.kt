package com.francisco.splitbite.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BillCalculatorBasicTest {

    @Test
    fun formatEuroCents_formatsSpanishCommaAndEuroSymbol() {
        assertEquals("0,00 €", BillCalculator.formatEuroCents(0L))
        assertEquals("1,50 €", BillCalculator.formatEuroCents(150L))
        assertEquals("43,68 €", BillCalculator.formatEuroCents(4368L))
        assertEquals("110,00 €", BillCalculator.formatEuroCents(11000L))
    }

    @Test
    fun formatFractionLabel_mapsCommonFractionsAndFallback() {
        assertEquals("1 unidad", BillCalculator.formatFractionLabel(1))
        assertEquals("½", BillCalculator.formatFractionLabel(2))
        assertEquals("⅓", BillCalculator.formatFractionLabel(3))
        assertEquals("¼", BillCalculator.formatFractionLabel(4))
        assertEquals("1/5", BillCalculator.formatFractionLabel(5))
    }

    @Test
    fun calculateSubtotalTipAndGrandTotal_handlesZeroAndHalfUpRounding() {
        val dishes = listOf(
            DishItem("d1", "Plato A", 1, 600L, DishCategory.BREAD, listOf("p1")),
            DishItem("d2", "Plato B", 1, 9400L, DishCategory.PASTA, listOf("p1"))
        )
        val bill = BillTable(
            id = "b1",
            restaurantName = "Test",
            occasionLabel = "Hoy",
            tipPercentage = 10,
            ivaPercentage = 10,
            activeParticipantId = "p1",
            participants = listOf(Participant("p1", "Ana", "A", 0)),
            dishes = dishes,
            availablePaymentMethods = emptyList(),
            selectedPaymentMethodId = ""
        )

        assertEquals(10000L, BillCalculator.calculateSubtotalCents(bill))
        assertEquals(1000L, BillCalculator.calculateTipCents(10000L, 10))
        assertEquals(11000L, BillCalculator.calculateGrandTotalCents(bill))

        assertEquals(0L, BillCalculator.calculateTipCents(10000L, 0))
        assertEquals(34L, BillCalculator.calculateTipCents(335L, 10))
    }

    @Test
    fun calculateIncludedIvaCents_extracts10PercentIncludedIva() {
        assertEquals(361L, BillCalculator.calculateIncludedIvaCents(3971L, 10))
        assertEquals(0L, BillCalculator.calculateIncludedIvaCents(0L, 10))
    }
}
