package com.example.sakanak.feature.student.propertydetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

class PropertyDetailsViewModel(
    private val studentRepository: StudentRepository,
    private val propertyId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(PropertyDetailsUiState())
    val uiState: StateFlow<PropertyDetailsUiState> = _uiState.asStateFlow()

    init {
        loadPropertyDetails()
    }

    private fun loadPropertyDetails() {
        viewModelScope.launch {
            studentRepository.getPropertyById(propertyId).collect { prop ->
                _uiState.update { current ->
                    val preservedBed = current.selectedBed?.let { sel ->
                        prop?.availableBeds?.find { it.id == sel.id && !it.isOccupied }
                    } ?: prop?.availableBeds?.firstOrNull { bed -> !bed.isOccupied }
                    current.copy(
                        property = prop,
                        selectedBed = preservedBed
                    )
                }
            }
        }
    }

    fun selectBed(bed: AvailableBed) {
        if (!bed.isOccupied) {
            _uiState.update { it.copy(selectedBed = bed) }
        }
    }

    fun toggleFavorite() {
        val currentProp = _uiState.value.property ?: return
        val newFav = !currentProp.isFavorite
        _uiState.update { current ->
            current.copy(property = currentProp.copy(isFavorite = newFav))
        }
        viewModelScope.launch {
            studentRepository.toggleFavorite(currentProp.id)
        }
    }

    fun sendWholePropertyBookingRequest() {
        val currentProp = _uiState.value.property ?: return
        val wholeProp = currentProp.wholeProperty ?: return
        if (!wholeProp.canBook) {
            _uiState.update {
                it.copy(requestMessage = "Whole property booking is not available.")
            }
            return
        }
        viewModelScope.launch {
            val result = studentRepository.submitWholePropertyBookingRequest(
                propertyId = currentProp.id,
                moveInDate = LocalDate.now().plusDays(1).toString(),
                durationMonths = 6
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isRequestSubmitted = true,
                        requestMessage = "Whole property booking request sent to the owner!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRequestSubmitted = false,
                        requestMessage = err.message ?: "Unable to submit whole property request."
                    )
                }
            }
        }
    }

    fun sendBookingRequest() {
        val currentProp = _uiState.value.property ?: return
        val selectedBed = _uiState.value.selectedBed ?: run {
            _uiState.update {
                it.copy(requestMessage = "Please select an available bed first.")
            }
            return
        }
        viewModelScope.launch {
            val result = studentRepository.submitBookingRequest(
                propertyId = currentProp.id,
                bedId = selectedBed.id,
                moveInDate = LocalDate.now().plusDays(1).toString(),
                durationMonths = 9
            )
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isRequestSubmitted = true,
                        requestMessage = "Booking request submitted! Owner approval is required to confirm."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRequestSubmitted = false,
                        requestMessage = err.message ?: "Unable to submit booking request."
                    )
                }
            }
        }
    }
}
