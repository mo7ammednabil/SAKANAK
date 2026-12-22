package com.example.sakanak.feature.splash

import com.example.sakanak.domain.model.UserRole

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object NavigateToOnboarding : SplashUiState
    data object NavigateToLogin : SplashUiState
    data class NavigateToHome(val role: UserRole) : SplashUiState
}
