
package com.example.skytrack.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

import com.example.skytrack.BuildConfig
import com.example.skytrack.data.repository.RealFlightRepository
import com.example.skytrack.presentation.*
import com.example.skytrack.presentation.map.FlightViewModel
import com.example.skytrack.presentation.map.FlightViewModelFactory

@Composable
fun SkyTrackNavigation() {

    // Navigation controller
    val navController = rememberNavController()

    // Create ONE shared real repository
    val repository = remember {
        RealFlightRepository(
            apiKey = BuildConfig.AVIATIONSTACK_ACCESS_KEY
        )
    }

    // Create ONE shared Flight ViewModel
    val flightViewModel: FlightViewModel = viewModel(
        factory = remember(repository) {
            FlightViewModelFactory(repository)
        }
    )

    // Current navigation destination
    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute = backStackEntry?.destination?.route

    // Bottom navigation destinations
    val bottomScreens = listOf(
        Screen.Map,
        Screen.Search,
        Screen.Favorites,
        Screen.Schools,
        Screen.Profile
    )

    val showBottomBar = currentRoute != null &&
            currentRoute in bottomScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {

                NavigationBar {

                    bottomScreens.forEach { screen ->

                        NavigationBarItem(
                            selected = currentRoute == screen.route,

                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(Screen.Map.route) {
                                        saveState = true
                                    }

                                    launchSingleTop = true
                                    restoreState = true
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

            // MAP SCREEN
            composable(Screen.Map.route) {
                MapScreen(
                    viewModel = flightViewModel
                )
            }

            // SEARCH SCREEN
            composable(Screen.Search.route) {
                SearchScreen()
            }

            // FAVORITES SCREEN
            composable(Screen.Favorites.route) {
                FavoritesScreen()
            }

            // FLIGHT SCHOOLS SCREEN
            composable(Screen.Schools.route) {
                SchoolsScreen()
            }

            // PROFILE SCREEN
            composable(Screen.Profile.route) {
                ProfileScreen()
            }

            // FLIGHT DETAILS SCREEN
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

// Navigation labels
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

// Navigation icons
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
