package com.example.sakanak.data.repository

import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.common.UniversityMapper
import com.example.sakanak.core.network.Outcome
import com.example.sakanak.data.mapper.BackendMappers.toDomainBooking
import com.example.sakanak.data.mapper.BackendMappers.toDomainAssistantSearch
import com.example.sakanak.data.mapper.BackendMappers.toDomainGroup
import com.example.sakanak.data.mapper.BackendMappers.toDomainNotification
import com.example.sakanak.data.mapper.BackendMappers.toDomainProperty
import com.example.sakanak.data.mapper.BackendMappers.toStudentProfile
import com.example.sakanak.data.mapper.BackendMappers.toBackendGenderOrNull
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.AssistantSearchRequest
import com.example.sakanak.data.remote.dto.AssistantTypeDto
import com.example.sakanak.data.remote.dto.GenderPolicyDto
import com.example.sakanak.data.remote.dto.CreateBookingRequest
import com.example.sakanak.data.remote.dto.CreateWholePropertyBookingRequest
import com.example.sakanak.data.remote.dto.CreateGroupRequest
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.AssistantSearchInput
import com.example.sakanak.domain.model.AssistantSearchResponse
import com.example.sakanak.domain.model.AssistantResultType
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.ChatItem
import com.example.sakanak.domain.model.ChatMessage
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.repository.StudentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class StudentRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = NetworkModule.remoteDataSource
) : StudentRepository {

    private val favoritesRefreshTrigger = MutableStateFlow(0)
    private val groupsRefreshTrigger = MutableStateFlow(0)
    private val communityError = MutableStateFlow<String?>(null)
    private val notificationsRefreshTrigger = MutableStateFlow(0)
    private val notificationError = MutableStateFlow<String?>(null)
    private val favoriteIdsSet = mutableSetOf<String>()

    // Local in-memory state for testing & local items
    private val _testProperties = MutableStateFlow<List<Property>>(emptyList())
    private val _testGroups = MutableStateFlow<List<RoommateGroup>>(emptyList())
    private val _testNotifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    private val _testBookings = MutableStateFlow<List<Booking>>(emptyList())

    // Local in-memory storage for chats & messages
    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    private val _chatMessagesMap = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    override fun getProperties(): Flow<List<Property>> = favoritesRefreshTrigger.flatMapLatest {
        flow {
            val remote = remoteDataSource ?: run {
                emit(_testProperties.value)
                return@flow
            }
            val outcome = remote.exploreProperties(page = 1, limit = 20)
            if (outcome is Outcome.Ok) {
                emit(outcome.value.data.map { dto ->
                    val p = dto.toDomainProperty()
                    if (favoriteIdsSet.contains(p.id)) p.copy(isFavorite = true) else p
                })
            } else {
                emit(emptyList())
            }
        }
    }

    override fun getPropertyById(id: String): Flow<Property?> = favoritesRefreshTrigger.flatMapLatest {
        flow {
            val remote = remoteDataSource ?: run {
                emit(_testProperties.value.find { it.id == id })
                return@flow
            }
            val outcome = remote.getPropertyDetails(id)
            if (outcome is Outcome.Ok) {
                val p = outcome.value.toDomainProperty()
                emit(if (favoriteIdsSet.contains(p.id)) p.copy(isFavorite = true) else p)
            } else {
                emit(null)
            }
        }
    }

    override fun getRecommendedProperties(): Flow<List<Property>> = favoritesRefreshTrigger.flatMapLatest {
        flow {
            val remote = remoteDataSource ?: run {
                emit(_testProperties.value.take(3))
                return@flow
            }
            val outcome = remote.getRecommendedProperties(limit = 6)
            if (outcome is Outcome.Ok) {
                emit(outcome.value.map { dto ->
                    val p = dto.toDomainProperty()
                    if (favoriteIdsSet.contains(p.id)) p.copy(isFavorite = true) else p
                })
            } else {
                emit(emptyList())
            }
        }
    }

    override fun getRecentlyAddedProperties(): Flow<List<Property>> = favoritesRefreshTrigger.flatMapLatest {
        flow {
            val remote = remoteDataSource ?: run {
                emit(_testProperties.value.takeLast(3))
                return@flow
            }
            val outcome = remote.getRecentProperties(limit = 6)
            if (outcome is Outcome.Ok) {
                emit(outcome.value.map { dto ->
                    val p = dto.toDomainProperty()
                    if (favoriteIdsSet.contains(p.id)) p.copy(isFavorite = true) else p
                })
            } else {
                emit(emptyList())
            }
        }
    }

    override fun getSavedFavorites(): Flow<List<Property>> {
        return favoritesRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testProperties.value.filter { it.isFavorite })
                    return@flow
                }
                val outcome = remote.getFavorites(page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    val list = outcome.value.data.map { it.toDomainProperty() }
                    favoriteIdsSet.clear()
                    favoriteIdsSet.addAll(list.map { it.id })
                    emit(list)
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override suspend fun toggleFavorite(propertyId: String) {
        _testProperties.update { list ->
            list.map { if (it.id == propertyId) it.copy(isFavorite = !it.isFavorite) else it }
        }

        val remote = remoteDataSource
        if (remote != null) {
            if (favoriteIdsSet.contains(propertyId)) {
                val outcome = remote.removeFavorite(propertyId)
                if (outcome is Outcome.Ok) {
                    favoriteIdsSet.remove(propertyId)
                }
            } else {
                val outcome = remote.addFavorite(propertyId)
                if (outcome is Outcome.Ok) {
                    favoriteIdsSet.add(propertyId)
                }
            }
        }
        favoritesRefreshTrigger.update { it + 1 }
    }

    override fun searchAndFilterProperties(query: String, filter: FilterOptions): Flow<List<Property>> = favoritesRefreshTrigger.flatMapLatest {
        flow {
            val remote = remoteDataSource ?: run {
                val filtered = _testProperties.value.filter { p ->
                    (query.isBlank() || p.title.contains(query, ignoreCase = true) || p.area.contains(query, ignoreCase = true)) &&
                            (filter.area.isNullOrBlank() || p.area.contains(filter.area, ignoreCase = true)) &&
                            (filter.maxPriceEgp == null || p.priceEgp <= filter.maxPriceEgp) &&
                            (!filter.requiresAc || p.hasAc) &&
                            (!filter.requiresWifi || p.hasWifi) &&
                            (filter.selectedAmenities.isEmpty() || p.amenities.containsAll(filter.selectedAmenities))
                }
                emit(filtered)
                return@flow
            }

            val amenityWires = filter.selectedAmenities.mapNotNull { name ->
                when {
                    name.contains("wifi", ignoreCase = true) -> AmenityDto.WIFI.wire
                    name.contains("ac", ignoreCase = true) -> AmenityDto.AC.wire
                    name.contains("wash", ignoreCase = true) -> AmenityDto.WASHING_MACHINE.wire
                    name.contains("desk", ignoreCase = true) -> AmenityDto.DESK.wire
                    name.contains("kitchen", ignoreCase = true) -> AmenityDto.KITCHEN.wire
                    name.contains("heater", ignoreCase = true) -> AmenityDto.HEATER.wire
                    else -> null
                }
            }.joinToString(",").ifEmpty { null }

            val typeWire = filter.roomType?.let {
                if (it.contains("shared", ignoreCase = true)) "sharedRoom" else "apartment"
            }

            val outcome = remote.exploreProperties(
                search = query.trim().ifEmpty { null },
                areas = filter.area?.trim()?.ifEmpty { null },
                university = mapUniversityToWire(filter.university),
                minPrice = null,
                maxPrice = filter.maxPriceEgp,
                bedrooms = filter.bedroomsCount,
                capacity = filter.capacity,
                type = typeWire,
                amenities = amenityWires,
                sort = filter.sort,
                page = 1,
                limit = 20
            )
            if (outcome is Outcome.Ok) {
                emit(outcome.value.data.map { dto ->
                    val p = dto.toDomainProperty()
                    if (favoriteIdsSet.contains(p.id)) p.copy(isFavorite = true) else p
                })
            } else {
                emit(emptyList())
            }
        }
    }

    override fun getBookings(): Flow<List<Booking>> = flow {
        val remote = remoteDataSource ?: run {
            emit(_testBookings.value)
            return@flow
        }
        val outcome = remote.getMyBookings(page = 1, limit = 50)
        if (outcome is Outcome.Ok) {
            emit(outcome.value.data.map { it.toDomainBooking() })
        } else {
            emit(emptyList())
        }
    }

    override suspend fun submitBookingRequest(
        propertyId: String,
        bedId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
            val newBooking = Booking(
                id = "SK-${(100000..999999).random()}",
                propertyId = propertyId,
                propertyTitle = prop?.title ?: "Property Booking",
                roomTypeDescription = "Bed Booking",
                status = BookingStatus.PENDING,
                moveInDate = moveInDate,
                durationMonths = durationMonths,
                bedId = bedId
            )
            _testBookings.update { listOf(newBooking) + it }
            return Result.success(newBooking.id)
        }

        val validDuration = if (durationMonths in listOf(3, 6, 9, 12)) durationMonths else 6
        val outcome = remote.createBooking(
            CreateBookingRequest(
                bedId = bedId,
                moveInDate = moveInDate,
                durationMonths = validDuration
            )
        )
        return when (outcome) {
            is Outcome.Ok -> Result.success(outcome.value.code)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun submitWholePropertyBookingRequest(
        propertyId: String,
        moveInDate: String,
        durationMonths: Int
    ): Result<String> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
            val beds = prop?.bedsCount ?: 4
            val newBooking = Booking(
                id = "SK-${(100000..999999).random()}",
                propertyId = propertyId,
                propertyTitle = prop?.title ?: "Property Booking",
                roomTypeDescription = "Whole Property ($beds Beds)",
                status = BookingStatus.PENDING,
                moveInDate = moveInDate,
                durationMonths = durationMonths,
                isWholeProperty = true,
                bedsCount = beds
            )
            _testBookings.update { listOf(newBooking) + it }
            return Result.success(newBooking.id)
        }

        val validDuration = if (durationMonths in listOf(3, 6, 9, 12)) durationMonths else 6
        val outcome = remote.createWholePropertyBooking(
            CreateWholePropertyBookingRequest(
                propertyId = propertyId,
                moveInDate = moveInDate,
                durationMonths = validDuration
            )
        )
        return when (outcome) {
            is Outcome.Ok -> Result.success(outcome.value.code)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override fun getRoommateGroups(): Flow<List<RoommateGroup>> {
        return groupsRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    _testGroups.collect { emit(it) }
                    return@flow
                }
                val outcome = remote.getGroups(page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    communityError.value = null
                    emit(outcome.value.data.map { it.toDomainGroup() })
                } else {
                    communityError.value = (outcome as Outcome.Fail).error.errorMessage
                    emit(emptyList())
                }
            }
        }
    }

    override fun getCommunityError(): Flow<String?> = communityError.asStateFlow()

    override suspend fun createRoommateGroup(
        title: String,
        area: String,
        university: String,
        priceEgp: Int,
        description: String,
        maxMembers: Int
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val group = RoommateGroup(
                id = "g_${System.currentTimeMillis()}",
                title = title,
                priceEgp = priceEgp,
                university = university,
                area = area,
                description = description,
                currentMembers = 1,
                maxMembers = maxMembers,
                badgeText = "New",
                memberInitials = listOf("ME"),
                extraMembersCount = maxMembers - 1,
                creatorId = "me",
                membership = "creator"
            )
            _testGroups.update { listOf(group) + it }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }

        val mappedUniv = mapUniversityToWire(university) ?: "other"
        val outcome = remote.createGroup(
            CreateGroupRequest(
                name = title.trim(),
                university = mappedUniv,
                area = area.trim(),
                description = description.trim().ifEmpty { null },
                rentPerPerson = priceEgp,
                maxMembers = maxMembers
            )
        )
        return when (outcome) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun joinRoommateGroup(groupId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list ->
                list.map { g ->
                    if (g.id == groupId) g.copy(membership = "requested") else g
                }
            }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }

        val outcome = remote.joinGroup(groupId)
        return when (outcome) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun acceptRoommateRequest(groupId: String, userId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list ->
                list.map { group ->
                    if (group.id == groupId) {
                        group.copy(
                            currentMembers = (group.currentMembers + 1).coerceAtMost(group.maxMembers),
                            pendingRequests = group.pendingRequests.filterNot { it.id == userId }
                        )
                    } else group
                }
            }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }
        return when (val outcome = remote.acceptGroupRequest(groupId, userId)) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun declineRoommateRequest(groupId: String, userId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list ->
                list.map { group ->
                    if (group.id == groupId) {
                        group.copy(pendingRequests = group.pendingRequests.filterNot { it.id == userId })
                    } else group
                }
            }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }
        return when (val outcome = remote.declineGroupRequest(groupId, userId)) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun leaveRoommateGroup(groupId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list ->
                list.map { group ->
                    if (group.id != groupId) group
                    else when (group.membership) {
                        "creator" -> group
                        "member" -> group.copy(
                            currentMembers = (group.currentMembers - 1).coerceAtLeast(0),
                            membership = "none"
                        )
                        else -> group.copy(membership = "none")
                    }
                }
            }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }
        return when (val outcome = remote.leaveGroup(groupId)) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun deleteRoommateGroup(groupId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testGroups.update { list -> list.filterNot { it.id == groupId } }
            groupsRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }
        return when (val outcome = remote.deleteGroup(groupId)) {
            is Outcome.Ok -> {
                groupsRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override fun getChats(): Flow<List<ChatItem>> = _chats.asStateFlow()

    override fun getChatMessages(chatId: String): Flow<List<ChatMessage>> = flow {
        emit(_chatMessagesMap.value[chatId] ?: emptyList())
    }

    override suspend fun sendMessage(chatId: String, text: String): Result<Unit> {
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }
        val currentMsgs = _chatMessagesMap.value[chatId] ?: emptyList()
        val newMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = "Me",
            text = trimmed,
            timestamp = "Just now",
            isFromMe = true
        )
        _chatMessagesMap.update { it + (chatId to (currentMsgs + newMsg)) }
        return Result.success(Unit)
    }

    override suspend fun searchWithAssistant(input: AssistantSearchInput): Result<AssistantSearchResponse> {
        val remote = remoteDataSource
            ?: return Result.failure(Exception("AI assistant requires a live backend"))
        val request = AssistantSearchRequest(
            query = input.query.trim(),
            type = when (input.type) {
                AssistantResultType.APARTMENT -> AssistantTypeDto.APARTMENT
                AssistantResultType.BED -> AssistantTypeDto.BED
                AssistantResultType.FAQ -> AssistantTypeDto.FAQ
                null -> null
            },
            university = input.university,
            maxPrice = input.maxPrice,
            genderPolicy = when (input.genderPolicy) {
                "male" -> GenderPolicyDto.MALE
                "female" -> GenderPolicyDto.FEMALE
                "any" -> GenderPolicyDto.ANY
                else -> null
            },
            availableOnly = input.availableOnly,
            limit = null
        )
        return when (val outcome = remote.assistantSearch(request)) {
            is Outcome.Ok -> {
                val domainResp = outcome.value.toDomainAssistantSearch()
                val mappedResults = domainResp.results.map { res ->
                    val p = res.property
                    if (p != null && (favoriteIdsSet.contains(p.id) || _testProperties.value.find { it.id == p.id }?.isFavorite == true)) {
                        res.copy(property = p.copy(isFavorite = true))
                    } else res
                }
                Result.success(domainResp.copy(results = mappedResults))
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override fun getNotifications(): Flow<List<NotificationItem>> {
        return notificationsRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    _testNotifications.collect { emit(it) }
                    return@flow
                }
                val outcome = remote.getNotifications(filter = "all", page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    notificationError.value = null
                    val fetched = outcome.value.data.map { it.toDomainNotification() }
                    _testNotifications.value = fetched
                    emit(fetched)
                } else {
                    notificationError.value = (outcome as Outcome.Fail).error.errorMessage
                    emit(emptyList())
                }
            }
        }
    }

    override fun getNotificationError(): Flow<String?> = notificationError.asStateFlow()

    override suspend fun markAllNotificationsAsRead(): Result<Unit> {
        val remote = remoteDataSource
        if (remote != null) {
            val outcome = remote.markAllNotificationsRead()
            if (outcome is Outcome.Fail) {
                notificationError.value = outcome.error.errorMessage
                return Result.failure(Exception(outcome.error.errorMessage))
            }
        }
        notificationError.value = null
        _testNotifications.update { list -> list.map { it.copy(isRead = true) } }
        notificationsRefreshTrigger.update { it + 1 }
        return Result.success(Unit)
    }

    override suspend fun markNotificationAsRead(id: String): Result<Unit> {
        val remote = remoteDataSource
        if (remote != null) {
            val outcome = remote.markNotificationRead(id)
            if (outcome is Outcome.Fail) {
                notificationError.value = outcome.error.errorMessage
                return Result.failure(Exception(outcome.error.errorMessage))
            }
        }
        notificationError.value = null
        _testNotifications.update { list ->
            list.map { if (it.id == id) it.copy(isRead = true) else it }
        }
        notificationsRefreshTrigger.update { it + 1 }
        return Result.success(Unit)
    }

    fun restoreNotification(notification: NotificationItem, index: Int) {
        _testNotifications.update { list ->
            val newList = list.toMutableList()
            if (index in 0..newList.size) newList.add(index, notification) else newList.add(notification)
            newList
        }
    }

    override fun getStudentProfile(): Flow<StudentProfile> = flow {
        val remote = remoteDataSource ?: run {
            emit(StudentProfile())
            return@flow
        }
        val outcome = remote.getProfile()
        if (outcome is Outcome.Ok) {
            emit(outcome.value.toStudentProfile())
        } else {
            emit(StudentProfile(name = "", email = "", phone = "", city = "", university = "", faculty = ""))
        }
    }

    override suspend fun updateStudentProfile(profile: StudentProfile) {
        val remote = remoteDataSource ?: return
        val mappedUniv = mapUniversityToWire(profile.university)
        remote.updateProfile(
            UpdateProfileRequest(
                fullName = profile.name.takeIf { it.isNotBlank() },
                phone = profile.phone.takeIf { it.isNotBlank() },
                gender = profile.gender.toBackendGenderOrNull(),
                university = mappedUniv,
                faculty = profile.faculty.takeIf { it.isNotBlank() }
            )
        )
    }

    override suspend fun uploadProfileImage(attachment: okhttp3.MultipartBody.Part): Result<String> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadProfileImage(attachment)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    private fun mapUniversityToWire(universityName: String?): String? =
        UniversityMapper.toWire(universityName)
}
