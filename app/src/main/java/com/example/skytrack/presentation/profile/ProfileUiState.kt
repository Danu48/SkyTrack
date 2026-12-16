package com.example.skytrack.presentation.profile

import com.example.skytrack.data.local.entity.UserEntity

data class ProfileUiState(
    val user: UserEntity? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)