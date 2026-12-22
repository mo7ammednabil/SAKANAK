package com.example.sakanak.feature.student.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.Constants
import com.example.sakanak.core.common.ImageUtils
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.StudentRepository
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val studentRepository: StudentRepository,
    private val userPreferencesRepository: UserPreferencesRepository? = null,
    private val userRepository: UserRepository = UserRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            combine(
                studentRepository.getStudentProfile(),
                studentRepository.getSavedFavorites(),
                studentRepository.getBookings()
            ) { profileData, favorites, bookings ->
                profileData.copy(
                    savedCount = favorites.size,
                    activeLeasesCount = bookings.count { it.status == BookingStatus.APPROVED }
                )
            }.collect { updatedProfile ->
                _uiState.update { it.copy(profile = updatedProfile) }
            }
        }
    }

    fun toggleEditSheet(isVisible: Boolean) {
        _uiState.update { it.copy(isEditSheetVisible = isVisible) }
    }

    fun updateProfile(
        context: Context,
        name: String,
        phone: String,
        gender: String,
        university: String,
        faculty: String,
        avatarUrl: String?
    ) {
        viewModelScope.launch {
            var uploadedAvatarUrl = avatarUrl

            if (!avatarUrl.isNullOrBlank() && (avatarUrl.startsWith("content://") || avatarUrl.startsWith("file://"))) {
                val uri = Uri.parse(avatarUrl)
                val part = ImageUtils.createMultipartBodyPart(context, uri)
                if (part != null) {
                    val uploadResult = studentRepository.uploadProfileImage(part)
                    uploadResult.onSuccess { key ->
                        uploadedAvatarUrl = Constants.buildImageUrl(key)
                    }.onFailure { err ->
                        Log.e("ProfileViewModel", "Failed to upload profile image: ${err.message}")
                    }
                }
            }

            val finalAvatarUrl = if (!uploadedAvatarUrl.isNullOrBlank()) {
                Constants.buildImageUrl(uploadedAvatarUrl)
            } else {
                uiState.value.profile.avatarUrl
            }

            val updated = uiState.value.profile.copy(
                name = name,
                phone = phone,
                gender = gender,
                university = university,
                faculty = faculty,
                avatarUrl = finalAvatarUrl
            )
            studentRepository.updateStudentProfile(updated)
            _uiState.update { it.copy(profile = updated, isEditSheetVisible = false) }
        }
    }

    fun toggleLanguage() {
        val newIsEnglish = !_uiState.value.profile.isLanguageEnglish
        _uiState.update { currentState ->
            val updated = currentState.profile.copy(isLanguageEnglish = newIsEnglish)
            currentState.copy(profile = updated)
        }
        viewModelScope.launch {
            userPreferencesRepository?.saveLanguage(!newIsEnglish)
        }
    }

    fun switchRole(onSuccess: (UserRole) -> Unit) {
        _uiState.update {
            it.copy(noticeMessage = "Switching to Property Owner mode...")
        }
        viewModelScope.launch {
            when (val result = userRepository.switchRole(UserRole.PROPERTY_OWNER)) {
                is NetworkResult.Success -> {
                    userPreferencesRepository?.saveRole(result.data.name)
                    _uiState.update { it.copy(noticeMessage = null) }
                    onSuccess(result.data)
                }
                is NetworkResult.Error ->
                    _uiState.update {
                        it.copy(noticeMessage = result.message ?: "Unable to switch role")
                    }
                is NetworkResult.Exception ->
                    _uiState.update {
                        it.copy(noticeMessage = result.throwable.message ?: "Unable to switch role")
                    }
                NetworkResult.Loading -> Unit
            }
        }
    }

    fun clearNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }
}
