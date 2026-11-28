package com.francisco.splitbite.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitBiteModelsTest {

    @Test
    fun participant_defaultsToPendingWithNullRecord() {
        val p = Participant(id = "p1", name = "Lucía", initial = "L", colorIndex = 0)
        assertEquals(PaymentStatus.PENDING, p.paymentStatus)
        assertNull(p.paymentRecord)
    }

    @Test
    fun dishItem_assignmentType_mapsCorrectly() {
        val unassigned = DishItem("d1", "Pan", 1, 600L, DishCategory.BREAD, emptyList())
        val personal = DishItem("d2", "Pasta", 1, 1850L, DishCategory.PASTA, listOf("lucia"))
        val shared = DishItem("d3", "Pizza", 1, 2100L, DishCategory.PIZZA, listOf("marta", "diego"))

        assertEquals(AssignmentType.UNASSIGNED, unassigned.assignmentType())
        assertEquals(AssignmentType.PERSONAL, personal.assignmentType())
        assertEquals(AssignmentType.SHARED, shared.assignmentType())

        assertTrue(personal.isSingleOwner("lucia"))
        assertFalse(personal.isSingleOwner("diego"))
        assertFalse(shared.isSingleOwner("marta"))
    }

    @Test
    fun paymentMethod_displayLabel_formatsBrandAndLast4() {
        val method = PaymentMethod(id = "pm1", brand = "Visa", last4 = "4242")
        assertEquals("Visa •••• 4242", method.displayLabel)
    }

    @Test
    fun billTable_activeParticipantAndSelectedPaymentMethod_resolveCorrectly() {
        val p1 = Participant("lucia", "Lucía", "L", 0)
        val p2 = Participant("diego", "Diego", "D", 1)
        val pm1 = PaymentMethod("pm1", "Visa", "4242")
        val bill = BillTable(
            id = "b1",
            restaurantName = "La Mesa Verde",
            occasionLabel = "Cena · viernes, 2 oct",
            tipPercentage = 10,
            ivaPercentage = 10,
            activeParticipantId = "diego",
            participants = listOf(p1, p2),
            dishes = emptyList(),
            availablePaymentMethods = listOf(pm1),
            selectedPaymentMethodId = "pm1"
        )

        assertEquals(p2, bill.activeParticipant())
        assertEquals(pm1, bill.selectedPaymentMethod())
    }
}
