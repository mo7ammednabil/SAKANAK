package com.example.sakanak.feature.owner.notifications

import com.example.sakanak.domain.model.NotificationItem

data class OwnerNotificationsUiState(
    val notifications: List<NotificationItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
