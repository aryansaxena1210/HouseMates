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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Brush
import java.time.Duration
import java.time.LocalTime
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.example.androidexample.app.NavAction
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Divider
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.snapshotFlow

@OptIn(ExperimentalFoundationApi::class)

private const val MINUTES_IN_DAY = 24 * 60

private fun isAllDay(e: Event): Boolean {
    // Heuristic: if start or end is null, or duration >= 12h → treat as all-day
    if (e.start == null || e.end == null) return true
    val dur = Duration.between(e.start, e.end).toMinutes().toInt().coerceAtLeast(0)
    return dur >= 12 * 60
}

@Composable
private fun DayTimelinePage(
    date: LocalDate,
    events: List<Event>,
    onEventClick: (Event) -> Unit,
    bottomPadding: Dp = 0.dp,
    onScrollForNavBar: (Float) -> Unit
) {
    val allDay = remember(events) { events.filter(::isAllDay) }
    val timed  = remember(events) { events.filterNot(::isAllDay) }

    val scrollState = rememberScrollState()
    val HOUR_HEIGHT = 64.dp
    val GUTTER_W = 56.dp
    val gridHeight = HOUR_HEIGHT * 24

    LaunchedEffect(scrollState) {
        var lastOffset = 0
        snapshotFlow { scrollState.value }
            .collect { offset ->
                val delta = offset - lastOffset
                if (kotlin.math.abs(delta) > 8) { // small threshold to avoid noise
                    onScrollForNavBar(delta.toFloat()) // >0 = scrolling down
                    lastOffset = offset
                }
            }
    }

    // Live current time (updates every minute)
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(60_000) // update once per minute
        }
    }
    val today = LocalDate.now()
    val isToday = date == today
    val nowMinutes = now.toSecondOfDay() / 60 // 0..1439

    Column(Modifier.fillMaxSize()) {
        // Header
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy")),
            style = MaterialTheme.typography.titleLarge.copy(
                color = HMColors.Dark.Text950,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp)
        )

        // All-day strip (chips)
        if (allDay.isNotEmpty()) {
            AllDayChipsRow(
                events = allDay,
                onEventClick = onEventClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
        }

        // Timeline grid
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = bottomPadding)
        ) {
            val maxW: Dp = this.maxWidth
            val maxH: Dp = gridHeight
            val contentW: Dp = maxW - GUTTER_W

            Box(
                modifier = Modifier
                    .size(maxW, maxH)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                HMColors.Dark.Background.copy(alpha = 0.98f),
                                HMColors.Dark.Bg100.copy(alpha = 0.98f)
                            )
                        )
                    )
            )

            HoursGutterAndGrid(
                hourHeight = HOUR_HEIGHT,
                gutterWidth = GUTTER_W,
                colorLine = HMColors.Dark.Divider,
                colorText = HMColors.Dark.Text900
            )

            // Events layer (now-aware)
            TimedEventsLayer(
                events = timed,
                hourHeight = HOUR_HEIGHT,
                gutterWidth = GUTTER_W,
                totalContentWidth = contentW,
                onEventClick = onEventClick,
                currentMinutesOfDay = if (isToday) nowMinutes else null
            )

            // ---- CURRENT TIME MARKER (bubble + horizontal line) ----
            if (isToday) {
                val clampedMinutes = nowMinutes.coerceIn(0, MINUTES_IN_DAY - 1)
                val fraction = clampedMinutes / 60f // hours as float
                val yOffset = HOUR_HEIGHT * fraction

                // Bubble on left gutter with current time
                Surface(
                    color = HMColors.Dark.Primary500,
                    shape = RoundedCornerShape(999.dp),
                    tonalElevation = 0.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .offset(
                            x = 8.dp,
                            y = (yOffset - 10.dp).coerceAtLeast(0.dp)
                        )
                        .padding(horizontal = 0.dp)
                ) {
                    Text(
                        text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                        color = HMColors.Dark.Text50,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // Horizontal line across the content area (aligned with bubble)
                Box(
                    modifier = Modifier
                        .offset(
                            x = GUTTER_W,
                            y = yOffset
                        )
                        .width(contentW)
                        .height(2.dp)
                        .background(HMColors.Dark.Primary500)
                )
            }
        }
    }
}
@Composable
private fun AllDayChipsRow(
    events: List<Event>,
    onEventClick: (Event) -> Unit,
    modifier: Modifier = Modifier
) {
    // Simple wrap row (no dependency on Accompanist); quick Layout to wrap chips
    Layout(
        modifier = modifier,
        content = {
            events.forEach { e ->
                Surface(
                    color = HMColors.Dark.Bg200,
                    shape = RoundedCornerShape(12.dp),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = BorderStroke(1.dp, HMColors.Dark.Divider),
                    modifier = Modifier
                        .padding(4.dp)
                        .clickable { onEventClick(e) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            e.title,
                            color = HMColors.Dark.Text950,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!e.location.isNullOrBlank()) {
                            Text(
                                "  •  ${e.location}",
                                color = HMColors.Dark.Text900,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints) }
        val maxWidth = constraints.maxWidth
        var x = 0
        var y = 0
        var rowHeight = 0
        val positions = mutableListOf<Pair<Int, Int>>()

        placeables.forEach { p ->
            if (x + p.width > maxWidth) {
                x = 0
                y += rowHeight
                rowHeight = 0
            }
            positions += x to y
            x += p.width
            rowHeight = max(rowHeight, p.height)
        }
        val totalHeight = y + rowHeight
        layout(maxWidth, totalHeight) {
            placeables.forEachIndexed { i, p ->
                val (px, py) = positions[i]
                p.place(px, py)
            }
        }
    }
}

@Composable
private fun HoursGutterAndGrid(
    hourHeight: Dp,
    gutterWidth: Dp,
    colorLine: Color,
    colorText: Color
) {
    val lineHours = 0..24      // draw 25 lines (top & bottom)
    val labelHours = 0 until 24 // labels 0..23

    Box(Modifier.fillMaxSize()) {
        // Lines across the whole width
        lineHours.forEach { h ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .offset(y = hourHeight * h)
                    .background(colorLine)
            )
        }
        // Labels in gutter
        labelHours.forEach { h ->
            val label = when {
                h == 0      -> "12 AM"
                h < 12      -> "$h AM"
                h == 12     -> "12 PM"
                else        -> "${h - 12} PM"
            }
            Text(
                text = label,
                color = colorText,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .width(gutterWidth - 8.dp)
                    .offset(x = 8.dp, y = hourHeight * h + 6.dp)
            )
        }
    }
}

private data class PlacedEvent(
    val event: Event,
    val startMin: Int,
    val endMin: Int,
    val column: Int,
    val columnsInGroup: Int
)

private fun buildOverlapColumns(events: List<Event>): List<PlacedEvent> {
    // Convert to minutes interval; clamp to day
    data class Slot(val e: Event, val s: Int, val t: Int)
    val slots = events.map { e ->
        val s = (e.start ?: LocalTime.MIDNIGHT).toSecondOfDay() / 60
        val t = (e.end ?: LocalTime.of(23, 59)).toSecondOfDay() / 60
        val start = s.coerceIn(0, MINUTES_IN_DAY - 1)
        val end = max(start + 15, t.coerceIn(start + 1, MINUTES_IN_DAY)) // at least 15 min tall
        Slot(e, start, end)
    }.sortedBy { it.s }

    // Sweep to create conflict groups, then assign greedy columns per group
    val out = mutableListOf<PlacedEvent>()
    var group = mutableListOf<Slot>()

    fun emitGroup(g: List<Slot>) {
        if (g.isEmpty()) return
        // Greedy color (column) assignment
        val active = mutableListOf<Pair<Slot, Int>>() // slot to column
        val columnsUsed = mutableSetOf<Int>()

        g.forEach { slot ->
            // remove finished
            val it = active.iterator()
            while (it.hasNext()) {
                val (a, col) = it.next()
                if (a.t <= slot.s) {
                    it.remove()
                    columnsUsed.remove(col)
                }
            }
            // pick smallest nonnegative column not in columnsUsed
            var col = 0
            while (columnsUsed.contains(col)) col++
            columnsUsed.add(col)
            active.add(slot to col)

            val currentMaxColumns = (active.maxOfOrNull { it.second } ?: 0) + 1
            out += PlacedEvent(slot.e, slot.s, slot.t, col, currentMaxColumns)
        }

        // Normalize columnsInGroup to true max across the group
        val groupMax = out.takeLast(g.size).maxOf { it.column + 1 }
        for (i in out.size - g.size until out.size) {
            val pe = out[i]
            out[i] = pe.copy(columnsInGroup = groupMax)
        }
    }

    // Partition into overlapping groups (chain of overlaps)
    for (s in slots) {
        if (group.isEmpty()) {
            group.add(s)
        } else {
            val lastEnd = group.maxOf { it.t }
            if (s.s < lastEnd) {
                group.add(s)
            } else {
                emitGroup(group)
                group = mutableListOf(s)
            }
        }
    }
    emitGroup(group)
    return out
}

@Composable
private fun TimedEventsLayer(
    events: List<Event>,
    hourHeight: Dp,
    gutterWidth: Dp,
    totalContentWidth: Dp,
    onEventClick: (Event) -> Unit,
    currentMinutesOfDay: Int? = null
) {
    val placed = remember(events) { buildOverlapColumns(events) }
    val density = LocalDensity.current

    Box(Modifier.fillMaxSize()) {
        placed.forEach { pe ->
            val minutesFromTop = pe.startMin
            val minutesLen = (pe.endMin - pe.startMin).coerceAtLeast(15)

            val y = with(density) { (hourHeight * (minutesFromTop / 60f)).toPx() }
            val h = with(density) { (hourHeight * (minutesLen / 60f)).toPx() }

            val columns = pe.columnsInGroup.coerceAtLeast(pe.column + 1)
            val colW = (totalContentWidth / columns)
            val x = gutterWidth + colW * pe.column

            val isCurrent = currentMinutesOfDay != null &&
                    currentMinutesOfDay in pe.startMin until pe.endMin

            val bgColor = if (isCurrent)
                HMColors.Dark.Primary500.copy(alpha = 0.35f)
            else
                HMColors.Dark.Bg200

            val borderColor = if (isCurrent)
                HMColors.Dark.Primary500
            else
                HMColors.Dark.Divider

            Box(
                modifier = Modifier
                    .offset(x = x, y = with(density) { y.toDp() })
                    .width(colW - 4.dp)
                    .height(with(density) { h.toDp() })
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(10.dp))
                    .clickable { onEventClick(pe.event) }
                    .padding(8.dp)
            ) {
                Column(Modifier.fillMaxSize()) {
                    Text(
                        pe.event.title,
                        color = HMColors.Dark.Text950,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val timeStr = buildString {
                        val s = pe.event.start
                        val t = pe.event.end
                        append(if (s != null) "%02d:%02d".format(s.hour, s.minute) else "—")
                        append(" – ")
                        append(if (t != null) "%02d:%02d".format(t.hour, t.minute) else "—")
                    }
                    Text(
                        timeStr + (pe.event.location?.let { " • $it" } ?: ""),
                        color = HMColors.Dark.Text900,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!pe.event.description.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            pe.event.description!!,
                            color = HMColors.Dark.Text900,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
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
    onEventClick: (Event) -> Unit = {},
    navActions: kotlinx.coroutines.flow.Flow<NavAction>? = null,
    bottomNavPadding: Dp = 0.dp,
    onScrollForNavBar: (Float) -> Unit
) {
    var headerHeightDp by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current
    val pageCount = vm.dailyData.size
    val initialIndex = remember(vm.dailyData) { max(vm.dailyData.indexOf(vm.selectedDate), 0) }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { pageCount })
    var showCreate by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }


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
        val page = pagerState.currentPage
        if (page in vm.dailyData.indices) {
            val date = vm.dailyData[page]
            vm.onDailyPageChanged(date)
        }
    }
    LaunchedEffect(vm.dailyData, vm.selectedDate) {
        val idx = vm.dailyData.indexOf(vm.selectedDate)
        if (idx >= 0 && idx != pagerState.currentPage) {
            pagerState.animateScrollToPage(idx)
        }
    }
    LaunchedEffect(navActions) {
        navActions?.let { flow ->
            flow.collect { act ->
                when (act) {
                    is NavAction.OpenEventCreate -> showCreate = true
                    is NavAction.OpenEventSearch -> showSearch = true
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(HMColors.Dark.Background)


    ) {
        CollapsibleCalendarHeader(
            selectedDate = vm.selectedDate,
            headerMonthDate = vm.headerDisplayDate,
            isExpanded = vm.headerExpanded,
            onToggle = { vm.toggleHeader() },
            onSelectDay = { day ->
                vm.onDayPressed(day)
                vm.collapseHeader()
            },
            onMonthChanged = { newMonthDate ->
                vm.onDayPressed(
                    newMonthDate.withDayOfMonth(
                        vm.selectedDate.dayOfMonth.coerceAtMost(newMonthDate.lengthOfMonth())
                    )
                )
            },
            weeks = vm.weeks,
            onVisibleWeekChange = vm::onVisibleWeekChanged,
            loadMoreBefore = vm::loadMoreBefore,
            loadMoreAfter = vm::loadMoreAfter,
            hasEventsForDate = { date -> vm.getEventsForDay(date).isNotEmpty() },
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
            DayTimelinePage(
                date = date,
                events = events,
                onEventClick = onEventClick,
                bottomPadding = bottomNavPadding,
                onScrollForNavBar = onScrollForNavBar
            )
        }


        CreateEventDialog(
            visible = showCreate,
            defaultDate = vm.selectedDate,
            onDismiss = { showCreate = false },
            onCreate = { title, desc, loc, date, h, m, dur ->
                vm.createEvent(title, desc, loc, date, h, m, dur)
            }
        )

        // Search sheet
        EventSearchSheet(
            visible = showSearch,
            onDismiss = { showSearch = false },
            vm = vm,
            onEventClick = onEventClick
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
    onSelectDay: (LocalDate) -> Unit,
    onMonthChanged: (LocalDate) -> Unit,
    weeks: List<WeekListItem>,
    onVisibleWeekChange: (LocalDate) -> Unit,
    loadMoreBefore: () -> Unit,
    loadMoreAfter: () -> Unit,
    hasEventsForDate: (LocalDate) -> Boolean,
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
        // Top bar: Month label only (tap to expand/collapse)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "${monthName(headerMonthDate)} ${headerMonthDate.year}",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.clickable { onToggle() }
            )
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
            WeekSelector(
                weeks = weeks,
                selectedDate = selectedDate,
                onDayClick = onSelectDay,
                onVisibleWeekChange = onVisibleWeekChange,
                loadMoreBefore = loadMoreBefore,
                loadMoreAfter = loadMoreAfter,
                hasEventsForDate = hasEventsForDate
            )
        } else {
            MonthPagerGrid(
                selectedDate = selectedDate,
                headerMonthDate = headerMonthDate,
                onSelectDay = onSelectDay,
                onMonthChanged = onMonthChanged,
                hasEventsForDate = hasEventsForDate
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
    onMonthChanged: (LocalDate) -> Unit,
    hasEventsForDate: (LocalDate) -> Boolean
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
                            hasEvents = hasEventsForDate(day),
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
    loadMoreAfter: () -> Unit,
    hasEventsForDate: (LocalDate) -> Boolean = { _ -> false }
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
                    hasEvents = hasEventsForDate(day),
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
    hasEvents: Boolean = false,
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
        Text(
            text = date.dayOfMonth.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Medium
            ),
            modifier = Modifier.alpha(alpha)
        )
            if (hasEvents && !isSelected) {
               Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                    .size(4.dp)
                    .background(
                        color = HMColors.Dark.Primary500,
                        shape = CircleShape
                    )
                )
            }
        }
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

    val today = LocalDate.now()
    val now = LocalTime.now()
    val isToday = date == today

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
                items(events) { e ->
                    val highlight = isToday &&
                            e.start != null &&
                            e.end != null &&
                            !now.isBefore(e.start) &&
                            now.isBefore(e.end)

                    EventCard(
                        e = e,
                        onEventClick = onEventClick,
                        highlight = highlight
                    )
                }
            }
        }
    }
}

@Composable
private fun EventCard(
    e: Event,
    onEventClick: (Event) -> Unit,
    highlight: Boolean = false
) {
    val bg = if (highlight)
        HMColors.Dark.Primary500.copy(alpha = 0.35f)
    else
        HMColors.Dark.Bg200

    Card(
        colors = CardDefaults.cardColors(containerColor = bg),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventSearchSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    vm: WeekViewModel,
    onEventClick: (Event) -> Unit
) {
    if (!visible) return
    var query by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = HMColors.Dark.Bg100
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Search events",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Type to search") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val results = remember(query, vm.allEvents) {
                val q = query.trim().lowercase()
                if (q.isBlank()) emptyList() else vm.allEvents.filter { e ->
                    e.title.lowercase().contains(q)
                            || (e.location?.lowercase()?.contains(q) == true)
                            || (e.description?.lowercase()?.contains(q) == true)
                }.sortedWith(
                    compareBy<Event> { it.date }.thenBy { it.start ?: LocalTime.MIDNIGHT }
                )
            }

            if (results.isEmpty() && query.isNotBlank()) {
                Text("No matches.", color = HMColors.Dark.Text900)
            } else {
                results.take(50).forEach { e ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                onDismiss()
                                onEventClick(e)
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                e.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = HMColors.Dark.Text950,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val time = if (e.start != null && e.end != null) "${e.start}–${e.end}" else "Time TBA"
                            Text(
                                "${e.date} • $time • ${e.location ?: "—"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Divider(color = HMColors.Dark.Divider)
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}


