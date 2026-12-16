
package com.example.skytrack.navigation

sealed class Screen(val route: String) {

    data object Map : Screen("map")

    data object Search : Screen("search")

    data object Favorites : Screen("favorites")

    data object Schools : Screen("schools")

    data object Profile : Screen("profile")

    data object Login : Screen("login")

    data object Register : Screen("register")

    data object FlightDetails : Screen("flight_details/{flightId}") {
        fun createRoute(flightId: String): String {
            return "flight_details/$flightId"
        }
    }
}
