package com.example.androidexample.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toArgb
import com.example.androidexample.tasks.theme.HMColors
import com.example.androidexample.user.UserSession
import com.example.androidexample.tasks.ui.TaskApp

class TasksActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = HMColors.Dark.Bg100.toArgb()

        val userName = intent.getStringExtra("user_name") ?: UserSession.userName ?: "there"

        setContent {
            TaskApp(userName = userName)
        }
    }

    annotation class TaskApp(val userName: String)
}
