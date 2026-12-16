
package com.example.skytrack.data.repository

import android.util.Log
import com.example.skytrack.data.mapper.OpenSkyMapper
import com.example.skytrack.data.remote.AirLabsFlightDetails
import com.example.skytrack.data.remote.RetrofitClient
import com.example.skytrack.domain.model.Flight
import com.example.skytrack.domain.model.AircraftPosition
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.CancellationException

class RealFlightRepository(
    private val apiKey: String
) : FlightRepository {

    companion object {
        private const val MIN_LATITUDE = 45.20
        private const val MAX_LATITUDE = 46.10
        private const val MIN_LONGITUDE = -74.20
        private const val MAX_LONGITUDE = -73.20

        private const val OPEN_SKY_CACHE_DURATION = 30_000L
        private const val AIRLABS_CACHE_DURATION = 300_000L
    }

    private val aircraftMutex = Mutex()

    private var cachedPositions: List<AircraftPosition>? = null
    private var lastAircraftFetchTime = 0L

    private val airLabsMutex = Mutex()

    private val airLabsCache =
        mutableMapOf<String, Pair<Long, AirLabsFlightDetails>>()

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
                flightNumber = aircraft.callsign
                    ?.trim()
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
        }.also {
            Log.d(
                "SKYTRACK_DEBUG",
                "AIRCRAFT DISPLAYABLE: ${it.size}"
            )
        }
    }

    override suspend fun getFlightById(id: String): Flight? {

        val flight = getFlights().find {
            it.id.equals(id, ignoreCase = true)
        } ?: return null

        val callsign = flight.flightNumber
            ?.trim()
            ?.uppercase()
            ?.takeIf { it.isNotEmpty() }
            ?: return flight

        return try {

            val details = getAirLabsDetails(callsign)

            if (details == null) {
                return flight
            }

            flight.copy(
                flightNumber = details.flightIata ?: callsign,
                airline = details.airlineName,
                aircraft = details.aircraftIcao,
                departure = details.departureIata,
                arrival = details.arrivalIata,
                departureCountry = details.departureCountry
                    ?: flight.departureCountry,
                arrivalCountry = details.arrivalCountry,
                terminal = details.arrivalTerminal,
                gate = details.arrivalGate,
                departureTerminal = details.departureTerminal,
                departureGate = details.departureGate,
                arrivalTerminal = details.arrivalTerminal,
                arrivalGate = details.arrivalGate,
                aircraftRegistration = details.registration,
                flightStatus = details.status,
                departureTime = details.departureTime,
                arrivalTime = details.arrivalTime
            )

        }
        catch (e: CancellationException) {
            throw e
        }
        catch (e: Exception) {

            Log.e(
                "SKYTRACK_AIRLABS",
                "Failed to retrieve $callsign",
                e
            )

            flight
        }
    }

    private suspend fun getAirLabsDetails(
        callsign: String
    ): AirLabsFlightDetails? {

        return airLabsMutex.withLock {

            val now = System.currentTimeMillis()

            val cached = airLabsCache[callsign]

            if (
                cached != null &&
                now - cached.first < AIRLABS_CACHE_DURATION
            ) {
                return@withLock cached.second
            }

            val response = RetrofitClient.airLabsApi.getFlightDetails(
                flightIcao = callsign,
                apiKey = apiKey
            )

            Log.d(
                "SKYTRACK_AIRLABS",
                "Requested callsign: $callsign"
            )

            Log.d(
                "SKYTRACK_AIRLABS",
                "API response: ${response.response}"
            )
            response.response?.let {
                airLabsCache[callsign] = now to it
            }

            response.response
        }
    }
}
