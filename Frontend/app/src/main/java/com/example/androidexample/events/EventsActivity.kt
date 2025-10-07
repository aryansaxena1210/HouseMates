package com.example.androidexample.events

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.events.ui.WeekScreen
import com.example.androidexample.events.theme.HMColors
import com.example.androidexample.ui.MainApp

class EventsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw normal system bars and tint status bar to match header
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        setContent {
            MainApp()
        }
    }
}
