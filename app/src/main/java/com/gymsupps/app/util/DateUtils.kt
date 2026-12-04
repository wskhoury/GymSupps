package com.gymsupps.app.util

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateUtils {
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayFormatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy")
    private val monthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy")

    fun toIso(date: LocalDate): String = date.format(isoFormatter)
    fun fromIso(str: String): LocalDate = LocalDate.parse(str, isoFormatter)

    fun formatDisplay(date: LocalDate): String = date.format(displayFormatter)
    fun formatMonthYear(yearMonth: YearMonth): String = yearMonth.format(monthYearFormatter)

    fun dayOfWeekShort(date: LocalDate): String =
        date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
}
