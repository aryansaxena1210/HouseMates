// features/chat/ui/CreateChannelDialog.kt
package com.example.androidexample.features.chat.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.features.chat.viewmodel.ChannelListViewModel

@Composable
fun CreateChannelDialog(
    currentUserId: Long?, // accept nullable just in case
    onDismiss: () -> Unit,
    onCreate: (name: String, memberIds: List<Long>) -> Unit
) {
    val vm: ChannelListViewModel = viewModel()
    LaunchedEffect(Unit) { vm.load() }
    val users by vm.users.collectAsState()

    var name by remember { mutableStateOf("") }
    val selected = remember {
        if (currentUserId != null) mutableStateListOf(currentUserId) else mutableStateListOf<Long>()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Channel") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Channel name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text("Members", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                users.forEach { u ->
                    // If this user has no id, show a disabled row and skip selection logic
                    val uid = u.id ?: run {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Checkbox(checked = false, onCheckedChange = null, enabled = false)
                            Text("${u.name} (no id)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        return@forEach
                    }

                    val checked = uid in selected
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    if (uid !in selected) selected.add(uid)
                                } else {
                                    selected.remove(uid)
                                }
                            }
                        )
                        Text("${u.name} (id $uid)")
                    }
                }
                if (users.isEmpty()) {
                    Text("No users loaded yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && selected.isNotEmpty(),
                onClick = { onCreate(name.trim(), selected.toList()) }
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}