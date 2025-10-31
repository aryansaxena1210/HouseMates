package com.example.androidexample.features.chat.ui


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
    var pinnedChats by remember { mutableStateOf(listOf("Alice", "Bob", "Charlie")) }
    var messages by remember { mutableStateOf(listOf<Message>()) }
    var newMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val fetched = repo.getMessages()
        if (fetched != null) messages = fetched
    }

    Row(modifier = Modifier.fillMaxSize().background(ChatColors.Background)) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(72.dp)
                .background(ChatColors.Bg100),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            listOf("💬", "📢", "🎯", "⚙️").forEach { icon ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(ChatColors.Accent)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, color = Color.White)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                pinnedChats.forEach { name ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(ChatColors.Accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name.first().toString(), color = Color.White)
                        }
                        Text(
                            text = name,
                            color = ChatColors.Text,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Divider(color = ChatColors.Divider, thickness = 1.dp)

            LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(ChatColors.Accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(msg.sender.first().toString(), color = Color.White)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(msg.sender, color = ChatColors.Text, style = MaterialTheme.typography.bodyMedium)
                            Text(msg.content, color = ChatColors.Text, style = MaterialTheme.typography.bodySmall)
                        }

                        Text(
                            msg.timestamp,
                            color = ChatColors.Text,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Divider(color = ChatColors.Divider, thickness = 0.5.dp)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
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
                            repo.sendMessage(msg)
                            messages = messages + msg
                            newMessage = ""
                        }
                    }
                }) {
                    Text("Send")
                }
            }
        }
    }
}