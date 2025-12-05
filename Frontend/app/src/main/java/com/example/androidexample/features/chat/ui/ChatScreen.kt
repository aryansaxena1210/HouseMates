//package com.example.androidexample.features.chat.ui
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material3.Divider
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.example.androidexample.features.chat.theme.ChatColors
//import com.example.androidexample.features.chat.viewmodel.ChannelListViewModel
//
//@Composable
//fun ChatScreen(
//    userName: String,
//    onChatClick: (channelId: Long, channelName: String) -> Unit
//) {
//    val vm: ChannelListViewModel = viewModel()
//    val channels by vm.channels.collectAsState()
//
//    LaunchedEffect(Unit) { vm.load() }
//
//    Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(ChatColors.Background)
//            .padding(horizontal = 12.dp, vertical = 8.dp)
//    ) {
//        Text(
//            text = "Chats",
//            color = ChatColors.Text,
//            style = MaterialTheme.typography.titleLarge,
//            modifier = Modifier.padding(vertical = 8.dp)
//        )
//
//        LazyColumn(Modifier.fillMaxSize()) {
//            items(channels) { ch ->
//                Row(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .clickable { onChatClick(ch.id, ch.name) }
//                        .padding(vertical = 12.dp),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Box(
//                        modifier = Modifier
//                            .size(48.dp)
//                            .clip(CircleShape)
//                            .background(ChatColors.Accent),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Text(ch.name.firstOrNull()?.toString() ?: "?", color = Color.White)
//                    }
//                    Spacer(Modifier.width(12.dp))
//                    Column(Modifier.weight(1f)) {
//                        Text(ch.name, color = ChatColors.Text, style = MaterialTheme.typography.bodyLarge)
//                        ch.lastMessage?.let {
//                            Text(
//                                text = "last: $it",
//                                color = ChatColors.Text.copy(alpha = 0.7f),
//                                style = MaterialTheme.typography.bodySmall,
//                                maxLines = 1
//                            )
//                        }
//                    }
//                }
//                Divider(color = ChatColors.Divider, thickness = 0.4.dp)
//            }
//        }
//    }
//}