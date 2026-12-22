package com.example.sakanak.feature.student.bookings

import com.example.sakanak.domain.model.Booking

data class BookingsUiState(
    val bookings: List<Booking> = emptyList(),
    val selectedTab: Int = 1, // 0 = New Request, 1 = My Bookings
    val isLoading: Boolean = false
)
