package com.example.androidexample.features.tasks.data

import com.example.androidexample.core.network.NetworkModule
import com.example.androidexample.features.tasks.data.net.TaskApi
import com.example.androidexample.features.tasks.data.net.TaskCreateRequest
import com.example.androidexample.features.tasks.data.net.TaskDto
import com.example.androidexample.features.tasks.data.net.TaskStatusUpdateRequest
import com.example.androidexample.features.tasks.data.net.TaskUpdateRequest
import com.example.androidexample.features.tasks.model.Task
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TaskRepository(
    private val api: TaskApi = NetworkModule.retrofit.create(TaskApi::class.java)
) {
    private val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE

    private fun parseDate(s: String?): LocalDate? =
        s?.let { runCatching { LocalDate.parse(it, dateFmt) }.getOrNull() }

    private fun formatDate(d: LocalDate?): String? = d?.format(dateFmt)

    private fun dtoToModel(dto: TaskDto): Task =
        Task(
            id = (dto.id ?: 0L).toString(),
            taskName = dto.taskName ?: "(Untitled)",
            isComplete = dto.complete ?: false,
            dueDate = parseDate(dto.dueDate),
            type = dto.type
        )

    // ---- CRUD ----
    suspend fun fetchAll(): List<Task> = api.getAll().map(::dtoToModel)

    suspend fun getById(id: String): Task = dtoToModel(api.getById(id.toLong()))

    suspend fun create(taskName: String, dueDate: LocalDate?, type: String?): Task {
        val created = api.create(
            TaskCreateRequest(
                taskName = taskName,
                dueDate = formatDate(dueDate),
                type = type
            )
        )
        return dtoToModel(created)
    }

    suspend fun update(
        id: String,
        taskName: String? = null,
        isComplete: Boolean? = null,
        dueDate: LocalDate? = null,
        type: String? = null
    ): Task {
        val updated = api.update(
            id.toLong(),
            TaskUpdateRequest(
                taskName = taskName,
                isComplete = isComplete,
                dueDate = formatDate(dueDate),
                type = type
            )
        )
        return dtoToModel(updated)
    }

    suspend fun updateStatus(id: String, isComplete: Boolean): Task {
        val updated = api.updateStatus(id.toLong(), TaskStatusUpdateRequest(isComplete))
        return dtoToModel(updated)
    }

    suspend fun delete(id: String) {
        api.delete(id.toLong())
    }
}