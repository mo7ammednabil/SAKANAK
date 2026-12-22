package com.example.sakanak.feature.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.mapper.BackendMappers.toDomainRole
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userRepository: UserRepository = UserRepositoryImpl(),
    private val userPreferencesRepository: UserPreferencesRepository? = null,
    private val fcmTokenProvider: (suspend () -> String?)? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailOrPhoneChange(value: String) {
        _uiState.update { it.copy(emailOrPhone = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun login(
        onSuccess: (UserRole) -> Unit,
        onUnverifiedEmail: ((email: String) -> Unit)? = null
    ) {
        val state = _uiState.value
        val input = state.emailOrPhone.trim()
        if (input.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your email or phone") }
            return
        }
        val isEmail = input.contains("@")
        if (isEmail && !EMAIL_REGEX.matches(input)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address") }
            return
        }
        if (!isEmail && !EGYPT_PHONE_REGEX.matches(input)) {
            _uiState.update { it.copy(errorMessage = "Enter a valid email or 11-digit Egyptian phone (010/011/012/015)") }
            return
        }
        if (state.password.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Please enter your password") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val fcmToken = runCatching { fcmTokenProvider?.invoke() }.getOrNull()
            when (val result = userRepository.loginUser(input, state.password, fcmToken)) {
                is NetworkResult.Success -> {
                    val loginData = result.data
                    val resolvedRole = loginData.user.role.toDomainRole()
                    userPreferencesRepository?.saveRole(resolvedRole.name)
                    userPreferencesRepository?.saveAuthToken(loginData.accessToken)
                    NetworkModule.saveTokens(loginData.accessToken, loginData.refreshToken)
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(resolvedRole)
                }
                is NetworkResult.Error -> {
                    // Backend returns HTTP 403 "please confirm your email first" when email is unconfirmed.
                    if (result.code == 403 && isEmail) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.message ?: "Please confirm your email first."
                            )
                        }
                        onUnverifiedEmail?.invoke(input)
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = result.message ?: "Login failed. Invalid email/phone or password."
                            )
                        }
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.throwable.localizedMessage ?: "Login failed due to a network error."
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val EGYPT_PHONE_REGEX = Regex("^(?:\\+?20|0)?(1[0125]\\d{8})$")
    }
}
