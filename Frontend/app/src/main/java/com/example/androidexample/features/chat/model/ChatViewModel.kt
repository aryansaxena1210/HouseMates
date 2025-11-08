package com.example.androidexample.features.chat.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.features.chat.data.ChatSocketRepository
import com.example.androidexample.features.chat.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class ChatViewModel(private val userId: String) : ViewModel() {

    private val socketRepo =
        ChatSocketRepository("ws://<host>:<port>/ws/channels/{channelId}/user/$userId")

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private var chatJob: kotlinx.coroutines.Job? = null
    private var connectedChat: String? = null

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun connect(chatName: String) {
        if (connectedChat == chatName && chatJob?.isActive == true) return

        connectedChat = chatName
        chatJob?.cancel()

        chatJob = viewModelScope.launch {
            try {

                socketRepo.connectToChat(chatName).collect { text ->
                    val msg = Message(
                        sender = "Other",
                        content = text,
                        timestamp = LocalDateTime.now().format(timeFormatter)
                    )
                    _messages.value = _messages.value + msg
                }
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error connecting: ${e.message}")
            }
        }
    }

    fun getMessages(chatName: String): StateFlow<List<Message>> {
        connect(chatName)
        return _messages
    }

    fun sendMessage(chatName: String, text: String) {
        viewModelScope.launch {
            try {
                socketRepo.sendMessage(chatName, text)
                val msg = Message(
                    sender = userId,
                    content = text,
                    timestamp = LocalDateTime.now().format(timeFormatter)
                )
                _messages.value = _messages.value + msg
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Failed to send message: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        chatJob?.cancel()
        socketRepo.close()
    }
}
