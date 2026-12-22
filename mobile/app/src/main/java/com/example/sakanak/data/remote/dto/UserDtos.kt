package com.example.sakanak.data.remote.dto

import com.google.gson.annotations.SerializedName

data class EmergencyContactDto(
    val name: String,
    val relation: String,
    val phone: String
)

/**
 * All fields nullable because shape differs between student/admin and owner.
 */
data class ProfileStatsDto(
    val bookings: Int? = null,
    val saved: Int? = null,
    val properties: Int? = null,
    val responseRate: Int? = null,
    val hostingYears: Int? = null
)

data class ProfileDto(
    @SerializedName("_id") val id: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val role: BackendRole = BackendRole.STUDENT,
    val gender: BackendGender? = null,
    val language: BackendLanguage = BackendLanguage.EN,
    val image: String? = null,
    val university: String? = null,
    val faculty: String? = null,
    val studentId: String? = null,
    val emergencyContact: EmergencyContactDto? = null,
    val isVerified: Boolean = false,
    val createdAt: String? = null,
    val stats: ProfileStatsDto? = null
)

/**
 * Strict schema — at least one non-null field required.
 * Gson omits null fields by default.
 */
data class UpdateProfileRequest(
    val fullName: String? = null,
    val phone: String? = null,
    val gender: BackendGender? = null,
    val language: BackendLanguage? = null,
    val university: String? = null,
    val faculty: String? = null,
    val studentId: String? = null,
    val emergencyContact: EmergencyContactDto? = null
)

data class SwitchRoleRequest(
    val role: BackendRole
)

data class RoleDto(
    val role: BackendRole
)

// Admin-only
data class VerifyUserRequest(
    val verified: Boolean
)

data class VerifyUserResponseDto(
    @SerializedName("_id") val id: String,
    val isVerified: Boolean
)
