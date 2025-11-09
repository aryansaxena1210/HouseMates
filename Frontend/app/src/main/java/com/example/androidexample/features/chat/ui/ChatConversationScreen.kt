package com.example.androidexample.features.chat.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.theme.ChatColors
import com.example.androidexample.features.chat.viewmodel.ChatViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.ZonedDateTime
import kotlinx.coroutines.launch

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
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            reverseLayout = false,
            contentPadding = PaddingValues(8.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(msg, userName, timeFormatter)
            }
        }

        LaunchedEffect(messages.size) {
            scope.launch {
                listState.animateScrollToItem(messages.size)
            }
        }

        Row(
            Modifier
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

@Composable
fun ChatBubble(message: Message, currentUser: String, formatter: DateTimeFormatter) {
    val isMe = message.sender == currentUser
    val alignment = if (isMe) Alignment.End else Alignment.Start
    val bubbleColor = if (isMe) ChatColors.Accent else ChatColors.Divider

    val formattedTime = try {

        val dt = LocalDateTime.parse(message.timestamp, DateTimeFormatter.ISO_DATE_TIME)
        dt.format(DateTimeFormatter.ofPattern("HH:mm"))
    } catch (e1: Exception) {
        try {
            val dt = ZonedDateTime.parse(message.timestamp)
            dt.format(DateTimeFormatter.ofPattern("HH:mm"))
        } catch (e2: Exception) {
            message.timestamp.take(5)
        }
    }

    Column(
        horizontalAlignment = alignment,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Surface(
            color = bubbleColor,
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .widthIn(min = 120.dp, max = 300.dp)
                .padding(2.dp)
        ) {
            Text(
                text = message.content,
                color = Color.White,
                modifier = Modifier.padding(12.dp) // bigger padding for bigger bubble
            )
        }
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.labelSmall,
            color = ChatColors.Text,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
