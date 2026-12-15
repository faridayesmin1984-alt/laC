package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

data class BillSplitResult(
  val billAmount: Double,
  val tipAmount: Double,
  val totalAmount: Double,
  val perPersonAmount: Double,
)

object BillSplitterEngine {

  fun calculate(
    billAmount: Double,
    tipPercent: Int,
    peopleCount: Int,
    roundUpPerPerson: Boolean,
  ): BillSplitResult {
    val safeBill = billAmount.coerceAtLeast(0.0)
    val safeTip = tipPercent.coerceIn(0, 100)
    val safePeople = peopleCount.coerceAtLeast(1)

    val tip = safeBill * (safeTip / 100.0)
    val total = safeBill + tip
    val rawPerPerson = total / safePeople
    val perPerson = if (roundUpPerPerson && rawPerPerson > 0.0) {
      BigDecimal.valueOf(rawPerPerson).setScale(0, RoundingMode.CEILING).toDouble()
    } else {
      BigDecimal.valueOf(rawPerPerson).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    return BillSplitResult(
      billAmount = roundMoney(safeBill),
      tipAmount = roundMoney(tip),
      totalAmount = roundMoney(total),
      perPersonAmount = perPerson,
    )
  }

  private fun roundMoney(value: Double): Double =
    BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
}
