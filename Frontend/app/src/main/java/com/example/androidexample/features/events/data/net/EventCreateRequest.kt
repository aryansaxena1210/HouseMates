package com.example.androidexample.features.events.data.net

data class EventCreateRequest(
    val eventName: String,
    val eventDescription: String?,
    val eventLocation: String?,
    val eventDateTime: String,     // "yyyy-MM-dd'T'HH:mm:ss"
    val eventDuration: Int,
    val userId: Long?,             // backend accepts null =>  we will pass current userId
    val houseId: Long              // REQUIRED
)