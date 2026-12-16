
package com.example.skytrack.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.skytrack.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    // READ - Get all users
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    // READ - Get user by ID
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: Int): Flow<UserEntity?>

    // AUTHENTICATION - Find account by email
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    // AUTHENTICATION - Check if email exists
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE email = :email)")
    suspend fun emailExists(email: String): Boolean

    // AUTHENTICATION - Verify email and password hash
    @Query("""
        SELECT * FROM users
        WHERE email = :email
        AND passwordHash = :passwordHash
        LIMIT 1
    """)
    suspend fun login(
        email: String,
        passwordHash: String
    ): UserEntity?

    // UPDATE
    @Update
    suspend fun updateUser(user: UserEntity)

    // DELETE
    @Delete
    suspend fun deleteUser(user: UserEntity)
}
