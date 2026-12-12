package com.example.skytrack.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AviationstackApi {

    @GET("flights")
    suspend fun getFlights(
        @Query("access_key") apiKey: String,
        @Query("dep_iata") departureAirport: String? = null,
        @Query("arr_iata") arrivalAirport: String? = null,
        @Query("flight_iata") flightNumber: String? = null
    ): AviationstackResponse
}
