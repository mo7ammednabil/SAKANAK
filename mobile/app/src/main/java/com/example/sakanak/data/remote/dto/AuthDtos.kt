package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Auth Requests ----------

data class SignupRequest(
    val role: BackendRole,
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String
)

data class ConfirmOtpRequest(
    val email: String,
    val otp: String
)

data class EmailRequest(
    val email: String
)

data class LoginRequest(
    val identifier: String,
    val password: String,
    @SerializedName("FCM") val fcmToken: String? = null
)

data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    val newPassword: String
)

data class LogoutRequest(
    val actions: Int = LogoutAction.THIS_SESSION
)

// ---------- Auth Responses ----------

data class AuthUserDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val email: String,
    val role: BackendRole = BackendRole.STUDENT,
    val image: String? = null
)

data class LoginDataDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: AuthUserDto
)

data class TokenPairDto(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)
