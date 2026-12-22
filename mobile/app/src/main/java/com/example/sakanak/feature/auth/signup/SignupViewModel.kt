package com.example.sakanak.feature.auth.signup

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignupViewModel(
    private val userRepository: UserRepository = UserRepositoryImpl(),
    private val userPreferencesRepository: UserPreferencesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState: StateFlow<SignupUiState> = _uiState.asStateFlow()

    fun nextStep() {
        _uiState.update { it.copy(currentStep = 2, errorMessage = null) }
    }

    fun previousStep() {
        _uiState.update { it.copy(currentStep = 1, errorMessage = null) }
    }

    fun onRoleSelect(role: UserRole) {
        _uiState.update { it.copy(selectedRole = role, errorMessage = null) }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPhoneChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(11)
        _uiState.update { it.copy(phone = filtered, errorMessage = null) }
    }

    fun onCityChange(value: String) {
        _uiState.update { it.copy(city = value, errorMessage = null) }
    }

    fun onUniversityChange(value: String) {
        _uiState.update { it.copy(university = value, errorMessage = null) }
    }

    fun onFacultyChange(value: String) {
        _uiState.update { it.copy(faculty = value, errorMessage = null) }
    }

    fun onDistrictChange(value: String) {
        _uiState.update { it.copy(district = value, errorMessage = null) }
    }

    fun onProfileImageSelected(uri: Uri?) {
        _uiState.update { it.copy(profileImageUri = uri, errorMessage = null) }
    }

    fun onGenderChange(gender: Gender) {
        _uiState.update {
            val nextGender = if (it.gender == gender) null else gender
            it.copy(gender = nextGender, errorMessage = null)
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun signup(onSuccess: (email: String) -> Unit) {
        val state = _uiState.value
        if (state.fullName.trim().length < 3) {
            _uiState.update { it.copy(errorMessage = "Full name must be at least 3 characters") }
            return
        }
        if (!EMAIL_REGEX.matches(state.email.trim())) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address") }
            return
        }
        if (!EGYPT_PHONE_REGEX.matches(state.phone)) {
            _uiState.update { it.copy(errorMessage = "Phone must be 11 digits starting with 010, 011, 012, or 015") }
            return
        }
        if (state.password.length < 8) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 8 characters") }
            return
        }
        if (state.confirmPassword.isNotEmpty() && state.confirmPassword != state.password) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = userRepository.registerUser(
                fullName = state.fullName.trim(),
                email = state.email.trim(),
                phone = state.phone.trim(),
                city = state.city.trim(),
                role = state.selectedRole.name,
                gender = state.gender?.name,
                university = if (state.selectedRole == UserRole.STUDENT) state.university.trim() else null,
                faculty = if (state.selectedRole == UserRole.STUDENT) state.faculty.trim() else null,
                district = if (state.selectedRole == UserRole.PROPERTY_OWNER) state.district.trim() else null,
                password = state.password
            )

            when (result) {
                is NetworkResult.Success -> {
                    userPreferencesRepository?.saveRole(state.selectedRole.name)
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess(state.email.trim())
                }
                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message ?: "Registration failed"
                        )
                    }
                }
                is NetworkResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.throwable.localizedMessage ?: "An unexpected error occurred"
                        )
                    }
                }
                is NetworkResult.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val EGYPT_PHONE_REGEX = Regex("^(?:\\+?20|0)?(1[0125]\\d{8})$")
    }
}
