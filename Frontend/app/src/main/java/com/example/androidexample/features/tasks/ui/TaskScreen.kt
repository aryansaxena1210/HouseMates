package com.example.androidexample.features.tasks.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.tasks.model.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Task
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.TextFieldValue
import java.time.format.DateTimeParseException
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun TaskScreen(
    vm: TaskViewModel = viewModel()
) {
    var showDialog by remember { mutableStateOf(false) }
    var editTask by remember { mutableStateOf<Task?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Gradient background (top light purple → bottom dark)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1B0E37), // subtle lighter purple at top
                            HMColors.Dark.Background // fade to your dark base
                        )
                    )
                )
        )

        // Foreground content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Tasks",
                    style = MaterialTheme.typography.headlineSmall.copy(color = HMColors.Dark.Text950))
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = HMColors.Dark.Primary500)
                ) { Text("Add Task", color = HMColors.Dark.Text50) }
            }

            if (vm.error.value != null) {
                Text(vm.error.value!!, color = MaterialTheme.colorScheme.error)
            }

            val hasTasks = vm.tasks.value.isNotEmpty()
            val isLoading = vm.loading.value
            val hasError = vm.error.value != null

            if (!isLoading && !hasError && !hasTasks) {
                EmptyTasksState(message = "No tasks for today")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(vm.tasks.value, key = { it.id }) { task ->
                        com.example.androidexample.features.tasks.ui.components.TaskCard(
                            task = task,
                            onToggleComplete = { vm.toggleComplete(task) },
                            onEdit = { editTask = task },
                            onDelete = { vm.delete(task.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (showDialog) {
            CreateTaskDialog(
                onDismiss = { showDialog = false },
                onCreate = { name, type, dateStr ->
                    val due = dateStr.takeIf { it.isNotBlank() }?.let {
                        runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
                    }
                    vm.create(name, due, type.ifBlank { null })
                    showDialog = false
                }
            )
        }

        editTask?.let { t ->
            EditTaskDialog(
                task = t,
                onDismiss = { editTask = null },
                onConfirm = { nameChanged, compChanged, typeChanged, dueChanged ->
                    val parsedDue = dueChanged?.let {
                        runCatching { LocalDate.parse(it, DateTimeFormatter.ISO_LOCAL_DATE) }.getOrNull()
                    }
                    vm.update(
                        id = t.id,
                        taskName = nameChanged,
                        isComplete = compChanged,
                        dueDate = parsedDue,
                        type = typeChanged
                    )
                    editTask = null
                }
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: Task,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Card(colors = CardDefaults.cardColors(containerColor = HMColors.Dark.Bg200)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(task.taskName, color = HMColors.Dark.Text950, style = MaterialTheme.typography.titleMedium)
                val dueText = task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "No due date"
                val typeText = task.type ?: "—"
                Text("Due: $dueText • Type: $typeText", color = HMColors.Dark.Text900)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if (task.isComplete) "Done" else "Open", color = HMColors.Dark.Text900)
                Spacer(Modifier.width(8.dp))
                Switch(checked = task.isComplete, onCheckedChange = { onToggle() })
                Spacer(Modifier.width(8.dp))
                Text("Delete", color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable { onDelete() })
            }
        }
    }
}

@Composable
private fun CreateTaskDialog(
    onDismiss: () -> Unit,
    onCreate: (taskName: String, type: String, dueDateISO: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("") } // ISO "YYYY-MM-DD"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Task name") })
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type (optional)") })
                OutlinedTextField(value = due,  onValueChange = { due = it },  label = { Text("Due (YYYY-MM-DD)") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onCreate(name.ifBlank { "Untitled" }, type, due)
            }) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun EditTaskDialog(
    task: Task,
    onDismiss: () -> Unit,
    onConfirm: (taskName: String?, isComplete: Boolean?, type: String?, dueDateISO: String?) -> Unit
) {
    var name by remember { mutableStateOf(TextFieldValue(task.taskName)) }
    var type by remember { mutableStateOf(TextFieldValue(task.type ?: "")) }
    var due by remember { mutableStateOf(TextFieldValue(task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "")) }
    var complete by remember { mutableStateOf(task.isComplete) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Task") },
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
                    label = { Text("Due (YYYY-MM-DD)") },
                    singleLine = true
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(checked = complete, onCheckedChange = { complete = it })
                    Text("Completed")
                }

                if (error != null) {
                    Text(error!!, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Validate date if present
                val dueStr = due.text.trim().ifBlank { null }
                if (dueStr != null) {
                    try { LocalDate.parse(dueStr, DateTimeFormatter.ISO_LOCAL_DATE) }
                    catch (_: DateTimeParseException) {
                        error = "Invalid date. Use YYYY-MM-DD."
                        return@TextButton
                    }
                }

                // Only send fields that actually changed (others as null → partial update)
                val nameChanged = if (name.text != task.taskName) name.text.trim().ifBlank { "Untitled" } else null
                val typeChanged = if ((task.type ?: "") != type.text.trim()) type.text.trim().ifBlank { null } else null
                val dueChanged  = if ((task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "") != (dueStr ?: "")) dueStr else null
                val compChanged = if (complete != task.isComplete) complete else null

                onConfirm(nameChanged, compChanged, typeChanged, dueChanged)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
@Composable
private fun EmptyTasksState(
    message: String = "No tasks for today",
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