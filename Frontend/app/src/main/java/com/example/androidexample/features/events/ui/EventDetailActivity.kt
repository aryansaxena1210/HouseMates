package com.example.androidexample.features.events.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

class EventDetailActivity : ComponentActivity() {
    companion object { const val EXTRA_EVENT_ID = "event_id" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val eventId = intent.getStringExtra(EXTRA_EVENT_ID) ?: return finish()

        setContent {
            EventDetailScreen(
                eventId = eventId,
                onBack = { finish() }
            )
        }
    }
}