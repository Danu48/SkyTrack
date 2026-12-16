
package com.example.skytrack.data.remote

import com.google.gson.annotations.SerializedName

data class AirLabsFlightResponse(
    @SerializedName("response")
    val response: AirLabsFlightDetails?
)

data class AirLabsFlightDetails(
    @SerializedName("flight_icao")
    val flightIcao: String?,

    @SerializedName("flight_iata")
    val flightIata: String?,

    @SerializedName("airline_name")
    val airlineName: String?,

    @SerializedName("airline_icao")
    val airlineIcao: String?,

    @SerializedName("dep_iata")
    val departureIata: String?,

    @SerializedName("dep_name")
    val departureName: String?,

    @SerializedName("dep_city")
    val departureCity: String?,

    @SerializedName("dep_country")
    val departureCountry: String?,

    @SerializedName("dep_terminal")
    val departureTerminal: String?,

    @SerializedName("dep_gate")
    val departureGate: String?,

    @SerializedName("arr_iata")
    val arrivalIata: String?,

    @SerializedName("arr_name")
    val arrivalName: String?,

    @SerializedName("arr_city")
    val arrivalCity: String?,

    @SerializedName("arr_country")
    val arrivalCountry: String?,

    @SerializedName("arr_terminal")
    val arrivalTerminal: String?,

    @SerializedName("arr_gate")
    val arrivalGate: String?,

    @SerializedName("aircraft_icao")
    val aircraftIcao: String?,

    @SerializedName("reg_number")
    val registration: String?,

    @SerializedName("status")
    val status: String?,

    @SerializedName("dep_time")
    val departureTime: String?,

    @SerializedName("arr_time")
    val arrivalTime: String?
)
