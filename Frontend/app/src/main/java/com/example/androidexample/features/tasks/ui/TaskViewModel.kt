package com.example.androidexample.features.tasks.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.features.tasks.data.TaskRepository
import com.example.androidexample.features.tasks.model.Task
import kotlinx.coroutines.launch
import java.time.LocalDate

class TaskViewModel(
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {

    val tasks = mutableStateOf<List<Task>>(emptyList())
    val loading = mutableStateOf(false)
    val error = mutableStateOf<String?>(null)

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            loading.value = true
            error.value = null
            runCatching { repo.fetchAll() }
                .onSuccess { tasks.value = it }
                .onFailure { error.value = it.message }
            loading.value = false
        }
    }

    fun create(taskName: String, dueDate: LocalDate?, type: String?) {
        viewModelScope.launch {
            loading.value = true
            runCatching { repo.create(taskName, dueDate, type) }
                .onSuccess { refresh() }
                .onFailure { error.value = it.message }
            loading.value = false
        }
    }

    fun toggleComplete(task: Task) {
        viewModelScope.launch {
            runCatching { repo.updateStatus(task.id, !task.isComplete) }
                .onSuccess { refresh() }
                .onFailure { error.value = it.message }
        }
    }

    fun update(
        id: String,
        taskName: String? = null,
        isComplete: Boolean? = null,
        dueDate: LocalDate? = null,
        type: String? = null
    ) {
        viewModelScope.launch {
            runCatching { repo.update(id, taskName, isComplete, dueDate, type) }
                .onSuccess { refresh() }
                .onFailure { error.value = it.message }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            runCatching { repo.delete(id) }
                .onSuccess { refresh() }
                .onFailure { error.value = it.message }
        }
    }
}