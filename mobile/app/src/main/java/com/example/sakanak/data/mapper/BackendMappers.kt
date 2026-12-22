package com.example.sakanak.data.mapper

import com.example.sakanak.core.common.Constants
import com.example.sakanak.core.common.formatRelativeTime
import com.example.sakanak.data.remote.dto.ActivityDto
import com.example.sakanak.data.remote.dto.AssistantSearchDto
import com.example.sakanak.data.remote.dto.AssistantResultDto
import com.example.sakanak.data.remote.dto.AssistantTypeDto
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.BackendGender
import com.example.sakanak.data.remote.dto.BackendLanguage
import com.example.sakanak.data.remote.dto.BackendRole
import com.example.sakanak.data.remote.dto.BedStatusDto
import com.example.sakanak.data.remote.dto.BookingStatusDto
import com.example.sakanak.data.remote.dto.DashboardDto
import com.example.sakanak.data.remote.dto.GroupDto
import com.example.sakanak.data.remote.dto.HouseRuleDto
import com.example.sakanak.data.remote.dto.MyBookingDto
import com.example.sakanak.data.remote.dto.NotificationDto
import com.example.sakanak.data.remote.dto.NotificationTypeDto
import com.example.sakanak.data.remote.dto.OccupancyDto
import com.example.sakanak.data.remote.dto.OwnerRequestDto
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.PropertyCardDto
import com.example.sakanak.data.remote.dto.PropertyDetailsDto
import com.example.sakanak.data.remote.dto.PropertyStatusDto
import com.example.sakanak.data.remote.dto.PropertyTypeDto
import com.example.sakanak.domain.model.AvailableBed
import com.example.sakanak.domain.model.AssistantBed
import com.example.sakanak.domain.model.AssistantFaq
import com.example.sakanak.domain.model.AssistantResult
import com.example.sakanak.domain.model.AssistantResultType
import com.example.sakanak.domain.model.AssistantSearchResponse
import com.example.sakanak.domain.model.BedStatus
import com.example.sakanak.domain.model.Booking
import com.example.sakanak.domain.model.BookingRequestStatus
import com.example.sakanak.domain.model.BookingStatus
import com.example.sakanak.domain.model.LandlordInfo
import com.example.sakanak.domain.model.NotificationGroupHeader
import com.example.sakanak.domain.model.WholePropertyInfo
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.domain.model.OwnerActivityItem
import com.example.sakanak.domain.model.OwnerBed
import com.example.sakanak.domain.model.OwnerBookingRequest
import com.example.sakanak.domain.model.OwnerDashboardStats
import com.example.sakanak.domain.model.OwnerProperty
import com.example.sakanak.domain.model.OwnerPropertyStatus
import com.example.sakanak.domain.model.OwnerRoom
import com.example.sakanak.domain.model.Property
import com.example.sakanak.domain.model.RoommateGroup
import com.example.sakanak.domain.model.RoommateRequest
import com.example.sakanak.domain.model.StudentProfile
import com.example.sakanak.domain.model.TenantInfo
import com.example.sakanak.domain.model.TenantStatus
import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.model.UserRole

object BackendMappers {

    fun AssistantSearchDto.toDomainAssistantSearch(): AssistantSearchResponse =
        AssistantSearchResponse(
            query = query,
            language = language.wire,
            message = message,
            total = total,
            results = results.map { it.toDomainAssistantResult() }
        )

    private fun AssistantResultDto.toDomainAssistantResult(): AssistantResult =
        AssistantResult(
            type = when (type) {
                AssistantTypeDto.APARTMENT -> AssistantResultType.APARTMENT
                AssistantTypeDto.BED -> AssistantResultType.BED
                AssistantTypeDto.FAQ -> AssistantResultType.FAQ
            },
            property = property?.toDomainProperty(),
            bed = bed?.let {
                AssistantBed(
                    id = it.id,
                    label = it.label,
                    price = it.price,
                    roomName = it.roomName
                )
            },
            faq = faq?.let {
                AssistantFaq(
                    id = it.id,
                    question = it.question,
                    answer = it.answer
                )
            }
        )

    fun BackendRole.toDomainRole(): UserRole = when (this) {
        BackendRole.OWNER -> UserRole.PROPERTY_OWNER
        BackendRole.STUDENT, BackendRole.ADMIN -> UserRole.STUDENT
    }

    fun UserRole.toBackendRole(): BackendRole = when (this) {
        UserRole.PROPERTY_OWNER -> BackendRole.OWNER
        UserRole.STUDENT -> BackendRole.STUDENT
    }

    fun String?.toImageUrlOrNull(): String? =
        this?.takeIf { it.isNotBlank() }?.let { key ->
            if (key.startsWith("http://") || key.startsWith("https://")) key
            else Constants.buildImageUrl(key)
        }

    fun String?.toBackendGenderOrNull(): BackendGender? =
        when (this?.trim()?.lowercase()) {
            "male" -> BackendGender.MALE
            "female" -> BackendGender.FEMALE
            else -> null
        }

    fun AmenityDto.toDisplayLabel(): String = when (this) {
        AmenityDto.WIFI -> "Wi-Fi"
        AmenityDto.AC -> "AC"
        AmenityDto.WASHING_MACHINE -> "Washing Machine"
        AmenityDto.DESK -> "Desk"
        AmenityDto.KITCHEN -> "Kitchen"
        AmenityDto.HEATER -> "Heater"
    }

    fun HouseRuleDto.toDisplayLabel(): String = when (this) {
        HouseRuleDto.NO_SMOKING -> "No smoking inside"
        HouseRuleDto.QUIET_HOURS -> "Quiet hours"
        HouseRuleDto.UNIVERSITY_ID -> "Valid university ID required"
        HouseRuleDto.NO_PETS -> "No pets allowed"
    }

    fun PropertyTypeDto.toDisplayLabel(): String = when (this) {
        PropertyTypeDto.APARTMENT -> "Entire Apt"
        PropertyTypeDto.SHARED_ROOM -> "Shared Room"
    }

    fun PropertyStatusDto.toOwnerStatus(): OwnerPropertyStatus = when (this) {
        PropertyStatusDto.ACTIVE -> OwnerPropertyStatus.ACTIVE
        PropertyStatusDto.UNDER_REVIEW -> OwnerPropertyStatus.UNDER_REVIEW
        PropertyStatusDto.DRAFT -> OwnerPropertyStatus.DRAFT
        PropertyStatusDto.REJECTED -> OwnerPropertyStatus.REJECTED
        PropertyStatusDto.ARCHIVED -> OwnerPropertyStatus.ARCHIVED
    }

    fun BedStatusDto.toDomainBedStatus(): BedStatus = when (this) {
        BedStatusDto.AVAILABLE -> BedStatus.AVAILABLE
        BedStatusDto.PENDING -> BedStatus.PENDING
        BedStatusDto.OCCUPIED -> BedStatus.OCCUPIED
    }

    fun BookingStatusDto.toStudentBookingStatus(): BookingStatus = when (this) {
        BookingStatusDto.APPROVED,
        BookingStatusDto.MOVED_IN,
        BookingStatusDto.MOVED_OUT -> BookingStatus.APPROVED
        BookingStatusDto.PENDING -> BookingStatus.PENDING
        BookingStatusDto.REJECTED,
        BookingStatusDto.CANCELLED -> BookingStatus.REJECTED
    }

    fun BookingStatusDto.toOwnerRequestStatus(): BookingRequestStatus = when (this) {
        BookingStatusDto.PENDING -> BookingRequestStatus.PENDING
        BookingStatusDto.APPROVED,
        BookingStatusDto.MOVED_IN,
        BookingStatusDto.MOVED_OUT -> BookingRequestStatus.APPROVED
        BookingStatusDto.REJECTED,
        BookingStatusDto.CANCELLED -> BookingRequestStatus.REJECTED
    }

    // ---------- User & Profile ----------

    fun AuthUserDto.toDomainUser(): User = User(
        id = id,
        name = fullName,
        email = email,
        role = role.toDomainRole(),
        isEmailVerified = true
    )

    fun ProfileDto.toDomainUser(): User = User(
        id = id,
        name = fullName,
        email = email,
        phone = phone.orEmpty(),
        role = role.toDomainRole(),
        isEmailVerified = true
    )

    fun ProfileDto.toStudentProfile(): StudentProfile = StudentProfile(
        name = fullName,
        email = email,
        phone = phone.orEmpty(),
        city = "",
        university = university.orEmpty(),
        faculty = faculty.orEmpty(),
        gender = gender?.wire.orEmpty(),
        avatarUrl = image.toImageUrlOrNull(),
        activeLeasesCount = stats?.bookings ?: 0,
        activeLeaseLocation = "",
        savedCount = stats?.saved ?: 0,
        isLanguageEnglish = language == BackendLanguage.EN
    )

    // ---------- Property ----------

    fun PropertyCardDto.toDomainProperty(): Property {
        val displayAmenities = amenities.map { it.toDisplayLabel() }
        val badge = when {
            bedsAvailable == 1 -> "1 Spot Left"
            bedsAvailable > 1 -> "$bedsAvailable Beds Open"
            isNew -> "New"
            else -> null
        }
        return Property(
            id = id,
            title = title,
            priceEgp = price,
            isVerified = isVerified,
            badgeText = badge,
            propertyType = type.toDisplayLabel(),
            area = area.orEmpty(),
            city = city.orEmpty(),
            governorate = city.orEmpty(),
            university = university.orEmpty(),
            distanceText = distanceMinutes?.let { "$it min to campus" }.orEmpty(),
            distanceMinutes = distanceMinutes,
            bedroomsCount = bedrooms,
            bedsCount = bedsTotal,
            capacity = bedsTotal,
            hasAc = amenities.contains(AmenityDto.AC),
            hasWifi = amenities.contains(AmenityDto.WIFI),
            amenities = displayAmenities,
            images = listOfNotNull(cover.toImageUrlOrNull()),
            isFavorite = isFavorite,
            latitude = approxLocation?.lat,
            longitude = approxLocation?.lng,
            liveLocationAddress = area?.takeIf { it.isNotBlank() }?.let { "$it, ${city.orEmpty()}" }
        )
    }

    fun PropertyDetailsDto.toDomainProperty(): Property {
        val allBeds = rooms.flatMap { room ->
            room.beds.map { bed ->
                AvailableBed(
                    id = bed.id,
                    name = "Bed ${bed.label} • ${room.name}",
                    roomName = room.name,
                    priceEgp = bed.price,
                    isOccupied = !bed.isAvailable
                )
            }
        }
        val landlordInfo = owner?.let { o ->
            LandlordInfo(
                id = o.id,
                name = o.fullName.orEmpty(),
                isVerified = o.isVerified,
                responseRate = o.responseRate?.let { "$it% response rate" }.orEmpty(),
                phone = o.phone.orEmpty(),
                avatarUrl = o.image.toImageUrlOrNull()
            )
        }
        return Property(
            id = id,
            title = title,
            description = description.orEmpty(),
            priceEgp = price,
            isVerified = isVerified,
            badgeText = if (bedsAvailable > 0) "$bedsAvailable Beds Open" else null,
            propertyType = type.toDisplayLabel(),
            area = area.orEmpty(),
            city = city.orEmpty(),
            governorate = city.orEmpty(),
            university = university.orEmpty(),
            distanceText = distanceMinutes?.let { "$it min to campus" }.orEmpty(),
            distanceMinutes = distanceMinutes,
            bedroomsCount = bedrooms,
            bedsCount = bedsTotal,
            bathroomsCount = bathrooms,
            capacity = bedsTotal,
            hasAc = amenities.contains(AmenityDto.AC),
            hasWifi = amenities.contains(AmenityDto.WIFI),
            amenities = amenities.map { it.toDisplayLabel() },
            houseRules = houseRules.map { it.toDisplayLabel() },
            genderPolicy = genderPolicy.wire,
            quietHoursFrom = quietHoursFrom,
            images = photos.mapNotNull { it.toImageUrlOrNull() },
            availableBeds = allBeds,
            landlord = landlordInfo,
            isFavorite = isFavorite,
            latitude = location?.lat,
            longitude = location?.lng,
            liveLocationAddress = address ?: area?.takeIf { it.isNotBlank() },
            wholeProperty = wholeProperty?.let {
                WholePropertyInfo(
                    canBook = it.canBook,
                    bedsCount = it.bedsCount,
                    pricePerMonth = it.pricePerMonth
                )
            }
        )
    }

    fun PropertyCardDto.toOwnerProperty(): OwnerProperty = OwnerProperty(
        id = id,
        title = title,
        priceEgp = price,
        propertyType = type.toDisplayLabel(),
        status = status.toOwnerStatus(),
        isVerified = isVerified,
        address = area.orEmpty(),
        area = area.orEmpty(),
        city = city.orEmpty(),
        governorate = city.orEmpty(),
        university = university.orEmpty(),
        distanceText = distanceMinutes?.let { "$it min to campus" }.orEmpty(),
        distanceMinutes = distanceMinutes,
        bedroomsCount = bedrooms,
        totalBeds = bedsTotal,
        bedsAvailable = bedsAvailable,
        capacity = bedsTotal,
        hasAc = amenities.contains(AmenityDto.AC),
        hasWifi = amenities.contains(AmenityDto.WIFI),
        amenities = amenities.map { it.toDisplayLabel() },
        images = listOfNotNull(cover.toImageUrlOrNull()),
        latitude = approxLocation?.lat,
        longitude = approxLocation?.lng
    )

    // ---------- Booking ----------

    fun MyBookingDto.toDomainBooking(): Booking = Booking(
        id = code,
        propertyId = property?.id.orEmpty(),
        propertyTitle = property?.title.orEmpty(),
        roomTypeDescription = if (isWholeProperty) {
            "Whole Property (${bedsCount ?: 0} Beds)"
        } else {
            listOfNotNull(
                bed?.label?.let { "Bed $it" },
                bed?.roomName
            ).joinToString(" · ")
        },
        status = status.toStudentBookingStatus(),
        moveInDate = moveInDate,
        durationMonths = durationMonths,
        imageUrl = property?.cover.toImageUrlOrNull(),
        ownerPhone = owner?.phone,
        canCallOrChat = status == BookingStatusDto.APPROVED || status == BookingStatusDto.MOVED_IN,
        bedId = bed?.id,
        isWholeProperty = isWholeProperty,
        bedsCount = bedsCount
    )

    fun OwnerRequestDto.toDomainOwnerRequest(): OwnerBookingRequest = OwnerBookingRequest(
        id = id,
        code = code,
        studentId = student?.id.orEmpty(),
        studentName = student?.fullName.orEmpty(),
        studentAvatarUrl = student?.image.toImageUrlOrNull(),
        isStudentVerified = student?.isVerified ?: false,
        university = student?.university.orEmpty(),
        major = student?.faculty.orEmpty(),
        propertyId = property?.id.orEmpty(),
        propertyTitle = property?.title.orEmpty(),
        roomName = if (isWholeProperty) "Whole Property" else bed?.roomName.orEmpty(),
        bedId = bed?.id.orEmpty(),
        bedName = if (isWholeProperty) "${bedsCount ?: 0} Beds" else bed?.label?.let { "Bed $it" }.orEmpty(),
        priceEgp = pricePerMonth,
        moveInDate = moveInDate,
        durationMonths = durationMonths,
        timeAgo = createdAt,
        status = status.toOwnerRequestStatus(),
        isWholeProperty = isWholeProperty,
        bedsCount = bedsCount
    )

    // ---------- Owner Dashboard & Occupancy ----------

    fun DashboardDto.toDomainStats(): OwnerDashboardStats = OwnerDashboardStats(
        totalListings = properties.total,
        activeListings = properties.active ?: 0,
        totalBeds = beds.total,
        bedsOpen = beds.available,
        occupiedBeds = beds.occupied,
        pendingBeds = beds.pending,
        monthlyRevenueEgp = 0,
        occupancyPercentage = occupancyRate.toInt(),
        occupancyTarget = occupancyTarget,
        pendingRequestsCount = pendingRequests
    )

    fun ActivityDto.toDomainActivity(): OwnerActivityItem = OwnerActivityItem(
        id = bookingId ?: propertyId ?: createdAt,
        title = if (type == "booking") "Booking Update" else "Property Update",
        description = message,
        timestamp = createdAt,
        type = type
    )

    fun OccupancyDto.toOwnerRooms(): List<OwnerRoom> = rooms.map { room ->
        OwnerRoom(
            id = room.id,
            roomName = room.name,
            bedCount = room.summary.total,
            roomType = room.label ?: "Standard",
            beds = room.beds.map { bed ->
                val tenantInfo = bed.tenant?.takeIf { bed.status == BedStatusDto.OCCUPIED }?.let { t ->
                    TenantInfo(
                        id = t.id,
                        name = t.fullName,
                        avatarUrl = t.image.toImageUrlOrNull(),
                        university = "",
                        major = "",
                        propertyId = property.id,
                        propertyTitle = property.title,
                        roomBedName = "${room.name} • Bed ${bed.label}",
                        moveInDate = bed.booking?.moveInDate.orEmpty(),
                        durationMonths = bed.booking?.durationMonths ?: 0,
                        monthlyRentEgp = bed.price,
                        phone = "",
                        status = TenantStatus.ACTIVE
                    )
                }
                OwnerBed(
                    id = bed.id,
                    bedName = "Bed ${bed.label}",
                    roomName = room.name,
                    status = bed.status.toDomainBedStatus(),
                    priceEgp = bed.price,
                    tenant = tenantInfo,
                    pendingStudentName = if (bed.status == BedStatusDto.PENDING) bed.tenant?.fullName else null,
                    pendingStudentAvatarUrl = if (bed.status == BedStatusDto.PENDING) bed.tenant?.image.toImageUrlOrNull() else null,
                    moveInDate = bed.booking?.moveInDate
                )
            }
        )
    }

    // ---------- Notification ----------

    fun NotificationDto.toDomainNotification(): NotificationItem {
        val today = java.time.LocalDate.now()
        val createdDate = runCatching {
            java.time.Instant.parse(createdAt).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        }.getOrNull()
        return NotificationItem(
            id = id,
            title = title,
            description = body,
            timestamp = formatRelativeTime(createdAt),
            isRead = isRead,
            groupHeader = if (createdDate == today) NotificationGroupHeader.TODAY else NotificationGroupHeader.EARLIER,
            iconType = when (type) {
                NotificationTypeDto.BOOKING -> "booking_approved"
                NotificationTypeDto.ROOMMATE -> "group_invite"
                NotificationTypeDto.MESSAGE -> "message"
                NotificationTypeDto.PROPERTY -> "verified"
                NotificationTypeDto.SYSTEM -> "verified"
            },
            type = type.wire,
            data = data.orEmpty(),
            createdAt = createdAt
        )
    }

    // ---------- Community ----------

    fun GroupDto.toDomainGroup(): RoommateGroup = RoommateGroup(
        id = id,
        title = name,
        priceEgp = rentPerPerson,
        university = university,
        area = area,
        description = description,
        currentMembers = members.size,
        maxMembers = maxMembers,
        badgeText = when {
            isFull -> "Full"
            maxMembers - members.size == 1 -> "1 Spot Left"
            else -> null
        },
        memberInitials = members.take(3).map { member ->
            member.fullName.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
                .take(2)
                .joinToString("")
        },
        extraMembersCount = (maxMembers - members.size).coerceAtLeast(0),
        creatorId = creatorId,
        membership = membership.wire,
        pendingRequests = requests.orEmpty().map { request ->
            RoommateRequest(
                id = request.id,
                fullName = request.fullName,
                imageUrl = request.image.toImageUrlOrNull()
            )
        },
        isFull = isFull
    )
}
