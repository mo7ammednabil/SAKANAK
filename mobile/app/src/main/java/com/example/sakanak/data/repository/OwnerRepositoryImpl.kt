package com.example.sakanak.data.repository

import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.common.UniversityMapper
import com.example.sakanak.core.network.Outcome
import com.example.sakanak.data.mapper.BackendMappers.toDomainActivity
import com.example.sakanak.data.mapper.BackendMappers.toDomainNotification
import com.example.sakanak.data.mapper.BackendMappers.toDomainOwnerRequest
import com.example.sakanak.data.mapper.BackendMappers.toDomainStats
import com.example.sakanak.data.mapper.BackendMappers.toImageUrlOrNull
import com.example.sakanak.data.mapper.BackendMappers.toDisplayLabel
import com.example.sakanak.data.mapper.BackendMappers.toOwnerProperty
import com.example.sakanak.data.mapper.BackendMappers.toOwnerRooms
import okhttp3.MultipartBody
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.remote.dto.AddRoomRequest
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.BedInput
import com.example.sakanak.data.remote.dto.BedStatusDto
import com.example.sakanak.data.remote.dto.CreatePropertyRequest
import com.example.sakanak.data.remote.dto.DeletePhotosRequest
import com.example.sakanak.data.remote.dto.HouseRuleDto
import com.example.sakanak.data.remote.dto.GenderPolicyDto
import com.example.sakanak.data.remote.dto.LatLngDto
import com.example.sakanak.data.remote.dto.PropertyTypeDto
import com.example.sakanak.data.remote.dto.RejectBookingRequest
import com.example.sakanak.data.remote.dto.UpdatePropertyRequest
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBed
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerPropertyStatus
import com.example.sakanak.domain.model.OwnerRoom
import com.example.sakanak.domain.model.TenantInfo
import com.example.sakanak.domain.model.TenantStatus
import com.example.sakanak.domain.repository.OwnerRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerRepositoryImpl(
    private val remoteDataSource: RemoteDataSource? = NetworkModule.remoteDataSource
) : OwnerRepository {

    private val propertiesRefreshTrigger = MutableStateFlow(0)
    private val dashboardRefreshTrigger = MutableStateFlow(0)
    private val requestsRefreshTrigger = MutableStateFlow(0)
    private val tenantsRefreshTrigger = MutableStateFlow(0)
    private val notificationsRefreshTrigger = MutableStateFlow(0)
    private val notificationError = MutableStateFlow<String?>(null)

    // Local in-memory state for unit testing & local updates
    private val _testProperties = MutableStateFlow<List<OwnerProperty>>(emptyList())
    private val _testRequests = MutableStateFlow<List<OwnerBookingRequest>>(emptyList())
    private val _testTenants = MutableStateFlow<List<TenantInfo>>(emptyList())
    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())

    private fun notifyAllOwnerTriggers() {
        dashboardRefreshTrigger.update { it + 1 }
        propertiesRefreshTrigger.update { it + 1 }
        requestsRefreshTrigger.update { it + 1 }
        tenantsRefreshTrigger.update { it + 1 }
    }

    override fun getDashboardStats(): Flow<OwnerDashboardStats> {
        return dashboardRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    val props = _testProperties.value
                    val reqs = _testRequests.value
                    val allBeds = props.flatMap { p -> p.rooms.flatMap { r -> r.beds } }
                    val totalBeds = props.sumOf { it.totalBedsCount }
                    val occupied = allBeds.count { it.status == BedStatus.OCCUPIED }
                    val pending = allBeds.count { it.status == BedStatus.PENDING }
                    val open = allBeds.count { it.status == BedStatus.AVAILABLE }
                    val revenue = allBeds.filter { it.status == BedStatus.OCCUPIED }.sumOf { it.priceEgp }
                    val pct = if (totalBeds > 0) ((occupied.toFloat() / totalBeds) * 100).toInt() else 0
                    val pendingReqs = reqs.count { it.status == BookingRequestStatus.PENDING }

                    emit(
                        OwnerDashboardStats(
                            totalListings = props.size,
                            totalBeds = totalBeds,
                            bedsOpen = open,
                            occupiedBeds = occupied,
                            pendingBeds = pending,
                            monthlyRevenueEgp = revenue,
                            occupancyPercentage = pct,
                            pendingRequestsCount = pendingReqs
                        )
                    )
                    return@flow
                }
                val outcome = remote.getOwnerDashboard()
                if (outcome is Outcome.Ok) {
                    val mineSummary = (remote.getMyProperties(page = 1, limit = 1) as? Outcome.Ok)?.value?.summary
                    emit(
                        outcome.value.toDomainStats().copy(
                            monthlyRevenueEgp = mineSummary?.estMonthlyRevenue ?: 0
                        )
                    )
                } else {
                    emit(
                        OwnerDashboardStats(
                            totalListings = 0,
                            totalBeds = 0,
                            bedsOpen = 0,
                            occupiedBeds = 0,
                            pendingBeds = 0,
                            monthlyRevenueEgp = 0,
                            occupancyPercentage = 0,
                            pendingRequestsCount = 0
                        )
                    )
                }
            }
        }
    }

    override fun getRecentActivities(): Flow<List<OwnerActivityItem>> {
        return dashboardRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(emptyList())
                    return@flow
                }
                val outcome = remote.getOwnerDashboard()
                if (outcome is Outcome.Ok) {
                    emit(outcome.value.recentActivity.map { it.toDomainActivity() })
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override fun getOwnerProperties(): Flow<List<OwnerProperty>> {
        return propertiesRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testProperties.value)
                    return@flow
                }
                val outcome = remote.getMyProperties(page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    emit(outcome.value.data.map { it.toOwnerProperty() })
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override fun getPropertyDetails(propertyId: String): Flow<OwnerProperty?> {
        return propertiesRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testProperties.value.find { it.id == propertyId })
                    return@flow
                }
                val detailsOutcome = remote.getPropertyDetails(propertyId)
                if (detailsOutcome is Outcome.Ok) {
                    val boardOutcome = remote.getOccupancyBoard(propertyId)
                    val d = detailsOutcome.value
                    val rooms = if (boardOutcome is Outcome.Ok) boardOutcome.value.toOwnerRooms() else emptyList()
                    emit(
                        OwnerProperty(
                            id = d.id,
                            title = d.title,
                            description = d.description.orEmpty(),
                            priceEgp = d.price,
                            propertyType = d.type.toDisplayLabel(),
                            status = when (d.status.wire) {
                                "active" -> OwnerPropertyStatus.ACTIVE
                                "underReview" -> OwnerPropertyStatus.UNDER_REVIEW
                                "draft" -> OwnerPropertyStatus.DRAFT
                                "rejected" -> OwnerPropertyStatus.REJECTED
                                "archived" -> OwnerPropertyStatus.ARCHIVED
                                else -> OwnerPropertyStatus.INACTIVE
                            },
                            rejectReason = d.rejectReason,
                            isVerified = d.isVerified,
                            address = d.address.orEmpty(),
                            area = d.area.orEmpty(),
                            city = d.city.orEmpty(),
                            governorate = d.city.orEmpty(),
                            university = d.university.orEmpty(),
                            distanceText = d.distanceMinutes?.let { "$it min to campus" }.orEmpty(),
                            distanceMinutes = d.distanceMinutes,
                            bedroomsCount = d.bedrooms,
                            totalBeds = d.bedsTotal,
                            bedsAvailable = d.bedsAvailable,
                            bathroomsCount = d.bathrooms,
                            capacity = d.bedsTotal,
                            hasAc = d.amenities.contains(AmenityDto.AC),
                            hasWifi = d.amenities.contains(AmenityDto.WIFI),
                            rooms = rooms,
                            amenities = d.amenities.map { it.toDisplayLabel() },
                            houseRules = d.houseRules.map { it.toDisplayLabel() },
                            genderPolicy = d.genderPolicy.wire,
                            quietHoursFrom = d.quietHoursFrom,
                            images = d.photos.mapNotNull { it.toImageUrlOrNull() },
                            latitude = d.location?.lat,
                            longitude = d.location?.lng
                        )
                    )
                } else {
                    emit(null)
                }
            }
        }
    }

    override fun getBookingRequests(): Flow<List<OwnerBookingRequest>> {
        return requestsRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testRequests.value)
                    return@flow
                }
                val outcome = remote.getBookingRequests(page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    emit(outcome.value.data.map { it.toDomainOwnerRequest() })
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override fun getTenants(): Flow<List<TenantInfo>> {
        return tenantsRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_testTenants.value)
                    return@flow
                }
                val myPropsOutcome = remote.getMyProperties(page = 1, limit = 50)
                if (myPropsOutcome is Outcome.Ok) {
                    val tenantsList = mutableListOf<TenantInfo>()
                    for (prop in myPropsOutcome.value.data) {
                        val boardOutcome = remote.getOccupancyBoard(prop.id)
                        if (boardOutcome is Outcome.Ok) {
                            val board = boardOutcome.value
                            for (room in board.rooms) {
                                for (bed in room.beds) {
                                    if (bed.status == BedStatusDto.OCCUPIED && bed.tenant != null) {
                                        tenantsList.add(
                                            TenantInfo(
                                                id = bed.tenant.id,
                                                name = bed.tenant.fullName,
                                                avatarUrl = bed.tenant.image.toImageUrlOrNull(),
                                                university = "",
                                                major = "",
                                                propertyId = prop.id,
                                                propertyTitle = prop.title,
                                                roomBedName = "${room.name} • Bed ${bed.label}",
                                                moveInDate = bed.booking?.moveInDate.orEmpty(),
                                                durationMonths = bed.booking?.durationMonths ?: 0,
                                                monthlyRentEgp = bed.price,
                                                phone = "",
                                                status = TenantStatus.ACTIVE
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                    emit(tenantsList)
                } else {
                    emit(emptyList())
                }
            }
        }
    }

    override fun getOwnerNotifications(): Flow<List<NotificationItem>> {
        return notificationsRefreshTrigger.flatMapLatest {
            flow {
                val remote = remoteDataSource ?: run {
                    emit(_notifications.value)
                    return@flow
                }
                val outcome = remote.getNotifications(filter = "all", page = 1, limit = 50)
                if (outcome is Outcome.Ok) {
                    notificationError.value = null
                    val list = outcome.value.data.map { it.toDomainNotification() }
                    _notifications.value = list
                    emit(list)
                } else {
                    notificationError.value = (outcome as Outcome.Fail).error.errorMessage
                    emit(emptyList())
                }
            }
        }
    }

    override fun getOwnerNotificationError(): Flow<String?> = notificationError.asStateFlow()

    override suspend fun approveBookingRequest(requestId: String): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val reqs = _testRequests.value.toMutableList()
            val index = reqs.indexOfFirst { it.id == requestId }
            if (index == -1) return Result.failure(IllegalArgumentException("Request not found"))
            val req = reqs[index]
            if (req.status != BookingRequestStatus.PENDING) {
                return Result.failure(IllegalStateException("Already handled"))
            }

            reqs[index] = req.copy(status = BookingRequestStatus.APPROVED)

            if (req.isWholeProperty) {
                // Auto-reject other pending requests for the same property
                for (i in reqs.indices) {
                    if (i != index && reqs[i].propertyId == req.propertyId && reqs[i].status == BookingRequestStatus.PENDING) {
                        reqs[i] = reqs[i].copy(status = BookingRequestStatus.REJECTED)
                    }
                }
                _testRequests.value = reqs

                // Update all beds in property to PENDING
                _testProperties.update { list ->
                    list.map { p ->
                        if (p.id == req.propertyId) {
                            p.copy(
                                rooms = p.rooms.map { r ->
                                    r.copy(
                                        beds = r.beds.map { b -> b.copy(status = BedStatus.PENDING) }
                                    )
                                }
                            )
                        } else p
                    }
                }
            } else {
                val prop = _testProperties.value.find { it.id == req.propertyId }
                val bed = prop?.rooms?.flatMap { it.beds }?.find { it.id == req.bedId }
                if (bed?.status != BedStatus.AVAILABLE) {
                    return Result.failure(IllegalStateException("Bed not available"))
                }
                _testRequests.value = reqs

                // Update single bed status to PENDING
                _testProperties.update { list ->
                    list.map { p ->
                        if (p.id == req.propertyId) {
                            p.copy(
                                rooms = p.rooms.map { r ->
                                    r.copy(
                                        beds = r.beds.map { b ->
                                            if (b.id == req.bedId) b.copy(status = BedStatus.PENDING) else b
                                        }
                                    )
                                }
                            )
                        } else p
                    }
                }
            }
            notifyAllOwnerTriggers()
            return Result.success(Unit)
        }

        val outcome = remote.approveBooking(requestId)
        return when (outcome) {
            is Outcome.Ok -> {
                notifyAllOwnerTriggers()
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun rejectBookingRequest(requestId: String, reason: String?): Result<Unit> {
        val remote = remoteDataSource ?: run {
            if (_testRequests.value.none { it.id == requestId }) {
                return Result.failure(IllegalArgumentException("Request not found"))
            }
            _testRequests.update { list ->
                list.map { if (it.id == requestId) it.copy(status = BookingRequestStatus.REJECTED) else it }
            }
            requestsRefreshTrigger.update { it + 1 }
            dashboardRefreshTrigger.update { it + 1 }
            return Result.success(Unit)
        }

        val outcome = remote.rejectBooking(
            requestId,
            RejectBookingRequest(reason = reason?.trim()?.takeIf { it.isNotEmpty() })
        )
        return when (outcome) {
            is Outcome.Ok -> {
                requestsRefreshTrigger.update { it + 1 }
                dashboardRefreshTrigger.update { it + 1 }
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun confirmRentalAgreementAndMoveIn(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
                ?: return Result.failure(IllegalArgumentException("Property not found"))
            val room = prop.rooms.find { it.id == roomId || it.roomName == roomId }
                ?: return Result.failure(IllegalArgumentException("Room not found"))
            val bed = room.beds.find { it.id == bedId || it.bedName == bedId }
                ?: return Result.failure(IllegalArgumentException("Bed not found"))

            if (bed.status == BedStatus.OCCUPIED) {
                return Result.failure(IllegalStateException("Bed already occupied"))
            }
            if (bed.status != BedStatus.PENDING) {
                return Result.failure(IllegalStateException("Bed must be pending"))
            }

            val approvedRequest = _testRequests.value.find {
                it.bedId == bed.id && it.status == BookingRequestStatus.APPROVED
            } ?: return Result.failure(IllegalStateException("No approved request for this bed"))

            _testProperties.update { list ->
                list.map { p ->
                    if (p.id == propertyId) {
                        p.copy(
                            rooms = p.rooms.map { r ->
                                if (r.id == room.id) {
                                    r.copy(
                                        beds = r.beds.map { b ->
                                            if (b.id == bed.id) {
                                                b.copy(
                                                    status = BedStatus.OCCUPIED,
                                                    tenant = TenantInfo(
                                                        id = approvedRequest.studentId,
                                                        name = approvedRequest.studentName,
                                                        avatarUrl = approvedRequest.studentAvatarUrl,
                                                        university = approvedRequest.university,
                                                        major = approvedRequest.major,
                                                        propertyId = propertyId,
                                                        propertyTitle = prop.title,
                                                        roomBedName = "${r.roomName} • ${b.bedName}",
                                                        moveInDate = approvedRequest.moveInDate,
                                                        durationMonths = approvedRequest.durationMonths,
                                                        monthlyRentEgp = approvedRequest.priceEgp,
                                                        phone = approvedRequest.studentPhone.orEmpty(),
                                                        status = TenantStatus.ACTIVE
                                                    )
                                                )
                                            } else b
                                        }
                                    )
                                } else r
                            }
                        )
                    } else p
                }
            }
            notifyAllOwnerTriggers()
            return Result.success(Unit)
        }

        val outcome = remote.confirmMoveIn(bedId)
        return when (outcome) {
            is Outcome.Ok -> {
                notifyAllOwnerTriggers()
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun confirmMoveOut(
        propertyId: String,
        roomId: String,
        bedId: String
    ): Result<Unit> {
        val remote = remoteDataSource ?: run {
            val prop = _testProperties.value.find { it.id == propertyId }
                ?: return Result.failure(IllegalArgumentException("Property not found"))
            val room = prop.rooms.find { it.id == roomId || it.roomName == roomId }
                ?: return Result.failure(IllegalArgumentException("Room not found"))
            val bed = room.beds.find { it.id == bedId || it.bedName == bedId }
                ?: return Result.failure(IllegalArgumentException("Bed not found"))

            if (bed.status != BedStatus.OCCUPIED) {
                return Result.failure(IllegalStateException("Only occupied bed can move out"))
            }

            _testProperties.update { list ->
                list.map { p ->
                    if (p.id == propertyId) {
                        p.copy(
                            rooms = p.rooms.map { r ->
                                if (r.id == room.id) {
                                    r.copy(
                                        beds = r.beds.map { b ->
                                            if (b.id == bed.id) b.copy(status = BedStatus.AVAILABLE, tenant = null) else b
                                        }
                                    )
                                } else r
                            }
                        )
                    } else p
                }
            }
            val tenantId = bed.tenant?.id
            _testTenants.update { list ->
                list.map { if (it.id == tenantId) it.copy(status = TenantStatus.MOVED_OUT) else it }
            }
            notifyAllOwnerTriggers()
            return Result.success(Unit)
        }

        val outcome = remote.confirmMoveOut(bedId)
        return when (outcome) {
            is Outcome.Ok -> {
                notifyAllOwnerTriggers()
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun addProperty(
        formState: AddPropertyFormState,
        photoParts: List<MultipartBody.Part>
    ): Result<String> {
        val price = formState.monthlyPriceEgp.toIntOrNull()
        if (price == null || price <= 0 || formState.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and valid monthly price are required"))
        }

        val remote = remoteDataSource ?: run {
            val newId = "p_${System.currentTimeMillis()}"
            val localRooms = formState.rooms.ifEmpty {
                val roomCount = formState.bedroomsCount.coerceAtLeast(1)
                val totalBeds = formState.totalBedsCount.coerceAtLeast(roomCount)
                val baseBedsPerRoom = totalBeds / roomCount
                val remainder = totalBeds % roomCount
                (1..roomCount).map { roomIndex ->
                    val bedsInRoom = baseBedsPerRoom + if (roomIndex <= remainder) 1 else 0
                    com.example.sakanak.domain.model.AddPropertyRoom(
                        name = "Room $roomIndex",
                        beds = (1..bedsInRoom).map {
                            com.example.sakanak.domain.model.AddPropertyBed(price)
                        }
                    )
                }
            }
            val generatedRooms = localRooms.mapIndexed { roomIndex, room ->
                val beds = room.beds.mapIndexed { bedIndex, bed ->
                    OwnerBed(
                        "b_${roomIndex}_$bedIndex",
                        bed.label ?: "Bed ${bedIndex + 1}",
                        room.name,
                        BedStatus.AVAILABLE,
                        bed.priceEgp
                    )
                }
                OwnerRoom(
                    "r_$roomIndex",
                    room.name,
                    beds.size,
                    "Standard",
                    beds
                )
            }
            val newProp = OwnerProperty(
                id = newId,
                title = formState.title,
                priceEgp = price,
                address = formState.address,
                area = formState.areaDistrict,
                city = formState.city,
                bedroomsCount = generatedRooms.size,
                totalBeds = generatedRooms.sumOf { it.beds.size },
                bathroomsCount = formState.bathroomsCount,
                rooms = generatedRooms
            )
            _testProperties.update { listOf(newProp) + it }
            notifyAllOwnerTriggers()
            return Result.success(newId)
        }

        val propType = if (formState.propertyType.contains("shared", ignoreCase = true)) {
            PropertyTypeDto.SHARED_ROOM
        } else {
            PropertyTypeDto.APARTMENT
        }

        // Step 1: Create property draft
        val createOutcome = remote.createProperty(
            CreatePropertyRequest(
                title = formState.title.trim(),
                type = propType,
                price = price
            )
        )
        val createdProp = when (createOutcome) {
            is Outcome.Ok -> createOutcome.value
            is Outcome.Fail -> return Result.failure(Exception(createOutcome.error.errorMessage))
        }
        val propertyId = createdProp.id

        // Step 2: Update property details
        val location = if (formState.latitude != null && formState.longitude != null) {
            LatLngDto(formState.latitude, formState.longitude)
        } else null

        val amenitiesList = formState.amenities.mapNotNull { mapAmenityToDto(it) }.ifEmpty { null }
        val houseRulesList = formState.houseRules.mapNotNull { mapHouseRuleToDto(it) }.ifEmpty { null }
        val mappedUniv = mapUniversityToWire(formState.universityProximity)

        val detailsOutcome = remote.updateProperty(
            propertyId,
            UpdatePropertyRequest(
                description = formState.description.trim().ifEmpty { null },
                university = mappedUniv,
                area = formState.areaDistrict.trim().ifEmpty { null },
                city = formState.city.trim().ifEmpty { null },
                address = formState.address.trim().ifEmpty { null },
                location = location,
                distanceMinutes = formState.distanceMinutes,
                genderPolicy = when (formState.genderPolicy.lowercase()) {
                    "male" -> GenderPolicyDto.MALE
                    "female" -> GenderPolicyDto.FEMALE
                    else -> GenderPolicyDto.ANY
                },
                bathrooms = formState.bathroomsCount,
                amenities = amenitiesList,
                houseRules = houseRulesList,
                quietHoursFrom = formState.quietHoursFrom
                    .takeIf { formState.houseRules.any { it.contains("quiet", ignoreCase = true) } }
            )
        )
        if (detailsOutcome is Outcome.Fail) {
            return Result.failure(Exception(detailsOutcome.error.errorMessage))
        }

        // Step 3: Add rooms and beds
        val rooms = formState.rooms.ifEmpty {
            val roomCount = formState.bedroomsCount.coerceAtLeast(1)
            val totalBeds = formState.totalBedsCount.coerceAtLeast(roomCount)
            val baseBedsPerRoom = totalBeds / roomCount
            val remainder = totalBeds % roomCount
            (1..roomCount).map { roomIndex ->
                val bedsInRoomCount = baseBedsPerRoom + if (roomIndex <= remainder) 1 else 0
                com.example.sakanak.domain.model.AddPropertyRoom(
                    name = "Room $roomIndex",
                    beds = (1..bedsInRoomCount).map {
                        com.example.sakanak.domain.model.AddPropertyBed(price)
                    }
                )
            }
        }

        for (room in rooms) {
            val roomOutcome = remote.addRoom(
                propertyId,
                AddRoomRequest(
                    name = room.name,
                    beds = room.beds.map { BedInput(price = it.priceEgp, label = it.label) }
                )
            )
            if (roomOutcome is Outcome.Fail) {
                return Result.failure(Exception(roomOutcome.error.errorMessage))
            }
        }

        // Step 4: Upload photos if any provided
        if (photoParts.isNotEmpty()) {
            val photoOutcome = remote.uploadPropertyPhotos(propertyId, photoParts)
            if (photoOutcome is Outcome.Fail) {
                return Result.failure(Exception(photoOutcome.error.errorMessage))
            }
        }

        // Step 5: Submit property for admin review
        val submitOutcome = remote.submitProperty(propertyId)
        if (submitOutcome is Outcome.Fail) {
            return Result.failure(Exception(submitOutcome.error.errorMessage))
        }

        notifyAllOwnerTriggers()
        return Result.success(propertyId)
    }

    override suspend fun uploadProfileImage(attachment: MultipartBody.Part): Result<String> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadProfileImage(attachment)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun uploadPropertyPhotos(
        propertyId: String,
        photos: List<MultipartBody.Part>
    ): Result<List<String>> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.uploadPropertyPhotos(propertyId, photos)) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun deletePropertyPhotos(
        propertyId: String,
        keys: List<String>
    ): Result<List<String>> {
        val remote = remoteDataSource ?: return Result.failure(Exception("No network available"))
        return when (val outcome = remote.deletePropertyPhotos(propertyId, DeletePhotosRequest(keys))) {
            is Outcome.Ok -> Result.success(outcome.value)
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun updateProperty(property: OwnerProperty): Result<Unit> {
        val remote = remoteDataSource ?: run {
            _testProperties.update { list ->
                list.map { if (it.id == property.id) property else it }
            }
            notifyAllOwnerTriggers()
            return Result.success(Unit)
        }

        val mappedUniversity = UniversityMapper.toWire(property.university)
        val propertyType = if (property.propertyType.contains("shared", ignoreCase = true)) {
            PropertyTypeDto.SHARED_ROOM
        } else {
            PropertyTypeDto.APARTMENT
        }
        val genderPolicy = when (property.genderPolicy.lowercase()) {
            "male" -> GenderPolicyDto.MALE
            "female" -> GenderPolicyDto.FEMALE
            else -> GenderPolicyDto.ANY
        }
        val amenities = property.amenities.mapNotNull { mapAmenityToDto(it) }
        val houseRules = property.houseRules.mapNotNull { mapHouseRuleToDto(it) }
        val location = if (property.latitude != null && property.longitude != null) {
            LatLngDto(property.latitude, property.longitude)
        } else null

        val outcome = remote.updateProperty(
            property.id,
            UpdatePropertyRequest(
                title = property.title.trim().ifEmpty { null },
                type = propertyType,
                price = property.priceEgp.takeIf { it > 0 },
                description = property.description.trim().ifEmpty { null },
                university = mappedUniversity,
                area = property.area.trim().ifEmpty { null },
                city = property.city.trim().ifEmpty { null },
                distanceMinutes = property.distanceMinutes,
                address = property.address.trim().ifEmpty { null },
                location = location,
                genderPolicy = genderPolicy,
                bathrooms = property.bathroomsCount.takeIf { it >= 0 },
                amenities = amenities,
                houseRules = houseRules,
                quietHoursFrom = property.quietHoursFrom
                    ?.takeIf { property.houseRules.any { it.contains("quiet", ignoreCase = true) } }
            )
        )
        return when (outcome) {
            is Outcome.Ok -> {
                notifyAllOwnerTriggers()
                Result.success(Unit)
            }
            is Outcome.Fail -> Result.failure(Exception(outcome.error.errorMessage))
        }
    }

    override suspend fun markNotificationAsRead(notificationId: String): Result<Unit> {
        val remote = remoteDataSource
        if (remote != null) {
            val outcome = remote.markNotificationRead(notificationId)
            if (outcome is Outcome.Fail) {
                notificationError.value = outcome.error.errorMessage
                return Result.failure(Exception(outcome.error.errorMessage))
            }
        }
        notificationError.value = null
        _notifications.update { list -> list.map { if (it.id == notificationId) it.copy(isRead = true) else it } }
        notificationsRefreshTrigger.update { it + 1 }
        return Result.success(Unit)
    }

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
        _notifications.update { list -> list.map { it.copy(isRead = true) } }
        notificationsRefreshTrigger.update { it + 1 }
        return Result.success(Unit)
    }

    fun restoreNotification(notification: NotificationItem, index: Int) {
        _notifications.update { list ->
            val mutable = list.toMutableList()
            if (index in 0..mutable.size) mutable.add(index, notification) else mutable.add(notification)
            mutable
        }
    }

    private fun mapUniversityToWire(universityName: String?): String? =
        UniversityMapper.toWire(universityName)

    private fun mapAmenityToDto(amenity: String): AmenityDto? {
        val lower = amenity.lowercase()
        return when {
            lower.contains("wifi") || lower.contains("wi-fi") -> AmenityDto.WIFI
            lower.contains("ac") || lower.contains("air") -> AmenityDto.AC
            lower.contains("wash") -> AmenityDto.WASHING_MACHINE
            lower.contains("desk") -> AmenityDto.DESK
            lower.contains("kitchen") -> AmenityDto.KITCHEN
            lower.contains("heat") -> AmenityDto.HEATER
            else -> null
        }
    }

    private fun mapHouseRuleToDto(rule: String): HouseRuleDto? {
        val lower = rule.lowercase()
        return when {
            lower.contains("smoke") || lower.contains("smoking") -> HouseRuleDto.NO_SMOKING
            lower.contains("quiet") -> HouseRuleDto.QUIET_HOURS
            lower.contains("id") || lower.contains("university") -> HouseRuleDto.UNIVERSITY_ID
            lower.contains("pet") || lower.contains("pets") -> HouseRuleDto.NO_PETS
            else -> null
        }
    }
}
