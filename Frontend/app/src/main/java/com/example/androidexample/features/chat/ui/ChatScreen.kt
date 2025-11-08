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
import com.example.androidexample.features.chat.data.ChatSocket
import com.example.androidexample.features.chat.model.OutboundMessage
import com.example.androidexample.features.chat.theme.ChatColors
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun ChatScreen(
    userName: String,
    userId: Long,
    channelId: Long
) {
    // --- UI state ---
    var pinnedChats by remember { mutableStateOf(listOf("General", "Announcements", "Random")) }
    val messages = remember { mutableStateListOf<OutboundMessage>() }
    var newMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }

    // --- WS client ---
    // IMPORTANT: use your actual host (same as Retrofit base but "ws://")
    val wsBase = remember { "ws://coms-3090-038.class.las.iastate.edu:8080" }
    val socket = remember {
        ChatSocket(
            baseWsUrl = wsBase,
            channelId = channelId,
            userId = userId,
            onOpen = { /* could request history via backend (SystemEndpoint already pushes history in onOpen if service wired) */ },
            onMessage = { txt ->
                // Try to parse backend OutboundMessage
                runCatching {
                    val j = JSONObject(txt)
                    // If history from ChatService.sendMessage is used, it returns OutboundMessage as well.
                    if (j.has("body") && j.has("channelId") && j.has("userId")) {
                        val m = OutboundMessage(
                            id = if (j.has("id") && !j.isNull("id")) j.getLong("id") else null,
                            channelId = j.getLong("channelId"),
                            userId = j.getLong("userId"),
                            body = j.getString("body"),
                            dateTime = j.optString("dateTime", "")
                        )
                        messages.add(m)
                    } else {
                        // Fallback: system text lines (e.g. "Welcome Alice" / plain broadcasts)
                        val m = OutboundMessage(null, channelId, -1, txt, "")
                        messages.add(m)
                    }
                }.onFailure {
                    // Backend ChatServer broadcast plain strings (e.g. "Alice: hi")
                    val m = OutboundMessage(null, channelId, -1, txt, "")
                    messages.add(m)
                }
            },
            onClosed = { _, _ -> },
            onFailure = { t -> error = t.message }
        )
    }

    // Connect / close with lifecycle of this Composable
    LaunchedEffect(channelId, userId) {
        if (userId <= 0L) {
            error = "Not logged in (missing userId)."
            return@LaunchedEffect
        }
        socket.connect()
    }
    DisposableEffect(Unit) {
        onDispose { socket.close() }
    }

    // --- UI ---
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
            if (error != null) {
                Text(text = "WS error: $error", color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
            }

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
                            val initial = if (msg.userId > 0) msg.userId.toString().takeLast(1) else "•"
                            Text(initial, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (msg.userId > 0) "User#${msg.userId}" else "System",
                                color = ChatColors.Text,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(msg.body, color = ChatColors.Text, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(msg.dateTime, color = ChatColors.Text, style = MaterialTheme.typography.labelSmall)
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
                        socket.sendTextBody(newMessage)
                        newMessage = ""
                    }
                }) {
                    Text("Send")
                }
            }
        }
    }
}