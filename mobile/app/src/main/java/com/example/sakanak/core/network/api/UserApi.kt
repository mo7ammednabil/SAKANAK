package com.example.sakanak.core.network.api

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.LogoutRequest
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.RoleDto
import com.example.sakanak.data.remote.dto.SwitchRoleRequest
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Streaming

/**
 * Note: `POST user/rotate-token` lives on `RefreshApi` (bare OkHttpClient).
 * `PATCH user/verify/{userId}` lives on `AdminApi`.
 */
interface UserApi {
    @GET("user/profile")
    suspend fun profile(): Response<ApiResponse<ProfileDto>>

    @PATCH("user/profile")
    suspend fun updateProfile(@Body body: UpdateProfileRequest): Response<ApiResponse<ProfileDto>>

    @PATCH("user/switch-role")
    suspend fun switchRole(@Body body: SwitchRoleRequest): Response<ApiResponse<RoleDto>>

    @POST("user/logout")
    suspend fun logout(@Body body: LogoutRequest = LogoutRequest()): Response<ApiResponse<Any>>

    @Multipart
    @PATCH("user/profile-image")
    suspend fun uploadProfileImage(@Part attachment: MultipartBody.Part): Response<ApiResponse<String>>

    @Streaming
    @GET("user/image/{key}")
    suspend fun image(@Path("key", encoded = true) key: String): Response<ResponseBody>
}
