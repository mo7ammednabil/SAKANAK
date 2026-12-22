package com.example.sakanak.feature.owner.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.common.Constants
import com.example.sakanak.core.common.ImageUtils
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.mapper.BackendMappers.toBackendGenderOrNull
import com.example.sakanak.data.mapper.BackendMappers.toImageUrlOrNull
import com.example.sakanak.data.remote.dto.BackendLanguage
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.repository.OwnerRepository
import com.example.sakanak.domain.repository.UserRepository
import com.example.sakanak.domain.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OwnerProfileViewModel(
    private val repository: OwnerRepository,
    private val userRepository: UserRepository = UserRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OwnerProfileUiState(isLoading = true))
    val uiState: StateFlow<OwnerProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
        loadUserProfile()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            repository.getDashboardStats().collect { stats ->
                _uiState.update { current ->
                    current.copy(
                        stats = stats,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            when (val result = userRepository.getProfile()) {
                is NetworkResult.Success -> applyProfile(result.data)
                is NetworkResult.Error ->
                    Log.e(TAG, "Failed to load profile: ${result.message}")
                is NetworkResult.Exception ->
                    Log.e(TAG, "Failed to load profile", result.throwable)
                NetworkResult.Loading -> Unit
            }
        }
    }

    private fun applyProfile(profile: ProfileDto, avatarUrlOverride: String? = null) {
        _uiState.update { current ->
            current.copy(
                ownerName = profile.fullName,
                email = profile.email,
                phone = profile.phone.orEmpty(),
                gender = profile.gender?.wire.orEmpty(),
                avatarUrl = avatarUrlOverride ?: profile.image.toImageUrlOrNull() ?: current.avatarUrl,
                isVerified = profile.isVerified,
                isLanguageEnglish = profile.language == BackendLanguage.EN
            )
        }
    }

    fun toggleEditSheet(isVisible: Boolean) {
        _uiState.update { it.copy(isEditSheetVisible = isVisible) }
    }

    fun toggleLanguage() {
        _uiState.update { it.copy(isLanguageEnglish = !it.isLanguageEnglish) }
    }

    fun switchRole(onSuccess: (UserRole) -> Unit) {
        viewModelScope.launch {
            when (val result = userRepository.switchRole(UserRole.STUDENT)) {
                is NetworkResult.Success -> onSuccess(result.data)
                is NetworkResult.Error ->
                    Log.e(TAG, "Failed to switch role: ${result.message}")
                is NetworkResult.Exception ->
                    Log.e(TAG, "Failed to switch role", result.throwable)
                NetworkResult.Loading -> Unit
            }
        }
    }

    fun updateProfile(
        context: Context,
        name: String,
        phone: String,
        gender: String,
        avatarUrl: String?
    ) {
        viewModelScope.launch {
            var uploadedAvatarUrl = avatarUrl

            if (!avatarUrl.isNullOrBlank() && (avatarUrl.startsWith("content://") || avatarUrl.startsWith("file://"))) {
                val uri = Uri.parse(avatarUrl)
                val part = ImageUtils.createMultipartBodyPart(context, uri)
                if (part != null) {
                    val uploadResult = userRepository.uploadProfileImage(part)
                    if (uploadResult is NetworkResult.Success) {
                        uploadedAvatarUrl = Constants.buildImageUrl(uploadResult.data)
                    } else if (uploadResult is NetworkResult.Error) {
                        Log.e(TAG, "Failed to upload avatar: ${uploadResult.message}")
                    }
                }
            }

            val finalAvatarUrl = if (!uploadedAvatarUrl.isNullOrBlank()) {
                Constants.buildImageUrl(uploadedAvatarUrl)
            } else {
                _uiState.value.avatarUrl
            }

            val request = UpdateProfileRequest(
                fullName = name.trim().takeIf { it.isNotBlank() },
                phone = phone.trim().takeIf { it.isNotBlank() },
                gender = gender.toBackendGenderOrNull()
            )

            if (request.fullName == null && request.phone == null && request.gender == null) {
                _uiState.update {
                    it.copy(
                        ownerName = name,
                        phone = phone,
                        gender = gender,
                        avatarUrl = finalAvatarUrl,
                        isEditSheetVisible = false
                    )
                }
                return@launch
            }

            when (val result = userRepository.updateProfile(request)) {
                is NetworkResult.Success ->
                    applyProfile(result.data, avatarUrlOverride = finalAvatarUrl)
                is NetworkResult.Error ->
                    Log.e(TAG, "Failed to update profile: ${result.message}")
                is NetworkResult.Exception ->
                    Log.e(TAG, "Failed to update profile", result.throwable)
                NetworkResult.Loading -> Unit
            }
            _uiState.update { it.copy(isEditSheetVisible = false) }
        }
    }

    companion object {
        private const val TAG = "OwnerProfileViewModel"
    }
}
