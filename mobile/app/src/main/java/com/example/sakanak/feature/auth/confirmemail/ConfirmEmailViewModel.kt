package com.example.sakanak.feature.auth.confirmemail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConfirmEmailViewModel(
    val initialEmail: String = "",
    private val userRepository: UserRepository = UserRepositoryImpl(),
    private val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConfirmEmailUiState(email = initialEmail))
    val uiState: StateFlow<ConfirmEmailUiState> = _uiState.asStateFlow()

    private var cooldownJob: Job? = null

    fun setEmail(email: String) {
        if (email.isNotBlank() && _uiState.value.email != email) {
            _uiState.update { it.copy(email = email) }
        }
    }

    fun confirmOtp(otp: String, onVerificationSuccess: (UserRole) -> Unit) {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email address is missing") }
            return
        }
        if (otp.trim().length != 6 || !otp.trim().all { it.isDigit() }) {
            _uiState.update { it.copy(errorMessage = "Enter the 6-digit OTP code from your email") }
            return
        }

        _uiState.update { it.copy(isCheckingVerification = true, errorMessage = null, resendSuccessMessage = null) }

        viewModelScope.launch {
            when (val result = userRepository.confirmOtp(email, otp.trim())) {
                is NetworkResult.Success -> {
                    val savedRole = userPreferencesRepository?.savedRole?.firstOrNull()
                    val resolvedRole = UserRole.fromString(savedRole)
                    _uiState.update { it.copy(isCheckingVerification = false, isVerified = true) }
                    onVerificationSuccess(resolvedRole)
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorMessage = result.message ?: "OTP is wrong or expired."
                        )
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isCheckingVerification = false,
                            errorMessage = result.throwable.localizedMessage ?: "An error occurred while confirming OTP."
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isCheckingVerification = true) }
                }
            }
        }
    }

    /**
     * Kept for backward compatibility with ConfirmEmailScreen button signature.
     * Note: The backend uses 6-digit OTP (`PATCH /auth/confirm_otp`); wire an OTP input field
     * and call `confirmOtp(otp, onVerificationSuccess)`.
     */
    fun checkEmailVerification(onVerificationSuccess: (UserRole) -> Unit) {
        _uiState.update {
            it.copy(
                errorMessage = "Please enter the 6-digit OTP sent to your email to confirm your account."
            )
        }
    }

    fun resendVerificationEmail() {
        val email = _uiState.value.email
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Email address is missing") }
            return
        }
        if (_uiState.value.cooldownSeconds > 0) return

        _uiState.update { it.copy(isResendingEmail = true, errorMessage = null, resendSuccessMessage = null) }

        viewModelScope.launch {
            when (val result = userRepository.resendVerificationEmail(email)) {
                is NetworkResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            resendSuccessMessage = "OTP sent! Check your inbox."
                        )
                    }
                    startCooldownTimer()
                }
                is NetworkResult.Error -> {
                    val secondsFromHint = result.message?.let { msg ->
                        Regex("after (\\d+) seconds").find(msg)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    }
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            errorMessage = result.message ?: "Failed to resend OTP."
                        )
                    }
                    if (result.code == 409 && secondsFromHint != null && secondsFromHint > 0) {
                        startCooldownTimer(secondsFromHint)
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isResendingEmail = false,
                            errorMessage = result.throwable.localizedMessage ?: "An error occurred while resending OTP."
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isResendingEmail = true) }
                }
            }
        }
    }

    private fun startCooldownTimer(seconds: Int = 60) {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (i in seconds downTo 1) {
                _uiState.update { it.copy(cooldownSeconds = i) }
                delay(1000L)
            }
            _uiState.update { it.copy(cooldownSeconds = 0) }
        }
    }

    override fun onCleared() {
        cooldownJob?.cancel()
    }
}
