package com.example.androidexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.ui.events.WeekScreen
import com.example.androidexample.ui.theme.HMColors

class EventsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw normal system bars and tint status bar to match header
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        setContent {
            WeekScreen()
        }
    }
}
