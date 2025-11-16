// features/members/ui/MembersScreen.kt
package com.example.androidexample.features.members.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.androidexample.core.ui.theme.HMColors
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp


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
    bottomNavPadding: Dp = 0.dp
) {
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
                            Color(0xFF1B0E37),   // lighter purple at top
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

            if (members.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No members yet", color = HMColors.Dark.Text900)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = bottomNavPadding + 24.dp)
                ) {
                    items(members, key = { it.id }) { m ->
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

                val primaryRole = member.roles.firstOrNull() ?: "Member"
                Text(
                    primaryRole.uppercase(),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = HMColors.Dark.Text900
                    ),
                    maxLines = 1
                )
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