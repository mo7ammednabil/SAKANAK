package com.example.sakanak.data.remote.datasource

import com.example.sakanak.core.network.Outcome
import com.example.sakanak.core.network.api.AdminApi
import com.example.sakanak.core.network.api.AssistantApi
import com.example.sakanak.core.network.api.AuthApi
import com.example.sakanak.core.network.api.BookingApi
import com.example.sakanak.core.network.api.CommunityApi
import com.example.sakanak.core.network.api.FavoriteApi
import com.example.sakanak.core.network.api.NotificationApi
import com.example.sakanak.core.network.api.OccupancyApi
import com.example.sakanak.core.network.api.PropertyApi
import com.example.sakanak.core.network.api.RootApi
import com.example.sakanak.core.network.api.UserApi
import com.example.sakanak.core.network.safeApiCall
import com.example.sakanak.core.network.safeApiCallUnit
import com.example.sakanak.data.remote.dto.AddBedRequest
import com.example.sakanak.data.remote.dto.AddRoomRequest
import com.example.sakanak.data.remote.dto.AddRoomResultDto
import com.example.sakanak.data.remote.dto.AssistantHealthDto
import com.example.sakanak.data.remote.dto.AssistantSearchDto
import com.example.sakanak.data.remote.dto.AssistantSearchRequest
import com.example.sakanak.data.remote.dto.AssistantSyncResultDto
import com.example.sakanak.data.remote.dto.AuthUserDto
import com.example.sakanak.data.remote.dto.BedRawDto
import com.example.sakanak.data.remote.dto.BookingRawDto
import com.example.sakanak.data.remote.dto.BookingStateDto
import com.example.sakanak.data.remote.dto.ConfirmOtpRequest
import com.example.sakanak.data.remote.dto.CreateBookingRequest
import com.example.sakanak.data.remote.dto.CreateWholePropertyBookingRequest
import com.example.sakanak.data.remote.dto.CreateFaqRequest
import com.example.sakanak.data.remote.dto.CreateGroupRequest
import com.example.sakanak.data.remote.dto.CreatePropertyRequest
import com.example.sakanak.data.remote.dto.DashboardDto
import com.example.sakanak.data.remote.dto.DeletePhotosRequest
import com.example.sakanak.data.remote.dto.EmailRequest
import com.example.sakanak.data.remote.dto.FaqDto
import com.example.sakanak.data.remote.dto.FavoriteStateDto
import com.example.sakanak.data.remote.dto.GroupDto
import com.example.sakanak.data.remote.dto.IdDto
import com.example.sakanak.data.remote.dto.LoginDataDto
import com.example.sakanak.data.remote.dto.LoginRequest
import com.example.sakanak.data.remote.dto.LogoutRequest
import com.example.sakanak.data.remote.dto.MineDto
import com.example.sakanak.data.remote.dto.MyBookingsDto
import com.example.sakanak.data.remote.dto.NotificationDto
import com.example.sakanak.data.remote.dto.NotificationPageDto
import com.example.sakanak.data.remote.dto.OccupancyDto
import com.example.sakanak.data.remote.dto.OwnerRequestsDto
import com.example.sakanak.data.remote.dto.PagedDto
import com.example.sakanak.data.remote.dto.ProfileDto
import com.example.sakanak.data.remote.dto.PropertyCardDto
import com.example.sakanak.data.remote.dto.PropertyDetailsDto
import com.example.sakanak.data.remote.dto.PropertyRawDto
import com.example.sakanak.data.remote.dto.RejectBookingRequest
import com.example.sakanak.data.remote.dto.ResetPasswordRequest
import com.example.sakanak.data.remote.dto.ReviewPropertyRequest
import com.example.sakanak.data.remote.dto.ReviewQueueItemDto
import com.example.sakanak.data.remote.dto.ReviewResultDto
import com.example.sakanak.data.remote.dto.RoleDto
import com.example.sakanak.data.remote.dto.RootWelcomeResponse
import com.example.sakanak.data.remote.dto.SignupRequest
import com.example.sakanak.data.remote.dto.SwitchRoleRequest
import com.example.sakanak.data.remote.dto.UnreadCountDto
import com.example.sakanak.data.remote.dto.UpdateBedRequest
import com.example.sakanak.data.remote.dto.UpdateFaqRequest
import com.example.sakanak.data.remote.dto.UpdateProfileRequest
import com.example.sakanak.data.remote.dto.UpdatePropertyRequest
import com.example.sakanak.data.remote.dto.UpdatedCountDto
import com.example.sakanak.data.remote.dto.VerifyUserRequest
import com.example.sakanak.data.remote.dto.VerifyUserResponseDto
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response

/**
 * Central remote data source wrapping all 66 SAKANAK backend endpoints.
 * Note: `POST /user/rotate-token` is invoked directly by `TokenAuthenticator` via `RefreshApi`.
 */
class RemoteDataSource(
    private val rootApi: RootApi,
    private val authApi: AuthApi,
    private val userApi: UserApi,
    private val propertyApi: PropertyApi,
    private val favoriteApi: FavoriteApi,
    private val bookingApi: BookingApi,
    private val occupancyApi: OccupancyApi,
    private val notificationApi: NotificationApi,
    private val assistantApi: AssistantApi,
    private val communityApi: CommunityApi,
    private val adminApi: AdminApi
) {
    // ---------- Root (1) ----------
    suspend fun welcome(): Response<RootWelcomeResponse> = rootApi.welcome()

    // ---------- Auth (6) ----------
    suspend fun signup(request: SignupRequest): Outcome<AuthUserDto> =
        safeApiCall { authApi.signup(request) }

    suspend fun confirmOtp(request: ConfirmOtpRequest): Outcome<Unit> =
        safeApiCallUnit { authApi.confirmOtp(request) }

    suspend fun resendOtp(request: EmailRequest): Outcome<Unit> =
        safeApiCallUnit { authApi.resendOtp(request) }

    suspend fun login(request: LoginRequest): Outcome<LoginDataDto> =
        safeApiCall { authApi.login(request) }

    suspend fun forgotPassword(request: EmailRequest): Outcome<Unit> =
        safeApiCallUnit { authApi.forgotPassword(request) }

    suspend fun updatePassword(request: ResetPasswordRequest): Outcome<Unit> =
        safeApiCallUnit { authApi.updatePassword(request) }

    // ---------- User (6 + 1 rotateToken + 1 admin verifyUser) ----------
    suspend fun getProfile(): Outcome<ProfileDto> =
        safeApiCall { userApi.profile() }

    suspend fun updateProfile(request: UpdateProfileRequest): Outcome<ProfileDto> =
        safeApiCall { userApi.updateProfile(request) }

    suspend fun switchRole(request: SwitchRoleRequest): Outcome<RoleDto> =
        safeApiCall { userApi.switchRole(request) }

    suspend fun logout(request: LogoutRequest = LogoutRequest()): Outcome<Unit> =
        safeApiCallUnit { userApi.logout(request) }

    suspend fun uploadProfileImage(attachment: MultipartBody.Part): Outcome<String> =
        safeApiCall { userApi.uploadProfileImage(attachment) }

    suspend fun getImage(key: String): Response<ResponseBody> =
        userApi.image(key)

    // ---------- Property (17 + 2 admin) ----------
    suspend fun exploreProperties(
        search: String? = null,
        areas: String? = null,
        university: String? = null,
        minPrice: Int? = null,
        maxPrice: Int? = null,
        bedrooms: Int? = null,
        capacity: Int? = null,
        type: String? = null,
        amenities: String? = null,
        sort: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<PagedDto<PropertyCardDto>> = safeApiCall {
        propertyApi.explore(
            search = search,
            areas = areas,
            university = university,
            minPrice = minPrice,
            maxPrice = maxPrice,
            bedrooms = bedrooms,
            capacity = capacity,
            type = type,
            amenities = amenities,
            sort = sort,
            page = page,
            limit = limit
        )
    }

    suspend fun getRecommendedProperties(limit: Int? = null): Outcome<List<PropertyCardDto>> =
        safeApiCall { propertyApi.recommended(limit) }

    suspend fun getRecentProperties(limit: Int? = null): Outcome<List<PropertyCardDto>> =
        safeApiCall { propertyApi.recent(limit) }

    suspend fun getPropertyDetails(propertyId: String): Outcome<PropertyDetailsDto> =
        safeApiCall { propertyApi.details(propertyId) }

    suspend fun getMyProperties(
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<MineDto> = safeApiCall { propertyApi.mine(status, page, limit) }

    suspend fun getOwnerDashboard(): Outcome<DashboardDto> =
        safeApiCall { propertyApi.dashboard() }

    suspend fun createProperty(request: CreatePropertyRequest): Outcome<PropertyRawDto> =
        safeApiCall { propertyApi.create(request) }

    suspend fun updateProperty(propertyId: String, request: UpdatePropertyRequest): Outcome<PropertyRawDto> =
        safeApiCall { propertyApi.update(propertyId, request) }

    suspend fun deleteProperty(propertyId: String): Outcome<Unit> =
        safeApiCallUnit { propertyApi.delete(propertyId) }

    suspend fun submitProperty(propertyId: String): Outcome<PropertyRawDto> =
        safeApiCall { propertyApi.submit(propertyId) }

    suspend fun addRoom(propertyId: String, request: AddRoomRequest): Outcome<AddRoomResultDto> =
        safeApiCall { propertyApi.addRoom(propertyId, request) }

    suspend fun deleteRoom(propertyId: String, roomId: String): Outcome<Unit> =
        safeApiCallUnit { propertyApi.deleteRoom(propertyId, roomId) }

    suspend fun addBed(propertyId: String, roomId: String, request: AddBedRequest): Outcome<BedRawDto> =
        safeApiCall { propertyApi.addBed(propertyId, roomId, request) }

    suspend fun updateBed(propertyId: String, bedId: String, request: UpdateBedRequest): Outcome<BedRawDto> =
        safeApiCall { propertyApi.updateBed(propertyId, bedId, request) }

    suspend fun deleteBed(propertyId: String, bedId: String): Outcome<Unit> =
        safeApiCallUnit { propertyApi.deleteBed(propertyId, bedId) }

    suspend fun uploadPropertyPhotos(propertyId: String, photos: List<MultipartBody.Part>): Outcome<List<String>> =
        safeApiCall { propertyApi.uploadPhotos(propertyId, photos) }

    suspend fun deletePropertyPhotos(propertyId: String, request: DeletePhotosRequest): Outcome<List<String>> =
        safeApiCall { propertyApi.deletePhotos(propertyId, request) }

    // ---------- Favorite (3) ----------
    suspend fun getFavorites(page: Int? = null, limit: Int? = null): Outcome<PagedDto<PropertyCardDto>> =
        safeApiCall { favoriteApi.list(page, limit) }

    suspend fun addFavorite(propertyId: String): Outcome<FavoriteStateDto> =
        safeApiCall { favoriteApi.add(propertyId) }

    suspend fun removeFavorite(propertyId: String): Outcome<FavoriteStateDto> =
        safeApiCall { favoriteApi.remove(propertyId) }

    // ---------- Booking (7) ----------
    suspend fun createBooking(request: CreateBookingRequest): Outcome<BookingRawDto> =
        safeApiCall { bookingApi.create(request) }

    suspend fun createWholePropertyBooking(request: CreateWholePropertyBookingRequest): Outcome<BookingRawDto> =
        safeApiCall { bookingApi.createWholeProperty(request) }

    suspend fun getMyBookings(
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<MyBookingsDto> = safeApiCall { bookingApi.mine(status, page, limit) }

    suspend fun getBookingRequests(
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<OwnerRequestsDto> = safeApiCall { bookingApi.requests(status, page, limit) }

    suspend fun approveBooking(bookingId: String): Outcome<BookingRawDto> =
        safeApiCall { bookingApi.approve(bookingId) }

    suspend fun rejectBooking(
        bookingId: String,
        request: RejectBookingRequest = RejectBookingRequest()
    ): Outcome<BookingRawDto> = safeApiCall { bookingApi.reject(bookingId, request) }

    suspend fun cancelBooking(bookingId: String): Outcome<BookingStateDto> =
        safeApiCall { bookingApi.cancel(bookingId) }

    // ---------- Occupancy (4) ----------
    suspend fun getOccupancyBoard(propertyId: String): Outcome<OccupancyDto> =
        safeApiCall { occupancyApi.board(propertyId) }

    suspend fun exportOccupancyCsv(propertyId: String): Response<ResponseBody> =
        occupancyApi.exportCsv(propertyId)

    suspend fun confirmMoveIn(bedId: String): Outcome<BedRawDto> =
        safeApiCall { occupancyApi.moveIn(bedId) }

    suspend fun confirmMoveOut(bedId: String): Outcome<BedRawDto> =
        safeApiCall { occupancyApi.moveOut(bedId) }

    // ---------- Notification (4) ----------
    suspend fun getNotifications(
        filter: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<NotificationPageDto> = safeApiCall { notificationApi.list(filter, page, limit) }

    suspend fun getUnreadNotificationCount(): Outcome<UnreadCountDto> =
        safeApiCall { notificationApi.unreadCount() }

    suspend fun markAllNotificationsRead(): Outcome<UpdatedCountDto> =
        safeApiCall { notificationApi.readAll() }

    suspend fun markNotificationRead(notificationId: String): Outcome<NotificationDto> =
        safeApiCall { notificationApi.markRead(notificationId) }

    // ---------- Assistant (1 student + 6 admin) ----------
    suspend fun assistantSearch(request: AssistantSearchRequest): Outcome<AssistantSearchDto> =
        safeApiCall { assistantApi.search(request) }

    // ---------- Community (8) ----------
    suspend fun getGroups(
        search: String? = null,
        university: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Outcome<PagedDto<GroupDto>> = safeApiCall { communityApi.list(search, university, page, limit) }

    suspend fun createGroup(request: CreateGroupRequest): Outcome<GroupDto> =
        safeApiCall { communityApi.create(request) }

    suspend fun getGroup(groupId: String): Outcome<GroupDto> =
        safeApiCall { communityApi.get(groupId) }

    suspend fun joinGroup(groupId: String): Outcome<GroupDto> =
        safeApiCall { communityApi.join(groupId) }

    suspend fun acceptGroupRequest(groupId: String, userId: String): Outcome<GroupDto> =
        safeApiCall { communityApi.accept(groupId, userId) }

    suspend fun declineGroupRequest(groupId: String, userId: String): Outcome<GroupDto> =
        safeApiCall { communityApi.decline(groupId, userId) }

    suspend fun leaveGroup(groupId: String): Outcome<GroupDto> =
        safeApiCall { communityApi.leave(groupId) }

    suspend fun deleteGroup(groupId: String): Outcome<IdDto> =
        safeApiCall { communityApi.delete(groupId) }

    // ---------- Admin (9) ----------
    suspend fun verifyUser(userId: String, request: VerifyUserRequest): Outcome<VerifyUserResponseDto> =
        safeApiCall { adminApi.verifyUser(userId, request) }

    suspend fun getReviewQueue(page: Int? = null, limit: Int? = null): Outcome<PagedDto<ReviewQueueItemDto>> =
        safeApiCall { adminApi.reviewQueue(page, limit) }

    suspend fun reviewProperty(propertyId: String, request: ReviewPropertyRequest): Outcome<ReviewResultDto> =
        safeApiCall { adminApi.reviewProperty(propertyId, request) }

    suspend fun syncAssistant(): Outcome<AssistantSyncResultDto> =
        safeApiCall { adminApi.syncAssistant() }

    suspend fun getAssistantHealth(): Outcome<AssistantHealthDto> =
        safeApiCall { adminApi.assistantHealth() }

    suspend fun listFaqs(page: Int? = null, limit: Int? = null): Outcome<PagedDto<FaqDto>> =
        safeApiCall { adminApi.listFaqs(page, limit) }

    suspend fun createFaq(request: CreateFaqRequest): Outcome<FaqDto> =
        safeApiCall { adminApi.createFaq(request) }

    suspend fun updateFaq(faqId: String, request: UpdateFaqRequest): Outcome<FaqDto> =
        safeApiCall { adminApi.updateFaq(faqId, request) }

    suspend fun deleteFaq(faqId: String): Outcome<IdDto> =
        safeApiCall { adminApi.deleteFaq(faqId) }
}
