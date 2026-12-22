package com.example.sakanak.feature.student

import com.example.sakanak.data.repository.StudentRepositoryImpl
import com.example.sakanak.domain.model.FilterOptions
import com.example.sakanak.domain.model.NotificationItem
import com.example.sakanak.feature.student.bookings.BookingsViewModel
import com.example.sakanak.feature.student.chats.ChatsViewModel
import com.example.sakanak.feature.student.community.CommunityViewModel
import com.example.sakanak.feature.student.explore.ExploreViewModel
import com.example.sakanak.feature.student.notifications.NotificationsViewModel
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StudentViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: StudentRepositoryImpl

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = StudentRepositoryImpl(remoteDataSource = null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun communityViewModel_startsEmptyAndCreatesGroup() = runTest {
        val vm = CommunityViewModel(repository)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.groups.isEmpty())

        vm.createGroup("New Study Group", "cairo_univ", "Dokki", "Quiet flat", "2500", "4")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.groups.size)
        assertEquals("New Study Group", vm.uiState.value.groups.first().title)
        assertNotNull(vm.uiState.value.actionMessage)
    }

    @Test
    fun communityViewModel_rejectsInvalidMaxMembers() = runTest {
        val vm = CommunityViewModel(repository)
        advanceUntilIdle()

        vm.createGroup("New Study Group", "cairo_univ", "Dokki", "Quiet flat", "2500", "9")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.groups.isEmpty())
        assertEquals("Members: 2–8", vm.uiState.value.errorMessage)
    }

    @Test
    fun communityViewModel_filtersGroupsByUniversity() = runTest {
        repository.createRoommateGroup(
            title = "Cairo Group",
            area = "Dokki",
            university = "Cairo University",
            priceEgp = 2500,
            description = "Quiet flat",
            maxMembers = 4
        )
        repository.createRoommateGroup(
            title = "Ain Shams Group",
            area = "Nasr City",
            university = "Ain Shams University",
            priceEgp = 2200,
            description = "Near campus",
            maxMembers = 4
        )

        val vm = CommunityViewModel(repository)
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.groups.size)

        vm.selectFilter("Ain Shams")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.groups.size)
        assertTrue(vm.uiState.value.groups.all { it.university.contains("Ain Shams", ignoreCase = true) })

        vm.selectFilter("All Groups")
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.groups.size)
    }

    @Test
    fun chatsViewModel_surfacesAssistantBackendFailure() = runTest {
        val vm = ChatsViewModel(repository)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.assistantTurns.isEmpty())
        assertEquals(
            listOf(
                "عايز سرير متاح للطلاب الذكور قريب من جامعة دمنهور",
                "شقة رخيصة فيها واي فاي ومكيف",
                "Cheap shared room near campus",
                "ازاي بدفع الإيجار؟"
            ),
            vm.uiState.value.suggestedQuestions
        )

        vm.sendSuggestedQuestion("كيف يمكنني حجز غرفة عبر تطبيق سكنك؟")
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.assistantTurns.size)
        assertTrue(vm.uiState.value.assistantTurns.single().error?.contains("live backend", ignoreCase = true) == true)
    }

    @Test
    fun notificationsViewModel_filtersByUnread() = runTest {
        repository.restoreNotification(
            NotificationItem("n1", "Booking Approved", "Your booking was approved.", "now", false),
            0
        )
        repository.restoreNotification(
            NotificationItem("n2", "Welcome", "Welcome to SAKANAK.", "1d ago", true),
            1
        )

        val vm = NotificationsViewModel(repository)
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.notifications.size)

        vm.selectFilter("Unread")
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.notifications.size)
        assertTrue(vm.uiState.value.notifications.all { !it.isRead })
    }

    @Test
    fun notificationsViewModel_marksNotificationAsRead() = runTest {
        val notification = NotificationItem("n1", "Booking Approved", "Your booking was approved.", "now", false)
        repository.restoreNotification(notification, 0)

        val vm = NotificationsViewModel(repository)
        advanceUntilIdle()

        val item = vm.uiState.value.notifications.first()
        vm.markAsRead(item.id)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.notifications.single { it.id == item.id }.isRead)
    }

    @Test
    fun bookingsViewModel_startsEmptyAndSwitchesTabs() = runTest {
        val vm = BookingsViewModel(repository)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.bookings.isEmpty())
        assertEquals(0, vm.uiState.value.selectedTab)

        vm.selectTab(1)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.selectedTab)
        assertTrue(vm.uiState.value.bookings.isEmpty())
    }

    @Test
    fun exploreViewModel_syncsQuickFiltersOnApply() = runTest {
        val vm = ExploreViewModel(repository)
        advanceUntilIdle()

        vm.applyFilters(FilterOptions(area = "Dokki", maxPriceEgp = 4000, requiresAc = true, requiresWifi = true))
        advanceUntilIdle()

        assertEquals("Dokki", vm.uiState.value.selectedAreaFilter)
        assertEquals(4000, vm.uiState.value.selectedMaxPriceFilter)
        assertTrue(vm.uiState.value.requiresAcFilter)
        assertTrue(vm.uiState.value.requiresWifiFilter)
    }

    @Test
    fun exploreViewModel_appliesWebsiteFilters() = runTest {
        val vm = ExploreViewModel(repository)
        advanceUntilIdle()

        vm.setPropertyType("sharedRoom")
        vm.setUniversity("cairo_univ")
        vm.setMaxPrice(4000)
        vm.setSort("priceAsc")
        vm.toggleAmenity("wifi")
        advanceUntilIdle()

        assertEquals("sharedRoom", vm.uiState.value.filterOptions.roomType)
        assertEquals("cairo_univ", vm.uiState.value.filterOptions.university)
        assertEquals(4000, vm.uiState.value.filterOptions.maxPriceEgp)
        assertEquals("priceAsc", vm.uiState.value.filterOptions.sort)
        assertTrue(vm.uiState.value.filterOptions.selectedAmenities.contains("wifi"))
    }

    @Test
    fun propertyDetailsViewModel_withUnknownProperty_staysEmpty() = runTest {
        val vm = PropertyDetailsViewModel(repository, "missing")
        advanceUntilIdle()

        assertNull(vm.uiState.value.property)
        assertNull(vm.uiState.value.selectedBed)
    }
}
