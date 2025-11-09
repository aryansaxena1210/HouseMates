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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.theme.ChatColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ChatScreen(userName: String, onChatClick: (String) -> Unit) {
    var chats by remember { mutableStateOf(listOf("Announcements", "Chat 1", "Chat 2", "Chat 3")) }
    var messagesMap by remember { mutableStateOf(mutableMapOf<String, MutableList<Message>>()) }

    LaunchedEffect(Unit) {
        chats.forEach { chat ->
            messagesMap[chat] = mutableListOf(
                Message("Admin", "Welcome to $chat!", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")))
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatColors.Background)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Chats",
            color = ChatColors.Text,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(chats) { chat ->
                val chatMessages = messagesMap[chat] ?: mutableListOf()
                val lastMsg = chatMessages.lastOrNull()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChatClick(chat) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(

                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ChatColors.Accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (chat == "Announcements") "🔒" else chat.first().toString(),
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat,
                            color = ChatColors.Text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (lastMsg != null) {
                            Text(
                                text = "${lastMsg.sender}: ${lastMsg.content}",
                                color = ChatColors.Text.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1
                            )
                        }
                    }

                    if (lastMsg != null) {
                        Text(
                            text = lastMsg.timestamp,
                            color = ChatColors.Text.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Divider(color = ChatColors.Divider, thickness = 0.4.dp)

            }
        }
    }
}
