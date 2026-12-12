package com.example.skytrack.domain.model

data class AircraftPosition(
    val icao24: String,
    val callsign: String?,
    val originCountry: String?,
    val longitude: Double?,
    val latitude: Double?,
    val altitude: Double?,
    val speed: Double?,
    val heading: Double?,
    val isOnGround: Boolean
)
