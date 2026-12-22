package com.example.sakanak.feature.student.notifications

import com.example.sakanak.domain.model.NotificationItem
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow("All")
    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init {
        loadNotifications()
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            combine(
                studentRepository.getNotifications(),
                _selectedFilter,
                studentRepository.getNotificationError()
            ) { list, filter, error ->
                val unread = list.count { !it.isRead }
                val filtered = when (filter) {
                    "Unread" -> list.filter { !it.isRead }
                    "Bookings" -> list.filter { it.iconType == "booking_approved" || it.title.contains("Booking", ignoreCase = true) }
                    "Roommates" -> list.filter { it.iconType == "group_invite" || it.title.contains("Roommate", ignoreCase = true) }
                    else -> list
                }
                Triple(filtered, unread, error)
            }.collect { (filtered, unread, error) ->
                _uiState.update {
                    it.copy(
                        notifications = filtered,
                        unreadCount = unread,
                        selectedFilter = _selectedFilter.value,
                        errorMessage = error
                    )
                }
            }
        }
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            val result = studentRepository.markAllNotificationsAsRead()
            result.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            val result = studentRepository.markNotificationAsRead(id)
            result.onFailure { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
        }
    }
}
