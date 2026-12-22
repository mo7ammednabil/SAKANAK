package com.example.sakanak.feature.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.domain.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SplashViewModel(
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkDestination()
    }

    private fun checkDestination() {
        viewModelScope.launch {
            delay(1500)
            val isCompleted = userPreferencesRepository.isOnboardingCompleted.first()
            val token = NetworkModule.getAccessToken() ?: userPreferencesRepository.authToken.first()
            if (!isCompleted) {
                _uiState.value = SplashUiState.NavigateToOnboarding
            } else if (!token.isNullOrBlank()) {
                val roleName = userPreferencesRepository.savedRole.first()
                val role = UserRole.entries.find { it.name == roleName } ?: UserRole.STUDENT
                _uiState.value = SplashUiState.NavigateToHome(role)
            } else {
                _uiState.value = SplashUiState.NavigateToLogin
            }
        }
    }
}
