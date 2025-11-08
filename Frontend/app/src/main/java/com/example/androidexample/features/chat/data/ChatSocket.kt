package com.example.androidexample.features.chat.data

import android.util.Log
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit

class ChatSocket(
    private val baseWsUrl: String,              // e.g. "ws://coms-3090-038.class.las.iastate.edu:8080"
    private val channelId: Long,
    private val userId: Long,
    private val onOpen: () -> Unit = {},
    private val onMessage: (String) -> Unit,
    private val onClosed: (code: Int, reason: String) -> Unit = { _, _ -> },
    private val onFailure: (Throwable) -> Unit = {}
) : WebSocketListener() {

    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS) // keep streaming
        .build()

    private var socket: WebSocket? = null

    fun connect() {
        // Use the SystemEndpoint (it sends/accepts JSON and broadcasts to channel peers)
        val req = Request.Builder()
            .url("$baseWsUrl/ws/channels/$channelId/user/$userId")
            .build()
        socket = client.newWebSocket(req, this)
    }

    fun sendTextBody(body: String) {
        // SystemEndpoint expects: {"body":"..."}
        socket?.send("""{"body":${body.toJsonString()}}""")
    }

    fun close() {
        try { socket?.close(1000, "client closing") } catch (_: Throwable) {}
    }

    // --- WebSocketListener ---
    override fun onOpen(webSocket: WebSocket, response: Response) {
        onOpen()
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        onMessage(text)
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        onMessage(bytes.utf8())
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        onClosed(code, reason)
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        Log.e("ChatSocket", "WS failure: ${t.message}")
        onFailure(t)
    }
}

// Simple string -> JSON string escaper
private fun String.toJsonString(): String =
    buildString {
        append('"')
        for (c in this@toJsonString) {
            when (c) {
                '\\' -> append("\\\\")
                '"'  -> append("\\\"")
                '\b' -> append("\\b")
                '\u000C' -> append("\\f")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
        append('"')
    }