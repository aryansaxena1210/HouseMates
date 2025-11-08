package com.example.androidexample.features.chat.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import com.example.androidexample.features.chat.theme.ChatColors
import com.example.androidexample.features.user.UserSession
import androidx.compose.ui.graphics.toArgb

class ChatActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = ChatColors.Background.toArgb()

        val userName = intent.getStringExtra("user_name") ?: (UserSession.userName ?: "User")
        val userId   = UserSession.userId ?: -1L
        // TODO: pass a real channelId via intent; fallback to 1 for now
        val channelId = intent.getLongExtra("channel_id", 1L)

        setContent {
            ChatScreen(
                userName = userName,
                userId = userId,
                channelId = channelId
            )
        }
    }
}