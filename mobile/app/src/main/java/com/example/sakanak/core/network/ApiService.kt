package com.example.sakanak.core.network

import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.ConfirmOtpRequest
import com.example.sakanak.data.remote.dto.EmailRequest
import com.example.sakanak.data.remote.dto.LoginDataDto
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.ResetPasswordRequest
import com.example.sakanak.data.remote.dto.RootWelcomeResponse
import com.example.sakanak.data.remote.dto.SignupRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST

/**
 * Legacy combined facade kept aligned with the real SAKANAK backend contract.
 * Prefer the modular interfaces in `com.example.sakanak.core.network.api.*` via `NetworkModule`.
 */
interface ApiService {
    @Headers("$NO_AUTH_HEADER: 1")
    @GET("/")
    suspend fun checkHealth(): Response<RootWelcomeResponse>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<ApiResponse<AuthUserDto>>

    @Headers("$NO_AUTH_HEADER: 1")
    @PATCH("auth/confirm_otp")
    suspend fun confirmOtp(@Body request: ConfirmOtpRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/resend_otp")
    suspend fun resendOtp(@Body request: EmailRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/forget_password_send_otp")
    suspend fun forgotPassword(@Body request: EmailRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @PATCH("auth/update_password")
    suspend fun updatePassword(@Body request: ResetPasswordRequest): Response<ApiResponse<Any>>
}
