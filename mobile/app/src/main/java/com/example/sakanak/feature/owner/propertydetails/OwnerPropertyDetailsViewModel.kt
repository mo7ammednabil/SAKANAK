package com.example.sakanak.feature.owner.propertydetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OwnerPropertyDetailsViewModel(
    private val repository: OwnerRepository,
    private val propertyId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerPropertyDetailsUiState(isLoading = true))
    val uiState: StateFlow<OwnerPropertyDetailsUiState> = _uiState.asStateFlow()

    init {
        loadPropertyDetails()
    }

    private fun loadPropertyDetails() {
        viewModelScope.launch {
            repository.getPropertyDetails(propertyId).collect { prop ->
                _uiState.update {
                    it.copy(
                        property = prop,
                        isLoading = false,
                        errorMessage = if (prop == null) "Property not found" else null
                    )
                }
            }
        }
    }

    fun confirmMoveIn(roomId: String, bedId: String) {
        viewModelScope.launch {
            val result = repository.confirmRentalAgreementAndMoveIn(propertyId, roomId, bedId)
            result.onSuccess {
                _uiState.update { it.copy(actionMessage = "Rental agreement confirmed & move-in saved!") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to confirm move-in") }
            }
        }
    }

    fun confirmMoveOut(roomId: String, bedId: String) {
        viewModelScope.launch {
            val result = repository.confirmMoveOut(propertyId, roomId, bedId)
            result.onSuccess {
                _uiState.update { it.copy(actionMessage = "Move-out confirmed. Bed is now available.") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Failed to confirm move-out") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionMessage = null, errorMessage = null) }
    }
}
