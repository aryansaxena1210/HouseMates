//package com.example.androidexample.features.chat.ui
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material3.*
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.example.androidexample.features.chat.data.ChatRepository
//import com.example.androidexample.features.chat.model.Message
//import com.example.androidexample.features.chat.theme.ChatColors
//import kotlinx.coroutines.launch
//import java.time.LocalDateTime
//import java.time.format.DateTimeFormatter
//
//@Composable
//fun ChatScreen(userName: String) {
//    val repo = remember { ChatRepository() }
//    var messages by remember { mutableStateOf(listOf<Message>()) }
//    var newMessage by remember { mutableStateOf("") }
//    val scope = rememberCoroutineScope()
//
//    LaunchedEffect(Unit) {
//        val fetched = repo.getMessages()
//        if (fetched != null) messages = fetched
//    }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(ChatColors.Background)
//            .padding(16.dp)
//    ) {
//        Text(
//            text = "Chat",
//            color = ChatColors.Accent,
//            style = MaterialTheme.typography.headlineSmall,
//            modifier = Modifier.align(Alignment.CenterHorizontally)
//        )
//
//        Spacer(modifier = Modifier.height(12.dp))
//
//        LazyColumn(
//            modifier = Modifier
//                .weight(1f)
//                .fillMaxWidth()
//        ) {
//            items(messages) { msg ->
//                Text(
//                    text = "${msg.sender}: ${msg.content}",
//                    color = ChatColors.Text,
//                    modifier = Modifier.padding(4.dp)
//                )
//            }
//        }
//
//        Row(
//            modifier = Modifier.fillMaxWidth(),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            TextField(
//                value = newMessage,
//                onValueChange = { newMessage = it },
//                modifier = Modifier.weight(1f),
//                placeholder = { Text("Type a message...", color = ChatColors.Accent) }
//            )
//            Spacer(modifier = Modifier.width(8.dp))
//            Button(onClick = {
//                if (newMessage.isNotBlank()) {
//                    val msg = Message(
//                        sender = userName,
//                        content = newMessage,
//                        timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME)
//                    )
//                    scope.launch {
//                        repo.sendMessage(msg)
//                        messages = messages + msg
//                        newMessage = ""
//                    }
//                }
//            }) {
//                Text("Send")
//            }
//        }
//    }
//}
