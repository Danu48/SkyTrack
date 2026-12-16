
package com.example.skytrack.data.repository

import com.example.skytrack.data.local.entity.FavoriteFlightEntity
import kotlinx.coroutines.flow.Flow

interface FavoriteFlightRepository {

    fun getAllFavorites(
        userId: Int
    ): Flow<List<FavoriteFlightEntity>>

    suspend fun addFavorite(
        flight: FavoriteFlightEntity
    )

    suspend fun removeFavorite(
        userId: Int,
        flightId: String
    )

    suspend fun isFavorite(
        userId: Int,
        flightId: String
    ): Boolean

    suspend fun getFavoriteById(
        userId: Int,
        flightId: String
    ): FavoriteFlightEntity?

    suspend fun deleteAllFavorites(
        userId: Int
    )
}
