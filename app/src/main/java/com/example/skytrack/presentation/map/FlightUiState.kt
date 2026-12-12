package com.example.skytrack.presentation.map

import com.example.skytrack.domain.model.Flight
import com.example.skytrack.domain.model.AircraftPosition

data class FlightUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val flights: List<Flight> = emptyList(),
    val aircraftPositions: List<AircraftPosition> = emptyList(),
    val error: String? = null
)