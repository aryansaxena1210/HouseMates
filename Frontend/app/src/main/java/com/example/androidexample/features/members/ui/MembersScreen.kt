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
import androidx.compose.ui.unit.dp


data class MemberUi(
    val id: Long,
    val name: String,
    val roles: List<String>
)

@Composable
fun MembersScreen(
    members: List<MemberUi>,
    onEditTask: (memberId: Long) -> Unit,
    onEditRole: (memberId: Long) -> Unit,
    onEditPermissions: (memberId: Long) -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)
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
                contentPadding = PaddingValues(bottom = 120.dp) // room under navbar
            ) {
                items(members, key = { it.id }) { m ->
                    MemberCard(
                        member = m,
                        onEditTask = { onEditTask(m.id) },
                        onEditRole = { onEditRole(m.id) },
                        onEditPermissions = { onEditPermissions(m.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberCard(
    member: MemberUi,
    onEditTask: () -> Unit,
    onEditRole: () -> Unit,
    onEditPermissions: () -> Unit
) {
    Surface(
        color = HMColors.Dark.Bg200,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: name + roles
            Column(Modifier.weight(1f)) {
                Text(
                    member.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = HMColors.Dark.Text950,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    member.roles.forEach { r ->
                        AssistChip(
                            onClick = { /* no-op */ },
                            label = { Text(r) },
                            border = BorderStroke(1.dp, HMColors.Dark.Divider),
                            colors = AssistChipDefaults.assistChipColors(
                                labelColor = HMColors.Dark.Text900,
                                containerColor = HMColors.Dark.Bg100
                            )
                        )
                    }
                }
            }

            // Right: menu
            var open by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { open = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More", tint = HMColors.Dark.Text900)
                }
                DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit task") },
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