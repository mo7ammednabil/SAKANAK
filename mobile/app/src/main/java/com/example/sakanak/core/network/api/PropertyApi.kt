package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.AddBedRequest
import com.example.sakanak.data.remote.dto.AddRoomRequest
import com.example.sakanak.data.remote.dto.AddRoomResultDto
import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.BedRawDto
import com.example.sakanak.data.remote.dto.CreatePropertyRequest
import com.example.sakanak.data.remote.dto.DashboardDto
import com.example.sakanak.data.remote.dto.DeletePhotosRequest
import com.example.sakanak.data.remote.dto.MineDto
import com.example.sakanak.data.remote.dto.PagedDto
import com.example.sakanak.data.remote.dto.PropertyCardDto
import com.example.sakanak.data.remote.dto.PropertyDetailsDto
import com.example.sakanak.data.remote.dto.PropertyRawDto
import com.example.sakanak.data.remote.dto.UpdateBedRequest
import com.example.sakanak.data.remote.dto.UpdatePropertyRequest
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Admin endpoints `GET property/review-queue` and `PATCH property/{id}/review` live on `AdminApi`.
 */
interface PropertyApi {
    // Student
    @GET("property/explore")
    suspend fun explore(
        @Query("search") search: String? = null,
        @Query("areas") areas: String? = null,         // CSV, max 10
        @Query("university") university: String? = null,
        @Query("minPrice") minPrice: Int? = null,
        @Query("maxPrice") maxPrice: Int? = null,
        @Query("bedrooms") bedrooms: Int? = null,
        @Query("capacity") capacity: Int? = null,
        @Query("type") type: String? = null,           // apartment | sharedRoom
        @Query("amenities") amenities: String? = null, // CSV of AmenityDto wire values
        @Query("sort") sort: String? = null,           // recommended | priceAsc | priceDesc | newest
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<PagedDto<PropertyCardDto>>>

    @GET("property/recommended")
    suspend fun recommended(@Query("limit") limit: Int? = null): Response<ApiResponse<List<PropertyCardDto>>>

    @GET("property/recent")
    suspend fun recent(@Query("limit") limit: Int? = null): Response<ApiResponse<List<PropertyCardDto>>>

    @GET("property/{id}")
    suspend fun details(@Path("id") id: String): Response<ApiResponse<PropertyDetailsDto>>

    // Owner
    @GET("property/mine")
    suspend fun mine(
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<ApiResponse<MineDto>>

    @GET("property/dashboard")
    suspend fun dashboard(): Response<ApiResponse<DashboardDto>>

    @POST("property")
    suspend fun create(@Body body: CreatePropertyRequest): Response<ApiResponse<PropertyRawDto>>

    @PATCH("property/{id}")
    suspend fun update(
        @Path("id") id: String,
        @Body body: UpdatePropertyRequest
    ): Response<ApiResponse<PropertyRawDto>>

    @DELETE("property/{id}")
    suspend fun delete(@Path("id") id: String): Response<ApiResponse<Any>>

    @PATCH("property/{id}/submit")
    suspend fun submit(@Path("id") id: String): Response<ApiResponse<PropertyRawDto>>

    @POST("property/{id}/rooms")
    suspend fun addRoom(
        @Path("id") id: String,
        @Body body: AddRoomRequest
    ): Response<ApiResponse<AddRoomResultDto>>

    @DELETE("property/{id}/rooms/{roomId}")
    suspend fun deleteRoom(
        @Path("id") id: String,
        @Path("roomId") roomId: String
    ): Response<ApiResponse<Any>>

    @POST("property/{id}/rooms/{roomId}/beds")
    suspend fun addBed(
        @Path("id") id: String,
        @Path("roomId") roomId: String,
        @Body body: AddBedRequest
    ): Response<ApiResponse<BedRawDto>>

    @PATCH("property/{id}/beds/{bedId}")
    suspend fun updateBed(
        @Path("id") id: String,
        @Path("bedId") bedId: String,
        @Body body: UpdateBedRequest
    ): Response<ApiResponse<BedRawDto>>

    @DELETE("property/{id}/beds/{bedId}")
    suspend fun deleteBed(
        @Path("id") id: String,
        @Path("bedId") bedId: String
    ): Response<ApiResponse<Any>>

    /** Part name MUST be `attachment` (repeat for each file, max 10 total per property). */
    @Multipart
    @POST("property/{id}/photos")
    suspend fun uploadPhotos(
        @Path("id") id: String,
        @Part photos: List<MultipartBody.Part>
    ): Response<ApiResponse<List<String>>>

    /** DELETE with a JSON body requires `@HTTP(hasBody = true)`. */
    @HTTP(method = "DELETE", path = "property/{id}/photos", hasBody = true)
    suspend fun deletePhotos(
        @Path("id") id: String,
        @Body body: DeletePhotosRequest
    ): Response<ApiResponse<List<String>>>
}
