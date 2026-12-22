package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.feature.owner.addproperty.AddPropertyViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AddPropertyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl
    private lateinit var viewModel: AddPropertyViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl(remoteDataSource = null)
        viewModel = AddPropertyViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun updateTitle_enforcesTitleLengthLimit() {
        val longTitle = "A".repeat(101)
        viewModel.updateTitle(longTitle)
        assertEquals("", viewModel.uiState.value.formState.title)

        val validTitle = "Sunny Dokki Flat"
        viewModel.updateTitle(validTitle)
        assertEquals(validTitle, viewModel.uiState.value.formState.title)
    }

    @Test
    fun updatePropertyType_updatesFormState() {
        viewModel.updatePropertyType("Shared Room")
        assertEquals("Shared Room", viewModel.uiState.value.formState.propertyType)
    }

    @Test
    fun submitProperty_validatesEmptyTitle() = runTest {
        viewModel.submitProperty()
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun submitProperty_submitsSuccessfullyWithValidData() = runTest {
        viewModel.updateTitle("New Dokki Flat")
        viewModel.updatePrice("4800")
        viewModel.updateUniversity("Cairo University")
        viewModel.updateArea("Dokki")
        viewModel.updateCity("Giza")
        viewModel.updateAddress("12 El-Tahrir St")
        viewModel.updateLatitude("30.0444")
        viewModel.updateLongitude("31.2357")
        viewModel.toggleAmenity("Kitchen")
        viewModel.addUploadedPhotos(listOf("content://photo1", "content://photo2", "content://photo3"))
        viewModel.addRoom("Room 1", listOf(4800))
        viewModel.submitProperty()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertNotNull(viewModel.uiState.value.createdPropertyId)
    }

    @Test
    fun nextStep_blocksAdvancingWhenStep1IsInvalid() {
        viewModel.nextStep()
        assertEquals(1, viewModel.uiState.value.formState.currentStep)
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.updateTitle("Valid Title")
        viewModel.updatePrice("0")
        viewModel.nextStep()
        assertEquals(1, viewModel.uiState.value.formState.currentStep)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun multiStepNavigation_preservesEnteredFormDataAcrossAllFiveSteps() = runTest {
        viewModel.updateTitle("Maadi 3BR Student Flat")
        viewModel.updatePrice("5400")
        viewModel.nextStep()
        assertEquals(2, viewModel.uiState.value.formState.currentStep)

        viewModel.updateUniversity("Cairo University")
        viewModel.updateArea("Maadi, Cairo")
        viewModel.updateCity("Cairo")
        viewModel.updateAddress("15 Road 9, Maadi")
        viewModel.updateLatitude("29.9602")
        viewModel.updateLongitude("31.2569")
        viewModel.nextStep()
        assertEquals(3, viewModel.uiState.value.formState.currentStep)

        viewModel.updateBedroomsCount(3)
        viewModel.updateTotalBedsCount(5)
        viewModel.addRoom("Room 1", listOf(5400, 5400))
        viewModel.addRoom("Room 2", listOf(5400, 5400))
        viewModel.addRoom("Room 3", listOf(5400))
        viewModel.nextStep()
        assertEquals(4, viewModel.uiState.value.formState.currentStep)

        viewModel.addUploadedPhotos(listOf("content://photo1", "content://photo2", "content://photo3"))
        viewModel.nextStep()
        assertEquals(5, viewModel.uiState.value.formState.currentStep)

        viewModel.previousStep()
        assertEquals(4, viewModel.uiState.value.formState.currentStep)
        viewModel.nextStep()
        assertEquals(5, viewModel.uiState.value.formState.currentStep)

        val form = viewModel.uiState.value.formState
        assertEquals("Maadi 3BR Student Flat", form.title)
        assertEquals("5400", form.monthlyPriceEgp)
        assertEquals(3, form.bedroomsCount)
        assertEquals(5, form.totalBedsCount)
        assertTrue(form.imageUrls.size >= 3)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.submitProperty()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isSubmitting)
    }
}
