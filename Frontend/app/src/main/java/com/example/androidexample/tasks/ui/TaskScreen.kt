package com.example.androidexample.tasks.ui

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
import com.example.androidexample.tasks.theme.HMColors
import com.example.androidexample.tasks.model.Task
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun TaskScreen(
    vm: TaskViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onTaskClick: (Task) -> Unit = {}
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier
        .fillMaxSize()
        .background(HMColors.Dark.Background)
        .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Your Tasks", style = MaterialTheme.typography.headlineSmall.copy(color = HMColors.Dark.Text950))
                Button(
                    onClick = { showDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = HMColors.Dark.Primary500)
                ) {
                    Text("Add Task", color = HMColors.Dark.Text50)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(vm.tasks.value) { task ->
                    TaskCard(task, onClick = { onTaskClick(task) })
                }
            }
        }

        if (showDialog) {
            CreateTaskDialog(
                onDismiss = { showDialog = false },
                onCreate = { title, desc, date ->
                    vm.addTask(title, desc, date)
                    showDialog = false
                }
            )
        }
    }
}

@Composable
private fun TaskCard(task: Task, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HMColors.Dark.Bg200),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(task.title, color = HMColors.Dark.Text950, style = MaterialTheme.typography.titleMedium)
            task.description?.let {
                Text(it, color = HMColors.Dark.Text900, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "Due: ${task.dueDateTime.format(DateTimeFormatter.ofPattern("MMM d, yyyy HH:mm"))}",
                color = HMColors.Dark.Text900,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun CreateTaskDialog(
    onDismiss: () -> Unit,
    onCreate: (title: String, description: String?, dueDateTime: LocalDateTime) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var hourText by remember { mutableStateOf("12") }
    var minuteText by remember { mutableStateOf("00") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description (optional)") })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hourText,
                        onValueChange = { hourText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Hour (0-23)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { minuteText = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Min (0-59)") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 12
                val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0
                val dueDate = LocalDateTime.now().withHour(h).withMinute(m)
                onCreate(title.ifBlank { "Untitled Task" }, description.ifBlank { null }, dueDate)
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
