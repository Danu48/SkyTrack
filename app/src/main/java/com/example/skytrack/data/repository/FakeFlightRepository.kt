
package com.example.skytrack.data.repository

import com.example.skytrack.domain.model.Flight
import com.example.skytrack.domain.model.AircraftPosition

class FakeFlightRepository : FlightRepository {

    private val flights = listOf(

        Flight(
            id = "1",
            flightNumber = "AC123",
            airline = "Air Canada",
            aircraft = "Boeing 787-9",
            departure = "Montreal (YUL)",
            arrival = "Paris (CDG)",
            departureCountry = "Canada",
            arrivalCountry = "France",
            altitude = 36000,
            speed = 850,
            latitude = 48.8566,
            longitude = 2.3522,
            terminal = "Terminal 2",
            gate = "Gate A12"
        ),

        Flight(
            id = "2",
            flightNumber = "AF456",
            airline = "Air France",
            aircraft = "Airbus A350-900",
            departure = "Paris (CDG)",
            arrival = "New York (JFK)",
            departureCountry = "France",
            arrivalCountry = "United States",
            altitude = 38000,
            speed = 900,
            latitude = 40.7128,
            longitude = -74.0060,
            terminal = "Terminal 2E",
            gate = "Gate K45"
        ),

        Flight(
            id = "3",
            flightNumber = "LH789",
            airline = "Lufthansa",
            aircraft = "Airbus A320",
            departure = "Frankfurt (FRA)",
            arrival = "Montreal (YUL)",
            departureCountry = "Germany",
            arrivalCountry = "Canada",
            altitude = 34000,
            speed = 820,
            latitude = 50.1109,
            longitude = 8.6821,
            terminal = null,
            gate = null
        )
    )

    override suspend fun getFlights(): List<Flight> {
        return flights
    }

    override suspend fun getFlightById(id: String): Flight? {
        return flights.find { it.id == id }
    }

    override suspend fun getAircraftPositions(): List<AircraftPosition> {
        return emptyList()
    }
}
