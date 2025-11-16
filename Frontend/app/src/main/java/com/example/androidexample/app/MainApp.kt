package com.example.androidexample.app

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.compose.ui.platform.LocalContext
import com.example.androidexample.features.events.ui.EventDetailScreen
import com.example.androidexample.features.events.ui.WeekScreen
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.core.navigation.Route
import com.example.androidexample.features.tasks.ui.TaskScreen
import com.example.androidexample.features.chat.ui.ChatScreen
import com.example.androidexample.features.user.ui.profile.ProfileScreen
import com.example.androidexample.features.user.ui.settings.SettingsScreen
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.material.icons.filled.Search
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.Dp

import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.androidexample.core.notification.NotificationHelper
import com.example.androidexample.features.chat.ui.ChatConversationScreen
import com.example.androidexample.features.chat.viewmodel.ChatViewModel
import com.example.androidexample.features.chat.model.ChatViewModelFactory
import com.example.androidexample.features.user.UserSession


@Composable
fun MainApp(userName: String = "there") {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Route.Events.path
    val context = LocalContext.current
    //NotificationHelper.createNotificationChannel(context)

    Box(Modifier.fillMaxSize().background(HMColors.Dark.Background)) {

        NavHost(
            navController = navController,
            startDestination = Route.Events.path,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 96.dp)
        ) {
            composable(Route.Events.path) {
                WeekScreen(onEventClick = { e ->
                    Log.d("WeekScreen", "Clicked event ${e.id}")
                    navController.navigate(Route.EventDetail.build(e.id))
                })
            }

            composable(Route.Messages.path) {
                val userId: Long = UserSession.userId ?: 1L
                var openCreate by remember { mutableStateOf(false) }

                ChatScreen(
                    userId = userId,
                    onChatClick = { channelId, channelName ->
                        navController.navigate("subchat/$channelId/$channelName")
                    },
                    onRequestCreate = { openCreate = true }
                )
            }


            composable(
                "subchat/{channelId}/{channelName}",
                arguments = listOf(
                    navArgument("channelId") { type = NavType.LongType },
                    navArgument("channelName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val channelId = backStackEntry.arguments?.getLong("channelId") ?: 1L
                val channelName = backStackEntry.arguments?.getString("channelName") ?: "Announcements"
                val currentUserId: Long = com.example.androidexample.features.user.UserSession.userId ?: 1L
                val chatViewModel: ChatViewModel = viewModel(factory = com.example.androidexample.features.chat.model.ChatViewModelFactory(currentUserId))
                ChatConversationScreen(currentUserId = currentUserId, channelId = channelId, viewModel = chatViewModel)
            }


            //com.example.androidexample.features.user.UserSession.userId ?:

            composable(Route.Profile.path) {
                ProfileScreen(
                    userName = userName,
                    onSettingsClick = { navController.navigate(Route.Settings.path) },

                    // "See all" → tabs within this NavHost
                    onOpenEvents = { navController.navigate(Route.Events.path) },
                    onOpenTasks  = { navController.navigate(Route.Tasks.path) },

                    // Clicking a single event on the widget → event detail route
                    onEventClick = { e ->
                        navController.navigate(Route.EventDetail.build(e.id))
                    },

                    // Clicking a task row in the widget → open Tasks tab (or your future TaskDetail)
                    onTaskClick = {
                        navController.navigate(Route.Tasks.path)
                    }
                )
            }

            composable(Route.Settings.path) {
                SettingsScreen(
                    onDeleted = {
                        navController.popBackStack(Route.Profile.path, inclusive = false)
                    }
                )
            }
            composable(Route.Tasks.path) {
                TaskScreen()
            }

            composable(
                route = Route.EventDetail.path,
                arguments = listOf(navArgument("eventId") { type = NavType.StringType })
            ) { backStackEntry ->
                val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
                EventDetailScreen(
                    eventId = eventId,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        DynamicNavBar(
            selected = currentRoute,
            onSelect = { route ->
                if (route != currentRoute) {
                    navController.navigate(route) {
                        launchSingleTop = true
                        popUpTo(Route.Events.path) { inclusive = false }
                    }
                }
            },
            onAddClick = {
                // TODO: branch on currentRoute to open create flows
                // when (currentRoute) { Route.Tasks.path -> /* open add-task */ }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }
}

@Composable
private fun DynamicNavBar(
    selected: String,
    onSelect: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isProfile  = selected == Route.Profile.path
    val isTasks    = selected == Route.Tasks.path
    val hasSearch  = selected == Route.Events.path || selected == Route.Messages.path
    val hasAdd     = isTasks || selected == Route.Events.path || selected == Route.Messages.path

    // Visual metrics (tuned to your guidance)
    val GAP_H = 8.dp
    val TOP_ROW_H = 40.dp          // search row (smaller)
    val BOTTOM_ROW_H = 56.dp       // nav row (taller, room for icon + label)
    val COLLAPSED_ROW_H = TOP_ROW_H // single-row search height

    // Collapsible nav cluster
    var navExpanded by remember { mutableStateOf(isProfile || isTasks) }
    LaunchedEffect(selected) { navExpanded = isProfile || isTasks }

    // Layout shares: 1/4 • 2/4 • 1/4 when collapsed; 3/4 • 1/4 when expanded
    val useThreeSlot = hasSearch && !navExpanded
    val navWeightTarget    = when { isProfile -> 1f; useThreeSlot -> 1f; else -> 3f }
    val searchWeightTarget = if (useThreeSlot) 2f else 0f
    val addWeightTarget    = if (hasAdd) 1f else 0f

    val navW    by animateFloatAsState(navWeightTarget, label = "navW")
    val searchW by animateFloatAsState(searchWeightTarget, label = "searchW")
    val addW    by animateFloatAsState(addWeightTarget,    label = "addW")

    // Dynamic heights and circle size
    val isTwoRowExpanded = hasSearch && navExpanded
    val rowHeight: Dp = when {
        isProfile -> BOTTOM_ROW_H
        isTasks && !hasSearch -> BOTTOM_ROW_H
        useThreeSlot -> COLLAPSED_ROW_H
        else -> BOTTOM_ROW_H
    }
    val topRowHeight = TOP_ROW_H
    val bottomRowHeight = BOTTOM_ROW_H
    val circleSize = if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H // nav icon (collapsed) & +

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isTwoRowExpanded) (topRowHeight + GAP_H + bottomRowHeight + 16.dp) else (rowHeight + 16.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(GAP_H),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TOP ROW: only when expanded search is present
            if (isTwoRowExpanded) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(0.94f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPill(
                        height = topRowHeight,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SearchStub(placeholder = "Search…")
                    }
                }
            }

            // BOTTOM (or single) ROW — only separate bubbles, no tray
            Row(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth(0.94f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isProfile) {
                    // Centered nav pill only
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(bottomRowHeight),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavPill(
                            height = bottomRowHeight,
                            selected = selected,
                            expanded = true,
                            onSelect = onSelect,
                            onToggleExpand = {}
                        )
                    }
                } else {
                    // NAV on the left
                    if (navW > 0f) {
                        Row(
                            modifier = Modifier
                                .weight(navW)
                                .height(rowHeight),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NavPill(
                                height = if (useThreeSlot) circleSize else bottomRowHeight,
                                selected = selected,
                                expanded = !useThreeSlot, // collapsed when three-slot
                                onSelect = onSelect,
                                onToggleExpand = { if (hasSearch) navExpanded = !navExpanded }
                            )
                        }
                    }

                    // SEARCH in the middle (collapsed mode)
                    if (searchW > 0f) {
                        Row(
                            modifier = Modifier
                                .weight(searchW)
                                .height(COLLAPSED_ROW_H),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassPill(
                                height = COLLAPSED_ROW_H,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                SearchStub(placeholder = "Search…")
                            }
                        }
                    }

                    // ADD on the right
                    if (addW > 0f) {
                        Row(
                            modifier = Modifier
                                .weight(addW)
                                .height(rowHeight),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AddCircle(onClick = onAddClick, size = circleSize)
                        }
                    }
                }
            }
        }
    }
}

/* ---------- GLASS SURFACES ---------- */

@Composable
private fun GlassPill(
    height: Dp,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg100.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = modifier.height(height)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
private fun GlassCircle(
    size: Dp,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg100.copy(alpha = 0.65f),
        shape = CircleShape,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center, content = content)
    }
}

/* ---------- NAV ---------- */

@Composable
private fun NavPill(
    height: Dp,
    selected: String,
    expanded: Boolean,
    onSelect: (String) -> Unit,
    onToggleExpand: () -> Unit
) {
    if (!expanded) {
        // Collapsed: round icon only (no label) — same size as +
        val (label, icon) = when (selected) {
            Route.Events.path   -> "Events"   to Icons.Filled.Event
            Route.Tasks.path    -> "Tasks"    to Icons.Filled.Task
            Route.Messages.path -> "Messages" to Icons.Filled.Message
            else                -> "Profile"  to Icons.Filled.Person
        }
        GlassCircle(size = height, onClick = onToggleExpand) {
            Icon(icon, contentDescription = label, tint = HMColors.Dark.Primary500)
        }
        return
    }

    // Expanded: full pill with stacked items, icon above label
    GlassPill(height = height) {
        val items = listOf(
            Triple(Route.Events.path,   "Events",   Icons.Filled.Event),
            Triple(Route.Tasks.path,    "Tasks",    Icons.Filled.Task),
            Triple(Route.Messages.path, "Messages", Icons.Filled.Message),
            Triple(Route.Profile.path,  "Profile",  Icons.Filled.Person),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (route, label, icon) ->
                val isSel = route == selected
                val tint = if (isSel) HMColors.Dark.Primary500 else HMColors.Dark.Text900
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onSelect(route) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Icon(icon, contentDescription = label, tint = tint)
                    Spacer(Modifier.height(2.dp))
                    Text(label, color = tint, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

/* ---------- SEARCH ---------- */

@Composable
private fun SearchStub(placeholder: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Search, contentDescription = "Search", tint = HMColors.Dark.Text900)
        Spacer(Modifier.width(6.dp))
        Text(placeholder, color = HMColors.Dark.Text900, style = MaterialTheme.typography.bodySmall)
    }
}

/* ---------- ADD ---------- */

@Composable
private fun AddCircle(onClick: () -> Unit, size: Dp) {
    Surface(
        color = HMColors.Dark.Primary500,
        shape = CircleShape,
        tonalElevation = 0.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("+", color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = "$title — TODO",
            style = MaterialTheme.typography.titleMedium.copy(color = HMColors.Dark.Text900)
        )
    }
}

@Composable
private fun FloatingNavBar(
    selected: String,
    onSelect: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = HMColors.Dark.Bg200.copy(alpha = 0.95f),
    shape: Shape = MaterialTheme.shapes.extraLarge
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.BottomCenter
    ) {

        Surface(
            color = containerColor,
            shape = shape,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .zIndex(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.92f)
                .height(64.dp)
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NavItem(Icons.Filled.Event, "Events", selected == Route.Events.path) {
                    onSelect(Route.Events.path)
                }
                NavItem(Icons.Filled.Task, "Tasks", selected == Route.Tasks.path) {
                    onSelect(Route.Tasks.path)
                }

                Spacer(Modifier.width(72.dp)) // reserve full FAB width

                NavItem(Icons.Filled.Message, "Messages", selected == Route.Messages.path) {
                    onSelect(Route.Messages.path)
                }
                NavItem(Icons.Filled.Person, "Profile", selected == Route.Profile.path) {
                    onSelect(Route.Profile.path)
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            containerColor = HMColors.Dark.Primary500,
            contentColor = Color.White,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
            modifier = Modifier
                .zIndex(2f)
                .size(62.dp)
                .offset(y = (-0).dp)
                .shadow(12.dp, CircleShape)
                .align(Alignment.BottomCenter)
        ) {
            Text("+", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val contentColor = if (selected) HMColors.Dark.Primary500 else HMColors.Dark.Text900
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 64.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Icon(icon, contentDescription = label, tint = contentColor)
        Text(label, color = contentColor, style = MaterialTheme.typography.labelSmall)
    }
}
