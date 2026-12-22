package com.example.sakanak.data.mapper

import com.example.sakanak.domain.model.User

object UserMapper {
    fun mapToDomain(id: String, name: String, email: String): User {
        return User(id = id, name = name, email = email)
    }
}
