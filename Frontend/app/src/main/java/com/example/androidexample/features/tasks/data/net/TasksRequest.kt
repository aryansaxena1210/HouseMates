package com.example.androidexample.features.tasks.data.net

data class TaskCreateRequest(
    val taskName: String,
    val dueDate: String?,  // "YYYY-MM-DD"
    val type: String?
)

data class TaskUpdateRequest(
    val taskName: String?,
    val isComplete: Boolean?,
    val dueDate: String?,  // "YYYY-MM-DD"
    val type: String?
)

data class TaskStatusUpdateRequest(
    val isComplete: Boolean
)