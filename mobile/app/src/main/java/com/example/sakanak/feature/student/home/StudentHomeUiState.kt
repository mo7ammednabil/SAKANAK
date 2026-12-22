package com.example.sakanak.feature.student.home

import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.StudentProfile

data class StudentHomeUiState(
    val profile: StudentProfile = StudentProfile(),
    val recommendedProperties: List<Property> = emptyList(),
    val recentlyAddedProperties: List<Property> = emptyList(),
    val searchQuery: String = "",
    val hasUnreadNotifications: Boolean = false,
    val isLoading: Boolean = false
)
