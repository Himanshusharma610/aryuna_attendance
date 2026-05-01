package com.founda.attendance.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Centralised date utilities. Uses Calendar + SimpleDateFormat for API 21+ compatibility
 * (avoids java.time.LocalDate which requires API 26+).
 */
object DateUtils {

    private const val DB_DATE_FORMAT = "yyyy-MM-dd"
    private val dbSdf = SimpleDateFormat(DB_DATE_FORMAT, Locale.US)

    /** Returns today's date as "yyyy-MM-dd". */
    fun today(): String = dbSdf.format(Calendar.getInstance().time)

    /**
     * Formats a calendar date to "yyyy-MM-dd".
     * @param month  0-indexed (as returned by DatePickerDialog).
     */
    fun format(year: Int, month: Int, day: Int): String {
        val cal = Calendar.getInstance()
        cal.set(year, month, day)
        return dbSdf.format(cal.time)
    }

    /**
     * Builds a SQLite LIKE pattern to match all records in a given month.
     * Example: year=2024, month=2 → "2024-03-%"
     * @param month  0-indexed (as returned by DatePickerDialog).
     */
    fun monthPattern(year: Int, month: Int): String {
        val m = String.format(Locale.US, "%02d", month + 1)
        return "$year-$m-%"
    }

    /**
     * Converts a stored "yyyy-MM-dd" date to a human-readable "dd MMM yyyy".
     * Returns the original string on parse failure.
     */
    fun displayFormat(dateStr: String): String {
        return try {
            val date = dbSdf.parse(dateStr) ?: return dateStr
            val displaySdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            displaySdf.format(date)
        } catch (e: Exception) {
            dateStr
        }
    }
}
