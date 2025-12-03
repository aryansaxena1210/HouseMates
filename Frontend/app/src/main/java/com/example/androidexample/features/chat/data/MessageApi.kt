package com.example.androidexample.features.chat.data

import com.squareup.moshi.Json
import retrofit2.http.*

data class ChatMessageDto(
    @Json(name = "id")          val id: Long?,
    @Json(name = "channelId")   val channelId: Long,
    @Json(name = "senderId")    val senderId: Long,
    @Json(name = "senderName")  val senderName: String?, // if your backend sends it
    @Json(name = "content")     val content: String,
    @Json(name = "timestamp")   val timestamp: String
)

data class SendMessageRequest(
    @Json(name = "content")   val content: String,
    @Json(name = "senderId")  val senderId: Long
)

interface MessageApi {
    @GET("Channel/{channelId}/Message")
    suspend fun getMessages(@Path("channelId") channelId: Long): List<ChatMessageDto>

    @POST("Channel/{channelId}/Message")
    suspend fun sendMessage(
        @Path("channelId") channelId: Long,
        @Body body: SendMessageRequest
    ): ChatMessageDto
}