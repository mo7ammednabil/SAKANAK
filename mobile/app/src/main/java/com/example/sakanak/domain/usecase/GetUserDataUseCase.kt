package com.example.sakanak.domain.usecase

import com.example.sakanak.domain.model.User
import com.example.sakanak.domain.repository.UserRepository

class GetUserDataUseCase(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): User? {
        return userRepository.getCurrentUser()
    }
}
