package com.example.androidexample.features.chat.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.androidexample.features.chat.theme.ChatColors
import com.example.androidexample.features.chat.viewmodel.ChannelListViewModel

@Composable
fun ChatScreen(
    userId: Long,
    onChatClick: (channelId: Long, channelName: String) -> Unit,
    onRequestCreate: (() -> Unit)?
) {
    val vm: ChannelListViewModel = viewModel()
    val channels by vm.channels.collectAsState()
    val error by vm.error.collectAsState()

    var showCreate by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.load() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        ChatColors.Background,
                        Color(0xFF1A1A33)
                    )
                )
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Chats",
                    color = ChatColors.Text,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                FilledTonalButton(onClick = { showCreate = true }) {
                    Text("New Channel")
                }
            }

            if (error != null) {
                Spacer(Modifier.height(8.dp))
                Text(error ?: "", color = Color.Red)
            }

            if (channels.isEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text("No channels yet.", color = ChatColors.Text)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(channels) { ch ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { ch.id?.let { onChatClick(it, ch.name) } }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(ChatColors.Accent)
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    ch.name.take(1).uppercase(),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    ch.name,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateChannelDialog(
            currentUserId = userId,
            onDismiss = { showCreate = false },
            onCreate = { name, ids ->
                vm.createChannel(name, ids) { showCreate = false }
            }
        )
    }
}
