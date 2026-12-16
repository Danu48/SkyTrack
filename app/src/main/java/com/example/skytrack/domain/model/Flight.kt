package com.example.skytrack.domain.model

data class Flight(
    val id: String,
    val flightNumber: String?,
    val airline: String?,
    val aircraft: String?,
    val departure: String?,
    val arrival: String?,
    val departureCountry: String?,
    val arrivalCountry: String?,
    val altitude: Int?,
    val speed: Int?,
    val latitude: Double?,
    val longitude: Double?,
    val terminal: String?,
    val gate: String?,

    // Additional AirLabs information
    val departureTerminal: String? = null,
    val departureGate: String? = null,
    val arrivalTerminal: String? = null,
    val arrivalGate: String? = null,
    val aircraftRegistration: String? = null,
    val flightStatus: String? = null,
    val departureTime: String? = null,
    val arrivalTime: String? = null
)
