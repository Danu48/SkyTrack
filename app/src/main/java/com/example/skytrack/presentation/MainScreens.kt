package com.example.skytrack.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.skytrack.presentation.map.FlightViewModel
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.skytrack.presentation.map.AircraftMapScreen

// 1. MAP SCREEN
@Composable
fun MapScreen(
    viewModel: FlightViewModel
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // SCREEN TITLE
        Text(
            text = "SkyTrack - Montreal",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        // INTERACTIVE MAP
        AircraftMapScreen(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
        )

        // FLIGHT INFORMATION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Commercial Flights (${uiState.flights.size})",
                    style = MaterialTheme.typography.titleLarge
                )

                Button(
                    onClick = viewModel::loadFlights
                ) {
                    Text("Refresh")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {

                // LOADING
                uiState.isLoading -> {

                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()

                        Text("Loading live flights...")
                    }
                }

                // ERROR
                uiState.error != null -> {

                    Text(
                        text = uiState.error,
                        color = MaterialTheme.colorScheme.error
                    )

                    Button(
                        onClick = viewModel::loadFlights
                    ) {
                        Text("Retry")
                    }
                }

                // EMPTY
                uiState.flights.isEmpty() -> {

                    Text(
                        text = "No matched commercial flights currently available.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // FLIGHT LIST
                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {

                        items(
                            items = uiState.flights,
                            key = { it.id }
                        ) { flight ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {

                                    Text(
                                        text = flight.flightNumber
                                            ?: "Flight unavailable",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = flight.airline
                                            ?: "Airline unavailable"
                                    )

                                    Text(
                                        text = "${flight.departure ?: "Unknown"} → ${flight.arrival ?: "Unknown"}"
                                    )

                                    Text(
                                        text = "Aircraft: ${flight.aircraft ?: "Unavailable"}"
                                    )

                                    Text(
                                        text = "Altitude: ${flight.altitude?.let { "$it m" } ?: "Unavailable"}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. SEARCH SCREEN
@Composable
fun SearchScreen() {
    PlaceholderScreen(
        title = "Search Flights",
        description = "Find flights by flight number."
    )
}

// 3. FAVORITES SCREEN
@Composable
fun FavoritesScreen() {
    PlaceholderScreen(
        title = "Favorite Flights",
        description = "Your saved flights will appear here."
    )
}

// 4. FLIGHT SCHOOLS SCREEN
@Composable
fun SchoolsScreen() {
    PlaceholderScreen(
        title = "Flight Schools",
        description = "Discover aviation schools and flying lessons."
    )
}

// 5. PROFILE SCREEN
@Composable
fun ProfileScreen() {
    PlaceholderScreen(
        title = "My Profile",
        description = "Manage your SkyTrack profile."
    )
}

// 6. FLIGHT DETAILS SCREEN
@Composable
fun FlightDetailsScreen(
    flightId: String
) {
    PlaceholderScreen(
        title = "Flight Details",
        description = "Selected flight: $flightId"
    )
}

// REUSABLE PLACEHOLDER
@Composable
private fun PlaceholderScreen(
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
