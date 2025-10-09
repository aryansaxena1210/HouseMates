package com.example.androidexample.tasks.model

import java.time.LocalDateTime

data class Task(
    val id: String,
    val title: String,
    val description: String? = null,
    val dueDateTime: LocalDateTime
)
