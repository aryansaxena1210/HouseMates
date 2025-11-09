//package com.example.androidexample.features.tasks.data.net
//
//data class TaskCreateRequest(
//    val taskName: String,
//    val dueDate: String?,  // "YYYY-MM-DD"
//    val type: String?
//)
//
//data class TaskUpdateRequest(
//    val taskName: String?,
//    val isComplete: Boolean?,
//    val dueDate: String?,  // "YYYY-MM-DD"
//    val type: String?
//)
//
//data class TaskStatusUpdateRequest(
//    val isComplete: Boolean
//)


package com.example.androidexample.features.tasks.data.net

import com.squareup.moshi.Json

data class TaskCreateRequest(
    @Json(name = "task_name") val taskName: String,
    @Json(name = "due_date")  val dueDate: String?,   // "YYYY-MM-DD"
    val type: String?,
    @Json(name = "user_id")   val userId: Long,       // REQUIRED by backend logic (0 = no user assignment)
    val houseId: Long                                 // REQUIRED to attach to house
)

data class TaskUpdateRequest(
    @Json(name = "task_name")  val taskName: String?,
    @Json(name = "is_complete") val isComplete: Boolean?,
    @Json(name = "due_date")    val dueDate: String?, // "YYYY-MM-DD"
    val type: String?
)

data class TaskStatusUpdateRequest(
    @Json(name = "is_complete") val isComplete: Boolean
)