package com.founda.attendance

import com.founda.attendance.util.DateUtils
import org.junit.Test
import org.junit.Assert.*

class DateUtilsTest {

    @Test
    fun testDisplayFormat() {
        val input = "2023-10-27"
        val output = DateUtils.displayFormat(input)
        // Note: result depends on locale, but "27 Oct 2023" is common for US locale
        assertTrue(output.contains("27"))
        assertTrue(output.contains("2023"))
    }

    @Test
    fun testMonthPattern() {
        val pattern = DateUtils.monthPattern(2024, 2) // March (0-indexed)
        assertEquals("2024-03-%", pattern)
    }

    @Test
    fun testFormat() {
        val formatted = DateUtils.format(2023, 9, 27) // October (0-indexed)
        assertEquals("2023-10-27", formatted)
    }
}
