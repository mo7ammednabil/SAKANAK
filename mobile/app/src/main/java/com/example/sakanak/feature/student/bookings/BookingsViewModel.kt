package com.example.sakanak.feature.student.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BookingsViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(BookingsUiState())
    val uiState: StateFlow<BookingsUiState> = _uiState.asStateFlow()

    init {
        loadBookings()
    }

    private fun loadBookings() {
        viewModelScope.launch {
            combine(
                studentRepository.getBookings(),
                _selectedTab
            ) { list, tab ->
                val filtered = if (tab == 0) {
                    list.filter { it.status == BookingStatus.PENDING }
                } else {
                    list.filter { it.status != BookingStatus.PENDING }
                }
                filtered to tab
            }.collect { (filtered, tab) ->
                _uiState.update { it.copy(bookings = filtered, selectedTab = tab) }
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }
}
