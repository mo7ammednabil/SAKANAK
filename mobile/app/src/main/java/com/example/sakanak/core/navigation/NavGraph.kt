package com.example.sakanak.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sakanak.core.common.Constants
import com.example.sakanak.core.datastore.UserPreferencesRepository
import com.example.sakanak.core.di.NetworkModule
import com.example.sakanak.core.di.StudentViewModelFactory
import com.example.sakanak.core.fcm.FcmTokenManager
import com.example.sakanak.core.network.SessionEvent
import com.example.sakanak.core.network.SessionManager
import com.example.sakanak.data.remote.datasource.RemoteDataSource
import com.example.sakanak.data.repository.OwnerRepositoryImpl
import com.example.sakanak.data.repository.StudentRepositoryImpl
import com.example.sakanak.data.repository.UserRepositoryImpl
import com.example.sakanak.domain.model.UserRole
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import com.example.sakanak.feature.auth.confirmemail.ConfirmEmailScreen
import com.example.sakanak.feature.auth.confirmemail.ConfirmEmailViewModel
import com.example.sakanak.feature.auth.forgotpassword.ForgotPasswordScreen
import com.example.sakanak.feature.auth.forgotpassword.ForgotPasswordViewModel
import com.example.sakanak.feature.auth.login.LoginScreen
import com.example.sakanak.feature.auth.login.LoginViewModel
import com.example.sakanak.feature.auth.signup.SignupScreen
import com.example.sakanak.feature.auth.signup.SignupViewModel
import com.example.sakanak.feature.onboarding.OnboardingScreen
import com.example.sakanak.feature.onboarding.OnboardingViewModel
import com.example.sakanak.feature.owner.OwnerHomeScreen
import com.example.sakanak.feature.splash.SplashScreen
import com.example.sakanak.feature.splash.SplashViewModel
import com.example.sakanak.feature.student.StudentHomeScreen
import com.example.sakanak.feature.student.bookings.BookingsScreen
import com.example.sakanak.feature.student.bookings.BookingsViewModel
import com.example.sakanak.feature.student.chats.ChatDetailScreen
import com.example.sakanak.feature.student.chats.ChatsScreen
import com.example.sakanak.feature.student.chats.ChatsViewModel
import com.example.sakanak.feature.student.community.CommunityScreen
import com.example.sakanak.feature.student.community.CommunityViewModel
import com.example.sakanak.feature.student.explore.ExploreScreen
import com.example.sakanak.feature.student.explore.ExploreViewModel
import com.example.sakanak.feature.student.favorites.FavoritesScreen
import com.example.sakanak.feature.student.favorites.FavoritesViewModel
import com.example.sakanak.feature.student.home.StudentHomeViewModel
import com.example.sakanak.feature.student.notifications.NotificationsScreen
import com.example.sakanak.feature.student.notifications.NotificationsViewModel
import com.example.sakanak.feature.student.profile.ProfileScreen
import com.example.sakanak.feature.student.profile.ProfileViewModel
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsScreen
import com.example.sakanak.feature.student.propertydetails.PropertyDetailsViewModel

fun NavHostController.safeNavigate(
    route: String,
    popUpToRoute: String? = null,
    inclusive: Boolean = true
) {
    if (this.currentDestination?.route == route) return
    this.navigate(route) {
        popUpToRoute?.let { popRoute ->
            popUpTo(popRoute) { this.inclusive = inclusive }
        }
        launchSingleTop = true
    }
}

fun NavHostController.safePopBackStack() {
    if (this.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
        this.popBackStack()
    }
}

@Composable
fun NavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    initialNotificationPayload: Map<String, String> = emptyMap()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val userPreferencesRepository = remember { UserPreferencesRepository(context) }
    val studentRepository = remember { StudentRepositoryImpl(NetworkModule.remoteDataSource) }
    val ownerRepository = remember { OwnerRepositoryImpl(NetworkModule.remoteDataSource) }
    val userRepository = remember { UserRepositoryImpl(NetworkModule.remoteDataSource) }
    fun routeForRole(role: UserRole): String =
        if (role == UserRole.PROPERTY_OWNER) Screen.OwnerHome.route else Screen.StudentHome.route

    LaunchedEffect(navController) {
        SessionManager.events.collect { event ->
            when (event) {
                SessionEvent.SessionExpired, SessionEvent.LoggedOut -> {
                    userPreferencesRepository.clearSession()
                    NetworkModule.clearTokens()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }

                }
            }
        }
    }

    LaunchedEffect(initialNotificationPayload) {
        if (initialNotificationPayload.isEmpty()) return@LaunchedEffect
        navController.currentBackStackEntryFlow.first {
            it.destination.route != Screen.Splash.route
        }
        val role = userPreferencesRepository.savedRole.first()
        val notificationType = initialNotificationPayload["type"]
            ?: initialNotificationPayload["notification_type"]
        navController.safeNavigate(
            if (role == UserRole.PROPERTY_OWNER.name) {
                Screen.OwnerHome.route
            } else {
                when (notificationType) {
                    "booking" -> Screen.Bookings.route
                    "roommate" -> Screen.Community.route
                    "message" -> Screen.Chats.route
                    "property" -> Screen.Explore.route
                    else -> Screen.Notifications.route
                }
            }
        )
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        composable(Screen.Splash.route) {
            val splashViewModel: SplashViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        SplashViewModel(userPreferencesRepository) as T
                }
            )
            SplashScreen(
                viewModel = splashViewModel,
                onNavigateToOnboarding = {
                    navController.safeNavigate(Screen.Onboarding.route, popUpToRoute = Screen.Splash.route)
                },
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Splash.route)
                },
                onNavigateToHome = { role ->
                    navController.safeNavigate(routeForRole(role), popUpToRoute = Screen.Splash.route)
                }
            )
        }

        composable(Screen.Onboarding.route) {
            val onboardingViewModel: OnboardingViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        OnboardingViewModel(userPreferencesRepository) as T
                }
            )
            OnboardingScreen(
                viewModel = onboardingViewModel,
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Onboarding.route)
                }
            )
        }

        composable(Screen.Login.route) {
            val loginViewModel: LoginViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        LoginViewModel(
                            userRepository,
                            userPreferencesRepository,
                            fcmTokenProvider = {
                                FcmTokenManager.fetchFcmToken(context.applicationContext)
                            }
                        ) as T
                }
            )
            LoginScreen(
                viewModel = loginViewModel,
                onNavigateToSignup = {
                    navController.safeNavigate(Screen.Signup.route)
                },
                onNavigateToForgotPassword = {
                    navController.safeNavigate(Screen.ForgotPassword.route)
                },
                onLoginSuccess = { role ->
                    navController.safeNavigate(routeForRole(role), popUpToRoute = Screen.Login.route)
                },
                onNavigateToConfirmEmail = { unverifiedEmail ->
                    navController.navigate(Screen.ConfirmEmail.createRoute(unverifiedEmail))
                }
            )
        }

        composable(Screen.Signup.route) {
            val signupViewModel: SignupViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        SignupViewModel(
                            userRepository,
                            userPreferencesRepository
                        ) as T
                }
            )
            SignupScreen(
                viewModel = signupViewModel,
                onNavigateToLogin = {
                    navController.safePopBackStack()
                },
                onSignupSuccess = { email ->
                    navController.navigate(Screen.ConfirmEmail.createRoute(email)) {
                        popUpTo(Screen.Signup.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.ConfirmEmail.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString("email") ?: ""
            val confirmEmailViewModel: ConfirmEmailViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        ConfirmEmailViewModel(
                            initialEmail = emailArg,
                            userRepository = userRepository,
                            userPreferencesRepository = userPreferencesRepository
                        ) as T
                }
            )
            ConfirmEmailScreen(
                viewModel = confirmEmailViewModel,
                onVerificationSuccess = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Login.route)
                },
                onNavigateToLogin = {
                    navController.safeNavigate(Screen.Login.route, popUpToRoute = Screen.Login.route)
                }
            )
        }

        composable(Screen.ForgotPassword.route) {
            val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel()
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onNavigateBackToLogin = {
                    navController.safePopBackStack()
                },
                onResetCodeSent = {
                    navController.safePopBackStack()
                }
            )
        }

        composable(Screen.StudentHome.route) {
            val homeViewModel: StudentHomeViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            StudentHomeScreen(
                viewModel = homeViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = {
                    navController.safeNavigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.safeNavigate(Screen.Profile.route)
                }
            )
        }

        composable(Screen.Explore.route) {
            val exploreViewModel: ExploreViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ExploreScreen(
                viewModel = exploreViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = {
                    navController.safeNavigate(Screen.Notifications.route)
                },
                onNavigateToProfile = {
                    navController.safeNavigate(Screen.Profile.route)
                }
            )
        }

        composable(
            route = Screen.PropertyDetails.route,
            arguments = listOf(navArgument("propertyId") { type = NavType.StringType })
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId").orEmpty()
            val detailsViewModel: PropertyDetailsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository, propertyId = propertyId)
            )
            PropertyDetailsScreen(
                viewModel = detailsViewModel,
                onNavigateBack = { navController.safePopBackStack() },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.Community.route) {
            val communityViewModel: CommunityViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            CommunityScreen(
                viewModel = communityViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.Bookings.route) {
            val bookingsViewModel: BookingsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            BookingsScreen(
                viewModel = bookingsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) },
                onNavigateToChat = { chatId ->
                    navController.navigate(Screen.ChatDetail.createRoute(chatId))
                }
            )
        }

        composable(Screen.Chats.route) {
            val chatsViewModel: ChatsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ChatsScreen(
                viewModel = chatsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { propertyId ->
                    navController.navigate(Screen.PropertyDetails.createRoute(propertyId))
                },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(
            route = Screen.ChatDetail.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId").orEmpty()
            val chatsViewModel: ChatsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            ChatDetailScreen(
                chatId = chatId,
                viewModel = chatsViewModel,
                onNavigateBack = { navController.safePopBackStack() }
            )
        }

        composable(Screen.Notifications.route) {
            val notificationsViewModel: NotificationsViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            NotificationsScreen(
                viewModel = notificationsViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateBack = { navController.safePopBackStack() },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) },
                onActionClick = { item ->
                    when (item.iconType) {
                        "booking_approved" -> navController.safeNavigate(Screen.Bookings.route)
                        "group_invite" -> navController.safeNavigate(Screen.Community.route)
                        "message" -> navController.safeNavigate(Screen.Chats.route)
                        else -> navController.safeNavigate(Screen.Explore.route)
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(
                factory = StudentViewModelFactory(
                    studentRepository,
                    userRepository = userRepository
                )
            )
            ProfileScreen(
                viewModel = profileViewModel,
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToBookings = { navController.safeNavigate(Screen.Bookings.route) },
                onNavigateToFavorites = { navController.safeNavigate(Screen.Favorites.route) },
                onNavigateToLogin = {
                    coroutineScope.launch {
                        userPreferencesRepository.clearSession()
                        NetworkModule.setAuthToken(null)
                    }
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onSwitchToOwner = {
                    coroutineScope.launch { userPreferencesRepository.saveRole(UserRole.PROPERTY_OWNER.name) }
                    navController.safeNavigate(Screen.OwnerHome.route, popUpToRoute = Screen.StudentHome.route)
                }
            )
        }

        composable(Screen.Favorites.route) {
            val favoritesViewModel: FavoritesViewModel = viewModel(
                factory = StudentViewModelFactory(studentRepository)
            )
            FavoritesScreen(
                viewModel = favoritesViewModel,
                onNavigateBack = { navController.safePopBackStack() },
                onNavigateToRoute = { route -> navController.safeNavigate(route) },
                onNavigateToPropertyDetails = { id ->
                    navController.navigate(Screen.PropertyDetails.createRoute(id))
                },
                onNavigateToNotifications = { navController.safeNavigate(Screen.Notifications.route) },
                onNavigateToProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.OwnerHome.route) {
            OwnerHomeScreen(
                ownerRepository = ownerRepository,
                initialNotificationType = initialNotificationPayload["type"]
                    ?: initialNotificationPayload["notification_type"],
                onNavigateToStudentHome = {
                    coroutineScope.launch { userPreferencesRepository.saveRole(UserRole.STUDENT.name) }
                    navController.safeNavigate(Screen.StudentHome.route, popUpToRoute = Screen.OwnerHome.route)
                },
                onNavigateToLogin = {
                    coroutineScope.launch {
                        userPreferencesRepository.clearSession()
                        NetworkModule.setAuthToken(null)
                    }
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
