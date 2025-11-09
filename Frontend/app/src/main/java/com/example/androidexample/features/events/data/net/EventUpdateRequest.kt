package com.example.androidexample.features.events.data.net

data class EventUpdateRequest(
    val eventName: String?,
    val eventDescription: String?,
    val eventLocation: String?,
    val eventDateTime: String?,
    val eventDuration: Int,
    val userId: Long               // 0 for unchanged
)