// features/tasks/data/net/TaskDto.kt
package com.example.androidexample.features.tasks.data.net

import com.squareup.moshi.Json

data class TaskDto(
    val id: Long?,
    val taskName: String?,
    @field:Json(name = "isComplete") val complete: Boolean?,
    val dueDate: String?,   // "YYYY-MM-DD"
    val type: String?
)