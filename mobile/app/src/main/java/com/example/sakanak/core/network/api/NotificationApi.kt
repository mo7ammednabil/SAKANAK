package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.NotificationDto
import com.example.sakanak.data.remote.dto.NotificationPageDto
import com.example.sakanak.data.remote.dto.UnreadCountDto
import com.example.sakanak.data.remote.dto.UpdatedCountDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApi {
    @GET("notification")
    suspend fun list(
        @Query("filter") filter: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<NotificationPageDto>>

    @GET("notification/unread-count")
    suspend fun unreadCount(): Response<ApiResponse<UnreadCountDto>>

    @PATCH("notification/read-all")
    suspend fun readAll(): Response<ApiResponse<UpdatedCountDto>>

    @PATCH("notification/{id}/read")
    suspend fun markRead(@Path("id") id: String): Response<ApiResponse<NotificationDto>>
}
