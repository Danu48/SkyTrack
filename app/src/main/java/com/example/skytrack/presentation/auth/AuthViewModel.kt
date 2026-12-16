
package com.example.skytrack.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skytrack.data.local.entity.UserEntity
import com.example.skytrack.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // REGISTER
    fun register(
        name: String,
        email: String,
        password: String
    ) {

        viewModelScope.launch {

            if (name.isBlank() ||
                email.isBlank() ||
                password.isBlank()
            ) {
                _uiState.value = _uiState.value.copy(
                    error = "Please complete all fields."
                )
                return@launch
            }

            if (!android.util.Patterns.EMAIL_ADDRESS
                    .matcher(email.trim())
                    .matches()
            ) {
                _uiState.value = _uiState.value.copy(
                    error = "Please enter a valid email."
                )
                return@launch
            }

            if (password.length < 6) {
                _uiState.value = _uiState.value.copy(
                    error = "Password must contain at least 6 characters."
                )
                return@launch
            }

            _uiState.value = AuthUiState(isLoading = true)

            try {

                val normalizedEmail = email.trim().lowercase()

                if (repository.emailExists(normalizedEmail)) {
                    _uiState.value = AuthUiState(
                        error = "This email is already registered."
                    )
                    return@launch
                }

                val user = UserEntity(
                    name = name.trim(),
                    email = normalizedEmail,
                    passwordHash = PasswordHasher.hashPassword(password),
                    role = "USER"
                )

                val userId = repository.insertUser(user)

                _uiState.value = AuthUiState(
                    currentUser = user.copy(id = userId.toInt()),
                    isLoggedIn = true
                )

            } catch (exception: Exception) {

                _uiState.value = AuthUiState(
                    error = exception.message
                        ?: "Unable to create account."
                )
            }
        }
    }

    // LOGIN
    fun login(
        email: String,
        password: String
    ) {

        viewModelScope.launch {

            if (email.isBlank() || password.isBlank()) {
                _uiState.value = AuthUiState(
                    error = "Enter your email and password."
                )
                return@launch
            }

            _uiState.value = AuthUiState(isLoading = true)

            try {

                val user = repository.getUserByEmail(
                    email.trim().lowercase()
                )

                if (user == null ||
                    !PasswordHasher.verifyPassword(
                        password,
                        user.passwordHash
                    )
                ) {
                    _uiState.value = AuthUiState(
                        error = "Incorrect email or password."
                    )
                    return@launch
                }

                _uiState.value = AuthUiState(
                    currentUser = user,
                    isLoggedIn = true
                )

            } catch (exception: Exception) {

                _uiState.value = AuthUiState(
                    error = exception.message
                        ?: "Login failed."
                )
            }
        }
    }

    // LOGOUT
    fun logout() {
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
