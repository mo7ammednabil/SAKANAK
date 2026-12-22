package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.CreateGroupRequest
import com.example.sakanak.data.remote.dto.GroupDto
import com.example.sakanak.data.remote.dto.IdDto
import com.example.sakanak.data.remote.dto.PagedDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommunityApi {
    @GET("community")
    suspend fun list(
        @Query("search") search: String? = null,
        @Query("university") university: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<PagedDto<GroupDto>>>

    @POST("community")
    suspend fun create(@Body body: CreateGroupRequest): Response<ApiResponse<GroupDto>>

    @GET("community/{id}")
    suspend fun get(@Path("id") id: String): Response<ApiResponse<GroupDto>>

    @POST("community/{id}/join")
    suspend fun join(@Path("id") id: String): Response<ApiResponse<GroupDto>>

    @PATCH("community/{id}/requests/{userId}/accept")
    suspend fun accept(
        @Path("id") id: String,
        @Path("userId") userId: String
    ): Response<ApiResponse<GroupDto>>

    @PATCH("community/{id}/requests/{userId}/decline")
    suspend fun decline(
        @Path("id") id: String,
        @Path("userId") userId: String
    ): Response<ApiResponse<GroupDto>>

    @DELETE("community/{id}/membership")
    suspend fun leave(@Path("id") id: String): Response<ApiResponse<GroupDto>>

    @DELETE("community/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<IdDto>>
}
