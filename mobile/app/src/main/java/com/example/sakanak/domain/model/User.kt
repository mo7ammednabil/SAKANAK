package com.example.sakanak.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val phone: String? = null,
    val city: String? = null,
    val role: UserRole = UserRole.STUDENT,
    val isEmailVerified: Boolean = false
)
