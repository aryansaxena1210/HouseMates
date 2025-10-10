// app/src/main/java/com/example/androidexample/events/EventsActivity.kt
package com.example.androidexample.features.events

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.app.MainApp
import com.example.androidexample.features.user.UserSession
import com.example.androidexample.core.ui.theme.HMColors

class EventsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        val userName = intent.getStringExtra("user_name") ?: UserSession.userName ?: "there"

        setContent {
            MainApp(userName = userName)
        }
    }
}