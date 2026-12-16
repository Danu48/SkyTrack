package com.example.skytrack.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AirLabsApi {

    @GET("flight")
    suspend fun getFlightDetails(
        @Query("flight_icao") flightIcao: String,
        @Query("api_key") apiKey: String
    ): AirLabsFlightResponse
}