// features/chat/ui/ChatScreen.kt
package com.example.androidexample.features.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.features.chat.theme.ChatColors
import com.example.androidexample.features.chat.viewmodel.ChannelListViewModel

@Composable
fun ChatScreen(
    userId: Long, // pass the logged-in user id here
    onChatClick: (channelId: Long, channelName: String) -> Unit,
    onRequestCreate: (() -> Unit)? = null // called by the + in the navbar
) {
    val vm: ChannelListViewModel = viewModel()
    val channels by vm.channels.collectAsState()
    val error by vm.error.collectAsState()

    var showCreate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatColors.Background)
            .padding(12.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Chats", color = ChatColors.Text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            FilledTonalButton(onClick = { showCreate = true }) { Text("New Channel") }
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }

        if (channels.isEmpty()) {
            Spacer(Modifier.height(16.dp))
            Text("No channels yet.", color = ChatColors.Text)
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(channels) { ch ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                ch.id?.let { nonNullId ->
                                    onChatClick(nonNullId, ch.name)
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ch.name, color = ChatColors.Text, style = MaterialTheme.typography.bodyLarge)
                    }
                    Divider(color = ChatColors.Divider, thickness = 0.4.dp)
                }
            }
        }
    }

    if (showCreate) {
        CreateChannelDialog(
            currentUserId = userId, // userId is Long (non-null), safe to pass
            onDismiss = { showCreate = false },
            onCreate = { name, memberIds -> vm.createChannel(name, memberIds) { showCreate = false } }
        )
    }
}