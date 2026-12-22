package com.example.sakanak.feature.owner.properties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.OwnerPropertyStatus
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class OwnerPropertiesViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow(PropertyFilterTab.ALL)
    private val _uiState = MutableStateFlow(OwnerPropertiesUiState(isLoading = true))
    val uiState: StateFlow<OwnerPropertiesUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                repository.getOwnerProperties(),
                repository.getDashboardStats(),
                repository.getOwnerNotifications(),
                _selectedFilter
            ) { properties, stats, notifications, filter ->
                val filtered = when (filter) {
                    PropertyFilterTab.ALL -> properties
                    PropertyFilterTab.ACTIVE -> properties.filter { it.status == OwnerPropertyStatus.ACTIVE }
                    PropertyFilterTab.UNDER_REVIEW -> properties.filter { it.status == OwnerPropertyStatus.UNDER_REVIEW }
                }
                OwnerPropertiesUiState(
                    selectedFilter = filter,
                    allProperties = properties,
                    filteredProperties = filtered,
                    stats = stats,
                    hasUnreadNotifications = notifications.any { !it.isRead },
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun setFilter(filter: PropertyFilterTab) {
        _selectedFilter.value = filter
    }
}
