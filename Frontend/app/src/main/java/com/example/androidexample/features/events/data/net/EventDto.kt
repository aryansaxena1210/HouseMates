package com.example.androidexample.features.events.data.net

// Match com.example.backend.model.event.Event
data class EventDto(
    val id: Long?,
    val description: String?,
    val name: String?,
    val dateTime: String?, // ISO-8601 string from backend
    val duration: Int?,
    val location: String?
)