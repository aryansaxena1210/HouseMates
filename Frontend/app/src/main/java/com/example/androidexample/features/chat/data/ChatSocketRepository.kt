package com.example.androidexample.features.chat.data

import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.ClosedReceiveChannelException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive

class ChatSocketRepository(private val serverUrl: String) {
    private val client = HttpClient {
        install(WebSockets)
    }

    private var session: DefaultClientWebSocketSession? = null


    suspend fun connectToChat(chatName: String): Flow<String> = callbackFlow {
        client.webSocket(serverUrl) {
            session = this
            send("JOIN:$chatName")

            try {
                while (isActive) {
                    val frame = incoming.receive()
                    if (frame is Frame.Text) trySend(frame.readText())
                }
            } catch (e: ClosedReceiveChannelException) {
                // socket closed normally
            } catch (e: Exception) {
                // unexpected error
                e.printStackTrace()
            } finally {
                session = null
                close()
            }
        }
    }


    suspend fun sendMessage(chatName: String, message: String) {
        session?.send("MSG:$chatName:$message")
    }


    fun close() {
        session?.cancel()
        session = null
    }
}
