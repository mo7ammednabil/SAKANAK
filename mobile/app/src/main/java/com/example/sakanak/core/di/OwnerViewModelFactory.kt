package com.example.sakanak.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.sakanak.domain.repository.OwnerRepository
import com.example.sakanak.feature.owner.addproperty.AddPropertyViewModel
import com.example.sakanak.feature.owner.bookingrequests.OwnerRequestsViewModel
import com.example.sakanak.feature.owner.dashboard.OwnerDashboardViewModel
import com.example.sakanak.feature.owner.editproperty.EditPropertyViewModel
import com.example.sakanak.feature.owner.notifications.OwnerNotificationsViewModel
import com.example.sakanak.feature.owner.profile.OwnerProfileViewModel
import com.example.sakanak.feature.owner.properties.OwnerPropertiesViewModel
import com.example.sakanak.feature.owner.propertydetails.OwnerPropertyDetailsViewModel
import com.example.sakanak.feature.owner.tenants.OwnerTenantsViewModel

class OwnerViewModelFactory(
    private val repository: OwnerRepository,
    private val propertyId: String? = null
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(OwnerDashboardViewModel::class.java) -> {
                OwnerDashboardViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerPropertiesViewModel::class.java) -> {
                OwnerPropertiesViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerPropertyDetailsViewModel::class.java) -> {
                requireNotNull(propertyId) { "propertyId is required for OwnerPropertyDetailsViewModel" }
                OwnerPropertyDetailsViewModel(repository, propertyId) as T
            }
            modelClass.isAssignableFrom(EditPropertyViewModel::class.java) -> {
                requireNotNull(propertyId) { "propertyId is required for EditPropertyViewModel" }
                EditPropertyViewModel(repository, propertyId) as T
            }
            modelClass.isAssignableFrom(AddPropertyViewModel::class.java) -> {
                AddPropertyViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerRequestsViewModel::class.java) -> {
                OwnerRequestsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerTenantsViewModel::class.java) -> {
                OwnerTenantsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerNotificationsViewModel::class.java) -> {
                OwnerNotificationsViewModel(repository) as T
            }
            modelClass.isAssignableFrom(OwnerProfileViewModel::class.java) -> {
                OwnerProfileViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
