package com.example.androidexample.features.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.core.ui.theme.HMColors
import com.example.androidexample.features.user.UserSession

class TasksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        val userName = intent.getStringExtra("user_name") ?: UserSession.userName ?: "there"

        setContent {
            com.example.androidexample.features.tasks.ui.TaskScreen()
        }
    }

}
