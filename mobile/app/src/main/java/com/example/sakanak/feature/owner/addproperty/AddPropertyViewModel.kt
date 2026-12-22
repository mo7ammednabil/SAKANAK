package com.example.sakanak.feature.owner.addproperty

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.ImageUtils
import com.example.sakanak.domain.model.AddPropertyBed
import com.example.sakanak.domain.model.AddPropertyRoom
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class AddPropertyViewModel(
    private val repository: OwnerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPropertyUiState())
    val uiState: StateFlow<AddPropertyUiState> = _uiState.asStateFlow()

    fun updateTitle(title: String) {
        if (title.length <= 100) {
            _uiState.update { it.copy(formState = it.formState.copy(title = title), errorMessage = null) }
        }
    }

    fun updateDescription(description: String) {
        if (description.length <= 2000) {
            _uiState.update { it.copy(formState = it.formState.copy(description = description), errorMessage = null) }
        }
    }

    fun updatePropertyType(type: String) {
        _uiState.update { it.copy(formState = it.formState.copy(propertyType = type), errorMessage = null) }
    }

    fun updatePrice(price: String) {
        val digitsOnly = price.filter { it.isDigit() }
        _uiState.update { it.copy(formState = it.formState.copy(monthlyPriceEgp = digitsOnly), errorMessage = null) }
    }

    fun updateUniversity(university: String) {
        _uiState.update { it.copy(formState = it.formState.copy(universityProximity = university), errorMessage = null) }
    }

    fun updateArea(area: String) {
        _uiState.update { it.copy(formState = it.formState.copy(areaDistrict = area), errorMessage = null) }
    }

    fun updateAddress(address: String) {
        _uiState.update { it.copy(formState = it.formState.copy(address = address), errorMessage = null) }
    }

    fun updateCity(city: String) {
        _uiState.update { it.copy(formState = it.formState.copy(city = city), errorMessage = null) }
    }

    fun updateBedroomsCount(count: Int) {
        val clamped = count.coerceIn(1, 20)
        _uiState.update {
            val adjustedBeds = it.formState.totalBedsCount.coerceAtLeast(clamped)
            it.copy(
                formState = it.formState.copy(bedroomsCount = clamped, totalBedsCount = adjustedBeds),
                errorMessage = null
            )
        }
    }

    fun updateTotalBedsCount(count: Int) {
        val clamped = count.coerceIn(1, 40)
        _uiState.update { it.copy(formState = it.formState.copy(totalBedsCount = clamped), errorMessage = null) }
    }

    fun addRoom(name: String, bedPrices: List<Int>) {
        val trimmedName = name.trim()
        val validPrices = bedPrices.filter { it in 100..200000 }
        if (trimmedName.isBlank() || trimmedName.length > 40 ||
            validPrices.size != bedPrices.size ||
            bedPrices.isEmpty() ||
            bedPrices.size > 6
        ) {
            _uiState.update { it.copy(errorMessage = "Enter a room name and 1–6 valid bed prices") }
            return
        }
        _uiState.update { state ->
            val rooms = state.formState.rooms
            if (rooms.size >= 10) {
                state.copy(errorMessage = "A property can have at most 10 rooms")
            } else if (rooms.sumOf { it.beds.size } + bedPrices.size > 30) {
                state.copy(errorMessage = "A property can have at most 30 beds")
            } else {
                val updatedRooms = rooms + AddPropertyRoom(
                    name = trimmedName,
                    beds = bedPrices.map { AddPropertyBed(it) }
                )
                state.copy(
                    formState = state.formState.copy(
                        rooms = updatedRooms,
                        bedroomsCount = updatedRooms.size,
                        totalBedsCount = updatedRooms.sumOf { it.beds.size }
                    ),
                    errorMessage = null
                )
            }
        }
    }

    fun removeRoom(roomIndex: Int) {
        _uiState.update { state ->
            val updatedRooms = state.formState.rooms.filterIndexed { index, _ -> index != roomIndex }
            state.copy(
                formState = state.formState.copy(
                    rooms = updatedRooms,
                    bedroomsCount = updatedRooms.size,
                    totalBedsCount = updatedRooms.sumOf { it.beds.size }
                ),
                errorMessage = null
            )
        }
    }

    fun addBed(roomIndex: Int, price: Int) {
        if (price !in 100..200000) {
            _uiState.update { it.copy(errorMessage = "Bed price must be between 100 and 200,000") }
            return
        }
        _uiState.update { state ->
            val rooms = state.formState.rooms.toMutableList()
            val room = rooms.getOrNull(roomIndex)
            if (room == null) {
                state.copy(errorMessage = "Room not found")
            } else if (room.beds.size >= 6) {
                state.copy(errorMessage = "A room can have at most 6 beds")
            } else if (rooms.sumOf { it.beds.size } >= 30) {
                state.copy(errorMessage = "A property can have at most 30 beds")
            } else {
                rooms[roomIndex] = room.copy(beds = room.beds + AddPropertyBed(price))
                state.copy(
                    formState = state.formState.copy(
                        rooms = rooms,
                        totalBedsCount = rooms.sumOf { it.beds.size }
                    ),
                    errorMessage = null
                )
            }
        }
    }

    fun removeBed(roomIndex: Int, bedIndex: Int) {
        _uiState.update { state ->
            val rooms = state.formState.rooms.toMutableList()
            val room = rooms.getOrNull(roomIndex)
            if (room == null) {
                state.copy(errorMessage = "Room not found")
            } else {
                val beds = room.beds.filterIndexed { index, _ -> index != bedIndex }
                rooms[roomIndex] = room.copy(beds = beds)
                state.copy(
                    formState = state.formState.copy(
                        rooms = rooms,
                        totalBedsCount = rooms.sumOf { it.beds.size }
                    ),
                    errorMessage = null
                )
            }
        }
    }

    fun updateBathroomsCount(count: Int) {
        val clamped = count.coerceIn(1, 10)
        _uiState.update { it.copy(formState = it.formState.copy(bathroomsCount = clamped), errorMessage = null) }
    }

    fun updateDistanceMinutes(value: String) {
        val parsed = value.filter { it.isDigit() }.toIntOrNull()
        _uiState.update {
            it.copy(
                formState = it.formState.copy(distanceMinutes = parsed?.coerceIn(0, 120) ?: 0),
                errorMessage = null
            )
        }
    }

    fun updateGenderPolicy(policy: String) {
        if (policy in listOf("male", "female", "any")) {
            _uiState.update {
                it.copy(formState = it.formState.copy(genderPolicy = policy), errorMessage = null)
            }
        }
    }

    fun updateQuietHoursFrom(value: String) {
        _uiState.update {
            it.copy(formState = it.formState.copy(quietHoursFrom = value), errorMessage = null)
        }
    }

    fun updateLatitude(value: String) {
        val parsed = value.toDoubleOrNull()
        _uiState.update {
            it.copy(
                formState = it.formState.copy(
                    latitudeText = value,
                    latitude = parsed
                ),
                errorMessage = null
            )
        }
    }

    fun updateLongitude(value: String) {
        val parsed = value.toDoubleOrNull()
        _uiState.update {
            it.copy(
                formState = it.formState.copy(
                    longitudeText = value,
                    longitude = parsed
                ),
                errorMessage = null
            )
        }
    }

    fun toggleAmenity(amenity: String) {
        _uiState.update { state ->
            val current = state.formState.amenities.toMutableList()
            if (current.contains(amenity)) {
                current.remove(amenity)
            } else {
                current.add(amenity)
            }
            state.copy(
                formState = state.formState.copy(
                    amenities = current,
                    hasAc = current.any { it.equals("AC", ignoreCase = true) },
                    hasWifi = current.any { it.equals("Wi-Fi", ignoreCase = true) }
                ),
                errorMessage = null
            )
        }
    }

    fun toggleHouseRule(rule: String) {
        _uiState.update { state ->
            val current = state.formState.houseRules.toMutableList()
            if (current.contains(rule)) {
                current.remove(rule)
            } else {
                current.add(rule)
            }
            state.copy(formState = state.formState.copy(houseRules = current), errorMessage = null)
        }
    }

    fun toggleImageUrl(url: String) {
        _uiState.update { state ->
            val current = state.formState.imageUrls.toMutableList()
            if (current.contains(url)) {
                current.remove(url)
            } else {
                current.add(url)
            }
            state.copy(formState = state.formState.copy(imageUrls = current), errorMessage = null)
        }
    }

    fun updateLiveLocation(latitude: Double, longitude: Double, address: String) {
        _uiState.update { state ->
            state.copy(
                formState = state.formState.copy(
                    latitude = latitude,
                    longitude = longitude,
                    latitudeText = String.format(Locale.US, "%.5f", latitude),
                    longitudeText = String.format(Locale.US, "%.5f", longitude),
                    liveLocationAddress = address
                ),
                errorMessage = null
            )
        }
    }

    fun setLocationServicesEnabled(isEnabled: Boolean) {
        _uiState.update { state ->
            state.copy(
                formState = state.formState.copy(isLocationServicesEnabled = isEnabled)
            )
        }
    }

    fun addUploadedPhotos(urisOrUrls: List<String>) {
        _uiState.update { state ->
            val current = state.formState.imageUrls.toMutableList()
            val remaining = (10 - current.size).coerceAtLeast(0)
            val accepted = urisOrUrls.distinct().take(remaining)
            accepted.forEach { item ->
                if (!current.contains(item)) {
                    current.add(item)
                }
            }
            state.copy(
                formState = state.formState.copy(imageUrls = current),
                errorMessage = if (accepted.size < urisOrUrls.distinct().size) {
                    "A property can have at most 10 photos"
                } else null
            )
        }
    }

    fun nextStep() {
        val currentStep = _uiState.value.formState.currentStep
        val validationError = validateStep(currentStep)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        if (currentStep < TOTAL_STEPS) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(currentStep = currentStep + 1),
                    errorMessage = null
                )
            }
        }
    }

    fun previousStep() {
        val currentStep = _uiState.value.formState.currentStep
        if (currentStep > 1) {
            _uiState.update {
                it.copy(
                    formState = it.formState.copy(currentStep = currentStep - 1),
                    errorMessage = null
                )
            }
        }
    }

    fun goToStep(step: Int) {
        val currentStep = _uiState.value.formState.currentStep
        if (step in 1..TOTAL_STEPS && step <= currentStep) {
            _uiState.update {
                it.copy(formState = it.formState.copy(currentStep = step), errorMessage = null)
            }
        }
    }

    fun submitProperty(context: Context? = null) {
        for (step in 1..TOTAL_STEPS) {
            val error = validateStep(step)
            if (error != null) {
                _uiState.update { it.copy(errorMessage = error) }
                return
            }
        }

        val form = _uiState.value.formState
        if (context != null && form.imageUrls.size < 3) {
            _uiState.update {
                it.copy(errorMessage = "At least 3 property photos are required")
            }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val photoParts = context?.let { ctx ->
                form.imageUrls.mapNotNull { uriStr ->
                    try {
                        val uri = Uri.parse(uriStr)
                        ImageUtils.createMultipartBodyPart(ctx, uri, "attachment")
                    } catch (_: Exception) {
                        null
                    }
                }
            } ?: emptyList()
            if (context != null && photoParts.size != form.imageUrls.size) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = "One or more property photos could not be read"
                    )
                }
                return@launch
            }

            val result = repository.addProperty(form, photoParts)
            result.onSuccess { newId ->
                _uiState.update { it.copy(isSubmitting = false, isSuccess = true, createdPropertyId = newId) }
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false, errorMessage = err.message ?: "Failed to add property") }
            }
        }
    }

    private fun validateStep(step: Int): String? {
        val form = _uiState.value.formState
        return when (step) {
            1 -> {
                val price = form.monthlyPriceEgp.toIntOrNull()
                when {
                    form.title.trim().length < 5 || form.title.trim().length > 100 ->
                        "Title must be 5–100 characters"
                    price == null || price < 100 || price > 200000 ->
                        "Price must be between 100 and 200,000"
                    else -> null
                }
            }
            2 -> {
                val latitude = form.latitude
                val longitude = form.longitude
                when {
                    form.universityProximity.isBlank() -> "Please choose a university"
                    form.areaDistrict.trim().length < 2 -> "Area must be at least 2 characters"
                    form.city.trim().length < 2 -> "City must be at least 2 characters"
                    form.address.trim().length < 5 -> "Street address must be at least 5 characters"
                    latitude == null || latitude !in -90.0..90.0 ->
                        "Enter a valid latitude"
                    longitude == null || longitude !in -180.0..180.0 ->
                        "Enter a valid longitude"
                    form.distanceMinutes !in 0..120 ->
                        "Minutes to campus must be between 0 and 120"
                    form.bathroomsCount !in 0..10 ->
                        "Bathrooms must be between 0 and 10"
                    else -> null
                }
            }
            3 -> when {
                form.rooms.isEmpty() -> "Add at least one room with one bed"
                form.rooms.any { it.name.isBlank() || it.beds.isEmpty() } ->
                    "Every room must have a name and at least one bed"
                form.rooms.any { it.beds.size > 6 } -> "A room can have at most 6 beds"
                form.rooms.sumOf { it.beds.size } > 30 -> "A property can have at most 30 beds"
                form.rooms.any { room -> room.beds.any { it.priceEgp !in 100..200000 } } ->
                    "Bed prices must be between 100 and 200,000"
                else -> null
            }
            4 -> if (form.imageUrls.size < 3) "At least 3 property photos are required" else null
            else -> null
        }
    }

    companion object {
        const val TOTAL_STEPS = 5
    }
}
