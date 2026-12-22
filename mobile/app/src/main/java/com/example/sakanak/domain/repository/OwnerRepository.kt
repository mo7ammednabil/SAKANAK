package com.example.sakanak.domain.repository

import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.TenantInfo
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

interface OwnerRepository {
    fun getDashboardStats(): Flow<OwnerDashboardStats>
    fun getRecentActivities(): Flow<List<OwnerActivityItem>>
    fun getOwnerProperties(): Flow<List<OwnerProperty>>
    fun getPropertyDetails(propertyId: String): Flow<OwnerProperty?>
    fun getBookingRequests(): Flow<List<OwnerBookingRequest>>
    fun getTenants(): Flow<List<TenantInfo>>
    fun getOwnerNotifications(): Flow<List<NotificationItem>>
    fun getOwnerNotificationError(): Flow<String?>

    suspend fun approveBookingRequest(requestId: String): Result<Unit>
    suspend fun rejectBookingRequest(requestId: String, reason: String? = null): Result<Unit>

    suspend fun confirmRentalAgreementAndMoveIn(propertyId: String, roomId: String, bedId: String): Result<Unit>
    suspend fun confirmMoveOut(propertyId: String, roomId: String, bedId: String): Result<Unit>

    suspend fun addProperty(formState: AddPropertyFormState, photoParts: List<MultipartBody.Part> = emptyList()): Result<String>
    suspend fun updateProperty(property: OwnerProperty): Result<Unit>
    suspend fun uploadProfileImage(attachment: MultipartBody.Part): Result<String>
    suspend fun uploadPropertyPhotos(propertyId: String, photos: List<MultipartBody.Part>): Result<List<String>>
    suspend fun deletePropertyPhotos(propertyId: String, keys: List<String>): Result<List<String>>

    suspend fun markNotificationAsRead(notificationId: String): Result<Unit>
    suspend fun markAllNotificationsAsRead(): Result<Unit>
}
