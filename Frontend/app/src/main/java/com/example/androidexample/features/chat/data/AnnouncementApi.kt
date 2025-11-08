package com.example.androidexample.features.chat.data

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

data class AnnouncementRequest(
    @Json(name = "channelId") val channelId: Long,
    @Json(name = "content")   val content: String
)

interface AnnouncementApi {
    @POST("Channel/{channelId}/Announcement")
    suspend fun postAnnouncement(
        @Path("channelId") channelId: Long,
        @Body body: AnnouncementRequest
    )
}