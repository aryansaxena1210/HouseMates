package com.example.androidexample.features.members.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Task
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.members.viewmodel.MemberTasksViewModel
import com.example.androidexample.features.members.viewmodel.MemberTasksViewModelFactory
import com.example.androidexample.features.tasks.ui.components.AdminTaskCard
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun MemberTasksScreen(
    memberId: Long,
    onBack: () -> Unit
) {
    val vm: MemberTasksViewModel = viewModel(
        factory = MemberTasksViewModelFactory(memberId)
    )
    val ui = vm.state.value

    var showCreateDialog by remember { mutableStateOf(false) }   // 👈 NEW

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B0E37),
                            HMColors.Dark.Background
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HEADER
            val user = ui.user

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HMColors.Dark.Text950
                    )
                }

                Spacer(Modifier.width(2.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    // First row: title + Add Task button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Member Tasks",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = HMColors.Dark.Text950,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = { showCreateDialog = true },   // 👈 OPEN DIALOG
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HMColors.Dark.Primary500
                            )
                        ) {
                            Text("Add Task", color = HMColors.Dark.Text50)
                        }
                    }

                    Spacer(Modifier.height(0.dp))
                    Text(
                        text = user?.name ?: "Unknown member",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = HMColors.Dark.Text950,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            // CONTENT
            when {
                ui.loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                ui.error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ui.error!!, color = HMColors.Dark.Text50)
                    }
                }

                ui.tasks.isEmpty() -> {
                    MemberEmptyTasksState(message = "No tasks for this member")
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(ui.tasks, key = { it.id }) { t ->
                            AdminTaskCard(
                                task = t,
                                onDelete = { vm.delete(t.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // CREATE TASK DIALOG for this member
        if (showCreateDialog) {
            MemberCreateTaskDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, type, dueStr ->
                    val dueDate = dueStr
                        .takeIf { it.isNotBlank() }
                        ?.let {
                            runCatching {
                                LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE)
                            }.getOrNull()
                        }

                    vm.createTaskForMember(
                        taskName = name.ifBlank { "Untitled" },
                        dueDate = dueDate,
                        type = type.ifBlank { null }
                    )

                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
private fun MemberCreateTaskDialog(
    onDismiss: () -> Unit,
    onCreate: (taskName: String, type: String, dueDateISO: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") } // ISO "YYYY-MM-DD"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create task for member") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Task name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Type (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = due,
                    onValueChange = { due = it },
                    label = { Text("Due (YYYY-MM-DD, optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onCreate(name, type, due)
            }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun MemberEmptyTasksState(
    message: String = "No tasks for this member",
    modifier: Modifier = Modifier
) {
    val tint = HMColors.Dark.Primary500.copy(alpha = 0.28f)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Task,
                contentDescription = "No tasks",
                tint = tint,
                modifier = Modifier.size(220.dp)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                text = message,
                color = tint,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 32.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}