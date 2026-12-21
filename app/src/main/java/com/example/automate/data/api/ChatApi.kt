package com.example.automate.data.api

import com.example.automate.data.model.AnswerEstimateRequest
import com.example.automate.data.model.ConversationDto
import com.example.automate.data.model.CreateConversationRequest
import com.example.automate.data.model.CreateConversationResponse
import com.example.automate.data.model.CreateEstimateRequest
import com.example.automate.data.model.MessageDto
import com.example.automate.data.model.MessagesResponse
import com.example.automate.data.model.OpenCustomerChatRequest
import com.example.automate.data.model.SendMessageRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ChatApi {

    @GET("chat/conversations")
    suspend fun conversations(): Response<List<ConversationDto>>

    @GET("chat/workshop/conversations")
    suspend fun workshopConversations(): Response<List<ConversationDto>>

    @POST("chat/workshop/conversations")
    suspend fun openCustomer(
        @Body request: OpenCustomerChatRequest
    ): Response<CreateConversationResponse>

    @POST("chat/conversations/{id}/estimates")
    suspend fun createEstimate(
        @Path("id") id: Int,
        @Body request: CreateEstimateRequest
    ): Response<MessageDto>

    @POST("chat/conversations")
    suspend fun createConversation(
        @Body request: CreateConversationRequest
    ): Response<CreateConversationResponse>

    @GET("chat/conversations/{id}/messages")
    suspend fun messages(@Path("id") id: Int): Response<MessagesResponse>

    @POST("chat/conversations/{id}/messages")
    suspend fun send(
        @Path("id") id: Int,
        @Body request: SendMessageRequest
    ): Response<MessageDto>

    @PATCH("chat/conversations/{id}/read")
    suspend fun markRead(@Path("id") id: Int): Response<Unit>

    @PATCH("chat/read-all")
    suspend fun markAllRead(): Response<Unit>

    @PATCH("chat/messages/{id}/estimate")
    suspend fun answerEstimate(
        @Path("id") id: Int,
        @Body request: AnswerEstimateRequest
    ): Response<MessageDto>
}
