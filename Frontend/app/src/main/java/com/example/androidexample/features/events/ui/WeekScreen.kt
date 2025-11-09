//WeekScreen

package com.example.androidexample.features.events.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.features.events.model.Event
import com.example.androidexample.features.events.util.monthName
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import androidx.compose.ui.draw.alpha
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.androidexample.core.ui.theme.HMColors
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.example.androidexample.features.events.util.*
import androidx.compose.animation.animateContentSize

@OptIn(ExperimentalFoundationApi::class)


@Composable
private fun CreateEventDialog(
    visible: Boolean,
    defaultDate: LocalDate,
    onDismiss: () -> Unit,
    onCreate: (title: String, description: String?, location: String?, date: LocalDate, startHour: Int, startMinute: Int, durationMin: Int) -> Unit
) {
    if (!visible) return

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var hourText by remember { mutableStateOf("18") }
    var minuteText by remember { mutableStateOf("00") }
    var durationText by remember { mutableStateOf("60") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                androidx.compose.material3.OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (optional)") })
                androidx.compose.material3.OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location (optional)") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.OutlinedTextField(
                        value = hourText, onValueChange = { hourText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Start hour (0-23)") }, modifier = Modifier.weight(1f)
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = minuteText, onValueChange = { minuteText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Start min (0-59)") }, modifier = Modifier.weight(1f)
                    )
                }
                androidx.compose.material3.OutlinedTextField(
                    value = durationText, onValueChange = { durationText = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Duration minutes") }
                )
                Text("Date: $defaultDate")
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = {
                val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 18
                val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0
                val d = durationText.toIntOrNull()?.coerceAtLeast(1) ?: 60
                onCreate(title.ifBlank { "Untitled" }, description.ifBlank { null }, location.ifBlank { null }, defaultDate, h, m, d)
                onDismiss()
            }) { Text("Create") }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WeekScreen(
    vm: WeekViewModel = viewModel(),
    onEventClick: (Event) -> Unit = {}
) {
    var headerHeightDp by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val pageCount = vm.dailyData.size
    val initialIndex = remember(vm.dailyData) { max(vm.dailyData.indexOf(vm.selectedDate), 0) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { pageCount })
    var showCreate by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refresh()        // pull latest list after update/delete
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage in vm.dailyData.indices) {
            vm.onDailyPageChanged(vm.dailyData[pagerState.currentPage])
        }
    }
    LaunchedEffect(vm.dailyData, vm.selectedDate) {
        val idx = vm.dailyData.indexOf(vm.selectedDate)
        if (idx >= 0 && idx != pagerState.currentPage) {
            pagerState.animateScrollToPage(idx)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(HMColors.Dark.Background)


    ) {
        CollapsibleCalendarHeader(
            selectedDate = vm.selectedDate,
            headerMonthDate = vm.headerDisplayDate,            // which month label/grid to show
            isExpanded = vm.headerExpanded,
            onToggle = { vm.toggleHeader() },
            onSearch = { /* TODO search */ },
            onAdd = { showCreate = true },
            onSelectDay = { day ->
                vm.onDayPressed(day)
                // If user picked a day, auto-collapse back to week for fast navigation
                vm.collapseHeader()
            },
            onMonthChanged = { newMonthDate ->
                // Keep header month in sync with swipe between months
                vm.onDayPressed(newMonthDate.withDayOfMonth(
                    vm.selectedDate.dayOfMonth.coerceAtMost(newMonthDate.lengthOfMonth())
                ))
            },
            weeks = vm.weeks,
            onVisibleWeekChange = vm::onVisibleWeekChanged,
            loadMoreBefore = vm::loadMoreBefore,
            loadMoreAfter = vm::loadMoreAfter,
            modifier = Modifier
                .align(Alignment.TopStart)
                .zIndex(1f)
                .onGloballyPositioned { coords ->
                    headerHeightDp = (coords.size.height.toFloat() / density.density).dp
                }
        )

        HorizontalPager(
            state = pagerState,
            key = { idx -> vm.dailyData[idx].toString() },
            pageSpacing = 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = headerHeightDp + 8.dp)
        ) { page ->
            val date = vm.dailyData[page]
            val events = vm.getEventsForDay(date)
            DailySummaryPage(date, events, onEventClick)
        }


        CreateEventDialog(
            visible = showCreate,
            defaultDate = vm.selectedDate,
            onDismiss = { showCreate = false },
            onCreate = { title, desc, loc, date, h, m, dur ->
                vm.createEvent(title, desc, loc, date, h, m, dur)
            }
        )


    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CollapsibleCalendarHeader(
    selectedDate: LocalDate,
    headerMonthDate: LocalDate,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSearch: () -> Unit,
    onAdd: () -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    onMonthChanged: (LocalDate) -> Unit,
    weeks: List<WeekListItem>,
    onVisibleWeekChange: (LocalDate) -> Unit,
    loadMoreBefore: () -> Unit,
    loadMoreAfter: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier
            .fillMaxWidth()
            .background(HMColors.Dark.Bg100)
            .animateContentSize()
            .pointerInput(isExpanded) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        if (dragAmount > 12f && !isExpanded) onToggle()
                        if (dragAmount < -12f && isExpanded) onToggle()
                    }
                )
            }
    ) {
        // Top bar: Month label + actions
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${monthName(headerMonthDate)} ${headerMonthDate.year}",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.clickable { onToggle() } // tap title to expand/collapse
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = HMColors.Dark.Text900,
                    modifier = Modifier.clickable { onSearch() }
                )
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add",
                    tint = HMColors.Dark.Text900,
                    modifier = Modifier.clickable { onAdd() }
                )
            }
        }

        // Weekday labels
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("S","M","T","W","T","F","S").forEach {
                Text(it, style = MaterialTheme.typography.labelLarge.copy(color = HMColors.Dark.Text900))
            }
        }

        if (!isExpanded) {
            // Compact: single week row (existing behavior)
            WeekSelector(
                weeks = weeks,
                selectedDate = selectedDate,
                onDayClick = onSelectDay,
                onVisibleWeekChange = onVisibleWeekChange,
                loadMoreBefore = loadMoreBefore,
                loadMoreAfter = loadMoreAfter
            )
        } else {
            // Expanded: 6×7 month grid with horizontal month paging
            MonthPagerGrid(
                selectedDate = selectedDate,
                headerMonthDate = headerMonthDate,
                onSelectDay = onSelectDay,
                onMonthChanged = onMonthChanged
            )
        }

        HorizontalDivider(color = HMColors.Dark.Divider)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MonthPagerGrid(
    selectedDate: LocalDate,
    headerMonthDate: LocalDate,
    onSelectDay: (LocalDate) -> Unit,
    onMonthChanged: (LocalDate) -> Unit
) {
    // Build a small window of months around the header month to page between
    val months = remember(headerMonthDate) {
        (-6..6).map { headerMonthDate.withDayOfMonth(1).plusMonths(it.toLong()) }
    }
    val initial = months.indexOfFirst { isSameMonth(it, headerMonthDate) }.coerceAtLeast(0)
    val pagerState = rememberPagerState(initialPage = initial, pageCount = { months.size })

    // Notify VM when month page changes
    LaunchedEffect(pagerState.currentPage) {
        months.getOrNull(pagerState.currentPage)?.let { onMonthChanged(it) }
    }

    HorizontalPager(
        state = pagerState,
        pageSpacing = 0.dp,
        key = { idx -> months[idx].toString() },
        modifier = Modifier.fillMaxWidth()
    ) { page ->
        val month = months[page]
        val days = remember(month) { monthGridDays(month) }

        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            // 6 rows × 7 columns
            for (r in 0 until 6) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (c in 0 until 7) {
                        val day = days[r * 7 + c]
                        val isSel = day == selectedDate
                        val inMonth = isSameMonth(day, month)

                        DayCell(
                            modifier = Modifier.weight(1f),
                            date = day,
                            isSelected = isSel,
                            isSameMonth = inMonth,
                            onClick = { onSelectDay(day) }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WeekHeader(
    monthLabel: String,
    selectedDate: LocalDate,
    weeks: List<WeekListItem>,
    onMonthYearClick: () -> Unit,
    onSearch: () -> Unit,
    onAdd: () -> Unit,
    onDayClick: (LocalDate) -> Unit,
    onVisibleWeekChange: (LocalDate) -> Unit,
    loadMoreBefore: () -> Unit,
    loadMoreAfter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(HMColors.Dark.Bg100)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.clickable { onMonthYearClick() }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = HMColors.Dark.Text900,
                    modifier = Modifier.clickable { onSearch() }
                )
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add",
                    tint = HMColors.Dark.Text900,
                    modifier = Modifier.clickable { onAdd() }
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            listOf("S","M","T","W","T","F","S").forEach {
                Text(it, style = MaterialTheme.typography.labelLarge.copy(color = HMColors.Dark.Text900))
            }
        }

        WeekSelector(
            weeks = weeks,
            selectedDate = selectedDate,
            onDayClick = onDayClick,
            onVisibleWeekChange = onVisibleWeekChange,
            loadMoreBefore = loadMoreBefore,
            loadMoreAfter = loadMoreAfter
        )

        HorizontalDivider(color = HMColors.Dark.Divider)
    }
}

@Composable
private fun WeekSelector(
    weeks: List<WeekListItem>,
    selectedDate: LocalDate,
    onDayClick: (LocalDate) -> Unit,
    onVisibleWeekChange: (LocalDate) -> Unit,
    loadMoreBefore: () -> Unit,
    loadMoreAfter: () -> Unit
) {
    val visibleIndex by remember(weeks, selectedDate) {
        mutableIntStateOf(weeks.indexOfFirst { it.days.contains(selectedDate) }.coerceAtLeast(0))
    }
    val currentWeek = weeks.getOrNull(visibleIndex)

    LaunchedEffect(visibleIndex, weeks) {
        if (visibleIndex <= 1) loadMoreBefore()
        if (visibleIndex >= weeks.lastIndex - 1) loadMoreAfter()
        weeks.getOrNull(visibleIndex)?.let { onVisibleWeekChange(it.startOfWeek) }
    }

    if (currentWeek != null) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            currentWeek.days.forEach { day ->
                DayCell(
                    modifier = Modifier.weight(1f),
                    date = day,
                    isSelected = day == selectedDate,
                    isSameMonth = day.month == currentWeek.startOfWeek.month,
                    onClick = { onDayClick(day) }
                )
            }
        }
    }
}

@Composable
private fun DayCell(
    modifier: Modifier = Modifier,
    date: LocalDate,
    isSelected: Boolean,
    isSameMonth: Boolean,
    onClick: () -> Unit
) {
    val today = LocalDate.now()
    val isToday = date == today

    val bg = if (isSelected) HMColors.Dark.Primary500 else HMColors.Dark.Bg200.copy(alpha = 0f)
    val textColor = when {
        isSelected -> HMColors.Dark.Text50
        isToday    -> HMColors.Dark.Accent500
        else       -> HMColors.Dark.Text900
    }
    val alpha = if (isSameMonth) 1f else 0.5f

    Box(
        modifier
            .height(50.dp)
            .padding(horizontal = 2.dp)
            .background(bg, shape = MaterialTheme.shapes.medium)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            modifier = Modifier.alpha(alpha)
        )
    }
}

@Composable
private fun DailySummaryPage(
    date: LocalDate,
    events: List<Event>,
    onEventClick: (Event) -> Unit
) {
    val dayName = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
    val dateStr = date.format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(dayName, style = MaterialTheme.typography.titleMedium.copy(color = HMColors.Dark.Text900))
        Text(
            dateStr,
            style = MaterialTheme.typography.titleLarge.copy(color = HMColors.Dark.Text950, fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (events.isEmpty()) {
            Text("No events.", style = MaterialTheme.typography.bodyMedium.copy(color = HMColors.Dark.Text900))
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(events) { e -> EventCard(e, onEventClick) }
            }
        }
    }
}

@Composable
private fun EventCard(
    e: Event,
    onEventClick: (Event) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HMColors.Dark.Bg200),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEventClick(e) }
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(
                e.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )
            val time = if (e.start != null && e.end != null) "${e.start}–${e.end}" else "Time TBA"
            Text(
                "$time • ${e.location ?: "Location TBA"}",
                style = MaterialTheme.typography.bodyMedium.copy(color = HMColors.Dark.Text900)
            )
            if (!e.description.isNullOrBlank()) {
                Text(
                    e.description,
                    style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900)
                )
            }
        }
    }
}