package com.example.androidexample.features.members.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.androidexample.core.network.NetworkModule
import com.example.androidexample.core.network.RetrofitInstance
import com.example.androidexample.features.tasks.data.net.TaskApi
import com.example.androidexample.features.tasks.data.net.TaskDto
import com.example.androidexample.features.tasks.model.Task
import com.example.androidexample.features.user.api.UserApi
import com.example.androidexample.features.user.dto.UserDto
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import com.example.androidexample.features.tasks.data.net.TaskCreateRequest
import com.example.androidexample.features.user.UserSession

data class MemberTasksState(
    val loading: Boolean = true,
    val user: UserDto? = null,
    val tasks: List<Task> = emptyList(),
    val error: String? = null
)

class MemberTasksViewModel(
    private val memberId: Long
) : ViewModel() {

    private val userApi: UserApi =
        RetrofitInstance.getInstance().create(UserApi::class.java)

    private val taskApi: TaskApi =
        NetworkModule.retrofit.create(TaskApi::class.java)

    val state = mutableStateOf(MemberTasksState())

    private val dateFmt = DateTimeFormatter.ISO_LOCAL_DATE

    init {
        refresh()
    }

    private fun dtoToModel(dto: TaskDto): Task =
        Task(
            id = (dto.id ?: 0L).toString(),
            taskName = dto.taskName ?: "(Untitled)",
            isComplete = dto.complete ?: false,
            dueDate = dto.dueDate?.let { runCatching { LocalDate.parse(it, dateFmt) }.getOrNull() },
            type = dto.type,
            description = null
        )

    fun refresh() {
        viewModelScope.launch {
            state.value = state.value.copy(loading = true, error = null)
            runCatching {
                val users = userApi.getUsers()
                val user = users.firstOrNull { it.id == memberId }

                val rawTasks = taskApi.getForUser(memberId)
                val tasks = rawTasks.map(::dtoToModel)

                Pair(user, tasks)
            }.onSuccess { (user, tasks) ->
                state.value = MemberTasksState(
                    loading = false,
                    user = user,
                    tasks = tasks,
                    error = null
                )
            }.onFailure { t ->
                state.value = MemberTasksState(
                    loading = false,
                    user = null,
                    tasks = emptyList(),
                    error = t.message ?: "Failed to load tasks"
                )
            }
        }
    }

    fun delete(taskId: String) {
        viewModelScope.launch {
            runCatching {
                taskApi.delete(taskId.toLong())
            }.onSuccess {
                refresh()
            }.onFailure { t ->
                state.value = state.value.copy(error = t.message)
            }
        }
    }
    fun createTaskForMember(
        taskName: String,
        dueDate: LocalDate?,
        type: String?
    ) {
        viewModelScope.launch {
            try {
                val houseId = UserSession.houseId
                    ?: error("houseId missing in UserSession")

                // 1) Create task for THIS member
                taskApi.create(
                    TaskCreateRequest(
                        taskName = taskName,
                        dueDate  = dueDate?.format(dateFmt),
                        type     = type,
                        userId   = memberId,
                        houseId  = houseId
                    )
                )

                // 2) Refresh tasks for this member
                val rawTasks = taskApi.getForUser(memberId)
                val tasks = rawTasks.map(::dtoToModel)

                state.value = state.value.copy(
                    loading = false,
                    tasks = tasks,
                    error = null
                )
            } catch (t: Throwable) {
                state.value = state.value.copy(
                    error = t.message ?: "Failed to create task"
                )
            }
        }
    }
}


class MemberTasksViewModelFactory(
    private val memberId: Long
) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MemberTasksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MemberTasksViewModel(memberId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}