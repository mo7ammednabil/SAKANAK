package com.example.sakanak.feature.auth.confirmemail

data class ConfirmEmailUiState(
    val email: String = "",
    val isCheckingVerification: Boolean = false,
    val isResendingEmail: Boolean = false,
    val isVerified: Boolean = false,
    val cooldownSeconds: Int = 0,
    val resendSuccessMessage: String? = null,
    val errorMessage: String? = null
)
