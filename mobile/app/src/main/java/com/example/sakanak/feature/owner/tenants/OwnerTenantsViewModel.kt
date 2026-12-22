package com.example.sakanak.feature.owner.tenants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import kotlinx.coroutines.flow.combine

class OwnerTenantsViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerTenantsUiState(isLoading = true))
    val uiState: StateFlow<OwnerTenantsUiState> = _uiState.asStateFlow()

    init {
        loadTenants()
    }

    private fun loadTenants() {
        viewModelScope.launch {
            combine(
                repository.getTenants(),
                repository.getOwnerNotifications()
            ) { tenants, notifications ->
                OwnerTenantsUiState(
                    tenants = tenants,
                    hasUnreadNotifications = notifications.any { !it.isRead },
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
