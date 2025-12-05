package com.example.androidexample.features.chat.data

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
data class ChannelDto(
    @Json(name = "id") val id: Long?,         // server returns Long
    @Json(name = "name") val name: String,
    @Json(name = "lastMessage") val lastMessage: String?
)

data class ChannelCreateRequest(
    @Json(name = "name") val name: String,
    // IMPORTANT: backend expects "userId"
    @Json(name = "userId") val userId: List<Long>
)
interface ChannelApi {
    @GET("Channel") suspend fun getChannels(): List<ChannelDto>
    @POST("Channel") suspend fun createChannel(@Body body: ChannelCreateRequest): ChannelDto
}