package com.example.sakanak.domain.model

enum class UserRole {
    STUDENT,
    PROPERTY_OWNER;

    companion object {
        fun fromString(value: String?): UserRole {
            return when (value?.uppercase()) {
                "PROPERTY_OWNER", "OWNER" -> PROPERTY_OWNER
                else -> STUDENT
            }
        }
    }
}
