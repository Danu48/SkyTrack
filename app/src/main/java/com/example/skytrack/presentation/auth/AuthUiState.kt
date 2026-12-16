
package com.example.skytrack.presentation.auth

import com.example.skytrack.data.local.entity.UserEntity

data class AuthUiState(
    val currentUser: UserEntity? = null,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)
