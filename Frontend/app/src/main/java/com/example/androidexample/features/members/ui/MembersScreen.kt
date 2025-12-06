// features/members/ui/MembersScreen.kt
package com.example.androidexample.features.members.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.androidexample.core.ui.theme.HMColors
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.example.androidexample.app.NavAction
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton


data class MemberUi(
    val id: Long,
    val name: String,
    val roles: List<String>,
    val email: String? = null
)

@Composable
fun MembersScreen(
    members: List<MemberUi>,
    onEditTask: (memberId: Long) -> Unit,
    onEditRole: (memberId: Long) -> Unit,
    onEditPermissions: (memberId: Long) -> Unit,
    onOpenMember: (memberId: Long) -> Unit,
    bottomNavPadding: Dp = 0.dp,
    navActions: SharedFlow<NavAction>,
    onScrollForNavBar: (Float) -> Unit
) {
    val listState = rememberLazyListState()

    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }

    // React to nav bar search action (circle / pill click)
    LaunchedEffect(navActions) {
        navActions
            .filterIsInstance<NavAction.OpenMemberSearch>()
            .collectLatest {
                showSearch = true
            }
    }

    // Report scroll direction to nav bar so it can collapse Members tabs
    LaunchedEffect(listState) {
        var lastIndex = 0
        var lastOffset = 0
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (index, offset) ->
                val delta = ((index - lastIndex) * 1000 + (offset - lastOffset)).toFloat()
                if (delta != 0f) {
                    onScrollForNavBar(delta)
                }
                lastIndex = index
                lastOffset = offset
            }
    }

    val filteredMembers by remember(members, searchQuery) {
        mutableStateOf(filterMembers(members, searchQuery))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Gradient background
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B0E37),          // lighter purple at top
                            HMColors.Dark.Background    // fade to dark
                        )
                    )
                )
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                "House members",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (showSearch) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    placeholder = {
                        Text(
                            "Search members…",
                            color = HMColors.Dark.Text900
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HMColors.Dark.Primary500,
                        unfocusedBorderColor = HMColors.Dark.Bg200,
                        cursorColor = HMColors.Dark.Primary500,
                        focusedTextColor = HMColors.Dark.Text950,
                        unfocusedTextColor = HMColors.Dark.Text950,
                        focusedPlaceholderColor = HMColors.Dark.Text900,
                        unfocusedPlaceholderColor = HMColors.Dark.Text900
                    ),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Members",
                            tint = HMColors.Dark.Text900
                        )
                    },
                    trailingIcon = {
                        IconButton(onClick = {
                            // close search mode + clear query
                            searchQuery = ""
                            showSearch = false
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close search",
                                tint = HMColors.Dark.Text900
                            )
                        }
                    }
                )
            } else {
                Spacer(Modifier.height(6.dp))
            }

            if (filteredMembers.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(bottom = bottomNavPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No members found", color = HMColors.Dark.Text900)
                }
            } else {
                LazyColumn(
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = bottomNavPadding + 24.dp)
                ) {
                    items(filteredMembers, key = { it.id }) { m ->
                        MemberCard(
                            member = m,
                            onOpen = { onOpenMember(m.id) },
                            onEditTask = { onEditTask(m.id) },
                            onEditRole = { onEditRole(m.id) },
                            onEditPermissions = { onEditPermissions(m.id) }
                        )
                    }
                }
            }
        }
    }
}

private fun filterMembers(members: List<MemberUi>, query: String): List<MemberUi> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return members
    return members.filter { m ->
        m.name.lowercase().contains(q) ||
                (m.email?.lowercase()?.contains(q) == true) ||
                m.roles.any { it.lowercase().contains(q) }
    }
}

@Composable
private fun MemberCard(
    member: MemberUi,
    onOpen: () -> Unit,
    onEditTask: () -> Unit,
    onEditRole: () -> Unit,
    onEditPermissions: () -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg200,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT: circular avatar placeholder
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = HMColors.Dark.Bg100,
                modifier = Modifier
                    .size(44.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Avatar",
                        tint = HMColors.Dark.Text900
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // MIDDLE: name + first role
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    member.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = HMColors.Dark.Text950,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )

                val rawRole = (member.roles.firstOrNull() ?: "MEMBER").uppercase()
                val isPrivileged = rawRole == "ADMIN" || rawRole == "OWNER"
                val displayRole = when (rawRole) {
                    "OWNER" -> "PRESIDENT"   // backend OWNER -> UI PRESIDENT
                    else    -> rawRole
                }

                if (isPrivileged) {
                    Surface(
                        color = HMColors.Dark.Primary500,
                        shape = MaterialTheme.shapes.large
                    ) {
                        Text(
                            text = displayRole,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = HMColors.Dark.Text50,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = displayRole,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = HMColors.Dark.Text900
                        ),
                        maxLines = 1
                    )
                }
            }

            // RIGHT: menu
            var open by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { open = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = HMColors.Dark.Text900)
                }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    DropdownMenuItem(
                        text = { Text("View tasks") },
                        onClick = { open = false; onEditTask() }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit role") },
                        onClick = { open = false; onEditRole() }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit permissions") },
                        onClick = { open = false; onEditPermissions() }
                    )
                }
            }
        }
    }
}