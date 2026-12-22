package com.example.sakanak.feature.owner.tenants

import com.example.sakanak.domain.model.TenantInfo

data class OwnerTenantsUiState(
    val tenants: List<TenantInfo> = emptyList(),
    val hasUnreadNotifications: Boolean = false,
    val isLoading: Boolean = false
)
