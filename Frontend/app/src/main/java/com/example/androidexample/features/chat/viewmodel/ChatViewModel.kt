// features/chat/viewmodel/ChatViewModel.kt
package com.example.androidexample.features.chat.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.ApiConfig
import com.example.androidexample.core.network.RetrofitProvider
import com.example.androidexample.features.chat.data.MessageApi
import com.example.androidexample.features.chat.data.PlainChatSocket
import com.example.androidexample.features.chat.data.SendMessageRequest
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.model.OutboundMessage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.concurrent.ConcurrentHashMap

class ChatViewModel(private val userId: Long) : ViewModel() {

    private val messageApi: MessageApi = RetrofitProvider.retrofit.create(MessageApi::class.java)
    private val baseWsUrl: String = ApiConfig.BASE_WS

    private val socketByChannel = ConcurrentHashMap<Long, PlainChatSocket?>()
    private val messagesByChannel = ConcurrentHashMap<Long, MutableStateFlow<List<Message>>>()

    private val moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
    private val outboundAdapter by lazy { moshi.adapter(OutboundMessage::class.java) }

    fun getMessages(channelId: Long): StateFlow<List<Message>> {
        val state = messagesByChannel.getOrPut(channelId) { MutableStateFlow(emptyList()) }
        if (state.value.isEmpty()) {
            loadHistory(channelId)
            connect(channelId)
        }
        return state
    }

    private fun loadHistory(channelId: Long) {
        viewModelScope.launch {
            runCatching { messageApi.getMessages(channelId) }
                .onSuccess { dtos ->
                    val history = dtos.map {
                        Message(
                            senderId = it.senderId,
                            senderName = it.senderName,
                            content = it.content,
                            timestamp = it.timestamp
                        )
                    }
                    messagesByChannel.getOrPut(channelId) { MutableStateFlow(emptyList()) }.value = history
                }
                .onFailure {
                    Log.e("ChatViewModel", "loadHistory failed: ${it.message}")
                }
        }
    }

    private fun connect(channelId: Long) {
        if (socketByChannel[channelId] != null) return
        val socket = PlainChatSocket(
            baseWsUrl = baseWsUrl,
            channelId = channelId,
            userId = userId,
            onOpen = { Log.d("ChatViewModel", "WS OPEN channel=$channelId") },
            onText = { inbound -> handleInbound(channelId, inbound) },
            onClosed = { code, reason -> Log.w("ChatViewModel", "WS CLOSED $channelId $code $reason") },
            onFailure = { t -> Log.e("ChatViewModel", "WS FAIL $channelId ${t.message}") }
        )
        socketByChannel[channelId] = socket
        socket.connect()
    }

    private fun handleInbound(channelId: Long, text: String) {
        val asJson = runCatching { outboundAdapter.fromJson(text) }.getOrNull()
        val msg = if (asJson != null) {
            Message(
                senderId = asJson.userId,
                senderName = null,
                content = asJson.body,
                timestamp = asJson.dateTime
            )
        } else {
            val (senderName, content) = if (":" in text) {
                val idx = text.indexOf(":")
                text.substring(0, idx).trim() to text.substring(idx + 1).trim()
            } else {
                "server" to text
            }
            Message(
                senderId = -1,
                senderName = senderName,
                content = content,
                timestamp = LocalDateTime.now().toString()
            )
        }
        val flow = messagesByChannel.getOrPut(channelId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value + msg
    }

    fun sendMessage(channelId: Long, text: String) {
        if (text.isBlank()) return
            val local = Message(
            senderId = userId,
                senderName = null,
            content = text,gi
            timestamp = LocalDateTime.now().toString()
            )
        val flow = messagesByChannel.getOrPut(channelId) { MutableStateFlow(emptyList()) }
        flow.value = flow.value + local

        val ok = socketByChannel[channelId]?.send(text) == true
        Log.d("ChatViewModel", "sendMessage queuedOrSent=$ok channel=$channelId text=$text")

        viewModelScope.launch {
            runCatching {
                messageApi.sendMessage(channelId, SendMessageRequest(content = text, senderId = userId))
            }.onFailure { Log.e("ChatViewModel", "sendMessage API failed: ${it.message}") }
        }
    }

    override fun onCleared() {
        super.onCleared()
        socketByChannel.forEach { (_, s) -> s?.close() }
        socketByChannel.clear()
    }
}
