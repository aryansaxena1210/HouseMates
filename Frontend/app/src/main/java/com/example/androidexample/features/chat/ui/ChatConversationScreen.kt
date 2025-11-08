package com.example.androidexample.features.chat.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.theme.ChatColors
import com.example.androidexample.features.chat.viewmodel.ChatViewModel
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatConversationScreen(
    userName: String,
    chatName: String,
    viewModel: ChatViewModel
) {
    val safeChatName = chatName.ifEmpty { "Announcements" }
    val messages: List<Message> by viewModel.getMessages(safeChatName).collectAsState(initial = emptyList())
    var inputText by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {

        TopAppBar(
            title = { Text(text = safeChatName, color = Color.White) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ChatColors.Accent)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.sender.equals(userName, ignoreCase = true)
                val bubbleColor = if (isUser) ChatColors.Accent else Color.Gray
                val alignment = if (isUser) Alignment.End else Alignment.Start

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalAlignment = alignment
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = bubbleColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.content,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = if (isUser) TextAlign.End else TextAlign.Start
                        )
                    }

                    Text(
                        text = formatTimestamp(msg.timestamp),
                        color = Color.LightGray,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(top = 2.dp, end = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message…") }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = {
                if (inputText.isNotBlank()) {
                    viewModel.sendMessage(safeChatName, inputText)
                    inputText = ""
                } else {
                    Toast.makeText(context, "Cannot send empty message", Toast.LENGTH_SHORT).show()
                }
            }) {
                Text("Send")
            }
        }
    }
}

private fun formatTimestamp(timestamp: String): String {
    return try {
        when {
            timestamp.contains("T") -> {
                LocalDateTime.parse(timestamp)
                    .format(DateTimeFormatter.ofPattern("HH:mm"))
            }
            timestamp.contains(":") -> {
                LocalTime.parse(timestamp)
                    .format(DateTimeFormatter.ofPattern("HH:mm"))
            }
            else -> timestamp
        }
    } catch (e: Exception) {
        timestamp
    }
}
