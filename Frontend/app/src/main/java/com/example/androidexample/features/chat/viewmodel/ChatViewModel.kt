// features/chat/viewmodel/ChatViewModel.kt
package com.example.androidexample.features.chat.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.ApiConfig
import com.example.androidexample.features.chat.data.PlainChatSocket
import com.example.androidexample.features.chat.model.Message
import com.example.androidexample.features.chat.model.OutboundMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.time.LocalDateTime

class ChatViewModel(private val userId: Long) : ViewModel() {

    private var socket: PlainChatSocket? = null
    private var activeChannelId: Long? = null

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
    private val outboundAdapter by lazy { moshi.adapter(OutboundMessage::class.java) }

    fun connect(channelId: Long, baseWsUrl: String = ApiConfig.BASE_WS) {
        if (activeChannelId == channelId && socket != null) return
        activeChannelId = channelId
        socket?.close()

        Log.d("ChatViewModel", "connect(channelId=$channelId) baseWs=$baseWsUrl")

        socket = PlainChatSocket(
            baseWsUrl = baseWsUrl,
            channelId = channelId,
            userId = userId,
            onOpen = { Log.d("ChatViewModel", "WS OPEN") },
            onText = { inbound ->
                Log.d("ChatViewModel", "WS IN: $inbound")
                handleInbound(inbound)
            },
            onClosed = { code, reason -> Log.w("ChatViewModel", "WS CLOSED $code $reason") },
            onFailure = { t -> Log.e("ChatViewModel", "WS FAIL ${t.message}") }
        ).also { it.connect() }
    }

    private fun handleInbound(text: String) {
        // Try JSON (future SystemEndpoint), else treat as "Name: body" (ChatServer)
        val asJson = runCatching { outboundAdapter.fromJson(text) }.getOrNull()
        val msg = if (asJson != null) {
            Message(
                senderId   = asJson.userId,
                senderName = null, // backend DTO has no name field
                content    = asJson.body,
                timestamp  = asJson.dateTime
            )
        } else {
            val (senderName, content) = if (":" in text) {
                val idx = text.indexOf(":")
                text.substring(0, idx).trim() to text.substring(idx + 1).trim()
            } else {
                "server" to text
            }
            Message(
                senderId   = -1,
                senderName = senderName,
                content    = content,
                timestamp  = LocalDateTime.now().toString()
            )
        }
        _messages.value = _messages.value + msg
    }

    fun getMessages(channelId: Long): StateFlow<List<Message>> {
        connect(channelId)
        return messages
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val ok = socket?.send(text) == true
        Log.d("ChatViewModel", "sendMessage('$text') queuedOrSent=$ok")

        if (ok) {
            // optimistic bubble
            val local = Message(
                senderId   = userId,
                senderName = null,
                content    = text,
                timestamp  = LocalDateTime.now().toString()
            )
            _messages.value = _messages.value + local
        }
    }

    override fun onCleared() {
        super.onCleared()
        socket?.close()
        socket = null
    }
}