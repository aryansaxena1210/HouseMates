package com.example.androidexample.features.events.data.net

import retrofit2.http.*

interface EventApi {
    @GET("/events")
    suspend fun getAllEvents(): List<EventDto>

    @GET("/events/posted/{userId}")
    suspend fun getEventsPostedBy(@Path("userId") userId: Long): List<EventDto>

    @POST("/events")
    suspend fun createEvent(@Body body: EventCreateRequest): EventDto

    @GET("/events/{id}")
    suspend fun getEvent(@Path("id") id: Long): EventDto

    @PUT("/events/{id}")
    suspend fun updateEvent(@Path("id") id: Long, @Body body: EventUpdateRequest): EventDto

    @DELETE("/events/{id}")
    suspend fun deleteEvent(@Path("id") id: Long)
}