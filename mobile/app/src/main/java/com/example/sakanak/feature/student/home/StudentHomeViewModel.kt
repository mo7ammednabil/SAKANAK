package com.example.sakanak.feature.student.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentHomeViewModel(
    private val studentRepository: StudentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentHomeUiState())
    val uiState: StateFlow<StudentHomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            combine(
                studentRepository.getStudentProfile(),
                studentRepository.getRecommendedProperties(),
                studentRepository.getRecentlyAddedProperties(),
                studentRepository.getNotifications()
            ) { profile, recommended, recentlyAdded, notifications ->
                StudentHomeUiState(
                    profile = profile,
                    recommendedProperties = recommended,
                    recentlyAddedProperties = recentlyAdded,
                    searchQuery = _uiState.value.searchQuery,
                    hasUnreadNotifications = notifications.any { !it.isRead }
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavorite(propertyId: String) {
        _uiState.update { state ->
            state.copy(
                recommendedProperties = state.recommendedProperties.map {
                    if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it
                },
                recentlyAddedProperties = state.recentlyAddedProperties.map {
                    if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it
                }
            )
        }
        viewModelScope.launch {
            studentRepository.toggleFavorite(propertyId)
        }
    }
}
