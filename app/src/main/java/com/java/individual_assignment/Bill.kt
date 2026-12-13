package com.java.individual_assignment

import java.math.BigDecimal

data class Bill(
    val id: Long = 0,
    val month: String,
    val kwh: Int,
    val rebate: Int,
    val charges: BigDecimal,
    val finalCost: BigDecimal
)

/** Progressive tariff calculation; values remain decimal-safe until formatted for display. */
object Tariff {
    fun charges(kwh: Int): BigDecimal {
        require(kwh in 1..1000) { "Usage must be between 1 and 1000 kWh." }
        val first = minOf(kwh, 200)
        val second = minOf((kwh - 200).coerceAtLeast(0), 100)
        val third = minOf((kwh - 300).coerceAtLeast(0), 300)
        val rest = (kwh - 600).coerceAtLeast(0)
        return BigDecimal(first).multiply(BigDecimal("0.218"))
            .add(BigDecimal(second).multiply(BigDecimal("0.334")))
            .add(BigDecimal(third).multiply(BigDecimal("0.516")))
            .add(BigDecimal(rest).multiply(BigDecimal("0.546")))
    }

    fun finalCost(charges: BigDecimal, rebate: Int): BigDecimal {
        require(rebate in 0..5) { "Rebate must be between 0% and 5%." }
        return charges.subtract(charges.multiply(BigDecimal(rebate)).divide(BigDecimal(100)))
    }
}
