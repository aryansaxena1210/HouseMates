package com.example.androidexample.events.data.net

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface EventApi {
    @GET("/events")
    suspend fun getAllEvents(): List<EventDto>

    @POST("/events")
    suspend fun createEvent(@Body body: EventCreateRequest): EventDto
}