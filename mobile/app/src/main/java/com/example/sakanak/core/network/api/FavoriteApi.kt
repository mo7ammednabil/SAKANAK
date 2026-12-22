package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.FavoriteStateDto
import com.example.sakanak.data.remote.dto.PagedDto
import com.example.sakanak.data.remote.dto.PropertyCardDto
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FavoriteApi {
    @GET("favorite")
    suspend fun list(
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<PagedDto<PropertyCardDto>>>

    @POST("favorite/{id}")
    suspend fun add(@Path("id") propertyId: String): Response<ApiResponse<FavoriteStateDto>>

    @DELETE("favorite/{id}")
    suspend fun remove(@Path("id") propertyId: String): Response<ApiResponse<FavoriteStateDto>>
}
