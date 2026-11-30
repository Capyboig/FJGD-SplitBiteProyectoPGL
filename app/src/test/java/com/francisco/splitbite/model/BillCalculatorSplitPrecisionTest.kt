package com.francisco.splitbite.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BillCalculatorSplitPrecisionTest {

    private fun mesaVerdeBill(
        tipPercentage: Int = 10,
        paidIds: Set<String> = emptySet()
    ): BillTable {
        val participants = listOf(
            Participant("lucia", "Lucía", "L", 0),
            Participant("diego", "Diego", "D", 1),
            Participant("marta", "Marta", "M", 2),
            Participant("alex", "Álex", "Á", 3)
        ).map { p ->
            if (p.id in paidIds) p.copy(paymentStatus = PaymentStatus.PAID) else p
        }

        val dishes = listOf(
            DishItem("d1", "Pan de masa madre", 1, 600L, DishCategory.BREAD, listOf("lucia", "diego", "marta", "alex")),
            DishItem("d2", "Burrata y tomates", 1, 1400L, DishCategory.SALAD, listOf("lucia", "diego")),
            DishItem("d3", "Rigatoni al ragú", 1, 1850L, DishCategory.PASTA, listOf("lucia")),
            DishItem("d4", "Pizza de trufa", 1, 2100L, DishCategory.PIZZA, listOf("marta", "diego")),
            DishItem("d5", "Agua con gas × 2", 2, 700L, DishCategory.DRINK, listOf("lucia", "diego", "marta")),
            DishItem("d6", "Botella de mencía", 1, 2400L, DishCategory.WINE, listOf("lucia", "diego", "marta")),
            DishItem("d7", "Tarta de queso", 1, 950L, DishCategory.DESSERT, listOf("lucia", "diego", "marta", "alex"))
        )

        return BillTable(
            id = "mesa_verde",
            restaurantName = "La Mesa Verde",
            occasionLabel = "Cena · viernes, 2 oct",
            tipPercentage = tipPercentage,
            ivaPercentage = 10,
            activeParticipantId = "lucia",
            participants = participants,
            dishes = dishes,
            availablePaymentMethods = listOf(PaymentMethod("pm_visa", "Visa", "4242")),
            selectedPaymentMethodId = "pm_visa"
        )
    }

    @Test
    fun calculateDishShares_marksExactAndRemainderAdjustedDishes() {
        val bill = mesaVerdeBill()
        val shares = BillCalculator.calculateDishShares(bill.dishes)

        val pan = shares.getValue("d1")
        assertFalse(pan.hasRemainderAdjustment)
        assertEquals(600L, pan.sharesByParticipant.values.sum())
        assertEquals(150L, pan.sharesByParticipant["lucia"])

        val agua = shares.getValue("d5")
        assertTrue(agua.hasRemainderAdjustment)
        assertEquals(700L, agua.sharesByParticipant.values.sum())

        val tarta = shares.getValue("d7")
        assertTrue(tarta.hasRemainderAdjustment)
        assertEquals(950L, tarta.sharesByParticipant.values.sum())
    }

    @Test
    fun calculateParticipantBreakdowns_matchesMesaVerdeMockupsToExactCent() {
        val bill = mesaVerdeBill(tipPercentage = 10)
        val breakdowns = BillCalculator.calculateParticipantBreakdowns(bill)
        val byId = breakdowns.associateBy { it.participantId }

        assertEquals(10000L, breakdowns.sumOf { it.consumedCents })
        assertEquals(1000L, breakdowns.sumOf { it.tipCents })
        assertEquals(11000L, breakdowns.sumOf { it.totalCents })

        val lucia = byId.getValue("lucia")
        assertEquals(6, lucia.consumedDishes.size)
        assertEquals(3971L, lucia.consumedCents)
        assertEquals(397L, lucia.tipCents)
        assertEquals(361L, lucia.ivaIncludedCents)
        assertEquals(4368L, lucia.totalCents)

        assertEquals(3488L, byId.getValue("diego").totalCents)
        assertEquals(2718L, byId.getValue("marta").totalCents)
        assertEquals(426L, byId.getValue("alex").totalCents)
    }

    @Test
    fun calculateParticipantBreakdowns_withUnassignedDish_keepsTipZeroForUnassigned() {
        val bill = mesaVerdeBill().copy(
            dishes = listOf(
                DishItem("d1", "Pan", 1, 1000L, DishCategory.BREAD, emptyList())
            )
        )
        val breakdowns = BillCalculator.calculateParticipantBreakdowns(bill)
        assertEquals(0L, breakdowns.sumOf { it.consumedCents })
        assertEquals(0L, breakdowns.sumOf { it.tipCents })
    }

    @Test
    fun calculateGroupPaymentProgress_tracksPartialAndFullSettlement() {
        val partialBill = mesaVerdeBill(paidIds = setOf("lucia"))
        val partial = BillCalculator.calculateGroupPaymentProgress(partialBill)
        assertEquals(4368L, partial.paidAmountCents)
        assertEquals(11000L, partial.totalAmountCents)
        assertEquals(1, partial.paidCount)
        assertEquals(4, partial.totalCount)
        assertFalse(partial.isFullySettled)

        val fullBill = mesaVerdeBill(paidIds = setOf("lucia", "diego", "marta", "alex"))
        val full = BillCalculator.calculateGroupPaymentProgress(fullBill)
        assertEquals(11000L, full.paidAmountCents)
        assertEquals(4, full.paidCount)
        assertTrue(full.isFullySettled)
        assertEquals(1.0f, full.progressFraction, 0.0001f)
    }
}
