package com.example.androidexample.features.chat.data

import android.util.Log
import okhttp3.*
import okio.ByteString
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class PlainChatSocket(
    private val baseWsUrl: String,     // e.g. ws://coms-...:8080
    private val channelId: Long,
    private val userId: Long,
    private val onOpen: () -> Unit = {},
    private val onText: (String) -> Unit,
    private val onClosed: (code: Int, reason: String) -> Unit = { _, _ -> },
    private val onFailure: (Throwable) -> Unit = {}
) : WebSocketListener() {

    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var socket: WebSocket? = null
    private val open = AtomicBoolean(false)
    private val outbox = ConcurrentLinkedQueue<String>()
    private var connecting = AtomicBoolean(false)
    fun connect() {
        if (connecting.getAndSet(true)) return
        val url = "$baseWsUrl/chat/$channelId/$userId"
        Log.d("PlainChatSocket", "Connecting to $url")
        val req = Request.Builder().url(url).build()
        socket = client.newWebSocket(req, this)
    }

    /**
     * Queue-safe send. If not open yet, we queue and flush in onOpen.
     * Returns true if the message was handed to OkHttp (open path) or queued (closed path).
     */
    fun send(text: String): Boolean {
        return if (open.get()) {
            val ok = socket?.send(text) == true
            Log.d("PlainChatSocket", "send(open=$ok): $text")
            ok
        } else {
            Log.d("PlainChatSocket", "queue(not-open): $text")
            outbox.add(text)
            true
        }
    }

    fun close() {
        try {
            Log.d("PlainChatSocket", "close()")
            socket?.close(1000, "client close")
        } catch (_: Throwable) {}
        open.set(false)
    }

    override fun onOpen(webSocket: WebSocket, response: Response) {
        Log.d("PlainChatSocket", "onOpen() code=${response.code}")
        open.set(true)
        // flush queue
        while (true) {
            val next = outbox.poll() ?: break
            val ok = webSocket.send(next)
            Log.d("PlainChatSocket", "flush send($ok): $next")
        }
        onOpen()
    }

    override fun onMessage(webSocket: WebSocket, text: String) {
        Log.d("PlainChatSocket", "onMessage(text): $text")
        onText(text)
    }

    override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
        val t = bytes.utf8()
        Log.d("PlainChatSocket", "onMessage(bytes): $t")
        onText(t)
    }

    override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
        Log.w("PlainChatSocket", "onClosed($code, $reason)")
        open.set(false)
        connecting.set(false)
        onClosed(code, reason)
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        Log.e("PlainChatSocket", "onFailure: ${t.message} resp=${response?.code}")
        open.set(false)
        connecting.set(false)
        onFailure(t)
    }
}