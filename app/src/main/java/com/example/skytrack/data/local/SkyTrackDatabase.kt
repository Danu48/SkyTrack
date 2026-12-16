
package com.example.skytrack.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.skytrack.data.local.dao.UserDao
import com.example.skytrack.data.local.dao.FavoriteFlightDao
import com.example.skytrack.data.local.entity.UserEntity
import com.example.skytrack.data.local.entity.FavoriteFlightEntity

@Database(
    entities = [
        UserEntity::class,
        FavoriteFlightEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class SkyTrackDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun favoriteFlightDao(): FavoriteFlightDao
}
