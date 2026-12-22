package com.example.sakanak.data.repository

import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.network.NetworkResult
import com.example.sakanak.core.network.Outcome
import com.example.sakanak.core.network.SessionManager
import com.example.sakanak.core.network.toNetworkResult
import com.example.sakanak.data.mapper.BackendMappers.toBackendRole
import com.example.sakanak.data.mapper.BackendMappers.toDomainRole
import com.example.sakanak.data.mapper.BackendMappers.toDomainUser
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.ConfirmOtpRequest
import com.example.sakanak.data.remote.dto.EmailRequest
import com.example.sakanak.data.remote.dto.LoginDataDto
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.LogoutAction
import com.example.sakanak.data.remote.dto.LogoutRequest
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.ResetPasswordRequest
import com.example.sakanak.data.remote.dto.SignupRequest
import com.example.sakanak.data.remote.dto.SwitchRoleRequest
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.model.UserRole
import com.example.sakanak.domain.repository.UserRepository
import okhttp3.MultipartBody

class UserRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = NetworkModule.remoteDataSource
) : UserRepository {

    private var cachedUser: User? = null

    override suspend fun getCurrentUser(): User? {
        cachedUser?.let { return it }
        val remote = remoteDataSource ?: return null
        if (!NetworkModule.getAccessToken().isNullOrBlank()) {
            val outcome = remote.getProfile()
            if (outcome is Outcome.Ok) {
                return outcome.value.toDomainUser().also { cachedUser = it }
            }
        }
        return null
    }

    override suspend fun registerUser(
        fullName: String,
        email: String,
        phone: String,
        city: String,
        role: String,
        gender: String?,
        university: String?,
        faculty: String?,
        district: String?,
        password: String
    ): NetworkResult<AuthUserDto> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val parsedRole = UserRole.fromString(role)
        val backendRole = parsedRole.toBackendRole()

        return remote.signup(
            SignupRequest(
                role = backendRole,
                fullName = fullName.trim(),
                email = email.trim().lowercase(),
                phone = phone.trim(),
                password = password
            )
        ).toNetworkResult()
    }

    override suspend fun confirmOtp(email: String, otp: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        return remote.confirmOtp(ConfirmOtpRequest(email = email.trim().lowercase(), otp = otp.trim()))
            .toNetworkResult()
    }

    override suspend fun resendVerificationEmail(email: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        return remote.resendOtp(EmailRequest(email = email.trim().lowercase()))
            .toNetworkResult()
    }

    override suspend fun loginUser(
        emailOrPhone: String,
        password: String,
        fcmToken: String?
    ): NetworkResult<LoginDataDto> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val outcome = remote.login(
            LoginRequest(
                identifier = emailOrPhone.trim(),
                password = password,
                fcmToken = fcmToken
            )
        )
        if (outcome is Outcome.Ok) {
            NetworkModule.saveTokens(outcome.value.accessToken, outcome.value.refreshToken)
            cachedUser = outcome.value.user.toDomainUser()
        }
        return outcome.toNetworkResult()
    }

    override suspend fun forgotPassword(email: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        return remote.forgotPassword(EmailRequest(email = email.trim().lowercase()))
            .toNetworkResult()
    }

    override suspend fun updatePassword(email: String, otp: String, newPassword: String): NetworkResult<Unit> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val outcome = remote.updatePassword(
            ResetPasswordRequest(
                email = email.trim().lowercase(),
                otp = otp.trim(),
                newPassword = newPassword
            )
        )
        if (outcome is Outcome.Ok) {
            NetworkModule.clearTokens()
            cachedUser = null
        }
        return outcome.toNetworkResult()
    }

    override suspend fun getProfile(): NetworkResult<ProfileDto> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val outcome = remote.getProfile()
        if (outcome is Outcome.Ok) {
            cachedUser = outcome.value.toDomainUser()
        }
        return outcome.toNetworkResult()
    }

    override suspend fun updateProfile(request: UpdateProfileRequest): NetworkResult<ProfileDto> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val outcome = remote.updateProfile(request)
        if (outcome is Outcome.Ok) {
            cachedUser = outcome.value.toDomainUser()
        }
        return outcome.toNetworkResult()
    }

    override suspend fun switchRole(role: UserRole): NetworkResult<UserRole> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        val outcome = remote.switchRole(SwitchRoleRequest(role = role.toBackendRole()))
        return when (outcome) {
            is Outcome.Ok -> {
                val resolved = outcome.value.role.toDomainRole()
                cachedUser = cachedUser?.copy(role = resolved)
                NetworkResult.Success(resolved)
            }
            is Outcome.Fail -> Outcome.Fail(outcome.error).toNetworkResult()
        }
    }

    override suspend fun uploadProfileImage(attachment: MultipartBody.Part): NetworkResult<String> {
        val remote = remoteDataSource ?: return NetworkResult.Error(503, "No network available")
        return remote.uploadProfileImage(attachment).toNetworkResult()
    }

    override suspend fun logout(allDevices: Boolean): NetworkResult<Unit> {
        val remote = remoteDataSource
        if (remote != null) {
            val actions = if (allDevices) LogoutAction.ALL_DEVICES else LogoutAction.THIS_SESSION
            runCatching { remote.logout(LogoutRequest(actions = actions)) }
        }
        NetworkModule.clearTokens()
        cachedUser = null
        SessionManager.emitLoggedOut()
        return NetworkResult.Success(Unit)
    }
}
