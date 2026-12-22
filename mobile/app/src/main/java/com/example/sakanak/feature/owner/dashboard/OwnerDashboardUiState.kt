package com.example.sakanak.feature.owner.dashboard

import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty

data class OwnerDashboardUiState(
    val stats: OwnerDashboardStats = OwnerDashboardStats(),
    val properties: List<OwnerProperty> = emptyList(),
    val pendingRequests: List<OwnerBookingRequest> = emptyList(),
    val recentActivities: List<OwnerActivityItem> = emptyList(),
    val hasUnreadNotifications: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
