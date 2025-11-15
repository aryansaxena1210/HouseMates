package com.example.androidexample.features.tasks.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.tasks.model.Task
import java.time.format.DateTimeFormatter
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            // Swipe right-to-left deletes
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            // Red delete background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        },
        content = {
            Card(
                modifier = modifier,
                colors = CardDefaults.cardColors(containerColor = HMColors.Dark.Bg200),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left check circle
                    CheckCircle(
                        checked = task.isComplete,
                        onClick = onToggleComplete
                    )

                    Spacer(Modifier.width(12.dp))

                    // Middle content
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (task.isComplete) {
                            // COMPLETED: only title (struck-through); hide time badge & description
                            Text(
                                text = task.taskName,
                                color = HMColors.Dark.Text900, // a bit dimmer when done
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textDecoration = TextDecoration.LineThrough
                            )
                        } else {
                            // OPEN: title + time badge row
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = task.taskName,
                                    color = HMColors.Dark.Text950,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                val due = task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE)
                                if (due != null) {
                                    TimeBadge(text = due)
                                }
                            }

                            // Description (smaller, lighter, truncated)
                            val desc = task.description ?: task.type
                            if (!desc.isNullOrBlank()) {
                                Text(
                                    text = desc,
                                    color = HMColors.Dark.Text900,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    // Overflow menu (3 dots)
                    TaskOverflowMenu(
                        onEdit = onEdit,
                        onDelete = onDelete
                    )
                }
            }
        }
    )
}

@Composable
private fun CheckCircle(
    checked: Boolean,
    onClick: () -> Unit
) {
    val size = 24.dp
    val borderColor = if (checked) HMColors.Dark.Primary500 else HMColors.Dark.Text900
    val fillColor = if (checked) HMColors.Dark.Primary500 else Color.Transparent

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(fillColor)
            .border(2.dp, SolidColor(borderColor), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = checked, enter = fadeIn(), exit = fadeOut()) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Done",
                tint = HMColors.Dark.Text50,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun TimeBadge(text: String) {
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(HMColors.Dark.Primary500)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text, // e.g., "2025-11-09" (or later "3:30 PM")
            color = HMColors.Dark.Text50,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun TaskOverflowMenu(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = HMColors.Dark.Text900)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Edit") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                onClick = { expanded = false; onEdit() }
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                onClick = { expanded = false; onDelete() }
            )
            // Add more options here if needed (e.g., "Assign", "Duplicate")
        }
    }
}

@Composable
fun AdminTaskCard(
    task: Task,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = HMColors.Dark.Bg200),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Title
                Text(
                    text = task.taskName,
                    color = HMColors.Dark.Text950,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Status chip
                val statusText = if (task.isComplete) "Completed" else "Open"
                val statusColor = if (task.isComplete) HMColors.Dark.Primary500 else HMColors.Dark.Bg100

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(statusColor)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        statusText,
                        color = if (task.isComplete) HMColors.Dark.Text50 else HMColors.Dark.Text900,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(Modifier.width(8.dp))

                // Arrow
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = HMColors.Dark.Text900
                )
            }

            // Due date row
            val dueText = task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "No due date"
            Text(
                text = "Due: $dueText",
                color = HMColors.Dark.Text900,
                style = MaterialTheme.typography.bodySmall
            )

            AnimatedVisibility(visible = expanded, enter = fadeIn(), exit = fadeOut()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val desc = task.description ?: task.type ?: "No description"
                    Text(
                        text = desc,
                        color = HMColors.Dark.Text900,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDelete) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}