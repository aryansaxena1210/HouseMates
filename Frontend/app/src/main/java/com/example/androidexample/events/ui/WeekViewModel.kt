//WeekViewModel

package com.example.androidexample.events.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.androidexample.events.model.Event
import com.example.androidexample.events.util.generateDailyWindow
import com.example.androidexample.events.util.startOfWeek
import com.example.androidexample.events.util.weekDays
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID



data class WeekListItem(
    val key: String,
    val startOfWeek: LocalDate,
    val days: List<LocalDate>
)

private const val RANGE = 5

class WeekViewModel(initial: LocalDate = LocalDate.now()) : ViewModel() {

    var selectedDate by mutableStateOf(initial)
        private set

    var headerDisplayDate by mutableStateOf(initial)
        private set

    var dailyData by mutableStateOf(generateDailyWindow(initial))
        private set

    var weeks by mutableStateOf(buildInitialWeeks(initial))
        private set

    fun onDayPressed(date: LocalDate) {
        selectedDate = date
        dailyData = generateDailyWindow(date)
        headerDisplayDate = date
    }

    fun onDailyPageChanged(visibleDate: LocalDate) {
        selectedDate = visibleDate
        headerDisplayDate = visibleDate
        dailyData = generateDailyWindow(visibleDate)
    }

    fun onVisibleWeekChanged(weekStart: LocalDate) {
        val idx = selectedDate.dayOfWeek.value % 7
        val newDate = weekStart.plusDays(idx.toLong())
        selectedDate = newDate
        headerDisplayDate = newDate
        dailyData = generateDailyWindow(newDate)
    }

    fun loadMoreBefore() {
        val first = weeks.first().startOfWeek
        val new = (RANGE downTo 1).map { i ->
            val s = first.minusWeeks(i.toLong())
            WeekListItem(s.toString(), s, weekDays(s))
        }
        weeks = new + weeks
    }

    fun loadMoreAfter() {
        val last = weeks.last().startOfWeek
        val new = (1..RANGE).map { i ->
            val s = last.plusWeeks(i.toLong())
            WeekListItem(s.toString(), s, weekDays(s))
        }
        weeks = weeks + new
    }

    fun getEventsForDay(date: LocalDate): List<Event> {
        val seed = date.dayOfMonth % 3
        if (seed == 0) return emptyList()
        return List(seed) { i ->
            Event(
                id = UUID.randomUUID().toString(),
                date = date,
                title = listOf("Chapter Meeting", "Social", "Study Hall")[i % 3],
                start = LocalTime.of(18 + i, 0).coerceAtMost(LocalTime.of(23, 0)),
                end = LocalTime.of(19 + i, 30).coerceAtMost(LocalTime.of(23, 59)),
                location = listOf("House Lounge", "Annex", "Library")[i % 3],
                description = "Auto-generated placeholder"
            )
        }
    }

    companion object {
        private fun buildInitialWeeks(center: LocalDate): List<WeekListItem> {
            val sunday = startOfWeek(center)
            val list = mutableListOf<WeekListItem>()
            for (offset in -RANGE..RANGE) {
                val s = sunday.plusWeeks(offset.toLong())
                list.add(WeekListItem(s.toString(), s, weekDays(s)))
            }
            return list
        }
    }
}

private fun LocalTime.coerceAtMost(max: LocalTime): LocalTime =
    if (this.isAfter(max)) max else this