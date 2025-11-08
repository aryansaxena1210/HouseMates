package com.example.androidexample.features.user.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.core.ui.theme.HMGradients
import com.example.androidexample.features.events.model.Event
import com.example.androidexample.features.events.ui.WeekViewModel
import com.example.androidexample.features.tasks.model.Task
import com.example.androidexample.features.tasks.ui.TaskViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userName: String,
    onSettingsClick: () -> Unit,
    onOpenEvents: () -> Unit = {},
    onOpenTasks: () -> Unit = {},
    onEventClick: (Event) -> Unit = {},
    onTaskClick: (Task) -> Unit = {}
) {
    val eventsVm: WeekViewModel = viewModel()
    val tasksVm: TaskViewModel  = viewModel()

    LaunchedEffect(Unit) {
        eventsVm.refresh()
        tasksVm.refresh()
    }

    val dateStr = LocalDate.now().format(
        DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy", Locale.getDefault())
    )

    // Collapsing top bar behavior (Material3 experimental)
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val collapsedFraction by remember {
        derivedStateOf { scrollBehavior.state.collapsedFraction.coerceIn(0f, 1f) }
    }
    val animatedFrac by animateFloatAsState(targetValue = collapsedFraction, label = "bgFrac")

    // List state must exist before any use
    val listState = rememberLazyListState()

    Box(Modifier.fillMaxSize()) {
        // 1) Background behind everything
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(HMGradients.vertical(animatedFrac))
        )

        // Optional soft top glow (also behind content)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x33FFFFFF), Color.Transparent)
                    )
                )
        )

        // 2) Foreground UI that actually scrolls
        Scaffold(
            modifier = Modifier
                .matchParentSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Hello, $userName",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = HMColors.Dark.Text900,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = dateStr,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = HMColors.Dark.Text900
                                )
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = HMColors.Dark.Text900
                            )
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                        titleContentColor = HMColors.Dark.Text900
                    ),
                    scrollBehavior = scrollBehavior
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),              // <-- key: use Scaffold insets here
                contentPadding = PaddingValues(          // side/bottom spacing only
                    start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    EventsWidget(
                        onOpenEvents = onOpenEvents,
                        onEventClick = onEventClick
                    )
                }
                item {
                    TasksWidget(
                        onOpenTasks = onOpenTasks,
                        onTaskClick = onTaskClick
                    )
                }
                item {
                    DashboardCard(
                        title = "Messages",
                        subtitle = "Recent conversations"
                    )
                }
                item {
                    DashboardCard(
                        title = "Payments & Dues",
                        subtitle = "Track balances, deadlines, and receipts"
                    )
                }
            }
        }
    }
}
/* ---------------------------- EVENTS WIDGET ---------------------------- */

@Composable
private fun EventsWidget(
    vm: WeekViewModel = viewModel(),
    onOpenEvents: () -> Unit,
    onEventClick: (Event) -> Unit
) {
    // Ensure we refresh when entering the dashboard
    LaunchedEffect(Unit) { vm.refresh() }

    val today = LocalDate.now()

    // Recompute directly from vm state so changes trigger recomposition
    val todaysEvents = vm.getEventsForDay(today)

    val startOfWeek = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    val endOfWeek   = today.with(java.time.temporal.TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))

    // Build week list from vm.allEvents (no remember/mutableState wrapper)
    val weekEvents = run {
        val all = vm.allEvents
        all.filter { it.date in startOfWeek..endOfWeek }
            .sortedWith(
                compareBy<Event> { it.date }
                    .thenBy { it.start ?: LocalTime.MIDNIGHT }
            )
    }

    val nowTime = LocalTime.now()
    val nextUpcoming = weekEvents.firstOrNull { e ->
        val d = e.date
        d.isAfter(today) || (d == today && (e.start ?: LocalTime.MIDNIGHT) > nowTime)
    }

    WidgetCard(
        title = "Events",
        subtitle = "Today & this week",
        onSeeAll = onOpenEvents
    ) {
        SectionHeader("Today")
        if (todaysEvents.isEmpty()) {
            Text("No events today.", style = MaterialTheme.typography.bodyMedium.copy(color = HMColors.Dark.Text900))
        } else {
            todaysEvents.take(3).forEach { e -> EventRow(e, onEventClick) }
            if (todaysEvents.size > 3) {
                Text("+${todaysEvents.size - 3} more…", style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900))
            }
        }

        Spacer(Modifier.height(10.dp))

        SectionHeader("This week")
        if (nextUpcoming == null) {
            Text("Nothing big coming up this week.", style = MaterialTheme.typography.bodyMedium.copy(color = HMColors.Dark.Text900))
        } else {
            EventRow(nextUpcoming, onEventClick)
        }
    }
}

@Composable
private fun EventRow(e: Event, onEventClick: (Event) -> Unit) {
    val dateLabel = (e.date ?: LocalDate.now()).format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    val timeLabel = if (e.start != null && e.end != null) "${e.start}–${e.end}" else "Time TBA"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onEventClick(e) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                e.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                "$dateLabel • $timeLabel • ${e.location ?: "Location TBA"}",
                style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = HMColors.Dark.Text900
        )
    }
}

/* ----------------------------- TASKS WIDGET ---------------------------- */

@Composable
private fun TasksWidget(
    vm: TaskViewModel = viewModel(),
    onOpenTasks: () -> Unit,
    onTaskClick: (Task) -> Unit
) {
    // Refresh when entering the dashboard so it pulls latest
    LaunchedEffect(Unit) { vm.refresh() }

    val today = LocalDate.now()

    // Observe state directly; this re-composes when vm.tasks.value changes
    val allTasks by vm.tasks

    val todaysOpen = allTasks
        .filter { it.dueDate == today && !it.isComplete }
        .sortedBy { it.taskName.lowercase(Locale.getDefault()) }

    WidgetCard(
        title = "Tasks",
        subtitle = "Due today",
        onSeeAll = onOpenTasks
    ) {
        val error = vm.error.value
        if (error != null) {
            Text(error, color = MaterialTheme.colorScheme.error); return@WidgetCard
        }

        if (todaysOpen.isEmpty()) {
            Text("No tasks due today.", style = MaterialTheme.typography.bodyMedium.copy(color = HMColors.Dark.Text900))
        } else {
            todaysOpen.take(4).forEach { t ->
                TaskRowMini(
                    task = t,
                    onToggle = { vm.toggleComplete(t) },
                    onClick   = { onTaskClick(t) }
                )
            }
            if (todaysOpen.size > 4) {
                Text("+${todaysOpen.size - 4} more…", style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900))
            }
        }
    }
}
@Composable
private fun TaskRowMini(
    task: Task,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                task.taskName,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )
            val typeText = task.type ?: "—"
            Text(
                "Type: $typeText",
                style = MaterialTheme.typography.bodySmall.copy(color = HMColors.Dark.Text900)
            )
        }
        Switch(checked = task.isComplete, onCheckedChange = { onToggle() })
    }
}

/* ------------------------- SHARED UI BUILDING BLOCKS ------------------------- */

@Composable
private fun WidgetCard(
    title: String,
    subtitle: String,
    onSeeAll: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg100.copy(alpha = 0.65f),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = HMColors.Dark.Text900,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy( // <- fixed here
                            color = HMColors.Dark.Text900
                        )
                    )
                }
                Text(
                    text = "See all",
                    color = HMColors.Dark.Primary500,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSeeAll() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun DashboardCard(
    title: String,
    subtitle: String
) {
    Surface(
        color = HMColors.Dark.Bg100,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text900,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = HMColors.Dark.Text900
                )
            )
        }
    }
}

@Composable
private fun SectionHeader(label: String) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge.copy(
            color = HMColors.Dark.Text900,
            fontWeight = FontWeight.SemiBold
        ),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}





