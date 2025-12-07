package com.example.androidexample.features.tasks.model

import java.time.LocalDate

data class Task(
    val id: String,
    val taskName: String,
    val isComplete: Boolean,
    val dueDate: LocalDate?,   // nullable
    val type: String?,
    val description: String? = null
)