package com.francisco.splitbite.repository

import com.francisco.splitbite.model.BillTable
import com.francisco.splitbite.model.DishCategory
import com.francisco.splitbite.model.DishItem
import com.francisco.splitbite.model.Participant
import com.francisco.splitbite.model.PaymentMethod

object SampleBillData {

    fun createDefaultBill(): BillTable {
        val participants = listOf(
            Participant(id = "lucia", name = "Lucía", initial = "L", colorIndex = 0),
            Participant(id = "diego", name = "Diego", initial = "D", colorIndex = 1),
            Participant(id = "marta", name = "Marta", initial = "M", colorIndex = 2),
            Participant(id = "alex", name = "Álex", initial = "Á", colorIndex = 3)
        )

        val dishes = listOf(
            DishItem(
                id = "dish_pan",
                name = "Pan de masa madre",
                quantity = 1,
                totalCents = 600L,
                category = DishCategory.BREAD,
                assignedParticipantIds = listOf("lucia", "diego", "marta", "alex")
            ),
            DishItem(
                id = "dish_burrata",
                name = "Burrata y tomates",
                quantity = 1,
                totalCents = 1400L,
                category = DishCategory.SALAD,
                assignedParticipantIds = listOf("lucia", "diego")
            ),
            DishItem(
                id = "dish_rigatoni",
                name = "Rigatoni al ragú",
                quantity = 1,
                totalCents = 1850L,
                category = DishCategory.PASTA,
                assignedParticipantIds = listOf("lucia")
            ),
            DishItem(
                id = "dish_pizza",
                name = "Pizza de trufa",
                quantity = 1,
                totalCents = 2100L,
                category = DishCategory.PIZZA,
                assignedParticipantIds = listOf("marta", "diego")
            ),
            DishItem(
                id = "dish_agua",
                name = "Agua con gas × 2",
                quantity = 2,
                totalCents = 700L,
                category = DishCategory.DRINK,
                assignedParticipantIds = listOf("lucia", "diego", "marta")
            ),
            DishItem(
                id = "dish_vino",
                name = "Botella de mencía",
                quantity = 1,
                totalCents = 2400L,
                category = DishCategory.WINE,
                assignedParticipantIds = listOf("lucia", "diego", "marta")
            ),
            DishItem(
                id = "dish_tarta",
                name = "Tarta de queso",
                quantity = 1,
                totalCents = 950L,
                category = DishCategory.DESSERT,
                assignedParticipantIds = listOf("lucia", "diego", "marta", "alex")
            )
        )

        val paymentMethods = listOf(
            PaymentMethod(id = "pm_visa", brand = "Visa", last4 = "4242"),
            PaymentMethod(id = "pm_mc", brand = "Mastercard", last4 = "8891")
        )

        return BillTable(
            id = "mesa_verde",
            restaurantName = "La Mesa Verde",
            occasionLabel = "Cena · viernes, 2 oct",
            tipPercentage = 10,
            ivaPercentage = 10,
            activeParticipantId = "lucia",
            participants = participants,
            dishes = dishes,
            availablePaymentMethods = paymentMethods,
            selectedPaymentMethodId = "pm_visa"
        )
    }
}
