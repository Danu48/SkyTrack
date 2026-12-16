
package com.example.skytrack.data.repository

import com.example.skytrack.data.local.dao.FavoriteFlightDao
import com.example.skytrack.data.local.entity.FavoriteFlightEntity
import kotlinx.coroutines.flow.Flow

class RealFavoriteFlightRepository(
    private val favoriteFlightDao: FavoriteFlightDao
) : FavoriteFlightRepository {

    override fun getAllFavorites(
        userId: Int
    ): Flow<List<FavoriteFlightEntity>> {

        return favoriteFlightDao.getAllFavorites(userId)
    }

    override suspend fun addFavorite(
        flight: FavoriteFlightEntity
    ) {

        favoriteFlightDao.addFavorite(flight)
    }

    override suspend fun removeFavorite(
        userId: Int,
        flightId: String
    ) {

        favoriteFlightDao.removeFavorite(userId, flightId)
    }

    override suspend fun isFavorite(
        userId: Int,
        flightId: String
    ): Boolean {

        return favoriteFlightDao.isFavorite(userId, flightId)
    }

    override suspend fun getFavoriteById(
        userId: Int,
        flightId: String
    ): FavoriteFlightEntity? {

        return favoriteFlightDao.getFavoriteById(
            userId,
            flightId
        )
    }

    override suspend fun deleteAllFavorites(
        userId: Int
    ) {

        favoriteFlightDao.deleteAllFavorites(userId)
    }
}
