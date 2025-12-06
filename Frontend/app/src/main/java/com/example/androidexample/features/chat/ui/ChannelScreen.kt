// features/chat/ui/ChatScreen.kt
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import com.example.androidexample.app.NavAction
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.chat.data.ChannelDto

@Composable
fun ChatScreen(
    userId: Long,
    onChatClick: (channelId: Long, channelName: String) -> Unit,
    onRequestCreate: (() -> Unit)?,
    navActions: Flow<NavAction>? = null,
    bottomNavPadding: Dp = 0.dp,
    onScrollForNavBar: (Float) -> Unit
) {
    val vm: ChannelListViewModel = viewModel()
    val channels by vm.channels.collectAsState()
    val error by vm.error.collectAsState()

    val listState = rememberLazyListState()
    var showCreate by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { vm.load() }

    LaunchedEffect(listState) {
        var lastIndex = 0
        var lastOffset = 0

        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            val delta = ((index - lastIndex) * 1000 + (offset - lastOffset)).toFloat()

            if (delta > 0f) {
                // scrolling down → accumulate towards collapse
                onScrollForNavBar(delta)
            } else if (delta < 0f) {
                // scrolling up → let MainApp reset pendingCollapseScroll
                onScrollForNavBar(delta)
            }

            lastIndex = index
            lastOffset = offset
        }
    }

    LaunchedEffect(navActions) {
        navActions?.let { flow ->
            flow.collect { act ->
                when (act) {
                    is NavAction.OpenChatCreate -> {
                        showCreate = true
                    }
                    is NavAction.OpenChatSearch -> {
                        showSearch = true
                    }
                    else -> Unit
                }
            }
        }
    }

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
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 16.dp, end = 16.dp) // 👈 no bottom padding here
        ) {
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
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                FilledTonalButton(
                    onClick = {
                        // Prefer external callback if given, else open local dialog
                        onRequestCreate?.invoke() ?: run { showCreate = true }
                    }
                ) {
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
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = bottomNavPadding + 16.dp)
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

    ChannelSearchSheet(
        visible = showSearch,
        onDismiss = { showSearch = false },
        channels = channels,
        onChannelClick = { ch ->
            showSearch = false
            ch.id?.let { onChatClick(it, ch.name) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChannelSearchSheet(
    visible: Boolean,
    onDismiss: () -> Unit,
    channels: List<ChannelDto>,
    onChannelClick: (ChannelDto) -> Unit
) {
    if (!visible) return

    var query by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = HMColors.Dark.Bg100
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Search channels",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = HMColors.Dark.Text950,
                    fontWeight = FontWeight.SemiBold
                )
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Type to search") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val results = remember(query, channels) {
                val q = query.trim().lowercase()
                if (q.isBlank()) emptyList() else channels.filter { ch ->
                    ch.name.lowercase().contains(q)
                }
            }

            if (results.isEmpty() && query.isNotBlank()) {
                Text("No matches.", color = HMColors.Dark.Text900)
            } else {
                results.forEach { ch ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                onChannelClick(ch)
                            }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            ch.name,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = HMColors.Dark.Text950,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1
                        )
                    }
                    Divider(color = HMColors.Dark.Divider)
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
