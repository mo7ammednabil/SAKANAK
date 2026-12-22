package com.example.sakanak.feature.owner.profile

import com.example.sakanak.domain.model.OwnerDashboardStats

data class OwnerProfileUiState(
    val ownerName: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val district: String = "",
    val gender: String = "",
    val roleTitle: String = "Property Owner",
    val isVerified: Boolean = false,
    val avatarUrl: String? = null,
    val stats: OwnerDashboardStats = OwnerDashboardStats(),
    val isEditSheetVisible: Boolean = false,
    val isLanguageEnglish: Boolean = true,
    val isLoading: Boolean = false
)
