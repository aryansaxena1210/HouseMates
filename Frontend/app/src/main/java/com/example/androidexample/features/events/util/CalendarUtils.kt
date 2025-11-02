//CalendarUtils
package com.example.androidexample.features.events.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

fun startOfWeek(date: LocalDate): LocalDate {
    var d = date
    while (d.dayOfWeek != DayOfWeek.SUNDAY) d = d.minusDays(1)
    return d
}

fun weekDays(start: LocalDate): List<LocalDate> =
    (0..6).map { start.plusDays(it.toLong()) }

fun monthName(date: LocalDate): String =
    date.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

fun generateDailyWindow(center: LocalDate): List<LocalDate> {
    val sow = startOfWeek(center)
    val currentWeek = weekDays(sow)
    val currentWeekdayIndex = center.dayOfWeek.value % 7 // Sunday=0
    val prev = sow.minusWeeks(1).plusDays(currentWeekdayIndex.toLong())
    val next = sow.plusWeeks(1).plusDays(currentWeekdayIndex.toLong())
    return listOf(prev) + currentWeek + listOf(next)
}
// --- Month helpers ---

/** First day-of-month (e.g., 2025-02-01). */
fun startOfMonth(d: LocalDate): LocalDate = d.withDayOfMonth(1)

/** Grid anchor: the Sunday on/before the first day of the month. */
fun startOfMonthGrid(d: LocalDate): LocalDate {
    val first = startOfMonth(d)
    return startOfWeek(first)
}

/** Exactly 42 dates (6 rows × 7 columns) for the month grid. */
fun monthGridDays(center: LocalDate): List<LocalDate> {
    val anchor = startOfMonthGrid(center)
    return (0 until 42).map { anchor.plusDays(it.toLong()) }
}

/** True if the date belongs to the visual (header) month. */
fun isSameMonth(a: LocalDate, b: LocalDate): Boolean =
    a.year == b.year && a.month == b.month

/** Returns [rowIndex, colIndex] (0-based) for a date inside the 6×7 grid of its month. */
fun monthGridPosition(target: LocalDate): Pair<Int, Int> {
    val anchor = startOfMonthGrid(target)
    val offset = java.time.temporal.ChronoUnit.DAYS.between(anchor, target).toInt()
    val row = offset / 7
    val col = offset % 7
    return row to col
}