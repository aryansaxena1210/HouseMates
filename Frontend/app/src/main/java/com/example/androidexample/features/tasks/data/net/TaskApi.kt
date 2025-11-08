// features/tasks/data/net/TaskApi.kt
package com.example.androidexample.features.tasks.data.net

import retrofit2.http.*

interface TaskApi {
    @GET("/tasks")
    suspend fun getAll(): List<TaskDto>

    @GET("/users/{id}/tasks")
    suspend fun getForUser(@Path("id") id: Long): List<TaskDto>

    @GET("/tasks/{id}")
    suspend fun getById(@Path("id") id: Long): TaskDto

    @POST("/tasks")
    suspend fun create(@Body body: TaskCreateRequest): TaskDto

    @PUT("/tasks/{id}")
    suspend fun update(@Path("id") id: Long, @Body body: TaskUpdateRequest): TaskDto

    @PATCH("/tasks/{id}/status")
    suspend fun updateStatus(@Path("id") id: Long, @Body body: TaskStatusUpdateRequest): TaskDto

    @DELETE("/tasks/{id}")
    suspend fun delete(@Path("id") id: Long)
}