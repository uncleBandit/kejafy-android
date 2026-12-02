package com.pitahmzalendo.kejafy.feature.messaging.data.remote

import com.pitahmzalendo.kejafy.feature.messaging.data.remote.dto.*
import com.pitahmzalendo.kejafy.feature.listings.data.remote.dto.PageDto
import retrofit2.http.*

interface ChatApi {
    @GET("api/v1/conversations")
    suspend fun getConversations(@Query("size") size: Int = 100): PageDto<ConversationResponseDto>

    @GET("api/v1/conversations/{id}/messages")
    suspend fun getMessages(@Path("id") id: Long, @Query("size") size: Int = 200): PageDto<MessageResponseDto>

    @POST("api/v1/conversations/{id}/messages")
    suspend fun sendMessage(
        @Path("id") id: Long,
        @Body request: SendMessageRequestDto
    ): MessageResponseDto

    @POST("api/v1/listings/{listingId}/chat")
    suspend fun startConversation(@Path("listingId") listingId: Long): ConversationResponseDto
}
