package com.example.sakanak.feature.owner.properties

import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerPropertyStatus

enum class PropertyFilterTab {
    ALL,
    ACTIVE,
    UNDER_REVIEW
}

data class OwnerPropertiesUiState(
    val selectedFilter: PropertyFilterTab = PropertyFilterTab.ALL,
    val allProperties: List<OwnerProperty> = emptyList(),
    val filteredProperties: List<OwnerProperty> = emptyList(),
    val stats: OwnerDashboardStats = OwnerDashboardStats(),
    val hasUnreadNotifications: Boolean = false,
    val isLoading: Boolean = false
)
