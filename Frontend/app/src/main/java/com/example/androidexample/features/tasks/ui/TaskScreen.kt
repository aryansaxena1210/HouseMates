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

@Composable
fun TaskScreen(
    vm: TaskViewModel = viewModel()
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HMColors.Dark.Background)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.tasks.value) { task ->
                    TaskRow(
                        task = task,
                        onToggle = { vm.toggleComplete(task) },
                        onDelete = { vm.delete(task.id) }
                    )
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