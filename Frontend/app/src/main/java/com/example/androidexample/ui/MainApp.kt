package com.example.androidexample.ui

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.androidexample.events.ui.WeekScreen
import com.example.androidexample.events.theme.HMColors
import com.example.androidexample.nav.Route

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Route.Events.path

    Box(Modifier.fillMaxSize().background(HMColors.Dark.Background)) {

        NavHost(
            navController = navController,
            startDestination = Route.Events.path,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 96.dp)
        ) {
            composable(Route.Events.path) { WeekScreen() }
            composable(Route.Tasks.path) { PlaceholderScreen("Tasks") }       // TODO
            composable(Route.Messages.path) { PlaceholderScreen("Messages") } // TODO
            composable(Route.Profile.path) { PlaceholderScreen("Profile") }   // TODO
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
    // Taller box so FAB can “float” above the 64dp bar
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),                  // <-- give vertical room
        contentAlignment = Alignment.BottomCenter
    ) {
        // The pill bar, pinned to bottom
        Surface(
            color = containerColor,
            shape = shape,
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
            modifier = Modifier
                .zIndex(1f)
                .widthIn(max = 560.dp)
                .fillMaxWidth(0.92f)
                .height(64.dp)               // <-- bar height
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

        // FAB is layered ABOVE the bar and independently positioned
        FloatingActionButton(
            onClick = onAddClick,
            containerColor = HMColors.Dark.Primary500,
            contentColor = Color.White,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
            modifier = Modifier
                .zIndex(2f)                  // <-- above the bar
                .size(62.dp)                 // perfect circle
                .offset(y = (-0).dp)        // “float” over the bar edge
                .shadow(12.dp, CircleShape)  // custom shadow for floating look
                .align(Alignment.BottomCenter)
        ) {
            Text("+", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
