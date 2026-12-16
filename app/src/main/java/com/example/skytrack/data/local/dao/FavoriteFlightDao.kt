
package com.example.skytrack.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.skytrack.data.local.entity.FavoriteFlightEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteFlightDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(flight: FavoriteFlightEntity)

    // READ - Get favorites belonging to one user
    @Query("""
        SELECT * FROM favorite_flights
        WHERE userId = :userId
        ORDER BY flightNumber ASC
    """)
    fun getAllFavorites(userId: Int): Flow<List<FavoriteFlightEntity>>

    // READ - Get a specific favorite belonging to one user
    @Query("""
        SELECT * FROM favorite_flights
        WHERE userId = :userId
        AND id = :flightId
        LIMIT 1
    """)
    suspend fun getFavoriteById(
        userId: Int,
        flightId: String
    ): FavoriteFlightEntity?

    // DELETE - Remove a specific user's favorite
    @Query("""
        DELETE FROM favorite_flights
        WHERE userId = :userId
        AND id = :flightId
    """)
    suspend fun removeFavorite(
        userId: Int,
        flightId: String
    )

    // CHECK - Is this flight a favorite for this user?
    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM favorite_flights
            WHERE userId = :userId
            AND id = :flightId
        )
    """)
    suspend fun isFavorite(
        userId: Int,
        flightId: String
    ): Boolean

    // DELETE - Remove all favorites belonging to one user
    @Query("""
        DELETE FROM favorite_flights
        WHERE userId = :userId
    """)
    suspend fun deleteAllFavorites(userId: Int)
}
