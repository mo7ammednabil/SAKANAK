package com.example.sakanak.domain.model

data class FilterOptions(
    val university: String? = null,
    val governorate: String? = null,
    val city: String? = null,
    val area: String? = null,              // e.g. "Dokki"
    val maxPriceEgp: Int? = null,           // e.g. 4000
    val bedroomsCount: Int? = null,
    val capacity: Int? = null,
    val roomType: String? = null,          // "Single", "Double", "Triple", "Quadruple", "Single Bed"
    val requiresAc: Boolean = false,
    val requiresWifi: Boolean = false,
    val requiresFurnished: Boolean = false,
    val selectedAmenities: Set<String> = emptySet(),
    val housingPolicies: Set<String> = emptySet(),
    val sort: String = "recommended"
)
