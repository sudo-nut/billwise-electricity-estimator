package com.java.individual_assignment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.math.BigDecimal

class TariffTest {
    @Test fun progressiveBoundaries() {
        assertEquals(0, BigDecimal("0.218").compareTo(Tariff.charges(1)))
        assertEquals(0, BigDecimal("43.600").compareTo(Tariff.charges(200)))
        assertEquals(0, BigDecimal("43.934").compareTo(Tariff.charges(201)))
        assertEquals(0, BigDecimal("77.000").compareTo(Tariff.charges(300)))
        assertEquals(0, BigDecimal("77.516").compareTo(Tariff.charges(301)))
        assertEquals(0, BigDecimal("231.800").compareTo(Tariff.charges(600)))
        assertEquals(0, BigDecimal("232.346").compareTo(Tariff.charges(601)))
        assertEquals(0, BigDecimal("450.200").compareTo(Tariff.charges(1000)))
        assertEquals(0, BigDecimal("60.300").compareTo(Tariff.charges(250)))
        assertEquals(0, BigDecimal("163.172").compareTo(Tariff.charges(467)))
        assertEquals(0, BigDecimal("32.700").compareTo(Tariff.charges(150)))
    }
    @Test fun rebateIsCalculatedBeforeDisplayRounding() {
        assertEquals(0, BigDecimal("163.172").compareTo(Tariff.finalCost(BigDecimal("163.172"), 0)))
        assertEquals(0, BigDecimal("155.0134").compareTo(Tariff.finalCost(BigDecimal("163.172"), 5)))
    }

    @Test fun rejectsUsageAndRebateOutsideAllowedRanges() {
        assertThrows(IllegalArgumentException::class.java) { Tariff.charges(0) }
        assertThrows(IllegalArgumentException::class.java) { Tariff.charges(1001) }
        assertThrows(IllegalArgumentException::class.java) { Tariff.finalCost(BigDecimal("10.00"), 6) }
    }
}
