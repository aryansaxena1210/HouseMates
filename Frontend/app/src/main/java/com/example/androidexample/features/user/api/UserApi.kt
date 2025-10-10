package com.example.androidexample.features.user.api

import com.example.androidexample.features.user.dto.UserDto
import com.example.androidexample.features.user.dto.UserLoginRequest
import com.example.androidexample.features.user.dto.UserSignupRequest
import com.example.androidexample.features.user.dto.UserUpdateRequest
import retrofit2.Response
import retrofit2.http.*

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