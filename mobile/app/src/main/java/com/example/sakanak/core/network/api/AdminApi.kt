package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.AssistantHealthDto
import com.example.sakanak.data.remote.dto.AssistantSyncResultDto
import com.example.sakanak.data.remote.dto.CreateFaqRequest
import com.example.sakanak.data.remote.dto.FaqDto
import com.example.sakanak.data.remote.dto.IdDto
import com.example.sakanak.data.remote.dto.PagedDto
import com.example.sakanak.data.remote.dto.ReviewPropertyRequest
import com.example.sakanak.data.remote.dto.ReviewQueueItemDto
import com.example.sakanak.data.remote.dto.ReviewResultDto
import com.example.sakanak.data.remote.dto.UpdateFaqRequest
import com.example.sakanak.data.remote.dto.VerifyUserRequest
import com.example.sakanak.data.remote.dto.VerifyUserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * All 9 admin-only endpoints isolated here so student/owner interfaces stay clean.
 */
interface AdminApi {
    // User
    @PATCH("user/verify/{userId}")
    suspend fun verifyUser(
        @Path("userId") userId: String,
        @Body body: VerifyUserRequest
    ): Response<ApiResponse<VerifyUserResponseDto>>

    // Property
    @GET("property/review-queue")
    suspend fun reviewQueue(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<PagedDto<ReviewQueueItemDto>>>

    @PATCH("property/{id}/review")
    suspend fun reviewProperty(
        @Path("id") propertyId: String,
        @Body body: ReviewPropertyRequest
    ): Response<ApiResponse<ReviewResultDto>>

    // Assistant
    @POST("assistant/sync")
    suspend fun syncAssistant(): Response<ApiResponse<AssistantSyncResultDto>>

    @GET("assistant/health")
    suspend fun assistantHealth(): Response<ApiResponse<AssistantHealthDto>>

    @GET("assistant/faqs")
    suspend fun listFaqs(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<PagedDto<FaqDto>>>

    @POST("assistant/faqs")
    suspend fun createFaq(@Body body: CreateFaqRequest): Response<ApiResponse<FaqDto>>

    @PATCH("assistant/faqs/{faqId}")
    suspend fun updateFaq(
        @Path("faqId") faqId: String,
        @Body body: UpdateFaqRequest
    ): Response<ApiResponse<FaqDto>>

    @DELETE("assistant/faqs/{faqId}")
    suspend fun deleteFaq(@Path("faqId") faqId: String): Response<ApiResponse<IdDto>>
}
