
    package com.example.skytrack.data.local.entity

    import androidx.room.Entity

    @Entity(
        tableName = "favorite_flights",
        primaryKeys = ["userId", "id"]
    )
    data class FavoriteFlightEntity(

        // User who saved this flight
        val userId: Int,

        // Flight information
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

        val departureTerminal: String?,
        val departureGate: String?,

        val arrivalTerminal: String?,
        val arrivalGate: String?,

        val aircraftRegistration: String?,
        val flightStatus: String?,

        val departureTime: String?,
        val arrivalTime: String?
    )
