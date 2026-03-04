package org.occasi.project.common

import kotlin.test.Test
import kotlin.test.assertEquals

class FormatUtilsTest {

    // --- formatAsPrice tests ---

    @Test
    fun `formatAsPrice formats small number without commas`() {
        assertEquals("₹ 500", 500.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats 4-digit number with Indian grouping`() {
        assertEquals("₹ 2,500", 2500.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats 5-digit number with Indian grouping`() {
        assertEquals("₹ 15,000", 15000.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats 6-digit number with Indian grouping`() {
        assertEquals("₹ 1,00,000", 100000.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats 7-digit number with Indian grouping`() {
        assertEquals("₹ 10,00,000", 1000000.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats 8-digit number with Indian grouping`() {
        assertEquals("₹ 1,00,00,000", 10000000.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats single digit`() {
        assertEquals("₹ 5", 5.formatAsPrice())
    }

    @Test
    fun `formatAsPrice formats zero`() {
        assertEquals("₹ 0", 0.formatAsPrice())
    }

    @Test
    fun `formatAsPrice is deterministic`() {
        val price = 250000
        assertEquals(price.formatAsPrice(), price.formatAsPrice())
    }

    // --- formatAsCount tests ---

    @Test
    fun `formatAsCount returns plain string for values under 1000`() {
        assertEquals("500", 500.formatAsCount())
    }

    @Test
    fun `formatAsCount returns k suffix for 1000`() {
        assertEquals("1.0k", 1000.formatAsCount())
    }

    @Test
    fun `formatAsCount returns k suffix for 1200`() {
        assertEquals("1.2k", 1200.formatAsCount())
    }

    @Test
    fun `formatAsCount returns k suffix for 5600`() {
        assertEquals("5.6k", 5600.formatAsCount())
    }

    @Test
    fun `formatAsCount returns plain string for 999`() {
        assertEquals("999", 999.formatAsCount())
    }

    @Test
    fun `formatAsCount returns plain string for zero`() {
        assertEquals("0", 0.formatAsCount())
    }

    @Test
    fun `formatAsCount truncates to one decimal for large values`() {
        assertEquals("10.0k", 10000.formatAsCount())
    }
}
