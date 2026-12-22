package com.example.sakanak.domain.model

data class StudentProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val university: String = "",
    val faculty: String = "",
    val gender: String = "",
    val avatarUrl: String? = null,
    val activeLeasesCount: Int = 0,
    val activeLeaseLocation: String = "",
    val savedCount: Int = 0,
    val tenantScore: Double = 0.0,
    val isLanguageEnglish: Boolean = true
)
