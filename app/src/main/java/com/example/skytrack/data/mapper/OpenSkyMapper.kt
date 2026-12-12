package com.example.skytrack.data.mapper

import com.example.skytrack.data.remote.OpenSkyResponse
import com.example.skytrack.domain.model.AircraftPosition

object OpenSkyMapper {

    fun map(response: OpenSkyResponse): List<AircraftPosition> {

        return response.states.orEmpty().mapNotNull { state ->

            if (state.size < 11) return@mapNotNull null

            fun stringAt(index: Int): String? {
                return state.getOrNull(index)
                    ?.takeUnless { it.isJsonNull }
                    ?.asString
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            }

            fun doubleAt(index: Int): Double? {
                return state.getOrNull(index)
                    ?.takeUnless { it.isJsonNull }
                    ?.asDouble
            }

            val icao24 = stringAt(0)
                ?: return@mapNotNull null

            AircraftPosition(
                icao24 = icao24,
                callsign = stringAt(1),
                originCountry = stringAt(2),
                longitude = doubleAt(5),
                latitude = doubleAt(6),
                altitude = doubleAt(7),
                speed = doubleAt(9),
                heading = doubleAt(10),
                isOnGround = stringAt(8)?.toBooleanStrictOrNull()
                    ?: false
            )
        }
    }
}
