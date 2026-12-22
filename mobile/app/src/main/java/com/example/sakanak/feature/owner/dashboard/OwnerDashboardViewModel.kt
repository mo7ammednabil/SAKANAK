package com.example.sakanak.feature.owner.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OwnerDashboardViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerDashboardUiState(isLoading = true))
    val uiState: StateFlow<OwnerDashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    private fun loadDashboardData() {
        viewModelScope.launch {
            combine(
                repository.getDashboardStats(),
                repository.getOwnerProperties(),
                repository.getBookingRequests(),
                repository.getRecentActivities(),
                repository.getOwnerNotifications()
            ) { stats, properties, requests, activities, notifications ->
                val pending = requests.filter { it.status == BookingRequestStatus.PENDING }
                OwnerDashboardUiState(
                    stats = stats,
                    properties = properties,
                    pendingRequests = pending,
                    recentActivities = activities,
                    hasUnreadNotifications = notifications.any { !it.isRead },
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun approveRequest(requestId: String) {
        viewModelScope.launch {
            repository.approveBookingRequest(requestId)
        }
    }

    fun rejectRequest(requestId: String) {
        viewModelScope.launch {
            repository.rejectBookingRequest(requestId)
        }
    }
}
