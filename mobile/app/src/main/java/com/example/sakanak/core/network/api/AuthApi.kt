package com.example.sakanak.core.network.api

import com.example.sakanak.core.network.NO_AUTH_HEADER
import com.example.sakanak.data.remote.dto.ApiResponse
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.ConfirmOtpRequest
import com.example.sakanak.data.remote.dto.EmailRequest
import com.example.sakanak.data.remote.dto.LoginDataDto
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.ResetPasswordRequest
import com.example.sakanak.data.remote.dto.SignupRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST

interface AuthApi {
    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/signup")
    suspend fun signup(@Body body: SignupRequest): Response<ApiResponse<AuthUserDto>>

    @Headers("$NO_AUTH_HEADER: 1")
    @PATCH("auth/confirm_otp")
    suspend fun confirmOtp(@Body body: ConfirmOtpRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/resend_otp")
    suspend fun resendOtp(@Body body: EmailRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<LoginDataDto>>

    @Headers("$NO_AUTH_HEADER: 1")
    @POST("auth/forget_password_send_otp")
    suspend fun forgotPassword(@Body body: EmailRequest): Response<ApiResponse<Any>>

    @Headers("$NO_AUTH_HEADER: 1")
    @PATCH("auth/update_password")
    suspend fun updatePassword(@Body body: ResetPasswordRequest): Response<ApiResponse<Any>>
}
