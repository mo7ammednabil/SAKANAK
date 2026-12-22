package com.example.sakanak.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.repository.StudentRepository
import com.example.sakanak.domain.repository.UserRepository
import com.example.sakanak.feature.student.bookings.BookingsViewModel
import com.example.sakanak.feature.student.chats.ChatsViewModel
import com.example.sakanak.feature.student.community.CommunityViewModel
import com.example.sakanak.feature.student.explore.ExploreViewModel
import com.example.sakanak.feature.student.favorites.FavoritesViewModel
import com.example.sakanak.feature.student.home.StudentHomeViewModel
import com.example.sakanak.feature.student.notifications.NotificationsViewModel
import com.example.sakanak.feature.student.profile.ProfileViewModel
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsViewModel

class StudentViewModelFactory(
    private val repository: StudentRepository,
    private val propertyId: String? = null,
    private val userRepository: UserRepository = UserRepositoryImpl()
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(StudentHomeViewModel::class.java) -> {
                StudentHomeViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ExploreViewModel::class.java) -> {
                ExploreViewModel(repository) as T
            }
            modelClass.isAssignableFrom(PropertyDetailsViewModel::class.java) -> {
                requireNotNull(propertyId) { "propertyId required for PropertyDetailsViewModel" }
                PropertyDetailsViewModel(repository, propertyId) as T
            }
            modelClass.isAssignableFrom(CommunityViewModel::class.java) -> {
                CommunityViewModel(repository) as T
            }
            modelClass.isAssignableFrom(BookingsViewModel::class.java) -> {
                BookingsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ChatsViewModel::class.java) -> {
                ChatsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(NotificationsViewModel::class.java) -> {
                NotificationsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(repository, userRepository = userRepository) as T
            }
            modelClass.isAssignableFrom(FavoritesViewModel::class.java) -> {
                FavoritesViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
