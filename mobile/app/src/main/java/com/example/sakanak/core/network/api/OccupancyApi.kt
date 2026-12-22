package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.BedRawDto
import com.example.sakanak.data.remote.dto.OccupancyDto
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Streaming

interface OccupancyApi {
    @GET("occupancy/property/{id}")
    suspend fun board(@Path("id") propertyId: String): Response<ApiResponse<OccupancyDto>>

    @Streaming
    @GET("occupancy/property/{id}/export")
    suspend fun exportCsv(@Path("id") propertyId: String): Response<ResponseBody>

    @PATCH("occupancy/beds/{bedId}/move-in")
    suspend fun moveIn(@Path("bedId") bedId: String): Response<ApiResponse<BedRawDto>>

    @PATCH("occupancy/beds/{bedId}/move-out")
    suspend fun moveOut(@Path("bedId") bedId: String): Response<ApiResponse<BedRawDto>>
}
