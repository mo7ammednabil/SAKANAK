package com.example.sakanak.core.navigation

import java.net.URLEncoder

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Login : Screen("login")
    data object Signup : Screen("signup")
    data object ConfirmEmail : Screen("confirm_email/{email}") {
        fun createRoute(email: String): String = "confirm_email/${URLEncoder.encode(email, "UTF-8")}"
    }
    data object ForgotPassword : Screen("forgot_password")

    // Student Screens
    data object StudentHome : Screen("student_home")
    data object Explore : Screen("explore")
    data object Community : Screen("community")
    data object Chats : Screen("chats")
    data object ChatDetail : Screen("chat_detail/{chatId}") {
        fun createRoute(chatId: String) = "chat_detail/$chatId"
    }
    data object Profile : Screen("profile")
    data object Notifications : Screen("notifications")
    data object PropertyDetails : Screen("property_details/{propertyId}") {
        fun createRoute(propertyId: String) = "property_details/$propertyId"
    }
    data object Bookings : Screen("bookings")
    data object Favorites : Screen("favorites")

    // Owner Screens
    data object OwnerHome : Screen("owner_home")
    data object OwnerDashboard : Screen("owner_dashboard")
    data object OwnerProperties : Screen("owner_properties")
    data object OwnerAddProperty : Screen("owner_add_property")
    data object OwnerPropertyDetails : Screen("owner_property_details/{propertyId}") {
        fun createRoute(propertyId: String) = "owner_property_details/$propertyId"
    }
    data object OwnerRequests : Screen("owner_requests")
    data object OwnerTenants : Screen("owner_tenants")
    data object OwnerNotifications : Screen("owner_notifications")
    data object OwnerProfile : Screen("owner_profile")
}
