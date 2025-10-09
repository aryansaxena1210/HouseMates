package com.example.androidexample.tasks.data

import com.example.androidexample.tasks.model.Task
import java.time.LocalDateTime
import java.util.UUID

class TaskRepository {
    private val tasks = mutableListOf<Task>()

    suspend fun getAll(): List<Task> = tasks

    suspend fun addTask(title: String, description: String?, dueDateTime: LocalDateTime): Task {
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            dueDateTime = dueDateTime
        )
        tasks.add(task)
        return task
    }

    suspend fun deleteTask(id: String) {
        tasks.removeAll { it.id == id }
    }

    suspend fun updateTask(updated: Task) {
        val index = tasks.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            tasks[index] = updated
        }
    }

    suspend fun getById(id: String): Task? = tasks.find { it.id == id }
}
