package com.example.sakanak.domain.model

enum class BedStatus {
    AVAILABLE,
    PENDING,
    OCCUPIED
}

enum class OwnerPropertyStatus {
    ACTIVE,
    UNDER_REVIEW,
    DRAFT,
    REJECTED,
    ARCHIVED,
    INACTIVE
}

enum class BookingRequestStatus {
    PENDING,
    APPROVED,
    REJECTED
}

enum class TenantStatus {
    ACTIVE,
    PENDING_MOVE_IN,
    MOVED_OUT
}

data class TenantInfo(
    val id: String,
    val name: String,
    val avatarUrl: String? = null,
    val university: String,
    val major: String,
    val propertyId: String,
    val propertyTitle: String,
    val roomBedName: String,
    val moveInDate: String,
    val durationMonths: Int,
    val monthlyRentEgp: Int,
    val phone: String,
    val status: TenantStatus = TenantStatus.ACTIVE
)

data class OwnerBed(
    val id: String,
    val bedName: String,               // e.g. "Bed A", "Bed B", "Bed C", "Bed D"
    val roomName: String,              // e.g. "Room 1", "Room 2"
    val status: BedStatus,
    val priceEgp: Int,
    val tenant: TenantInfo? = null,
    val pendingStudentName: String? = null,
    val pendingStudentAvatarUrl: String? = null,
    val pendingStudentNote: String? = null, // e.g. "Awaiting Signature", "Move-in Sep 1"
    val moveInDate: String? = null
)

data class OwnerRoom(
    val id: String,
    val roomName: String,              // e.g. "Room 1", "Room 2"
    val bedCount: Int = 0,
    val roomType: String = "",         // e.g. "Master", "Balcony", "Standard"
    val beds: List<OwnerBed> = emptyList()
)

data class OwnerProperty(
    val id: String,
    val title: String,                 // e.g. "Dokki 2-Bedroom Apartment" / "Dokki Student Flat"
    val description: String = "",       // e.g. "Spacious 2BR apartment for students"
    val priceEgp: Int,                 // e.g. 4500
    val propertyType: String = "Apartment",
    val status: OwnerPropertyStatus = OwnerPropertyStatus.ACTIVE,
    val rejectReason: String? = null,
    val isVerified: Boolean = false,
    val address: String,               // e.g. "12 El-Tahrir St, Dokki"
    val area: String,                  // e.g. "Dokki"
    val city: String,                  // e.g. "Giza"
    val governorate: String = "",
    val university: String = "",
    val distanceText: String = "",
    val distanceMinutes: Int? = null,
    val bedroomsCount: Int = 0,
    val totalBeds: Int = 0,
    val bedsAvailable: Int = 0,
    val bathroomsCount: Int = 0,
    val capacity: Int = 0,
    val hasAc: Boolean = false,
    val hasWifi: Boolean = false,
    val amenities: List<String> = emptyList(),
    val houseRules: List<String> = emptyList(),
    val genderPolicy: String = "any",
    val quietHoursFrom: String? = null,
    val images: List<String> = emptyList(),
    val rooms: List<OwnerRoom> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val liveLocationAddress: String? = null
) {
    val occupiedBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.OCCUPIED }

    val pendingBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.PENDING }

    val availableBedsCount: Int
        get() = rooms.flatMap { it.beds }.count { it.status == BedStatus.AVAILABLE }

    val totalBedsCount: Int
        get() = rooms.flatMap { it.beds }.size.takeIf { it > 0 } ?: totalBeds
}

data class OwnerBookingRequest(
    val id: String,
    val code: String = "",
    val studentId: String,
    val studentName: String,
    val studentAvatarUrl: String? = null,
    val isStudentVerified: Boolean = false,
    val university: String,            // e.g. "Cairo Univ"
    val major: String,                 // e.g. "Engineering"
    val propertyId: String,
    val propertyTitle: String,         // e.g. "Dokki 2BR"
    val roomName: String = "",
    val bedId: String = "",
    val bedName: String = "",
    val priceEgp: Int = 0,
    val moveInDate: String = "",
    val durationMonths: Int = 0,
    val timeAgo: String = "",
    val status: BookingRequestStatus = BookingRequestStatus.PENDING,
    val studentPhone: String? = null,
    val isWholeProperty: Boolean = false,
    val bedsCount: Int? = null
)

data class OwnerDashboardStats(
    val totalListings: Int = 0,
    val activeListings: Int = 0,
    val totalBeds: Int = 0,
    val bedsOpen: Int = 0,
    val occupiedBeds: Int = 0,
    val pendingBeds: Int = 0,
    val monthlyRevenueEgp: Int = 0,
    val occupancyPercentage: Int = 0,
    val occupancyTarget: Int = 85,
    val pendingRequestsCount: Int = 0
)

data class OwnerActivityItem(
    val id: String,
    val title: String,
    val description: String,
    val timestamp: String,
    val type: String = "booking"
)

data class AddPropertyBed(
    val priceEgp: Int,
    val label: String? = null
)

data class AddPropertyRoom(
    val name: String,
    val beds: List<AddPropertyBed>
)

data class AddPropertyFormState(
    val title: String = "",
    val description: String = "",
    val propertyType: String = "Apartment", // "Apartment" or "Shared Room"
    val monthlyPriceEgp: String = "",
    val universityProximity: String = "",
    val areaDistrict: String = "",
    val address: String = "",
    val city: String = "",
    val bedroomsCount: Int = 1,
    val totalBedsCount: Int = 1,
    val bathroomsCount: Int = 1,
    val rooms: List<AddPropertyRoom> = emptyList(),
    val isFurnished: Boolean = false,
    val hasAc: Boolean = false,
    val hasWifi: Boolean = false,
    val amenities: List<String> = emptyList(),
    val houseRules: List<String> = emptyList(),
    val imageUrls: List<String> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val latitudeText: String = "",
    val longitudeText: String = "",
    val distanceMinutes: Int = 10,
    val genderPolicy: String = "any",
    val quietHoursFrom: String = "22:00",
    val liveLocationAddress: String? = null,
    val isLocationServicesEnabled: Boolean = true,
    val currentStep: Int = 1
)
