package com.example.sakanak.feature.owner.bookingrequests

import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.OwnerBookingRequest

enum class RequestFilterTab {
    PENDING,
    APPROVED,
    REJECTED
}

data class OwnerRequestsUiState(
    val selectedFilter: RequestFilterTab = RequestFilterTab.PENDING,
    val allRequests: List<OwnerBookingRequest> = emptyList(),
    val filteredRequests: List<OwnerBookingRequest> = emptyList(),
    val hasUnreadNotifications: Boolean = false,
    val isLoading: Boolean = false,
    val actionMessage: String? = null,
    val errorMessage: String? = null,
    val suggestRejectRequestId: String? = null
)
