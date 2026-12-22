package com.example.sakanak.data

import com.example.sakanak.core.common.UniversityMapper
import com.example.sakanak.data.mapper.BackendMappers.toDomainGroup
import com.example.sakanak.data.mapper.BackendMappers.toDomainAssistantSearch
import com.example.sakanak.data.mapper.BackendMappers.toDomainNotification
import com.example.sakanak.data.mapper.BackendMappers.toDomainProperty
import com.example.sakanak.data.remote.dto.AmenityDto
import com.example.sakanak.data.remote.dto.AssistantSearchRequest
import com.example.sakanak.data.remote.dto.AssistantSearchDto
import com.example.sakanak.data.remote.dto.AssistantResultDto
import com.example.sakanak.data.remote.dto.AssistantBedDto
import com.example.sakanak.data.remote.dto.AssistantFaqDto
import com.example.sakanak.data.remote.dto.AssistantTypeDto
import com.example.sakanak.data.remote.dto.BackendLanguage
import com.example.sakanak.data.remote.dto.BackendRole
import com.example.sakanak.data.remote.dto.GenderPolicyDto
import com.example.sakanak.data.remote.dto.GroupDto
import com.example.sakanak.data.remote.dto.HouseRuleDto
import com.example.sakanak.data.remote.dto.LatLngDto
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.MembershipDto
import com.example.sakanak.data.remote.dto.NotificationDto
import com.example.sakanak.data.remote.dto.NotificationTypeDto
import com.example.sakanak.data.remote.dto.PersonDto
import com.example.sakanak.data.remote.dto.PropertyDetailsDto
import com.example.sakanak.data.remote.dto.PropertyStatusDto
import com.example.sakanak.data.remote.dto.PropertyTypeDto
import com.example.sakanak.data.remote.dto.SignupRequest
import com.example.sakanak.data.remote.dto.UpdatePropertyRequest
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IntegrationContractTest {

    @Test
    fun assistantResponseMapping_preservesMessageAndPolymorphicResults() {
        val response = AssistantSearchDto(
            query = "bed near campus",
            language = BackendLanguage.AR,
            message = "I found a matching bed",
            total = 2,
            results = listOf(
                AssistantResultDto(
                    type = AssistantTypeDto.BED,
                    bed = AssistantBedDto(
                        id = "bed1",
                        label = "A",
                        price = 1500,
                        roomName = "Room 1"
                    )
                ),
                AssistantResultDto(
                    type = AssistantTypeDto.FAQ,
                    faq = AssistantFaqDto(
                        id = "faq1",
                        question = "How do I pay?",
                        answer = "Use the booking flow."
                    )
                )
            )
        ).toDomainAssistantSearch()

        assertEquals("ar", response.language)
        assertEquals("I found a matching bed", response.message)
        assertEquals(2, response.total)
        assertEquals("A", response.results[0].bed?.label)
        assertEquals("How do I pay?", response.results[1].faq?.question)
    }

    @Test
    fun assistantSearchRequest_serializesWebsiteFields() {
        val json = GsonBuilder().create().toJson(
            AssistantSearchRequest(
                query = "bed near campus",
                type = AssistantTypeDto.BED,
                university = "cairo_univ",
                maxPrice = 2000,
                genderPolicy = GenderPolicyDto.FEMALE,
                availableOnly = true,
                limit = 5
            )
        )

        assertTrue(json.contains("\"query\":\"bed near campus\""))
        assertTrue(json.contains("\"type\":\"bed\""))
        assertTrue(json.contains("\"university\":\"cairo_univ\""))
        assertTrue(json.contains("\"maxPrice\":2000"))
        assertTrue(json.contains("\"genderPolicy\":\"female\""))
        assertTrue(json.contains("\"availableOnly\":true"))
        assertTrue(json.contains("\"limit\":5"))
    }

    @Test
    fun signupRequest_doesNotSendUnsupportedFcmField() {
        val json = GsonBuilder().create().toJson(
            SignupRequest(
                role = BackendRole.STUDENT,
                fullName = "Student",
                email = "student@example.com",
                phone = "01012345678",
                password = "Str0ng!Pass"
            )
        )

        assertFalse(json.contains("FCM"))
        assertFalse(json.contains("fcmToken"))
    }

    @Test
    fun loginRequest_serializesFcmTokenWithExpectedKey() {
        val json = GsonBuilder().create().toJson(
            LoginRequest(
                identifier = "student@example.com",
                password = "Str0ng!Pass",
                fcmToken = "test-fcm-token"
            )
        )

        assertTrue(json.contains("\"FCM\":\"test-fcm-token\""))
    }

    @Test
    fun universityMapper_usesExactBackendWireValues() {
        assertEquals("cairo_univ", UniversityMapper.toWire("Cairo University"))
        assertEquals("suez_canal", UniversityMapper.toWire("Suez Canal University"))
        assertEquals("du_nati", UniversityMapper.toWire("du_nati"))
    }

    @Test
    fun updatePropertyRequest_serializesAllSupportedFields() {
        val json = GsonBuilder().create().toJson(
            UpdatePropertyRequest(
                type = PropertyTypeDto.SHARED_ROOM,
                university = "cairo_univ",
                city = "Giza",
                distanceMinutes = 10,
                location = LatLngDto(30.1, 31.2),
                genderPolicy = GenderPolicyDto.ANY,
                bathrooms = 2,
                amenities = listOf(AmenityDto.WIFI, AmenityDto.AC),
                houseRules = listOf(HouseRuleDto.NO_SMOKING),
                quietHoursFrom = "22:00"
            )
        )

        assertTrue(json.contains("\"university\":\"cairo_univ\""))
        assertTrue(json.contains("\"type\":\"sharedRoom\""))
        assertTrue(json.contains("\"city\":\"Giza\""))
        assertTrue(json.contains("\"distanceMinutes\":10"))
        assertTrue(json.contains("\"location\":{\"lat\":30.1,\"lng\":31.2}"))
        assertTrue(json.contains("\"genderPolicy\":\"any\""))
        assertTrue(json.contains("\"bathrooms\":2"))
        assertTrue(json.contains("\"amenities\":[\"wifi\",\"ac\"]"))
        assertTrue(json.contains("\"houseRules\":[\"noSmoking\"]"))
        assertTrue(json.contains("\"quietHoursFrom\":\"22:00\""))
    }

    @Test
    fun propertyDetails_mapping_preservesSupportedFields() {
        val property = PropertyDetailsDto(
            id = "p1",
            title = "Test property",
            type = PropertyTypeDto.APARTMENT,
            price = 1000,
            status = PropertyStatusDto.ACTIVE,
            distanceMinutes = 12,
            genderPolicy = GenderPolicyDto.FEMALE,
            bathrooms = 1,
            bedrooms = 2,
            bedsTotal = 3,
            bedsAvailable = 2,
            quietHoursFrom = "23:00"
        ).toDomainProperty()

        assertEquals(12, property.distanceMinutes)
        assertEquals("female", property.genderPolicy)
        assertEquals("23:00", property.quietHoursFrom)
    }

    @Test
    fun groupMapping_preservesMembershipAndPendingRequests() {
        val group = GroupDto(
            id = "g1",
            name = "Test group",
            university = "cairo_univ",
            area = "Dokki",
            rentPerPerson = 1000,
            maxMembers = 4,
            creatorId = "owner",
            membership = MembershipDto.CREATOR,
            requests = listOf(PersonDto(id = "u1", fullName = "Student")),
            createdAt = "2026-12-12T10:00:00Z"
        ).toDomainGroup()

        assertEquals("creator", group.membership)
        assertEquals(1, group.pendingRequests.size)
        assertEquals("u1", group.pendingRequests.single().id)
    }

    @Test
    fun notificationMapping_preservesTypeAndData() {
        val notification = NotificationDto(
            id = "n1",
            type = NotificationTypeDto.BOOKING,
            title = "Booking approved",
            body = "Your request was approved.",
            data = mapOf("bookingId" to "b1"),
            createdAt = "2026-12-12T10:00:00Z"
        ).toDomainNotification()

        assertEquals("booking", notification.type)
        assertEquals("b1", notification.data["bookingId"])
    }
}
