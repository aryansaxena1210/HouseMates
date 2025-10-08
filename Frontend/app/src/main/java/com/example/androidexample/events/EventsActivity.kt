// app/src/main/java/com/example/androidexample/events/EventsActivity.kt
package com.example.androidexample.events

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.events.theme.HMColors
import com.example.androidexample.ui.MainApp
import com.example.androidexample.user.UserSession

class EventsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        // ✅ Read the name from intent or from UserSession as a fallback
        val userName = intent.getStringExtra("user_name") ?: UserSession.userName ?: "there"

        setContent {
            MainApp(userName = userName)
        }
    }
}