//WeekViewModel

package com.example.androidexample.features.events.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.androidexample.features.events.model.Event
import com.example.androidexample.features.events.util.generateDailyWindow
import com.example.androidexample.features.events.util.startOfWeek
import com.example.androidexample.features.events.util.weekDays
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID
import androidx.lifecycle.viewModelScope
import com.example.androidexample.features.events.data.EventRepository
import com.example.androidexample.features.events.util.*
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver


enum class DateChangeSource {
    PAGER,
    HEADER,
    WEEK
}

data class WeekListItem(
    val key: String,
    val startOfWeek: LocalDate,
    val days: List<LocalDate>
)
private const val RANGE = 5

class WeekViewModel(
    initial: LocalDate = LocalDate.now(),
    private val repo: EventRepository = EventRepository()
) : ViewModel() {

    // Whether header is expanded to month grid
    var headerExpanded by mutableStateOf(false); private set
    var selectedDate by mutableStateOf(initial); private set
    var headerDisplayDate by mutableStateOf(initial); private set
    var dailyData by mutableStateOf(generateDailyWindow(initial)); private set
    var weeks by mutableStateOf(buildInitialWeeks(initial)); private set
    var lastChangeSource by mutableStateOf(DateChangeSource.PAGER)
        private set
    var allEvents by mutableStateOf<List<Event>>(emptyList())
        private set

    init {
        refresh()
    }

    fun expandHeader() { headerExpanded = true }
    fun collapseHeader() { headerExpanded = false }
    fun toggleHeader() { headerExpanded = !headerExpanded }

    fun refresh() {
        viewModelScope.launch {
            runCatching { repo.fetchAll() }
                .onSuccess { allEvents = it }
                .onFailure { /* TODO: surface error to UI if you want */ }
        }
    }

    fun createEvent(
        title: String,
        description: String?,
        location: String?,
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            runCatching {
                repo.create(
                    title,
                    description,
                    location,
                    date,
                    startHour,
                    startMinute,
                    durationMinutes
                )
            }.onSuccess {
                refresh()
                onDayPressed(date)
            }
        }
    }

    fun getEventsForDay(date: LocalDate): List<Event> =
        allEvents.filter { it.date == date }
    fun onDayPressed(date: LocalDate) {
        // Simple: "select this day and recenter window"
        lastChangeSource = DateChangeSource.HEADER
        selectedDate = date
        headerDisplayDate = date
        dailyData = generateDailyWindow(date)
    }
    fun onHeaderDayClicked(date: LocalDate, recenterWindow: Boolean) {
        lastChangeSource = DateChangeSource.HEADER
        selectedDate = date
        headerDisplayDate = date

        if (recenterWindow) {
            // Only rebuild the 9-day window when we’re jumping far
            dailyData = generateDailyWindow(date)
        }
    }
    fun onDailyPageChanged(visibleDate: LocalDate) {
        lastChangeSource = DateChangeSource.PAGER
        selectedDate = visibleDate
        headerDisplayDate = visibleDate
        dailyData = generateDailyWindow(visibleDate)
    }

    fun onVisibleWeekChanged(weekStart: LocalDate) {
        val idx = selectedDate.dayOfWeek.value % 7
        val newDate = weekStart.plusDays(idx.toLong())
        lastChangeSource = DateChangeSource.WEEK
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