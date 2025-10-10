package com.example.androidexample.features.events.data.net

data class EventCreateRequest(
    val eventName: String,
    val eventDescription: String?,
    val eventLocation: String?,
    val eventDateTime: String, // e.g., "2025-10-02T18:00:00"
    val eventDuration: Int,
)