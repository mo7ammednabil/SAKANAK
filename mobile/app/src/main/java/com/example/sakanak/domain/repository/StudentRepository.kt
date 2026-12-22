package com.example.sakanak.domain.repository

import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.AssistantSearchInput
import com.example.sakanak.domain.model.AssistantSearchResponse
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import okhttp3.MultipartBody
import kotlinx.coroutines.flow.Flow

interface StudentRepository {
    fun getProperties(): Flow<List<Property>>
    fun getPropertyById(id: String): Flow<Property?>
    fun getRecommendedProperties(): Flow<List<Property>>
    fun getRecentlyAddedProperties(): Flow<List<Property>>
    fun getSavedFavorites(): Flow<List<Property>>
    suspend fun toggleFavorite(propertyId: String)

    fun searchAndFilterProperties(query: String, filter: FilterOptions): Flow<List<Property>>

    fun getBookings(): Flow<List<Booking>>
    suspend fun submitBookingRequest(
        propertyId: String,
        bedId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String>
    suspend fun submitWholePropertyBookingRequest(
        propertyId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String>
    fun getRoommateGroups(): Flow<List<RoommateGroup>>
    fun getCommunityError(): Flow<String?>
    suspend fun createRoommateGroup(
        title: String,
        area: String,
        university: String,
        priceEgp: Int,
        description: String,
        maxMembers: Int
    ): Result<Unit>
    suspend fun joinRoommateGroup(groupId: String): Result<Unit>
    suspend fun searchWithAssistant(input: AssistantSearchInput): Result<AssistantSearchResponse>
    suspend fun acceptRoommateRequest(groupId: String, userId: String): Result<Unit>
    suspend fun declineRoommateRequest(groupId: String, userId: String): Result<Unit>
    suspend fun leaveRoommateGroup(groupId: String): Result<Unit>
    suspend fun deleteRoommateGroup(groupId: String): Result<Unit>
    fun getChats(): Flow<List<ChatItem>>
    fun getChatMessages(chatId: String): Flow<List<ChatMessage>>
    suspend fun sendMessage(chatId: String, text: String): Result<Unit>
    fun getNotifications(): Flow<List<NotificationItem>>
    fun getNotificationError(): Flow<String?>
    suspend fun markAllNotificationsAsRead(): Result<Unit>
    suspend fun markNotificationAsRead(id: String): Result<Unit>
    fun getStudentProfile(): Flow<StudentProfile>
    suspend fun updateStudentProfile(profile: StudentProfile)
    suspend fun uploadProfileImage(attachment: MultipartBody.Part): Result<String>
}
