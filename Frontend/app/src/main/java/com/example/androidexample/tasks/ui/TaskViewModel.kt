package com.example.androidexample.tasks.ui

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidexample.tasks.data.TaskRepository
import com.example.androidexample.tasks.model.Task
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class TaskViewModel(
    private val repo: TaskRepository = TaskRepository()
) : ViewModel() {
    val tasks = mutableStateOf<List<Task>>(emptyList())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            tasks.value = repo.getAll()
        }
    }

    fun addTask(title: String, description: String?, dueDateTime: LocalDateTime) {
        viewModelScope.launch {
            repo.addTask(title, description, dueDateTime)
            refresh()
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repo.deleteTask(id)
            refresh()
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repo.updateTask(task)
            refresh()
        }
    }

    fun getTaskById(id: String, onFound: (Task?) -> Unit) {
        viewModelScope.launch {
            onFound(repo.getById(id))
        }
    }
}
