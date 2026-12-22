package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.BookingRawDto
import com.example.sakanak.data.remote.dto.BookingStateDto
import com.example.sakanak.data.remote.dto.CreateBookingRequest
import com.example.sakanak.data.remote.dto.MyBookingsDto
import com.example.sakanak.data.remote.dto.OwnerRequestsDto
import com.example.sakanak.data.remote.dto.RejectBookingRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

import com.example.sakanak.data.remote.dto.CreateWholePropertyBookingRequest

interface BookingApi {
    @POST("booking")
    suspend fun create(@Body body: CreateBookingRequest): Response<ApiResponse<BookingRawDto>>

    @POST("booking/whole-property")
    suspend fun createWholeProperty(@Body body: CreateWholePropertyBookingRequest): Response<ApiResponse<BookingRawDto>>

    @GET("booking/mine")
    suspend fun mine(
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<MyBookingsDto>>

    @GET("booking/requests")
    suspend fun requests(
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<OwnerRequestsDto>>

    @PATCH("booking/{id}/approve")
    suspend fun approve(@Path("id") id: String): Response<ApiResponse<BookingRawDto>>

    @PATCH("booking/{id}/reject")
    suspend fun reject(
        @Path("id") id: String,
        @Body body: RejectBookingRequest = RejectBookingRequest()
    ): Response<ApiResponse<BookingRawDto>>

    @PATCH("booking/{id}/cancel")
    suspend fun cancel(@Path("id") id: String): Response<ApiResponse<BookingStateDto>>
}
