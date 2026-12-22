package com.example.sakanak.feature.auth.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val userRepository: UserRepository = UserRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null, isSuccess = false) }
    }

    fun sendResetCode() {
        val email = _uiState.value.email.trim()
        if (!EMAIL_REGEX.matches(email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid registered email address") }
            return
        }

        viewModelScope.launch {
            when (val result = userRepository.forgotPassword(email)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isSuccess = true, errorMessage = null) }
                }
                is NetworkResult.Error -> {
                    // Per integration guide: 409 reveals the account exists; show neutral copy instead.
                    if (result.code == 409) {
                        _uiState.update { it.copy(isSuccess = true, errorMessage = null) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSuccess = false,
                                errorMessage = result.message ?: "Failed to send reset code."
                            )
                        }
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isSuccess = false,
                            errorMessage = result.throwable.localizedMessage ?: "Network error. Please try again."
                        )
                    }
                }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    fun resetPassword(otp: String, newPassword: String, onSuccess: () -> Unit) {
        val email = _uiState.value.email.trim()
        if (!EMAIL_REGEX.matches(email)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address") }
            return
        }
        viewModelScope.launch {
            when (val result = userRepository.updatePassword(email, otp.trim(), newPassword)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(isSuccess = true, errorMessage = null) }
                    onSuccess()
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSuccess = false,
                            errorMessage = result.message ?: "Failed to reset password."
                        )
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isSuccess = false,
                            errorMessage = result.throwable.localizedMessage ?: "Network error. Please try again."
                        )
                    }
                }
                is NetworkResult.Loading -> Unit
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
