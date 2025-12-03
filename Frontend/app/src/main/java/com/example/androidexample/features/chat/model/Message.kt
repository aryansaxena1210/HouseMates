package com.example.androidexample.features.chat.model

data class Message(
    val senderId: Long,
    val senderName: String?,
    val content: String,
    val timestamp: String
)