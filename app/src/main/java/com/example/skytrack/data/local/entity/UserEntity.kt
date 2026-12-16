
package com.example.skytrack.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [
        androidx.room.Index(value = ["email"], unique = true)
    ]
)
data class UserEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val photoUri: String? = null,

    val role: String = "USER",

    val email: String,

    val passwordHash: String
)
