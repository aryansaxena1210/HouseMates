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
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.features.chat.ui.ChatConversationScreen
import com.example.androidexample.features.chat.viewmodel.ChatViewModel
import com.example.androidexample.features.members.ui.MembersScreen
import com.example.androidexample.features.user.UserSession
import com.example.androidexample.features.members.viewmodel.MembersViewModel
import android.graphics.Shader
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.border
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.background
import com.example.androidexample.features.members.ui.MemberDetailScreen
import com.example.androidexample.features.members.ui.MemberTasksScreen
import android.os.Build
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing

sealed interface NavAction {
    data object OpenEventCreate : NavAction
    data object OpenEventSearch : NavAction
    data object OpenMemberSearch : NavAction
    data object OpenChatCreate   : NavAction
    data object OpenChatSearch   : NavAction
}

@Composable
fun MainApp(userName: String = "there") {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Route.Events.path
    val hideNavBar =
        currentRoute == Route.MemberDetail.path ||
                currentRoute == Route.MemberTasks.path ||
                currentRoute == "subchat/{channelId}/{chatName}"
    val context = LocalContext.current
    val navActions = remember { kotlinx.coroutines.flow.MutableSharedFlow<NavAction>(extraBufferCapacity = 1) }

    var navBarHeight by remember { mutableStateOf(0.dp) }

    val role = (UserSession.role.value ?: "").uppercase()
    val showMembersTab = role == "ADMIN" || role == "OWNER" || role == "PRESIDENT"

    val canCreateEvents = role == "ADMIN" || role == "OWNER" || role == "PRESIDENT"

    var eventsScrollCollapseTick by remember { mutableStateOf(0) }

    var pendingCollapseScroll by remember { mutableStateOf(0f) }

    val collapseScrollThreshold = 300f

    val membersViewModel: MembersViewModel = viewModel()

    Box(Modifier.fillMaxSize().background(HMColors.Dark.Background)) {

        //test cicd 1
        NavHost(
            navController = navController,
            startDestination = Route.Profile.path,
            modifier = Modifier
                .fillMaxSize()
        ) {
            composable(Route.Tasks.path) {
                TaskScreen()
            }

            composable(Route.Events.path) {
                WeekScreen(
                    onEventClick = { e ->
                        navController.navigate(Route.EventDetail.build(e.id))
                    },
                    navActions = navActions,
                    bottomNavPadding = navBarHeight,
                    onScrollForNavBar = { direction ->
                        if (direction > 0f) {
                            pendingCollapseScroll += direction

                            if (pendingCollapseScroll >= collapseScrollThreshold) {
                                eventsScrollCollapseTick++
                                pendingCollapseScroll = 0f   // reset after firing
                            }
                        } else if (direction < 0f) {
                            // scrolling up: cancel any pending collapse
                            pendingCollapseScroll = 0f
                        }
                    }
                )
            }

            composable(Route.Messages.path) {
                val userId: Long = UserSession.userId ?: 1L

                ChatScreen(
                    userId = userId,
                    onChatClick = { channelId, channelName ->
                        navController.navigate("subchat/$channelId/$channelName")
                    },
                    navActions = navActions,
                    bottomNavPadding = navBarHeight,
                    onScrollForNavBar = { direction ->
                        if (direction > 0f) {
                            pendingCollapseScroll += direction
                            if (pendingCollapseScroll >= collapseScrollThreshold) {
                                eventsScrollCollapseTick++
                                pendingCollapseScroll = 0f
                            }
                        } else if (direction < 0f) {
                            pendingCollapseScroll = 0f
                        }
                    }
                )
            }


            composable(
                "subchat/{channelId}/{chatName}",
                arguments = listOf(
                    navArgument("channelId") { type = NavType.LongType },
                    navArgument("chatName")  { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val channelId = backStackEntry.arguments?.getLong("channelId") ?: return@composable
                val chatName  = backStackEntry.arguments?.getString("chatName") ?: ""
                val userId: Long = UserSession.userId ?: 1L

                val chatViewModel: ChatViewModel = viewModel(
                    factory = com.example.androidexample.features.chat.model.ChatViewModelFactory(userId = userId)
                )

                ChatConversationScreen(
                    currentUserId = userId,
                    channelId = channelId,
                    channelName = chatName,
                    viewModel = chatViewModel,
                    onBack = { navController.popBackStack() }
                )
            }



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
            if (showMembersTab) {

                composable(Route.Members.path) {
                    val ui by membersViewModel.state.collectAsState()

                    when {
                        ui.loading -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                        ui.error != null -> {
                            Column(
                                Modifier.fillMaxSize().padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(ui.error!!, color = HMColors.Dark.Text900)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = { membersViewModel.refresh() }) { Text("Retry") }
                            }
                        }
                        else -> {
                            MembersScreen(
                                members = ui.members,
                                onEditTask = { memberId ->
                                    navController.navigate(Route.MemberTasks.build(memberId))
                                },
                                onEditRole = { memberId ->
                                    // open the member detail screen to edit role
                                    navController.navigate(Route.MemberDetail.build(memberId))
                                },
                                onEditPermissions = { _ ->
                                    // TODO: permissions sheet
                                },
                                onOpenMember = { memberId ->
                                    navController.navigate(Route.MemberDetail.build(memberId))
                                },
                                bottomNavPadding = navBarHeight,
                                navActions = navActions,
                                onScrollForNavBar = { direction ->
                                    if (direction > 0f) {
                                        pendingCollapseScroll += direction
                                        if (pendingCollapseScroll >= collapseScrollThreshold) {
                                            eventsScrollCollapseTick++
                                            pendingCollapseScroll = 0f
                                        }
                                    } else if (direction < 0f) {
                                        pendingCollapseScroll = 0f
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                composable(Route.Tasks.path) {
                    TaskScreen()
                }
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

            composable(
                route = Route.MemberDetail.path,
                arguments = listOf(navArgument("memberId") { type = NavType.LongType })
            ) { backStackEntry ->
                val memberId = backStackEntry.arguments?.getLong("memberId") ?: return@composable

                MemberDetailScreen(
                    memberId = memberId,
                    onBack = { navController.popBackStack() },
                    onOpenTasks = { id ->
                        navController.navigate(Route.MemberTasks.build(id))
                    },
                    bottomNavPadding = if (hideNavBar) 0.dp else navBarHeight,
                    onRoleChanged = {
                        membersViewModel.refresh()
                    }
                )
            }

            composable(
                route = Route.MemberTasks.path,
                arguments = listOf(navArgument("memberId") { type = NavType.LongType })
            ) { backStackEntry ->
                val memberId = backStackEntry.arguments?.getLong("memberId") ?: return@composable
                MemberTasksScreen(
                    memberId = memberId,
                    onBack = { navController.popBackStack() }
                )
            }

        }
        if (!hideNavBar) {
            DynamicNavBar(
                selected = currentRoute,
                showMembersTab = showMembersTab,
                onSelect = { route ->
                    if (route != currentRoute) {
                        navController.navigate(route) {
                            launchSingleTop = true
                            popUpTo(Route.Events.path) { inclusive = false }
                        }
                    }
                },
                onAddClick = {
                    when (currentRoute) {
                        Route.Events.path   -> navActions.tryEmit(NavAction.OpenEventCreate)
                        Route.Messages.path -> navActions.tryEmit(NavAction.OpenChatCreate)
                        Route.Members.path  -> { /* maybe open invite flow later */ }
                        Route.Tasks.path    -> { /* add task */ }
                    }
                },
                onSearchClick = {
                    when (currentRoute) {
                        Route.Events.path   -> navActions.tryEmit(NavAction.OpenEventSearch)
                        Route.Messages.path -> navActions.tryEmit(NavAction.OpenChatSearch)
                        Route.Members.path  -> navActions.tryEmit(NavAction.OpenMemberSearch)
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(2f),
                onHeightChanged = { navBarHeight = it },
                canCreateEvents = canCreateEvents,
                scrollCollapseTick = eventsScrollCollapseTick
            )
        }
    }
}

fun Modifier.liquidGlass(
    cornerRadius: Dp = 26.dp
): Modifier = this
    // Clip + purple-tinted base
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        Brush.verticalGradient(
            colors = listOf(
                HMColors.Dark.Bg200.copy(alpha = 0.60f),   // deeper purple top
                HMColors.Dark.Bg100.copy(alpha = 0.52f)    // softer purple bottom
            )
        )
    )
    // Purple-ish edge
    .border(
        width = 1.dp,
        color = HMColors.Dark.Accent500.copy(alpha = 0.35f),
        shape = RoundedCornerShape(cornerRadius)
    )
    // Inner highlight + bottom shadow for thickness
    .drawBehind {
        val r = cornerRadius.toPx()

        // Top / diagonal highlight using Accent + a bit of Primary
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    HMColors.Dark.Accent500.copy(alpha = 0.40f),
                    HMColors.Dark.Primary500.copy(alpha = 0.15f),
                    Color.Transparent
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * 0.55f)
            ),
            cornerRadius = CornerRadius(r, r),
            style = Fill
        )

        // Slight darker bottom to feel "thick"
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    HMColors.Dark.Background.copy(alpha = 0.55f)
                )
            ),
            topLeft = Offset(0f, size.height * 0.45f),
            size = size.copy(height = size.height * 0.55f),
            cornerRadius = CornerRadius(r, r)
        )
    }

@Composable
private fun DynamicNavBar(
    selected: String,
    onSelect: (String) -> Unit,
    showMembersTab: Boolean,
    onAddClick: () -> Unit,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHeightChanged: (Dp) -> Unit = {},
    canCreateEvents: Boolean,
    scrollCollapseTick: Int = 0
) {
    val middleRoute = if (showMembersTab) Route.Members.path else Route.Tasks.path
    val middleLabel = if (showMembersTab) "Members" else "Tasks"
    val middleIcon  = if (showMembersTab) Icons.Filled.Person else Icons.Filled.Task

    val isProfile   = selected == Route.Profile.path
    val isMiddle    = selected == middleRoute
    val isTasks     = selected == Route.Tasks.path
    val isEvents    = selected == Route.Events.path
    val isMembers   = selected == Route.Members.path

    // Where do we show a search?
    val hasSearch   = isEvents || selected == Route.Messages.path || isMembers

    // Only privileged roles can create events; Members never shows "+"
    val hasAdd      = (!isMembers && isMiddle) ||
            selected == Route.Messages.path ||
            (isEvents && canCreateEvents)

    val nonPrivEvents = isEvents && !canCreateEvents

    // ─────────────────────────────────────────────────────────────
    //  Visual metrics
    // ─────────────────────────────────────────────────────────────
    val GAP_H            = 8.dp
    val TOP_ROW_H        = 42.dp   // header search row when expanded
    val BOTTOM_ROW_H     = 58.dp   // full nav row
    val COLLAPSED_ROW_H  = 46.dp   // collapsed nav height

// Collapsible nav cluster – start expanded whenever we first show the bar
    var navExpanded by remember { mutableStateOf(true) }

    // ─────────────────────────────────────────────────────────────
    //  Define layout archetypes
    // ─────────────────────────────────────────────────────────────
    // 1) TABS + CIRCLE (stable):
    //    - nonPrivEvents: tabs + search
    //    - isMembers: tabs + search
    //    - Tasks non-admins: tabs + "+"
    val isTabsPlusCircleStable =
        nonPrivEvents ||
                (!isMembers && (!hasSearch && hasAdd && !isProfile))

    // 2) THREE SLOT DYNAMIC (tabs + search pill + circle) – animated weights
    val isThreeSlotDynamic =
        hasSearch && hasAdd && !nonPrivEvents && !isMembers

    // 3) Everything else: original animated-weight behavior but without the circle.
    val isTabsOnlyOrTabsPlusPill =
        !isTabsPlusCircleStable && !isThreeSlotDynamic

    // We only need animated weights for the dynamic layouts
    val useThreeSlot = isThreeSlotDynamic && !navExpanded

    val navWeightTarget = when {
        isProfile    -> 1f
        useThreeSlot -> 0.9f
        else         -> 3f
    }

    val searchWeightTarget =
        if (useThreeSlot || (hasSearch && isTabsOnlyOrTabsPlusPill)) 4.2f else 0f

    val addWeightTarget =
        if (isThreeSlotDynamic && hasAdd) 0.9f else 0f

    val navW by animateFloatAsState(
        targetValue = navWeightTarget,
        animationSpec = tween(
            durationMillis = 320,
            easing = FastOutSlowInEasing
        ),
        label = "navW"
    )

    val searchW by animateFloatAsState(
        targetValue = searchWeightTarget,
        animationSpec = tween(
            durationMillis = 320,
            easing = FastOutSlowInEasing
        ),
        label = "searchW"
    )

    val addW by animateFloatAsState(
        targetValue = addWeightTarget,
        animationSpec = tween(
            durationMillis = 320,
            easing = FastOutSlowInEasing
        ),
        label = "addW"
    )

    // Two-row header (only for dynamic search-pill layouts)
    val isTwoRowExpanded = hasSearch &&
            navExpanded &&
            !nonPrivEvents &&
            !isMembers &&
            !isTabsPlusCircleStable

    val rowHeight: Dp = when {
        isProfile              -> BOTTOM_ROW_H
        isMiddle && !hasSearch -> BOTTOM_ROW_H
        useThreeSlot           -> COLLAPSED_ROW_H
        else                   -> BOTTOM_ROW_H
    }
    val barHeight =
        if (isTwoRowExpanded) (TOP_ROW_H + GAP_H + BOTTOM_ROW_H + 16.dp)
        else (rowHeight + 16.dp)

    val navBarInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val extraLift = 12.dp
    val totalHeight = barHeight + navBarInset + extraLift

    val gradientExtraHeight = 20.dp

    var lastCollapseTick by remember { mutableStateOf(0) }

    LaunchedEffect(selected) {
        // Any time we switch to a new top-level screen,
        // start with the tabs expanded.
        navExpanded = true
        lastCollapseTick = scrollCollapseTick
    }

    LaunchedEffect(scrollCollapseTick, isMembers) {
        if (
            scrollCollapseTick > lastCollapseTick &&
            (isTwoRowExpanded || (isMembers && navExpanded))
        ) {
            // Events: collapse header
            // Members: collapse tabs → expand search pill
            navExpanded = false
            lastCollapseTick = scrollCollapseTick
        }
    }

    LaunchedEffect(totalHeight) {
        onHeightChanged(totalHeight)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight),
        contentAlignment = Alignment.BottomCenter
    ) {
        // background gradient behind nav
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(totalHeight + gradientExtraHeight)
                .zIndex(0f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // foreground nav container
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = navBarInset + extraLift)
                .height(totalHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(GAP_H),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top search pill row for dynamic layouts only
                if (isTwoRowExpanded) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth(0.90f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassPill(height = TOP_ROW_H, modifier = Modifier.fillMaxWidth()) {
                            SearchStub(placeholder = "Search…", onClick = onSearchClick)
                        }
                    }
                }

                // Main nav row
                Row(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth(0.90f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when {
                        // ─────────────────────────────────────
                        // MEMBERS LAYOUT (animated)
                        // ─────────────────────────────────────
                        isMembers -> {
                            val tabsExpanded = navExpanded

                            AnimatedContent(
                                targetState = tabsExpanded,
                                transitionSpec = {
                                    fadeIn(
                                        animationSpec = tween(
                                            durationMillis = 320,
                                            easing = FastOutSlowInEasing
                                        )
                                    ) togetherWith fadeOut(
                                        animationSpec = tween(
                                            durationMillis = 320,
                                            easing = FastOutSlowInEasing
                                        )
                                    )
                                },
                                label = "MembersNavTransition",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(BOTTOM_ROW_H)
                            ) { expanded ->
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!expanded) {
                                        // DEFAULT: tabs collapsed to circle, search pill expanded
                                        NavPill(
                                            height = BOTTOM_ROW_H,
                                            selected = selected,
                                            expanded = false,
                                            onSelect = onSelect,
                                            onToggleExpand = { navExpanded = true }, // expand tabs when tapped
                                            middleRoute = middleRoute,
                                            middleLabel = middleLabel,
                                            middleIcon = middleIcon
                                        )

                                        Spacer(Modifier.width(12.dp))

                                        GlassPill(
                                            height = BOTTOM_ROW_H,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            SearchStub(
                                                placeholder = "Search members…",
                                                onClick = onSearchClick
                                            )
                                        }
                                    } else {
                                        // TABS EXPANDED, SEARCH COLLAPSED TO CIRCLE
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(BOTTOM_ROW_H),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            NavPill(
                                                height = BOTTOM_ROW_H,
                                                selected = selected,
                                                expanded = true,
                                                onSelect = onSelect,
                                                onToggleExpand = { navExpanded = false },  // collapse back
                                                middleRoute = middleRoute,
                                                middleLabel = middleLabel,
                                                middleIcon = middleIcon
                                            )
                                        }

                                        Spacer(Modifier.width(12.dp))

                                        GlassCircle(
                                            size = BOTTOM_ROW_H,
                                            onClick = onSearchClick
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Search,
                                                contentDescription = "Search members",
                                                tint = HMColors.Dark.Primary500
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        isThreeSlotDynamic && isTwoRowExpanded -> {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BOTTOM_ROW_H),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavPill(
                                    height = BOTTOM_ROW_H,
                                    selected = selected,
                                    expanded = true,
                                    onSelect = onSelect,
                                    onToggleExpand = {},
                                    middleRoute = middleRoute,
                                    middleLabel = middleLabel,
                                    middleIcon = middleIcon
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            AddCircle(
                                onClick = onAddClick,
                                size = BOTTOM_ROW_H
                            )
                        }

                        // ─────────────────────────────────────────────
                        // 1) TABS + CIRCLE (stable archetype)
                        // ─────────────────────────────────────────────
                        isTabsPlusCircleStable -> {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(BOTTOM_ROW_H),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavPill(
                                    height = BOTTOM_ROW_H,
                                    selected = selected,
                                    expanded = true,          // always expanded in this archetype
                                    onSelect = onSelect,
                                    onToggleExpand = {},
                                    middleRoute = middleRoute,
                                    middleLabel = middleLabel,
                                    middleIcon = middleIcon
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            GlassCircle(
                                size = BOTTOM_ROW_H,
                                onClick = onSearchClick.takeIf { hasSearch } ?: onAddClick
                            ) {
                                if (hasSearch) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Search",
                                        tint = HMColors.Dark.Primary500
                                    )
                                } else {
                                    Text(
                                        "+",
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }

                        // ─────────────────────────────────────────────
                        // 2) THREE SLOT DYNAMIC (single-row)
                        //     tabs + search pill + "+"
                        // ─────────────────────────────────────────────
                        isThreeSlotDynamic -> {
                            if (navW > 0f) {
                                Row(
                                    modifier = Modifier
                                        .weight(navW)
                                        .height(if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NavPill(
                                        height = if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H,
                                        selected = selected,
                                        expanded = !useThreeSlot,
                                        onSelect = onSelect,
                                        onToggleExpand = { if (hasSearch) navExpanded = !navExpanded },
                                        middleRoute = middleRoute,
                                        middleLabel = middleLabel,
                                        middleIcon = middleIcon
                                    )
                                }
                            }
                            if (searchW > 0f) {
                                Row(
                                    modifier = Modifier
                                        .weight(searchW)
                                        .height(COLLAPSED_ROW_H),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassPill(
                                        height = COLLAPSED_ROW_H,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        SearchStub(
                                            placeholder = "Search…",
                                            onClick = onSearchClick
                                        )
                                    }
                                }
                            }
                            if (addW > 0f) {
                                Row(
                                    modifier = Modifier
                                        .weight(addW)
                                        .height(if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AddCircle(
                                        onClick = onAddClick,
                                        size = if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H
                                    )
                                }
                            }
                        }

                        // ─────────────────────────────────────────────
                        // 3) TABS ONLY or TABS + SEARCH
                        // ─────────────────────────────────────────────
                        else -> {
                            if (navW > 0f) {
                                Row(
                                    modifier = Modifier
                                        .weight(navW)
                                        .height(rowHeight),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    NavPill(
                                        height = if (useThreeSlot) COLLAPSED_ROW_H else BOTTOM_ROW_H,
                                        selected = selected,
                                        expanded = !useThreeSlot,
                                        onSelect = onSelect,
                                        onToggleExpand = { if (hasSearch) navExpanded = !navExpanded },
                                        middleRoute = middleRoute,
                                        middleLabel = middleLabel,
                                        middleIcon = middleIcon,
                                        centerTabs = !hasSearch
                                    )
                                }
                            }
                            if (hasSearch && searchW > 0f) {
                                Row(
                                    modifier = Modifier
                                        .weight(searchW)
                                        .height(COLLAPSED_ROW_H),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassPill(
                                        height = COLLAPSED_ROW_H,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        SearchStub(
                                            placeholder = "Search…",
                                            onClick = onSearchClick
                                        )
                                    }
                                }
                            }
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
        color = Color.Transparent,                // let liquidGlass handle tint
        shape = MaterialTheme.shapes.extraLarge,
        tonalElevation = 0.dp,
        shadowElevation = 16.dp,
        modifier = modifier
            .height(height)
            .liquidGlass(cornerRadius = 999.dp)   // very rounded pill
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
        color = Color.Transparent,
        shape = CircleShape,
        tonalElevation = 0.dp,
        shadowElevation = 18.dp,
        modifier = Modifier
            .size(size)
            .liquidGlass(cornerRadius = size / 2f)   // full circle “glass”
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
    onToggleExpand: () -> Unit,
    middleRoute: String,
    middleLabel: String,
    middleIcon: ImageVector,
    centerTabs: Boolean = false   // 👈 NEW
) {
    if (!expanded) {
        // Collapsed: round icon only (no label) — same size as +
        val (label, icon) = when (selected) {
            Route.Events.path   -> "Events"   to Icons.Filled.Event
            middleRoute         -> middleLabel to middleIcon
            Route.Messages.path -> "Chats" to Icons.Filled.Message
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
            Triple(middleRoute,         middleLabel, middleIcon),
            Triple(Route.Messages.path, "Chats", Icons.Filled.Message),
            Triple(Route.Profile.path,  "Profile",  Icons.Filled.Person),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (centerTabs) {
                Arrangement.SpaceEvenly
            } else {
                Arrangement.spacedBy(18.dp)
            },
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
private fun SearchStub(placeholder: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }      // 🔽 clickable
            .padding(vertical = 4.dp)
    ) {
        Icon(Icons.Filled.Search, contentDescription = "Search", tint = HMColors.Dark.Text900)
        Spacer(Modifier.width(6.dp))
        Text(placeholder, color = HMColors.Dark.Text900, style = MaterialTheme.typography.bodySmall)
    }
}
/* ---------- ADD ---------- */

@Composable
private fun AddCircle(onClick: () -> Unit, size: Dp) {
    GlassCircle(size = size, onClick = onClick) {
        Text(
            "+",
            color = HMColors.Dark.Accent500,
            style = MaterialTheme.typography.titleLarge
        )
    }
}