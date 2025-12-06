package com.example.androidexample.features.house.api

import com.example.androidexample.features.house.dto.HouseCreateRequest
import com.example.androidexample.features.house.dto.HouseDto
import retrofit2.Response
import retrofit2.http.*

interface HouseApi {
    @GET("/house")
    suspend fun getAll(): Response<List<HouseDto>>

    @GET("/house/{id}")
    suspend fun getById(@Path("id") id: Long): Response<HouseDto>

    @POST("/house")
    suspend fun create(@Body body: HouseCreateRequest): Response<HouseDto>
}