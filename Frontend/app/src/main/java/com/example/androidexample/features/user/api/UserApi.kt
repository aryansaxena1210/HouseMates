package com.example.androidexample.features.user.api

import com.example.androidexample.features.user.dto.UserDto
import com.example.androidexample.features.user.dto.UserLoginRequest
import com.example.androidexample.features.user.dto.UserSignupRequest
import com.example.androidexample.features.user.dto.UserUpdateRequest
import retrofit2.Response
import retrofit2.http.*

interface UserApi {
    @GET("users")
    suspend fun getUsers(): List<UserDto>

    @POST("/users/login")
    suspend fun login(@Body body: UserLoginRequest): Response<UserDto>

    @POST("/users/signup")
    suspend fun signup(@Body body: UserSignupRequest): Response<Boolean>

    @PUT("/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body body: UserUpdateRequest
    ): Response<UserDto>

    @DELETE("/users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<Unit>
}
