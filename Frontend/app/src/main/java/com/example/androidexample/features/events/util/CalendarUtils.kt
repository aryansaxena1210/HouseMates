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