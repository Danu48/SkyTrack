
package com.example.skytrack.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytrack.data.local.entity.UserEntity
import com.example.skytrack.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var currentUserId: Int? = null

    // LOAD CURRENT USER
    fun loadProfile(userId: Int) {

        if (currentUserId == userId) return

        currentUserId = userId

        viewModelScope.launch {

            _uiState.value = ProfileUiState(isLoading = true)

            repository.getUserById(userId).collect { user ->

                if (currentUserId == userId) {
                    _uiState.value = ProfileUiState(
                        user = user,
                        isLoading = false
                    )
                }
            }
        }
    }

    // UPDATE PROFILE
    fun updateProfile(user: UserEntity) {

        viewModelScope.launch {
            try {
                repository.updateUser(user)
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Unable to update profile."
                )
            }
        }
    }

    // DELETE PROFILE
    fun deleteProfile() {

        val user = _uiState.value.user ?: return

        viewModelScope.launch {
            try {
                repository.deleteUser(user)
                currentUserId = null
                _uiState.value = ProfileUiState()
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = exception.message ?: "Unable to delete profile."
                )
            }
        }
    }
}
