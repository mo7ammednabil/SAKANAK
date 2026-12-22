package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.AssistantSearchDto
import com.example.sakanak.data.remote.dto.AssistantSearchRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Admin assistant endpoints (`sync`, `health`, `faqs` CRUD) live on `AdminApi`.
 */
interface AssistantApi {
    @POST("assistant/search")
    suspend fun search(@Body body: AssistantSearchRequest): Response<ApiResponse<AssistantSearchDto>>
}
