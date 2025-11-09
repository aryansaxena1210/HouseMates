package com.example.androidexample.features.chat.model

// Payload received from backend broadcast
data class OutboundMessage(
    val id: Long?,
    val channelId: Long,
    val userId: Long,
    val body: String,
    val dateTime: String
)