package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.feature.owner.propertydetails.OwnerPropertyDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerPropertyDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl(remoteDataSource = null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun addProperty(): String = repository.addProperty(
        AddPropertyFormState(
            title = "Dokki Student Flat",
            monthlyPriceEgp = "4500",
            universityProximity = "Cairo University",
            areaDistrict = "Dokki",
            address = "12 El-Tahrir St",
            bedroomsCount = 1,
            totalBedsCount = 1
        )
    ).getOrThrow()

    @Test
    fun loadPropertyDetails_loadsCreatedProperty() = runTest {
        val propertyId = addProperty()
        val viewModel = OwnerPropertyDetailsViewModel(repository, propertyId)

        testDispatcher.scheduler.advanceUntilIdle()

        val property = viewModel.uiState.value.property
        assertNotNull(property)
        assertEquals(propertyId, property?.id)
        assertEquals("Dokki Student Flat", property?.title)
    }

    @Test
    fun confirmMoveIn_onAvailableBedSetsError() = runTest {
        val propertyId = addProperty()
        val property = repository.getPropertyDetails(propertyId).first()
        val room = property!!.rooms.first()
        val bed = room.beds.first()

        val viewModel = OwnerPropertyDetailsViewModel(repository, propertyId)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.confirmMoveIn(room.id, bed.id)
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }
}
