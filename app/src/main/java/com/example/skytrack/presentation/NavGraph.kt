
package com.example.skytrack.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

import com.example.skytrack.BuildConfig
import com.example.skytrack.data.local.DatabaseProvider
import com.example.skytrack.data.repository.UserRepository
import com.example.skytrack.data.repository.RealFlightRepository
import com.example.skytrack.data.repository.RealFavoriteFlightRepository

import com.example.skytrack.presentation.*
import com.example.skytrack.presentation.auth.AuthViewModel
import com.example.skytrack.presentation.auth.AuthViewModelFactory
import com.example.skytrack.presentation.auth.LoginScreen
import com.example.skytrack.presentation.auth.RegisterScreen
import com.example.skytrack.presentation.map.FlightViewModel
import com.example.skytrack.presentation.map.FlightViewModelFactory
import com.example.skytrack.presentation.profile.ProfileViewModel
import com.example.skytrack.presentation.profile.ProfileViewModelFactory
import com.example.skytrack.presentation.profile.ProfileScreen

@Composable
fun SkyTrackNavigation() {

    val navController = rememberNavController()

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ROOM DATABASE
    val database = remember(context) {
        DatabaseProvider.getDatabase(context)
    }

    // USER REPOSITORY
    val userRepository = remember(database) {
        UserRepository(database.userDao())
    }

    // FAVORITE REPOSITORY
    val favoriteRepository = remember(database) {
        RealFavoriteFlightRepository(
            database.favoriteFlightDao()
        )
    }

    // SHARED AUTH VIEWMODEL
    val authViewModel: AuthViewModel = viewModel(
        factory = remember(userRepository) {
            AuthViewModelFactory(userRepository)
        }
    )

    val authState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    // PROFILE VIEWMODEL
    val profileViewModel: ProfileViewModel = viewModel(
        factory = remember(userRepository) {
            ProfileViewModelFactory(userRepository)
        }
    )

    // FLIGHT REPOSITORY
    val repository = remember {
        RealFlightRepository(
            apiKey = BuildConfig.AIRLABS_API_KEY
        )
    }

    // SHARED FLIGHT VIEWMODEL
    val flightViewModel: FlightViewModel = viewModel(
        factory = remember(repository, favoriteRepository) {
            FlightViewModelFactory(
                repository,
                favoriteRepository
            )
        }
    )

    // KEEP FAVORITES CONNECTED TO THE LOGGED-IN USER
    LaunchedEffect(authState.currentUser?.id) {
        flightViewModel.setCurrentUser(
            authState.currentUser?.id
        )
    }

    // SCREEN TO OPEN AFTER LOGIN
    var destinationAfterAuth by remember {
        mutableStateOf(Screen.Map.route)
    }
    // CURRENT DESTINATION
    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    // BOTTOM NAVIGATION
    val bottomScreens = listOf(
        Screen.Map,
        Screen.Search,
        Screen.Favorites,
        Screen.Schools,
        Screen.Profile
    )

    val protectedRoutes = listOf(
        Screen.Favorites.route,
        Screen.Profile.route
    )

    val showBottomBar = currentRoute != null

    Scaffold(
        bottomBar = {

            if (showBottomBar) {

                NavigationBar {

                    bottomScreens.forEach { screen ->

                        NavigationBarItem(

                            selected = currentRoute == screen.route,

                            onClick = {

                                if (screen.route in protectedRoutes &&
                                    authState.currentUser == null
                                ) {

                                    destinationAfterAuth = screen.route

                                    navController.navigate(Screen.Login.route) {
                                        launchSingleTop = true
                                    }

                                } else {

                                    navController.navigate(screen.route) {

                                        popUpTo(Screen.Map.route) {
                                            inclusive = false
                                        }

                                        launchSingleTop = true
                                    }
                                }
                            },

                            icon = {
                                Text(screenIcon(screen))
                            },

                            label = {
                                Text(screenLabel(screen))
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Map.route,
            modifier = Modifier.padding(innerPadding)
        ) {

            // MAP - NO LOGIN REQUIRED
            composable(Screen.Map.route) {

                MapScreen(
                    viewModel = flightViewModel
                )
            }

            // SEARCH - NO LOGIN REQUIRED
            composable(Screen.Search.route) {

                SearchScreen(
                    viewModel = flightViewModel,

                    onFlightSelected = { flightId ->

                        flightViewModel.selectFlight(flightId)

                        navController.navigate(Screen.Map.route) {
                            popUpTo(Screen.Map.route) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // FAVORITES - LOGIN REQUIRED
            composable(Screen.Favorites.route) {

                if (authState.currentUser != null) {

                    FavoritesScreen(
                        viewModel = flightViewModel
                    )

                } else {

                    LaunchedEffect(Unit) {
                        destinationAfterAuth = Screen.Favorites.route
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Favorites.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }

            // FLIGHT SCHOOLS - NO LOGIN REQUIRED
            composable(Screen.Schools.route) {

                SchoolsScreen()
            }

            // PROFILE - LOGIN REQUIRED
            composable(Screen.Profile.route) {

                if (authState.currentUser != null) {

                    val user = authState.currentUser!!

                    LaunchedEffect(user.id) {
                        profileViewModel.loadProfile(user.id)
                    }

                    ProfileScreen(
                        viewModel = profileViewModel,

                        onLogout = {
                            authViewModel.logout()

                            navController.navigate(Screen.Map.route) {
                                popUpTo(Screen.Map.route) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        },

                        onDeleteAccount = {

                            val user = authState.currentUser

                            if (user != null) {
                                coroutineScope.launch {

                                    favoriteRepository.deleteAllFavorites(
                                        user.id
                                    )

                                    userRepository.deleteUser(user)

                                    authViewModel.logout()

                                    navController.navigate(Screen.Map.route) {
                                        popUpTo(Screen.Map.route) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            }
                        }
                    )

                } else {

                    LaunchedEffect(Unit) {
                        destinationAfterAuth = Screen.Profile.route
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Profile.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            }

            // LOGIN
            composable(Screen.Login.route) {

                LoginScreen(
                    viewModel = authViewModel,

                    onLoginSuccess = {

                        navController.navigate(destinationAfterAuth) {

                            popUpTo(Screen.Map.route) {
                                inclusive = false
                            }

                            launchSingleTop = true
                        }
                    },

                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }

            // REGISTER
            composable(Screen.Register.route) {

                RegisterScreen(
                    viewModel = authViewModel,

                    onRegisterSuccess = {

                        navController.navigate(destinationAfterAuth) {

                            popUpTo(Screen.Login.route) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    },

                    onNavigateToLogin = {

                        navController.popBackStack()
                    }
                )
            }

            // FLIGHT DETAILS
            composable(
                route = Screen.FlightDetails.route,
                arguments = listOf(
                    navArgument("flightId") {
                        type = NavType.StringType
                    }
                )
            ) { entry ->

                val flightId =
                    entry.arguments?.getString("flightId") ?: ""

                FlightDetailsScreen(flightId)
            }
        }
    }
}

private fun screenLabel(screen: Screen): String {
    return when (screen) {
        Screen.Map -> "Map"
        Screen.Search -> "Search"
        Screen.Favorites -> "Favorites"
        Screen.Schools -> "Schools"
        Screen.Profile -> "Profile"
        else -> ""
    }
}

private fun screenIcon(screen: Screen): String {
    return when (screen) {
        Screen.Map -> "🌍"
        Screen.Search -> "🔎"
        Screen.Favorites -> "♥"
        Screen.Schools -> "✈"
        Screen.Profile -> "👤"
        else -> ""
    }
}
