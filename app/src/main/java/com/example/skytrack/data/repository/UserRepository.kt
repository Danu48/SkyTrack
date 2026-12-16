
package com.example.skytrack.data.repository

import com.example.skytrack.data.local.dao.UserDao
import com.example.skytrack.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val userDao: UserDao
) {

    // PROFILE CRUD

    suspend fun insertUser(user: UserEntity): Long {
        return userDao.insertUser(user)
    }

    fun getAllUsers(): Flow<List<UserEntity>> {
        return userDao.getAllUsers()
    }

    fun getUserById(userId: Int): Flow<UserEntity?> {
        return userDao.getUserById(userId)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }

    // AUTHENTICATION

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun emailExists(email: String): Boolean {
        return userDao.emailExists(email)
    }

    suspend fun login(
        email: String,
        passwordHash: String
    ): UserEntity? {
        return userDao.login(email, passwordHash)
    }
}
