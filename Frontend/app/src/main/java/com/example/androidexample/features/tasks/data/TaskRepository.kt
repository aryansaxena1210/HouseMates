// features/tasks/data/TaskRepository.kt
package com.example.androidexample.features.tasks.data

import com.example.androidexample.core.network.NetworkModule
import com.example.androidexample.features.tasks.data.net.*
import com.example.androidexample.features.tasks.model.Task
import com.example.androidexample.features.user.UserSession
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
            type = dto.type,
            description = null // until backend supports it
        )

    /** Prefer tasks for the logged-in user */
    suspend fun fetchAll(): List<Task> {
        val uid = UserSession.userId
        val raw = if (uid != null) api.getForUser(uid) else api.getAll()
        return raw.map(::dtoToModel)
    }

    suspend fun getById(id: String): Task = dtoToModel(api.getById(id.toLong()))

    suspend fun create(taskName: String, dueDate: LocalDate?, type: String?): Task {
        val uid = UserSession.userId ?: 0L         // backend treats 0 as "no assignee"
        val hid = UserSession.houseId ?: error("houseId missing in UserSession")
        val created = api.create(
            TaskCreateRequest(
                taskName = taskName,
                dueDate  = formatDate(dueDate),
                type     = type,
                userId   = uid,
                houseId  = hid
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
                taskName   = taskName,
                isComplete = isComplete,
                dueDate    = formatDate(dueDate),
                type       = type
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