package com.example.sakanak.domain.model

data class AvailableBed(
    val id: String,
    val name: String,             // e.g. "Bed A • Room 1"
    val roomName: String,         // e.g. "Room 1"
    val priceEgp: Int,            // e.g. 1800
    val isOccupied: Boolean = false
)

data class LandlordInfo(
    val id: String,
    val name: String,             // e.g. "Tarek Mansour"
    val isVerified: Boolean = false,
    val responseRate: String = "",
    val responseTime: String = "",
    val phone: String = "",
    val avatarUrl: String? = null
)

data class Property(
    val id: String,
    val title: String,            // e.g. "Sunny 2BR near Cairo University"
    val description: String = "",  // e.g. "Fully furnished student flat near Cairo Univ"
    val priceEgp: Int,            // e.g. 3850
    val pricePeriod: String = "month",
    val isVerified: Boolean = false,
    val rating: Double = 0.0,
    val badgeText: String? = null, // e.g. "Available", "1 Spot Left", "2 Beds Open"
    val propertyType: String = "", // "Entire Apt", "Single Bed", "Private Room", "Shared Bed"
    val area: String,              // e.g. "Dokki"
    val city: String,              // e.g. "Giza"
    val governorate: String = "",
    val university: String = "",
    val distanceText: String,      // e.g. "6 min walk to Metro", "10 min from Cairo University"
    val distanceMinutes: Int? = null,
    val bedroomsCount: Int = 0,
    val bedsCount: Int = 0,
    val bathroomsCount: Int = 0,
    val capacity: Int = 0,
    val isFurnished: Boolean = false,
    val hasAc: Boolean = false,
    val hasWifi: Boolean = false,
    val amenities: List<String> = emptyList(),
    val houseRules: List<String> = emptyList(),
    val genderPolicy: String = "any",
    val quietHoursFrom: String? = null,
    val images: List<String> = emptyList(),
    val availableBeds: List<AvailableBed> = emptyList(),
    val landlord: LandlordInfo? = null,
    val isFavorite: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val liveLocationAddress: String? = null,
    val wholeProperty: WholePropertyInfo? = null
)

data class WholePropertyInfo(
    val canBook: Boolean = false,
    val bedsCount: Int = 0,
    val pricePerMonth: Int = 0
)
