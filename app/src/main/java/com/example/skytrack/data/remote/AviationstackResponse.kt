package com.example.skytrack.data.remote

import com.google.gson.annotations.SerializedName

data class AviationstackResponse(
    val data: List<AviationstackFlight>?,
    val pagination: AviationstackPagination?
)

data class AviationstackPagination(
    val limit: Int?,
    val offset: Int?,
    val count: Int?,
    val total: Int?
)

data class AviationstackFlight(
    @SerializedName("flight_date")
    val flightDate: String?,

    val flight_status: String?,

    val departure: AviationstackAirport?,

    val arrival: AviationstackAirport?,

    val airline: AviationstackAirline?,

    val flight: AviationstackFlightNumber?,

    val aircraft: AviationstackAircraft?
)

data class AviationstackAirport(
    val airport: String?,
    val timezone: String?,
    val iata: String?,
    val terminal: String?,
    val gate: String?,
    val delay: Int?,
    val scheduled: String?,
    val estimated: String?,
    val actual: String?
)

data class AviationstackAirline(
    val name: String?,
    val iata: String?,
    val icao: String?
)

data class AviationstackFlightNumber(
    val number: String?,
    val iata: String?,
    val icao: String?
)

data class AviationstackAircraft(
    val registration: String?,
    val iata: String?,
    val icao: String?
)
