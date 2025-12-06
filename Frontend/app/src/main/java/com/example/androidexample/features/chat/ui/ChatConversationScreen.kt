package com.example.androidexample.features.chat.ui

import android.widget.Toast
import androidx.compose.foundation.background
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
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.shape.CircleShape
import com.example.androidexample.core.ui.theme.HMColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatConversationScreen(
    currentUserId: Long,
    channelId: Long,
    channelName: String,
    viewModel: ChatViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.getMessages(channelId).collectAsState(initial = emptyList())
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val formatter = DateTimeFormatter.ofPattern("HH:mm")

    LaunchedEffect(messages.size) {
        scope.launch {
            if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ChatColors.Background)
    ) {
        // Top back bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = HMColors.Dark.Bg100.copy(alpha = 0.9f),
                tonalElevation = 0.dp,
                shadowElevation = 8.dp
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = HMColors.Dark.Text950
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (channelName.isNotBlank()) channelName else "Chat",
                style = MaterialTheme.typography.titleMedium,
                color = ChatColors.Text
            )
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false,
            contentPadding = PaddingValues(8.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(
                    message = msg,
                    currentUserId = currentUserId,
                    formatter = formatter
                )
            }
        }

        // Input row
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
                val t = inputText.trim()
                if (t.isNotEmpty()) {
                    viewModel.sendMessage(channelId, t)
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
private fun ChatBubble(message: Message, currentUserId: Long, formatter: DateTimeFormatter) {
    val isMe = message.senderId == currentUserId
    val alignment = if (isMe) Alignment.End else Alignment.Start
    val bubbleColor = if (isMe) ChatColors.Accent else ChatColors.Divider
    val formattedTime = try {
        val dt = LocalDateTime.parse(message.timestamp, DateTimeFormatter.ISO_DATE_TIME)
        dt.format(formatter)
    } catch (_: Exception) {
        try {
            val dt = ZonedDateTime.parse(message.timestamp)
            dt.format(formatter)
        } catch (_: Exception) {
            message.timestamp.take(5)
        }
    }

    Column(
        horizontalAlignment = alignment,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp)
    ) {
        Surface(
            color = bubbleColor,
            shape = MaterialTheme.shapes.medium,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier
                .widthIn(min = 140.dp, max = 360.dp)
                .padding(2.dp)
        ) {
            Text(text = message.content, color = Color.White, modifier = Modifier.padding(14.dp))
        }
        Text(text = formattedTime, style = MaterialTheme.typography.labelSmall, color = ChatColors.Text, modifier = Modifier.padding(top = 4.dp))
    }
}
