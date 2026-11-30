package com.francisco.splitbite.model

import java.util.Locale

data class DishShareResult(
    val sharesByParticipant: Map<String, Long>,
    val hasRemainderAdjustment: Boolean
)

data class ConsumedDishShare(
    val dish: DishItem,
    val shareCents: Long,
    val splitCount: Int
)

data class ParticipantBreakdown(
    val participantId: String,
    val consumedDishes: List<ConsumedDishShare>,
    val consumedCents: Long,
    val tipCents: Long,
    val ivaIncludedCents: Long,
    val totalCents: Long
)

data class GroupPaymentProgress(
    val paidAmountCents: Long,
    val totalAmountCents: Long,
    val paidCount: Int,
    val totalCount: Int,
    val progressFraction: Float,
    val isFullySettled: Boolean
)

/**
 * Pure integer-cent financial calculation engine for SplitBite.
 */
object BillCalculator {

    fun formatEuroCents(cents: Long): String {
        val absCents = kotlin.math.abs(cents)
        val euros = absCents / 100L
        val decimals = absCents % 100L
        val sign = if (cents < 0L) "-" else ""
        return String.format(Locale.US, "%s%d,%02d €", sign, euros, decimals)
    }

    fun formatFractionLabel(splitCount: Int): String = when (splitCount) {
        1 -> "1 unidad"
        2 -> "½"
        3 -> "⅓"
        4 -> "¼"
        else -> "1/$splitCount"
    }

    fun calculateSubtotalCents(bill: BillTable): Long =
        bill.dishes.sumOf { it.totalCents }

    fun calculateTipCents(subtotalCents: Long, tipPercentage: Int): Long {
        if (subtotalCents <= 0L || tipPercentage <= 0) return 0L
        return (subtotalCents * tipPercentage.toLong() + 50L) / 100L
    }

    fun calculateGrandTotalCents(bill: BillTable): Long {
        val subtotal = calculateSubtotalCents(bill)
        return subtotal + calculateTipCents(subtotal, bill.tipPercentage)
    }

    fun calculateIncludedIvaCents(grossCents: Long, ivaPercentage: Int): Long {
        if (grossCents <= 0L || ivaPercentage <= 0) return 0L
        val divisor = 100L + ivaPercentage.toLong()
        val netCents = ((grossCents * 100L) + (divisor / 2L)) / divisor
        return grossCents - netCents
    }

    fun calculateDishShares(dishes: List<DishItem>): Map<String, DishShareResult> {
        val extraCentsCount = mutableMapOf<String, Int>()
        var unevenDishIndex = 0
        val result = linkedMapOf<String, DishShareResult>()

        for (dish in dishes) {
            val assigned = dish.assignedParticipantIds.distinct()
            if (assigned.isEmpty()) {
                result[dish.id] = DishShareResult(emptyMap(), hasRemainderAdjustment = false)
                continue
            }

            val count = assigned.size
            val baseShare = dish.totalCents / count.toLong()
            val remainder = (dish.totalCents % count.toLong()).toInt()

            if (remainder == 0) {
                val shares = assigned.associateWith { baseShare }
                result[dish.id] = DishShareResult(shares, hasRemainderAdjustment = false)
            } else {
                val offset = (unevenDishIndex + 1) % 2
                unevenDishIndex++

                val orderedIndices = (0 until count).sortedWith(
                    compareBy<Int>(
                        { idx -> extraCentsCount.getOrDefault(assigned[idx], 0) },
                        { idx -> ((idx - offset) + count) % count }
                    )
                )
                val bonusSet = orderedIndices.take(remainder).toSet()
                val shares = linkedMapOf<String, Long>()
                assigned.forEachIndexed { idx, participantId ->
                    val bonus = if (idx in bonusSet) 1L else 0L
                    if (bonus > 0L) {
                        extraCentsCount[participantId] =
                            extraCentsCount.getOrDefault(participantId, 0) + 1
                    }
                    shares[participantId] = baseShare + bonus
                }
                result[dish.id] = DishShareResult(shares, hasRemainderAdjustment = true)
            }
        }
        return result
    }

    fun calculateParticipantBreakdowns(bill: BillTable): List<ParticipantBreakdown> {
        val dishShares = calculateDishShares(bill.dishes)
        val subtotalCents = calculateSubtotalCents(bill)
        val totalTipCents = calculateTipCents(subtotalCents, bill.tipPercentage)

        val consumedPerParticipant = bill.participants.map { participant ->
            val consumedList = mutableListOf<ConsumedDishShare>()
            var consumedSum = 0L
            for (dish in bill.dishes) {
                val shareResult = dishShares[dish.id] ?: continue
                val share = shareResult.sharesByParticipant[participant.id]
                if (share != null) {
                    consumedList += ConsumedDishShare(
                        dish = dish,
                        shareCents = share,
                        splitCount = shareResult.sharesByParticipant.size
                    )
                    consumedSum += share
                }
            }
            participant.id to (consumedList to consumedSum)
        }

        val assignedSubtotal = consumedPerParticipant.sumOf { it.second.second }
        val allDishesAssigned = bill.dishes.all { it.assignedParticipantIds.isNotEmpty() }

        val tipByParticipant: Map<String, Long> = when {
            assignedSubtotal <= 0L || totalTipCents <= 0L ->
                bill.participants.associate { it.id to 0L }
            allDishesAssigned && assignedSubtotal == subtotalCents -> {
                val baseTips = consumedPerParticipant.mapIndexed { idx, (id, pair) ->
                    val consumed = pair.second
                    val numerator = consumed * totalTipCents
                    val base = numerator / assignedSubtotal
                    val rem = numerator % assignedSubtotal
                    Triple(id, base, rem to idx)
                }
                val leftover = (totalTipCents - baseTips.sumOf { it.second }).toInt()
                val bonusIds = baseTips
                    .sortedWith(
                        compareByDescending<Triple<String, Long, Pair<Long, Int>>> { it.third.first }
                            .thenByDescending { consumedPerParticipant[it.third.second].second.second }
                            .thenBy { it.third.second }
                    )
                    .take(leftover.coerceAtLeast(0))
                    .map { it.first }
                    .toSet()
                baseTips.associate { (id, base, _) ->
                    id to (base + if (id in bonusIds) 1L else 0L)
                }
            }
            else -> {
                consumedPerParticipant.associate { (id, pair) ->
                    id to calculateTipCents(pair.second, bill.tipPercentage)
                }
            }
        }

        return consumedPerParticipant.map { (id, pair) ->
            val (items, consumed) = pair
            val tip = tipByParticipant[id] ?: 0L
            val iva = calculateIncludedIvaCents(consumed, bill.ivaPercentage)
            ParticipantBreakdown(
                participantId = id,
                consumedDishes = items,
                consumedCents = consumed,
                tipCents = tip,
                ivaIncludedCents = iva,
                totalCents = consumed + tip
            )
        }
    }

    fun calculateGroupPaymentProgress(bill: BillTable): GroupPaymentProgress {
        val breakdowns = calculateParticipantBreakdowns(bill).associateBy { it.participantId }
        val totalBillCents = calculateGrandTotalCents(bill)
        val paidParticipants = bill.participants.filter { it.paymentStatus == PaymentStatus.PAID }
        val paidAmountCents = paidParticipants.sumOf { participant ->
            participant.paymentRecord?.paidAmountCents
                ?: breakdowns[participant.id]?.totalCents
                ?: 0L
        }
        val totalCount = bill.participants.size
        val paidCount = paidParticipants.size
        val progressFraction = if (totalBillCents > 0L) {
            (paidAmountCents.toFloat() / totalBillCents.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val allDishesAssigned = bill.dishes.all { it.assignedParticipantIds.isNotEmpty() }
        val isFullySettled = totalCount > 0 &&
            paidCount == totalCount &&
            allDishesAssigned &&
            paidAmountCents >= totalBillCents

        return GroupPaymentProgress(
            paidAmountCents = paidAmountCents,
            totalAmountCents = totalBillCents,
            paidCount = paidCount,
            totalCount = totalCount,
            progressFraction = progressFraction,
            isFullySettled = isFullySettled
        )
    }
}
