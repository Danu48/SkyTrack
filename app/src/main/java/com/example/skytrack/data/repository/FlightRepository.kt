
package com.example.skytrack.data.repository

import com.example.skytrack.domain.model.Flight
import com.example.skytrack.domain.model.AircraftPosition

interface FlightRepository {

    suspend fun getFlights(): List<Flight>

    suspend fun getFlightById(id: String): Flight?

    suspend fun getAircraftPositions(): List<AircraftPosition>
}
