
package com.example.skytrack.data.repository

import com.example.skytrack.data.mapper.OpenSkyMapper
import com.example.skytrack.data.remote.AviationstackFlight
import com.example.skytrack.data.remote.RetrofitClient
import com.example.skytrack.domain.model.Flight
import com.example.skytrack.domain.model.AircraftPosition
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import android.util.Log

class RealFlightRepository(
    private val apiKey: String
) : FlightRepository {

    companion object {
        private const val MIN_LATITUDE = 45.20
        private const val MAX_LATITUDE = 46.10
        private const val MIN_LONGITUDE = -74.20
        private const val MAX_LONGITUDE = -73.20

        private const val OPEN_SKY_CACHE_DURATION = 30_000L
        private const val AVIATIONSTACK_CACHE_DURATION = 60_000L
    }

    // OpenSky cache
    private val aircraftMutex = Mutex()

    private var cachedPositions: List<AircraftPosition>? = null
    private var lastAircraftFetchTime = 0L

    // Aviationstack cache
    private val flightsMutex = Mutex()

    private var cachedCommercialFlights: List<AviationstackFlight>? = null
    private var lastFlightsFetchTime = 0L

    private suspend fun fetchAircraftPositions(): List<AircraftPosition> {

        return aircraftMutex.withLock {

            val currentTime = System.currentTimeMillis()

            val cached = cachedPositions

            if (
                cached != null &&
                currentTime - lastAircraftFetchTime < OPEN_SKY_CACHE_DURATION
            ) {
                return@withLock cached
            }

            val token = RetrofitClient.openSkyTokenManager
                .getAccessToken()

            val response = RetrofitClient.openSkyApi.getAircraftStates(
                authorization = "Bearer $token",
                minLatitude = MIN_LATITUDE,
                maxLatitude = MAX_LATITUDE,
                minLongitude = MIN_LONGITUDE,
                maxLongitude = MAX_LONGITUDE
            )

            val positions = OpenSkyMapper.map(response)

            cachedPositions = positions
            lastAircraftFetchTime = System.currentTimeMillis()

            positions
        }
    }

    private suspend fun fetchCommercialFlights(): List<AviationstackFlight> {

        return flightsMutex.withLock {

            val currentTime = System.currentTimeMillis()

            val cached = cachedCommercialFlights

            if (
                cached != null &&
                currentTime - lastFlightsFetchTime < AVIATIONSTACK_CACHE_DURATION
            ) {
                return@withLock cached
            }

            val response = RetrofitClient.aviationstackApi.getFlights(
                apiKey = apiKey,
                departureAirport = "YUL"
            )

            val flights = response.data.orEmpty()

            cachedCommercialFlights = flights
            lastFlightsFetchTime = System.currentTimeMillis()

            flights
        }
    }

    override suspend fun getAircraftPositions(): List<AircraftPosition> {
        return fetchAircraftPositions()
    }

    override suspend fun getFlights(): List<Flight> {

        val aircraftPositions = fetchAircraftPositions()

        Log.d(
            "SKYTRACK_DEBUG",
            "OpenSky aircraft received: ${aircraftPositions.size}"
        )

        return aircraftPositions.mapNotNull { aircraft ->

            val latitude = aircraft.latitude
                ?.takeIf { it.isFinite() && it in -90.0..90.0 }
                ?: return@mapNotNull null

            val longitude = aircraft.longitude
                ?.takeIf { it.isFinite() && it in -180.0..180.0 }
                ?: return@mapNotNull null

            Flight(
                id = aircraft.icao24,
                flightNumber = aircraft.callsign?.trim()
                    ?.takeIf { it.isNotEmpty() },
                airline = null,
                aircraft = null,
                departure = null,
                arrival = null,
                departureCountry = aircraft.originCountry,
                arrivalCountry = null,
                altitude = aircraft.altitude?.toInt(),
                speed = aircraft.speed?.toInt(),
                latitude = latitude,
                longitude = longitude,
                terminal = null,
                gate = null
            )
        }.also { flights ->

            Log.d(
                "SKYTRACK_DEBUG",
                "AIRCRAFT DISPLAYABLE: ${flights.size}"
            )
        }
    }

    override suspend fun getFlightById(id: String): Flight? {
        return getFlights().find { it.id == id }
    }
}
