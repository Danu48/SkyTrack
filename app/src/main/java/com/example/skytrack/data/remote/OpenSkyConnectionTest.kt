
package com.example.skytrack.data.remote

import com.example.skytrack.data.mapper.OpenSkyMapper
import retrofit2.HttpException

class OpenSkyConnectionTest {

    suspend fun testConnection(): String {

        // STAGE 1: Authentication
        val token = try {

            RetrofitClient.openSkyTokenManager.getAccessToken()

        } catch (exception: HttpException) {

            return """
                AUTHENTICATION FAILED
                HTTP status: ${exception.code()}
                Message: ${exception.message()}
            """.trimIndent()

        } catch (exception: Exception) {

            return "AUTHENTICATION ERROR: ${exception.javaClass.simpleName}: ${exception.message}"
        }

        // STAGE 2: Aircraft request
        val response = try {

            RetrofitClient.openSkyApi.getAircraftStates(
                authorization = "Bearer $token",
                minLatitude = 45.20,
                maxLatitude = 46.10,
                minLongitude = -74.20,
                maxLongitude = -73.20
            )

        } catch (exception: HttpException) {

            return """
                TOKEN ACQUIRED, AIRCRAFT REQUEST FAILED
                HTTP status: ${exception.code()}
                Message: ${exception.message()}
            """.trimIndent()

        } catch (exception: Exception) {

            return "AIRCRAFT REQUEST ERROR: ${exception.javaClass.simpleName}: ${exception.message}"
        }

        // STAGE 3: Map aircraft data
        val aircraft = OpenSkyMapper.map(response)

        return """
            SUCCESS: OpenSky connected!

            Response timestamp: ${response.time}
            Raw aircraft records: ${response.states?.size ?: 0}
            Valid aircraft records: ${aircraft.size}
            Aircraft with callsigns: ${aircraft.count { !it.callsign.isNullOrBlank() }}
        """.trimIndent()
    }
}
