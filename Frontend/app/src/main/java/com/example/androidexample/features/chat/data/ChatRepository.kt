package com.example.androidexample.features.chat.data

import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class ChatSocketRepository(val serverUrl: String) {
    private val client = HttpClient {
        install(WebSockets)
    }

    suspend fun connectToChat(chatName: String): Flow<String> = callbackFlow {
        client.webSocket(serverUrl) {
            send(chatName)
            for (frame in incoming) {
                if (frame is Frame.Text) trySend(frame.readText())
            }
        }
    }

    suspend fun sendMessage(chatName: String, message: String) {
        client.webSocket(serverUrl) {
            send("$chatName:$message")
        }
    }
}
