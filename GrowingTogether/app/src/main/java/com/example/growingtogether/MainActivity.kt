package com.example.growingtogether

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.growingtogether.auth.FirebaseAuthManager
import com.example.growingtogether.data.ThemePreferences
import com.example.growingtogether.navbar.BottomNavBar
import com.example.growingtogether.navbar.TopNavBar
import com.example.growingtogether.navigation.Routes
import com.example.growingtogether.pages.AddBlogScreen
import com.example.growingtogether.pages.BabyScreen
import com.example.growingtogether.pages.BabyWeightScreen
import com.example.growingtogether.pages.BlogScreen
import com.example.growingtogether.pages.ChatbotScreen
import com.example.growingtogether.pages.DashboardScreen
import com.example.growingtogether.pages.DiaryScreen
import com.example.growingtogether.pages.EventCalendarScreen
import com.example.growingtogether.pages.FAQScreen
import com.example.growingtogether.pages.ForgotPasswordScreen
import com.example.growingtogether.pages.KickCounterScreen
import com.example.growingtogether.pages.LanguageSelectionScreen
import com.example.growingtogether.pages.LoginScreen
import com.example.growingtogether.pages.MomWeightScreen
import com.example.growingtogether.pages.NameGeneratorScreen
import com.example.growingtogether.pages.PrivacyPolicyScreen
import com.example.growingtogether.pages.RegistrationScreen
import com.example.growingtogether.pages.SettingsScreen
import com.example.growingtogether.pages.TermsAndConditionsScreen
import com.example.growingtogether.pages.ThemeScreen
import com.example.growingtogether.pages.UpdateBabyInfoScreen
import com.example.growingtogether.pages.UpdatePasswordScreen
import com.example.growingtogether.pages.UserBlogsScreen
import com.example.growingtogether.pages.UserProfileScreen
import com.example.growingtogether.pages.UsernamePromptScreen
import com.example.growingtogether.pages.ViewBlogScreen
import com.example.growingtogether.ui.theme.GrowingTogetherTheme
import com.example.growingtogether.utils.LocaleHelper
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.DiaryViewModel
import com.example.growingtogether.viewmodel.AddBlogViewModel
import com.example.growingtogether.viewmodel.BlogViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.RegistrationViewModel
import com.example.growingtogether.viewmodel.SettingsViewModel
import com.example.growingtogether.viewmodel.UserBlogsViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel
import com.example.growingtogether.viewmodel.ViewBlogViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdateBabyViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdateMomViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdatePartnerViewModel
import com.example.growingtogether.pages.UsernamePromptScreen
import com.example.growingtogether.pages.WeeklyUpdateBabyScreen
import com.example.growingtogether.pages.WeeklyUpdateMomScreen
import com.example.growingtogether.pages.WeeklyUpdatePartnerScreen
import com.example.growingtogether.ui.ContractionTrackerScreen
import com.example.growingtogether.viewmodel.BabyInfoViewModel
import com.example.growingtogether.viewmodel.CounterViewModel
import com.example.growingtogether.viewmodel.EventViewModel
import com.example.growingtogether.viewmodel.ThemeViewModel
import com.google.firebase.FirebaseApp
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.growingtogether.notifications.NotificationWorker
import com.example.growingtogether.pages.InviteUserScreen
import java.util.concurrent.TimeUnit
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import androidx.work.OneTimeWorkRequestBuilder
import com.example.growingtogether.notifications.PregnancyWeekWorker
import com.example.growingtogether.pages.BiometricScreen
import com.example.growingtogether.pages.BiometricSettingsScreen
import com.example.growingtogether.utils.InviteCleanupWorker
import com.example.growingtogether.utils.SessionManager

class MainActivity : FragmentActivity() {

    @SuppressLint("ViewModelConstructorInComposable")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FirebaseApp.initializeApp(this)

        // Create FirebaseAuthManager instance
        val authManager = FirebaseAuthManager(this)
        val themeViewModel = ThemeViewModel(ThemePreferences(this))
        val loginViewModel = LoginViewModel(this)
        val settingsViewModel = SettingsViewModel(authManager, loginViewModel)

        setContent {
            val currentTheme by themeViewModel.currentTheme.collectAsState()
            GrowingTogetherTheme(theme = currentTheme) {
                val navController = rememberNavController()
                val registrationViewModel: RegistrationViewModel = viewModel()

                // Checks if the notification can navigate to Event Calendar
                val navigateTo = intent.getStringExtra("navigateTo")
                LaunchedEffect(navigateTo) {
                    if (!navigateTo.isNullOrEmpty() && loginViewModel.isSignedIn()) {
                        navController.navigate(navigateTo) {
                            popUpTo("dashboard") { inclusive = false }
                        }
                    }
                }

                // Schedules a daily worker to check events and send notifications for the logged-in user
                val username = loginViewModel.loggedInUsername ?: "Unknown"
                val workRequest = PeriodicWorkRequestBuilder<NotificationWorker>(1, TimeUnit.DAYS)
                    .setInputData(workDataOf("username" to username))
                    .build()

                // Starts daily notification task and makes sure only one runs at a time
                WorkManager.getInstance(this)
                    .enqueueUniquePeriodicWork(
                        "daily_event_notification",
                        ExistingPeriodicWorkPolicy.REPLACE,
                        workRequest
                    )

                // Schedule daily worker to check what week you're in
                val req = PeriodicWorkRequestBuilder<PregnancyWeekWorker>(1, TimeUnit.DAYS)
                    .setInitialDelay(0, TimeUnit.MINUTES)
                    .build()

                // Starts daily notification task and makes sure it only runs once
                WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    "pregnancy_weekly_worker",
                    ExistingPeriodicWorkPolicy.KEEP,
                    req
                )

                // Run cleanup immediately on app startup
                val immediateCleanup = OneTimeWorkRequestBuilder<InviteCleanupWorker>().build()
                WorkManager.getInstance(this).enqueue(immediateCleanup)

                // Schedule background worker to clean up expired invites
                val inviteCleanupRequest = PeriodicWorkRequestBuilder<InviteCleanupWorker>(
                    6, TimeUnit.HOURS
                ).build()

                WorkManager.getInstance(this)
                    .enqueueUniquePeriodicWork(
                        "invite_cleanup_worker",
                        ExistingPeriodicWorkPolicy.KEEP,
                        inviteCleanupRequest
                    )


                Box(modifier = Modifier.fillMaxSize()) {
                    NavGraph(
                        navController = navController,
                        loginViewModel = loginViewModel,
                        registrationViewModel = registrationViewModel,
                        settingsViewModel = settingsViewModel,
                        themeViewModel = themeViewModel
                    )
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(newBase, LocaleHelper.getLanguage(newBase)))
    }
}

// NavGraph to define all screens and how to navigate between them
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(navController: NavHostController, loginViewModel: LoginViewModel, registrationViewModel: RegistrationViewModel, settingsViewModel: SettingsViewModel, themeViewModel: ThemeViewModel) {
    // Determine the start destination based on whether the user is logged in and has biometrics on
    val sessionManager = SessionManager(navController.context)
    val startDestination = if (loginViewModel.isSignedIn() && loginViewModel.loggedInUsername != null) {
        if (sessionManager.isBiometricsEnabled()) "biometrics" else "dashboard"
    } else {
        "login"
    }

    NavHost(navController = navController, startDestination = startDestination) {
        // Login screen route
        composable("login") {
            LoginScreen(navController = navController, viewModel = loginViewModel)
        }
        // Registration screen route
        composable("register") {
            RegistrationScreen(navController = navController, viewModel = registrationViewModel)
        }

        // Forgot Password screen route
        composable("forgot_password") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            ForgotPasswordScreen(navController = navController, userProfileViewModel = userProfileViewModel)
        }

        // Biometric Authentication screen route
        composable("biometrics") { backStackEntry ->
            val userProfileViewModel: UserProfileViewModel = viewModel()
            BiometricScreen(
                navController = navController
            )
        }

        // Biometric Settings screen route
        composable("biometric_settings") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel

                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    BiometricSettingsScreen(navController = navController)
                }
            }
        }

        // Username prompt screen route (for SSO users)
        composable(
            route = "${Routes.USERNAME_PROMPT}/{email}/{displayName}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("displayName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val displayName = backStackEntry.arguments?.getString("displayName")?.takeIf { it.isNotEmpty() }

            UsernamePromptScreen(
                navController = navController,
                loginViewModel = loginViewModel,
                userEmail = email,
                userDisplayName = displayName
            )
        }

        // Dashboard screen route
        composable("dashboard") {
            val weeklyUpdateMomViewModel : WeeklyUpdateMomViewModel = viewModel()
            val weeklyUpdatePartnerViewModel : WeeklyUpdatePartnerViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            val babyViewModel: BabyViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel

                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    DashboardScreen(viewModel = loginViewModel, navController = navController, weeklyUpdateMomViewModel = weeklyUpdateMomViewModel, userProfileViewModel = userProfileViewModel,weeklyUpdatePartnerViewModel = weeklyUpdatePartnerViewModel, babyViewModel = babyViewModel )
                }
            }
        }
        // View Blog screen route
        composable(
            route = "view_blog/{blogID}",
            arguments = listOf(navArgument("blogID") { type = NavType.StringType })
        ) { backStackEntry ->
            val blogID = backStackEntry.arguments?.getString("blogID") ?: ""
            val viewBlogViewModel: ViewBlogViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    ViewBlogScreen(
                        viewBlogViewModel = viewBlogViewModel,
                        blogID = blogID
                    )
                }
            }
        }
        // Blog screen route
        composable("blogs") {
            val blogViewModel: BlogViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    BlogScreen(blogViewModel = blogViewModel, loginViewModel = loginViewModel, navController = navController)
                }
            }
        }
        // User Blogs screen route
        composable("user_blogs") {
            val userBlogsViewModel: UserBlogsViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    UserBlogsScreen(userBlogsViewModel = userBlogsViewModel, loginViewModel = loginViewModel, navController = navController)
                }
            }
        }
        // Add Blog screen route
        composable("add_blog") {
            val addBlogViewModel: AddBlogViewModel = viewModel()
            AddBlogScreen(navController = navController, addBlogViewModel = addBlogViewModel, loginViewModel = loginViewModel)
        }

        composable(
            route = "${Routes.USERNAME_PROMPT}/{email}/{displayName}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("displayName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val displayName = backStackEntry.arguments?.getString("displayName")?.takeIf { it.isNotEmpty() }

            UsernamePromptScreen(
                navController = navController,
                loginViewModel = loginViewModel,
                userEmail = email,
                userDisplayName = displayName
            )
        }

        // Diary screen route
        composable("diary") {
            val diaryViewModel: DiaryViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    DiaryScreen(
                        diaryViewModel = diaryViewModel,
                        navController = navController,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }
        // Settings screen route
        composable("settings") {
            val babyViewModel : BabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    SettingsScreen(
                        viewModel = loginViewModel,
                        navController = navController,
                        babyViewModel = babyViewModel
                    )
                }
            }
        }

        // User Profile screen route
        composable("name_generator") {
            val babyViewModel: BabyViewModel = viewModel()
            val babyInfoViewModel: BabyInfoViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    NameGeneratorScreen(
                        navController = navController,
                        babyViewModel = babyViewModel,
                        babyInfoViewModel = babyInfoViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // Update Baby Info screen route
        composable("update_baby_info") {
            val babyInfoViewModel: BabyInfoViewModel = viewModel()
            val babyViewModel: BabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    UpdateBabyInfoScreen(
                        navController = navController,
                        babyViewModel = babyViewModel,
                        babyInfoViewModel = babyInfoViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // User Password Change screen route
        composable("user_password_change") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    UpdatePasswordScreen(
                        navController = navController,
                        userProfileViewModel = userProfileViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }
        // User Profile screen route
        composable("user_profile") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    UserProfileScreen(
                        navController = navController,
                        userProfileViewModel = userProfileViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // User Profile screen route
        composable("invite_user") {
            val babyViewModel: BabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    InviteUserScreen(
                        babyViewModel = babyViewModel,
                        loginViewModel = loginViewModel,
                        userProfileViewModel = userProfileViewModel,
                        navController = navController
                    )
                }
            }
        }

        // Themes screen route
        composable("theme_selection") {
            ThemeScreen(
                navController = navController,
                themeViewModel = themeViewModel
            )
        }

        // User Blogs screen route
        composable("baby_overview") {
            val babyViewModel: BabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    BabyScreen(babyViewModel = babyViewModel, loginViewModel = loginViewModel, navController = navController)
                }
            }
        }

        // Baby Weight Tracker screen route
        composable("baby_weight_tracker") {
            val babyInfoViewModel: BabyInfoViewModel = viewModel()
            val babyViewModel: BabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    BabyWeightScreen(
                        navController = navController,
                        babyViewModel = babyViewModel,
                        babyInfoViewModel = babyInfoViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // Mom Weight Tracker screen route
        composable("mom_weight_tracker") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    MomWeightScreen(
                        navController = navController,
                        userProfileViewModel = userProfileViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // Kick Counter screen route
        composable("kick_counter") {
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    KickCounterScreen(
                        userProfileViewModel = userProfileViewModel,
                        viewModel = loginViewModel
                    )
                }
            }
        }

        // Contraction Tracker screen route
        composable("contraction_tracker") {
            val counterViewModel: CounterViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    ContractionTrackerScreen(
                        viewModel = counterViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // Event Calendar screen route
        composable("event_calender") {
            val eventViewModel: EventViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    EventCalendarScreen(
                        eventViewModel = eventViewModel,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }

        // Mom Weekly Update screen route
        composable("weekly_update_mom") {
            val weeklyUpdateMomViewModel: WeeklyUpdateMomViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    WeeklyUpdateMomScreen(
                        viewModel = weeklyUpdateMomViewModel,
                        loginViewModel = loginViewModel,
                        navController = navController
                    )
                }
            }
        }
        // Partner Weekly Update screen route
        composable("weekly_update_partner") {
            val weeklyUpdatePartnerViewModel: WeeklyUpdatePartnerViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    WeeklyUpdatePartnerScreen(
                        viewModel = weeklyUpdatePartnerViewModel,
                        loginViewModel = loginViewModel,
                        navController = navController
                    )
                }
            }
        }

        // Baby Weekly Update screen route
        composable("weekly_update_baby") {
            val WeeklyUpdateBabyViewModel: WeeklyUpdateBabyViewModel = viewModel()
            val userProfileViewModel: UserProfileViewModel = viewModel()
            Scaffold(
                // Top Navbar
                topBar = {
                    TopNavBar(
                        navController = navController,
                        username = loginViewModel.loggedInUsername ?: "User",
                        userProfileViewModel = userProfileViewModel
                    )
                },
                // Bottom Navbar
                bottomBar = {
                    BottomNavBar(navController = navController)
                }
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    WeeklyUpdateBabyScreen(
                        viewModel = WeeklyUpdateBabyViewModel,
                        loginViewModel = loginViewModel,
                        navController = navController
                    )
                }
            }
        }

        // Language Selection screen route
        composable(Routes.LANGUAGE_SELECTION) {
            LanguageSelectionScreen(navController = navController)
        }

        // Chatbot Support screen route
        composable(Routes.CHATBOT) {
            ChatbotScreen(navController = navController)
        }

        // FAQ screen route
        composable(Routes.FAQ) {
            FAQScreen(navController = navController)
        }

        // Terms and Conditions screen route
        composable(Routes.TERMS) {
            TermsAndConditionsScreen(navController = navController)
        }

        // Privacy Policy screen route
        composable(Routes.PRIVACY) {
            PrivacyPolicyScreen(navController = navController)
        }
    }
}