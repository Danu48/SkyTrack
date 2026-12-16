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
import androidx.compose.runtime.*
import com.example.skytrack.domain.model.Flight
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp


// 1. MAP SCREEN
@Composable
fun MapScreen(
    viewModel: FlightViewModel
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    val selectedFlight by viewModel.selectedFlight
        .collectAsStateWithLifecycle()

    val isLoadingDetails by viewModel.isLoadingDetails
        .collectAsStateWithLifecycle()

    val favoriteFlights by viewModel.favoriteFlights
        .collectAsStateWithLifecycle()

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
            selectedFlight = selectedFlight,
            onFlightSelected = { flight ->
                viewModel.selectFlight(flight?.id ?: "Unknown")
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        // SELECTED AIRCRAFT DETAILS
        selectedFlight?.let { flight ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),

                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {


                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = flight.flightNumber ?: "Unknown flight",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )

                        val isFavorite = favoriteFlights.any {
                            it.id == flight.id
                        }

                        TextButton(
                            onClick = {
                                viewModel.toggleFavorite(flight)
                            }
                        ) {
                            Text(
                                text = if (isFavorite) "♥ Saved" else "♡ Favorite",
                                color = if (isFavorite)
                                    MaterialTheme.colorScheme.error
                                else
                                    MaterialTheme.colorScheme.primary
                            )
                        }

                        TextButton(
                            onClick = viewModel::clearSelectedFlight
                        ) {
                            Text("Close")
                        }
                    }


                    Text("Airline: ${flight.airline ?: "Unknown"}")

                    Text("Aircraft: ${flight.aircraft ?: "Unknown"}")

                    Text(
                        "Route: ${flight.departure ?: "Unknown"} → ${flight.arrival ?: "Unknown"}"
                    )

                    Text("Flight: ${flight.flightNumber ?: "Unavailable"}")

                    //Text("ICAO24: ${flight.id}")

                    //Text("Altitude: ${flight.altitude?.let { "$it m" } ?: "Unknown"}")

                    Text(
                        "Position: ${
                            flight.latitude ?: "?"
                        }, ${
                            flight.longitude ?: "?"
                        }"
                    )

                    HorizontalDivider()

                    Text(
                        "Departure: ${flight.departure ?: "Unavailable"}"
                    )

                    Text(
                        "Departure country: ${flight.departureCountry ?: "Unavailable"}"
                    )

                    Text(
                        "Departure terminal: ${flight.departureTerminal ?: "Unavailable"}"
                    )

                    Text(
                        "Departure gate: ${flight.departureGate ?: "Unavailable"}"
                    )

                    HorizontalDivider()

                    Text(
                        "Arrival: ${flight.arrival ?: "Unavailable"}"
                    )

                    Text(
                        "Arrival country: ${flight.arrivalCountry ?: "Unavailable"}"
                    )

                    Text(
                        "Arrival terminal: ${flight.arrivalTerminal ?: "Unavailable"}"
                    )

                    Text(
                        "Arrival gate: ${flight.arrivalGate ?: "Unavailable"}"
                    )

                    HorizontalDivider()

                    Text("Status: ${flight.flightStatus ?: "Unavailable"}")

                    Text("Departure time: ${flight.departureTime ?: "Unavailable"}")

                    Text("Arrival time: ${flight.arrivalTime ?: "Unavailable"}")
                }
            }
        }

        if (isLoadingDetails) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Loading flight information...")
            }
        }

        // FLIGHT INFORMATION
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.8f)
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
                                onClick = {
                                    viewModel.selectFlight(flight.id)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        if (selectedFlight?.id == flight.id)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    if (selectedFlight?.id == flight.id) {
                                        Text(
                                            text = "Selected aircraft",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }

                                    Text(
                                        text = flight.flightNumber
                                            ?: "Flight unavailable",
                                        style = MaterialTheme.typography.titleMedium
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
fun SearchScreen(
    viewModel: FlightViewModel,
    onFlightSelected: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredFlights = remember(
        uiState.flights,
        searchQuery
    ) {
        if (searchQuery.isBlank()) {
            emptyList()
        } else {
            uiState.flights.filter { flight ->

                val query = searchQuery.trim()

                flight.flightNumber.orEmpty()
                    .contains(query, ignoreCase = true) ||

                        flight.airline.orEmpty()
                            .contains(query, ignoreCase = true) ||

                        flight.aircraftRegistration.orEmpty()
                            .contains(query, ignoreCase = true) ||

                        flight.aircraft.orEmpty()
                            .contains(query, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = stringResource(com.example.skytrack.R.string.rechercher_vols),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(com.example.skytrack.R.string.rechercher_description),
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(com.example.skytrack.R.string.numero_vol_ou_compagnie))
            },
            placeholder = {
                Text(stringResource(com.example.skytrack.R.string.exemple_recherche))
            },
            singleLine = true,
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    TextButton(
                        onClick = { searchQuery = "" }
                    ) {
                        Text("Clear")
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {

            uiState.isLoading -> {
                CircularProgressIndicator()
                Text("Loading available flights...")
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error
                )
            }

            searchQuery.isBlank() -> {
                Text(
                    text = "Enter a flight number or airline to begin.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            filteredFlights.isEmpty() -> {
                Text(
                    text = "No matching flights found.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            else -> {

                Text(
                    text = "${filteredFlights.size} results found",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = filteredFlights,
                        key = { it.id }
                    ) { flight ->

                        Card(
                            onClick = {
                                onFlightSelected(flight.id)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = flight.flightNumber
                                        ?: "Unknown flight",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = flight.airline
                                        ?: "Unknown airline"
                                )

                                Text(
                                    text = flight.aircraft
                                        ?: "Unknown aircraft"
                                )

                                Text(
                                    text = "Registration: ${
                                        flight.aircraftRegistration
                                            ?: "Unavailable"
                                    }",
                                    style = MaterialTheme.typography.bodySmall
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "${flight.departure ?: "Unknown"} → ${flight.arrival ?: "Unknown"}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "View flight details →",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


// 3. FAVORITES SCREEN

@Composable
fun FavoritesScreen(
    viewModel: FlightViewModel
) {

    val favorites by viewModel.favoriteFlights
        .collectAsStateWithLifecycle()

    val favoriteError by viewModel.favoriteError
        .collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Favorite Flights",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${favorites.size} saved flights",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        favoriteError?.let { error ->

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (favorites.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "♡",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "No favorite flights yet",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Select an aircraft on the map and add it to your favorites.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(
                    items = favorites,
                    key = { it.id }
                ) { flight ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = flight.flightNumber
                                        ?: "Unknown flight",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "♥",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = flight.airline ?: "Unknown airline"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "${flight.departure ?: "Unknown"} → ${flight.arrival ?: "Unknown"}"
                            )

                            Text(
                                text = "${flight.departureCountry ?: "Unknown"} → ${flight.arrivalCountry ?: "Unknown"}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            HorizontalDivider()

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Text(
                                    text = flight.aircraft ?: "Unknown aircraft",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.removeFavorite(flight.id)
                                    }
                                ) {
                                    Text(
                                        "Remove",
                                        color = MaterialTheme.colorScheme.error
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
fun ProfilePlaceholderScreen() {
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
