package com.example.sakanak.feature.owner.bookingrequests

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

class OwnerRequestsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(RequestFilterTab.PENDING)
    private val _uiState = MutableStateFlow(OwnerRequestsUiState(isLoading = true))
    val uiState: StateFlow<OwnerRequestsUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    private fun loadRequests() {
        viewModelScope.launch {
            combine(
                repository.getBookingRequests(),
                repository.getOwnerNotifications(),
                _selectedFilter
            ) { requests, notifications, filter ->
                val filtered = when (filter) {
                    RequestFilterTab.PENDING -> requests.filter { it.status == BookingRequestStatus.PENDING }
                    RequestFilterTab.APPROVED -> requests.filter { it.status == BookingRequestStatus.APPROVED }
                    RequestFilterTab.REJECTED -> requests.filter { it.status == BookingRequestStatus.REJECTED }
                }
                val unread = notifications.any { !it.isRead }
                Triple(requests, filtered, unread)
            }.collect { (requests, filtered, unread) ->
                _uiState.update { current ->
                    current.copy(
                        allRequests = requests,
                        filteredRequests = filtered,
                        hasUnreadNotifications = unread,
                        selectedFilter = _selectedFilter.value,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun setFilter(filter: RequestFilterTab) {
        _selectedFilter.value = filter
    }

    fun approveRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.approveBookingRequest(requestId)
            res.onSuccess {
                _uiState.update { it.copy(actionMessage = "Request approved! Contact info unlocked.", suggestRejectRequestId = null, errorMessage = null) }
            }.onFailure { err ->
                val msg = err.message.orEmpty()
                if (msg.contains("changed", ignoreCase = true) || msg.contains("rooms or beds", ignoreCase = true)) {
                    _uiState.update {
                        it.copy(
                            suggestRejectRequestId = requestId,
                            errorMessage = "The rooms or beds of the property changed after this request. Please reject it so the student can request again."
                        )
                    }
                } else {
                    _uiState.update { it.copy(errorMessage = msg.ifBlank { "Failed to approve request" }, suggestRejectRequestId = null) }
                }
            }
        }
    }

    fun dismissRejectPrompt() {
        _uiState.update { it.copy(suggestRejectRequestId = null) }
    }

    fun rejectRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.rejectBookingRequest(requestId)
            res.onSuccess {
                _uiState.update { it.copy(actionMessage = "Request rejected.", suggestRejectRequestId = null, errorMessage = null) }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to reject request") }
            }
        }
    }
}
