package com.example.androidexample.user.api

import retrofit2.Response
import retrofit2.http.*
import com.example.androidexample.user.dto.*

interface UserApi {
    @POST("/user/login")
    suspend fun login(@Body body: UserLoginRequest): Response<UserDto>

    @POST("/user/signup")
    suspend fun signup(@Body body: UserSignupRequest): Response<Boolean>

    @PUT("/user/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body body: UserUpdateRequest
    ): Response<UserDto>

    @DELETE("/user/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Response<Unit>
}