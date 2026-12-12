
package com.example.skytrack.data.remote

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface OpenSkyApi {

    @GET("states/all")
    suspend fun getAircraftStates(
        @Header("Authorization")
        authorization: String,

        @Query("lamin")
        minLatitude: Double,

        @Query("lamax")
        maxLatitude: Double,

        @Query("lomin")
        minLongitude: Double,

        @Query("lomax")
        maxLongitude: Double
    ): OpenSkyResponse
}
