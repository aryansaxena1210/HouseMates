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

@Composable
fun MainApp(userName: String = "there") {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Route.Events.path
    val context = LocalContext.current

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

            composable(Route.Messages.path) { ChatScreen(userName) }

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

        FloatingNavBar(
            selected = currentRoute,
            onSelect = { route ->
                if (route != currentRoute) {
                    navController.navigate(route) {
                        launchSingleTop = true
                        popUpTo(Route.Events.path) { inclusive = false }
                    }
                }
            },
//            onSelect = { route ->
//                when (route) {
//                    Route.Tasks.path -> {
//                        // Launch TasksXmlActivity as a separate activity
//
//                    }
//                    else -> {
//                        if (route != currentRoute) {
//                            navController.navigate(route) {
//                                launchSingleTop = true
//                                popUpTo(Route.Events.path) { inclusive = false }
//                            }
//                        }
//                    }
//                }
//            },
            onAddClick = { /* TODO: open create flow later */ },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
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
