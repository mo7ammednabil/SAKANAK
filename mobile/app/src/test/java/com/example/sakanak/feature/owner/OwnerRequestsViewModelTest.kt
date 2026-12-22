package com.example.sakanak.feature.owner

import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.feature.owner.bookingrequests.OwnerRequestsViewModel
import com.example.sakanak.feature.owner.bookingrequests.RequestFilterTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OwnerRequestsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: OwnerRepositoryImpl
    private lateinit var viewModel: OwnerRequestsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = OwnerRepositoryImpl(remoteDataSource = null)
        viewModel = OwnerRequestsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun setFilter_updatesSelectedFilterAndKeepsEmptyList() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value.filteredRequests.isEmpty())

        viewModel.setFilter(RequestFilterTab.APPROVED)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(RequestFilterTab.APPROVED, viewModel.uiState.value.selectedFilter)
        assertTrue(viewModel.uiState.value.filteredRequests.isEmpty())
    }

    @Test
    fun approveRequest_setsErrorForUnknownRequest() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.approveRequest("missing")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }
}
