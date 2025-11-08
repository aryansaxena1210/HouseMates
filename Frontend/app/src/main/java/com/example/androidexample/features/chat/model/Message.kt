package com.example.androidexample.features.chat.model

data class Message(
    val id: String? = null,
    val sender: String,
    val content: String,
    val timestamp: String
)