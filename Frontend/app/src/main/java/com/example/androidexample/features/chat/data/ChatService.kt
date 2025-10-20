package com.example.androidexample.features.chat.data

import com.example.androidexample.features.chat.model.Message
import retrofit2.Response
import retrofit2.http.*

interface ChatService {
    @GET("messages")
    suspend fun getMessages(): Response<List<Message>>

    @POST("messages")
    suspend fun sendMessage(@Body message: Message): Response<Message>
}
