package com.example.sakanak.feature.owner.addproperty

import com.example.sakanak.domain.model.AddPropertyFormState

data class AddPropertyUiState(
    val formState: AddPropertyFormState = AddPropertyFormState(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
    val createdPropertyId: String? = null
)
