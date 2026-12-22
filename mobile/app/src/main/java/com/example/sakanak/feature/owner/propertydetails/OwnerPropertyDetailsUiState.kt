package com.example.sakanak.feature.owner.propertydetails

import com.example.sakanak.domain.model.OwnerProperty

data class OwnerPropertyDetailsUiState(
    val property: OwnerProperty? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
)
