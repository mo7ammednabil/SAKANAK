package com.example.sakanak.data.repository

import com.example.sakanak.domain.model.AddPropertyFormState
import com.example.sakanak.domain.model.NotificationItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OwnerRepositoryTest {

    private lateinit var repository: OwnerRepositoryImpl

    @Before
    fun setUp() {
        repository = OwnerRepositoryImpl(remoteDataSource = null)
    }

    @Test
    fun getOwnerProperties_withoutBackend_returnsEmptyList() = runTest {
        assertTrue(repository.getOwnerProperties().first().isEmpty())
    }

    @Test
    fun getDashboardStats_withoutBackend_returnsZeros() = runTest {
        val stats = repository.getDashboardStats().first()
        assertEquals(0, stats.totalListings)
        assertEquals(0, stats.totalBeds)
        assertEquals(0, stats.monthlyRevenueEgp)
    }

    @Test
    fun approveBookingRequest_failsForUnknownRequest() = runTest {
        val result = repository.approveBookingRequest("missing")
        assertTrue(result.isFailure)
    }

    @Test
    fun rejectBookingRequest_failsForUnknownRequest() = runTest {
        val result = repository.rejectBookingRequest("missing")
        assertTrue(result.isFailure)
    }

    @Test
    fun addProperty_createsNewPropertyAndUpdatesList() = runTest {
        val formState = AddPropertyFormState(
            title = "New Sunset Apartment",
            monthlyPriceEgp = "5200",
            universityProximity = "Cairo University",
            areaDistrict = "Dokki, Giza",
            address = "12 El-Tahrir St"
        )

        val result = repository.addProperty(formState)
        assertTrue(result.isSuccess)

        val newId = result.getOrNull()
        assertNotNull(newId)

        val properties = repository.getOwnerProperties().first()
        assertEquals(1, properties.size)
        val addedProp = properties.find { it.id == newId }
        assertNotNull(addedProp)
        assertEquals("New Sunset Apartment", addedProp?.title)
    }

    @Test
    fun addProperty_generatesDynamicRoomsAndBedsFromInput() = runTest {
        val formState = AddPropertyFormState(
            title = "3BR Zamalek Flat",
            monthlyPriceEgp = "6000",
            universityProximity = "Cairo University",
            areaDistrict = "Zamalek, Cairo",
            address = "10 Brazil St",
            bedroomsCount = 3,
            totalBedsCount = 5,
            bathroomsCount = 2
        )

        val result = repository.addProperty(formState)
        assertTrue(result.isSuccess)

        val addedProp = repository.getPropertyDetails(result.getOrThrow()).first()
        assertNotNull(addedProp)
        assertEquals(3, addedProp?.rooms?.size)
        assertEquals(5, addedProp?.totalBedsCount)
        assertEquals(5, addedProp?.availableBedsCount)
    }

    @Test
    fun addProperty_rejectsIncompleteProperty() = runTest {
        val invalidForm = AddPropertyFormState(title = "", monthlyPriceEgp = "0")
        val result = repository.addProperty(invalidForm)
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_failsForUnknownProperty() = runTest {
        val result = repository.confirmRentalAgreementAndMoveIn("missing", "r1", "bed_a")
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmRentalAgreementAndMoveIn_failsWhenBedIsNotPending() = runTest {
        val propertyId = repository.addProperty(
            AddPropertyFormState(
                title = "Available Bed Flat",
                monthlyPriceEgp = "5000",
                universityProximity = "Cairo University",
                areaDistrict = "Dokki",
                address = "12 El-Tahrir St",
                bedroomsCount = 1,
                totalBedsCount = 1
            )
        ).getOrThrow()

        val property = repository.getPropertyDetails(propertyId).first()
        val room = property?.rooms?.first()
        val bed = room?.beds?.first()
        assertNotNull(room)
        assertNotNull(bed)

        val result = repository.confirmRentalAgreementAndMoveIn(propertyId, room!!.id, bed!!.id)
        assertTrue(result.isFailure)
    }

    @Test
    fun confirmMoveOut_failsForUnknownProperty() = runTest {
        val result = repository.confirmMoveOut("missing", "r1", "bed_a")
        assertTrue(result.isFailure)
    }

    @Test
    fun markOwnerNotificationAsRead_updatesState() = runTest {
        val notification = NotificationItem("n1", "Title", "Body", "now", false)
        repository.restoreNotification(notification, 0)

        val result = repository.markNotificationAsRead(notification.id)
        assertTrue(result.isSuccess)
        assertTrue(repository.getOwnerNotifications().first().single { it.id == notification.id }.isRead)
    }
}
