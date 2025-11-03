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
import com.example.androidexample.features.chat.data.ChatRepository
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.theme.ChatColors
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ChatScreen(userName: String) {

    val repo = remember { ChatRepository() }
    var chats by remember { mutableStateOf(listOf("Announcement", "Chat 1", "Chat 2", "Chat 3")) }
    var messagesMap by remember { mutableStateOf(mutableMapOf<String, List<Message>>()) }
    var newMessage by remember { mutableStateOf("") }
    var selectedChat by remember { mutableStateOf("Announcement") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        chats.forEach { chat ->
            val fetched = repo.getMessages()
            if (fetched != null) messagesMap[chat] = fetched
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(ChatColors.Background).padding(16.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Chats",
                color = ChatColors.Text,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ChatColors.Accent)
                    .clickable {
                        chats = chats + "Chat ${chats.size}"
                        messagesMap["Chat ${chats.size}"] = listOf()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(chats) { chat ->
                val chatMessages = messagesMap[chat] ?: listOf()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable { selectedChat = chat },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ChatColors.Accent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (chat == "Announcement") {
                            Text("🔒", color = Color.White)
                        } else {
                            Text(chat.first().toString(), color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(chat, color = ChatColors.Text, style = MaterialTheme.typography.bodyMedium)
                        if (chatMessages.isNotEmpty()) {
                            val lastMsg = chatMessages.last()
                            Text(lastMsg.content, color = ChatColors.Text, style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (chatMessages.isNotEmpty()) {
                        val lastMsg = chatMessages.last()
                        Text(lastMsg.timestamp, color = ChatColors.Text, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Divider(color = ChatColors.Divider, thickness = 0.5.dp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = newMessage,
                onValueChange = { newMessage = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...", color = ChatColors.Accent) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (newMessage.isNotBlank()) {
                    val msg = Message(
                        sender = userName,
                        content = newMessage,
                        timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME)
                    )
                    scope.launch {
                        val current = messagesMap[selectedChat]?.toMutableList() ?: mutableListOf()
                        current.add(msg)
                        messagesMap[selectedChat] = current
                        repo.sendMessage(msg, )
                        newMessage = ""
                    }
                }
            }) {
                Text("Send")
            }
        }
    }
}
