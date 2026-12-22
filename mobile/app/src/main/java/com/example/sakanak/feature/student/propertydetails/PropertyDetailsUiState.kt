package com.example.sakanak.feature.student.propertydetails

import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.Property

data class PropertyDetailsUiState(
    val property: Property? = null,
    val selectedBed: AvailableBed? = null,
    val isRequestSubmitted: Boolean = false,
    val requestMessage: String? = null,
    val isLoading: Boolean = false
)
