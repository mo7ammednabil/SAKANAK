package com.example.sakanak.feature.auth.signup

import android.net.Uri
import com.example.sakanak.domain.model.UserRole

enum class Gender {
    MALE,
    FEMALE
}

data class SignupUiState(
    val currentStep: Int = 1,
    val selectedRole: UserRole = UserRole.STUDENT,
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val university: String = "",
    val faculty: String = "",
    val district: String = "",
    val profileImageUri: Uri? = null,
    val gender: Gender? = null,
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
