package com.example.sakanak.feature.owner.editproperty

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.ImageUtils
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditPropertyUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val originalProperty: OwnerProperty? = null,
    val title: String = "",
    val description: String = "",
    val monthlyPriceEgp: String = "",
    val propertyType: String = "Apartment",
    val university: String = "",
    val area: String = "",
    val city: String = "",
    val address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val latitudeText: String = "",
    val longitudeText: String = "",
    val distanceMinutes: Int = 10,
    val genderPolicy: String = "any",
    val bathroomsCount: Int = 1,
    val amenities: List<String> = emptyList(),
    val houseRules: List<String> = emptyList(),
    val quietHoursFrom: String = "22:00",
    val images: List<String> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class EditPropertyViewModel(
    private val repository: OwnerRepository,
    private val propertyId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditPropertyUiState())
    val uiState: StateFlow<EditPropertyUiState> = _uiState.asStateFlow()

    init {
        loadProperty()
    }

    private fun loadProperty() {
        viewModelScope.launch {
            val prop = repository.getPropertyDetails(propertyId).firstOrNull()
            if (prop == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Property not found") }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        originalProperty = prop,
                        title = prop.title,
                        description = prop.description,
                        monthlyPriceEgp = prop.priceEgp.toString(),
                        propertyType = prop.propertyType,
                        university = prop.university,
                        area = prop.area,
                        city = prop.city,
                        address = prop.address,
                        latitude = prop.latitude,
                        longitude = prop.longitude,
                        latitudeText = prop.latitude?.toString().orEmpty(),
                        longitudeText = prop.longitude?.toString().orEmpty(),
                        distanceMinutes = prop.distanceMinutes ?: 10,
                        genderPolicy = prop.genderPolicy,
                        bathroomsCount = prop.bathroomsCount,
                        amenities = prop.amenities,
                        houseRules = prop.houseRules,
                        quietHoursFrom = prop.quietHoursFrom ?: "22:00",
                        images = prop.images
                    )
                }
            }
        }
    }

    fun updateTitle(value: String) {
        if (value.length <= 100) _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun updateDescription(value: String) {
        if (value.length <= 2000) _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun updatePrice(value: String) {
        _uiState.update { it.copy(monthlyPriceEgp = value.filter { c -> c.isDigit() }, errorMessage = null) }
    }

    fun updateUniversity(value: String) {
        _uiState.update { it.copy(university = value, errorMessage = null) }
    }

    fun updateArea(value: String) {
        _uiState.update { it.copy(area = value, errorMessage = null) }
    }

    fun updateCity(value: String) {
        _uiState.update { it.copy(city = value, errorMessage = null) }
    }

    fun updateAddress(value: String) {
        _uiState.update { it.copy(address = value, errorMessage = null) }
    }

    fun updateLatitude(value: String) {
        _uiState.update {
            it.copy(
                latitudeText = value,
                latitude = value.toDoubleOrNull(),
                errorMessage = null
            )
        }
    }

    fun updateLongitude(value: String) {
        _uiState.update {
            it.copy(
                longitudeText = value,
                longitude = value.toDoubleOrNull(),
                errorMessage = null
            )
        }
    }

    fun updateDistanceMinutes(value: String) {
        val parsed = value.filter { it.isDigit() }.toIntOrNull()
        _uiState.update {
            it.copy(
                distanceMinutes = parsed?.coerceIn(0, 120) ?: 0,
                errorMessage = null
            )
        }
    }

    fun updateGenderPolicy(value: String) {
        if (value in listOf("male", "female", "any")) {
            _uiState.update { it.copy(genderPolicy = value, errorMessage = null) }
        }
    }

    fun updateBathroomsCount(value: Int) {
        _uiState.update {
            it.copy(bathroomsCount = value.coerceIn(0, 10), errorMessage = null)
        }
    }

    fun updateQuietHoursFrom(value: String) {
        _uiState.update { it.copy(quietHoursFrom = value, errorMessage = null) }
    }

    fun updatePropertyType(value: String) {
        if (value in listOf("Apartment", "Shared Room")) {
            _uiState.update { it.copy(propertyType = value, errorMessage = null) }
        }
    }

    fun toggleAmenity(amenity: String) {
        _uiState.update { state ->
            val updated = state.amenities.toMutableList()
            if (updated.contains(amenity)) updated.remove(amenity) else updated.add(amenity)
            state.copy(amenities = updated, errorMessage = null)
        }
    }

    fun toggleHouseRule(rule: String) {
        _uiState.update { state ->
            val updated = state.houseRules.toMutableList()
            if (updated.contains(rule)) updated.remove(rule) else updated.add(rule)
            state.copy(houseRules = updated, errorMessage = null)
        }
    }

    fun addImages(uris: List<String>) {
        _uiState.update { state ->
            val updated = (state.images + uris).distinct()
            val accepted = updated.take(10)
            state.copy(
                images = accepted,
                errorMessage = if (updated.size > 10) "A property can have at most 10 photos" else null
            )
        }
    }

    fun removeImage(url: String) {
        _uiState.update { state ->
            state.copy(images = state.images - url, errorMessage = null)
        }
    }

    fun saveChanges(context: Context? = null) {
        val state = _uiState.value
        val original = state.originalProperty ?: return
        val price = state.monthlyPriceEgp.toIntOrNull()
        when {
            state.title.trim().length !in 5..100 -> {
                _uiState.update { it.copy(errorMessage = "Title must be 5–100 characters") }
                return
            }
            price == null || price !in 100..200000 -> {
                _uiState.update { it.copy(errorMessage = "Price must be between 100 and 200,000") }
                return
            }
            state.area.trim().length < 2 || state.city.trim().length < 2 ||
                    state.address.trim().length < 5 -> {
                _uiState.update { it.copy(errorMessage = "Area, city and street address are required") }
                return
            }
            state.latitude == null || state.latitude !in -90.0..90.0 ||
                    state.longitude == null || state.longitude !in -180.0..180.0 -> {
                _uiState.update { it.copy(errorMessage = "Enter valid latitude and longitude") }
                return
            }
            state.distanceMinutes !in 0..120 -> {
                _uiState.update { it.copy(errorMessage = "Minutes to campus must be between 0 and 120") }
                return
            }
            state.bathroomsCount !in 0..10 -> {
                _uiState.update { it.copy(errorMessage = "Bathrooms must be between 0 and 10") }
                return
            }
            state.houseRules.contains("Quiet hours") &&
                    !Regex("^([01]\\d|2[0-3]):[0-5]\\d$").matches(state.quietHoursFrom) -> {
                _uiState.update { it.copy(errorMessage = "Quiet hours must use HH:mm format") }
                return
            }
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            // 1. Delete removed photos from backend
            val deletedImageUrls = original.images.filter { !state.images.contains(it) }
            val deletedKeys = deletedImageUrls.mapNotNull { extractImageKey(it) }.filter { it.isNotBlank() }
            if (deletedKeys.isNotEmpty()) {
                val deleteResult = repository.deletePropertyPhotos(propertyId, deletedKeys)
                if (deleteResult.isFailure) {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = deleteResult.exceptionOrNull()?.message ?: "Failed to delete photos"
                        )
                    }
                    return@launch
                }
            }

            // 2. Upload newly added local photos to backend
            val newLocalUris = state.images.filter { it.startsWith("content://") || it.startsWith("file://") }
            if (newLocalUris.isNotEmpty()) {
                if (context == null) {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = "A context is required to upload photos")
                    }
                    return@launch
                }
                val photoParts = newLocalUris.mapNotNull { uriStr ->
                    try {
                        val uri = Uri.parse(uriStr)
                        ImageUtils.createMultipartBodyPart(context, uri, "attachment")
                    } catch (_: Exception) {
                        null
                    }
                }
                if (photoParts.size != newLocalUris.size) {
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = "One or more photos could not be read")
                    }
                    return@launch
                }
                if (photoParts.isNotEmpty()) {
                    val uploadResult = repository.uploadPropertyPhotos(propertyId, photoParts)
                    if (uploadResult.isFailure) {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                errorMessage = uploadResult.exceptionOrNull()?.message ?: "Failed to upload photos"
                            )
                        }
                        return@launch
                    }
                }
            }

            // 3. Save property details
            val updatedProperty = original.copy(
                title = state.title.trim(),
                description = state.description.trim(),
                priceEgp = price,
                propertyType = state.propertyType,
                university = state.university.trim(),
                area = state.area.trim(),
                city = state.city.trim(),
                address = state.address.trim(),
                latitude = state.latitude,
                longitude = state.longitude,
                distanceMinutes = state.distanceMinutes,
                genderPolicy = state.genderPolicy,
                bathroomsCount = state.bathroomsCount,
                amenities = state.amenities,
                hasAc = state.amenities.any { it.equals("AC", ignoreCase = true) },
                hasWifi = state.amenities.any { it.equals("Wi-Fi", ignoreCase = true) },
                houseRules = state.houseRules,
                quietHoursFrom = state.quietHoursFrom
                    .takeIf { state.houseRules.contains("Quiet hours") },
                images = state.images
            )
            repository.updateProperty(updatedProperty)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSuccess = true,
                            successMessage = "Property updated."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = err.message ?: "Failed to update property")
                    }
                }
        }
    }

    private fun extractImageKey(urlOrKey: String): String? {
        if (urlOrKey.isBlank() || urlOrKey.startsWith("content://") || urlOrKey.startsWith("file://")) {
            return null
        }
        return urlOrKey
            .substringAfter("/user/image/", urlOrKey)
            .removePrefix("/")
    }
}

