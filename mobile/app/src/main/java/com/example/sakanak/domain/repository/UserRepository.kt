package com.example.sakanak.domain.repository

import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.LoginDataDto
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.model.UserRole
import okhttp3.MultipartBody

interface UserRepository {
    suspend fun getCurrentUser(): User?

    suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        city: String = "",
        role: String,
        gender: String? = null,
        university: String? = null,
        faculty: String? = null,
        district: String? = null,
        password: String
    ): NetworkResult<AuthUserDto>

    suspend fun confirmOtp(email: String, otp: String): NetworkResult<Unit>

    suspend fun resendVerificationEmail(email: String): NetworkResult<Unit>

    suspend fun loginUser(
        emailOrPhone: String,
        password: String,
        fcmToken: String? = null
    ): NetworkResult<LoginDataDto>

    suspend fun forgotPassword(email: String): NetworkResult<Unit>

    suspend fun updatePassword(email: String, otp: String, newPassword: String): NetworkResult<Unit>

    suspend fun getProfile(): NetworkResult<ProfileDto>

    suspend fun updateProfile(request: UpdateProfileRequest): NetworkResult<ProfileDto>

    suspend fun switchRole(role: UserRole): NetworkResult<UserRole>

    suspend fun uploadProfileImage(attachment: MultipartBody.Part): NetworkResult<String>

    suspend fun logout(allDevices: Boolean = false): NetworkResult<Unit>
}
