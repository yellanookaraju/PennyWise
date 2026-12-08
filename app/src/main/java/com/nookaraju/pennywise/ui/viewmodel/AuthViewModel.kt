package com.nookaraju.pennywise.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.nookaraju.pennywise.data.auth.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Authentication screen state
data class AuthUiState(
    val isInitializing: Boolean = true,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userId: String? = null,
    val userEmail: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(AuthUiState())

    val uiState: StateFlow<AuthUiState> =
        _uiState.asStateFlow()

    private var isCleared = false

    // Observe Firebase authentication session changes
    private val authStateListener =
        FirebaseAuth.AuthStateListener { auth ->

            if (!isCleared) {

                val user = auth.currentUser

                _uiState.update { state ->

                    state.copy(
                        isInitializing = false,
                        isLoggedIn = user != null,
                        userId = user?.uid,
                        userEmail = user?.email
                    )
                }
            }
        }

    init {
        repository.addAuthStateListener(authStateListener)
    }

    // Register a new user
    fun register(
        email: String,
        password: String,
        confirmPassword: String
    ) {

        if (_uiState.value.isLoading ||
            _uiState.value.isInitializing ||
            _uiState.value.isLoggedIn
        ) return

        val cleanedEmail = email.trim()

        // Validate email address
        if (!isValidEmail(cleanedEmail)) {
            showError("Please enter a valid email address.")
            return
        }

        // Validate password length
        if (password.length < 8) {
            showError(
                "Password must contain at least 8 characters."
            )
            return
        }

        if (password.length > 128) {
            showError(
                "Password cannot exceed 128 characters."
            )
            return
        }

        // Validate password confirmation
        if (password != confirmPassword) {
            showError("Passwords do not match.")
            return
        }

        startLoading()

        repository.registerUser(
            email = cleanedEmail,
            password = password,

            onSuccess = { user ->

                if (!isCleared) {

                    _uiState.update { state ->

                        state.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            userId = user.uid,
                            userEmail = user.email,
                            errorMessage = null
                        )
                    }
                }
            },

            onFailure = { exception ->

                if (!isCleared) {

                    showError(
                        getAuthErrorMessage(
                            exception = exception,
                            isRegistration = true
                        )
                    )
                }
            }
        )
    }

    // Sign in an existing user
    fun login(
        email: String,
        password: String
    ) {

        if (_uiState.value.isLoading ||
            _uiState.value.isInitializing ||
            _uiState.value.isLoggedIn
        ) return

        val cleanedEmail = email.trim()

        if (!isValidEmail(cleanedEmail)) {
            showError("Please enter a valid email address.")
            return
        }

        if (password.isBlank()) {
            showError("Please enter your password.")
            return
        }

        startLoading()

        repository.loginUser(
            email = cleanedEmail,
            password = password,

            onSuccess = { user ->

                if (!isCleared) {

                    _uiState.update { state ->

                        state.copy(
                            isLoading = false,
                            isLoggedIn = true,
                            userId = user.uid,
                            userEmail = user.email,
                            errorMessage = null
                        )
                    }
                }
            },

            onFailure = { exception ->

                if (!isCleared) {

                    showError(
                        getAuthErrorMessage(
                            exception = exception,
                            isRegistration = false
                        )
                    )
                }
            }
        )
    }

    // Sign out the authenticated user
    fun logout() {

        if (_uiState.value.isLoading) return

        repository.logoutUser()

        _uiState.value = AuthUiState(
            isInitializing = false
        )
    }

    // Validate email format
    private fun isValidEmail(email: String): Boolean {

        return email.isNotBlank() &&
                email.length <= 254 &&
                Patterns.EMAIL_ADDRESS
                    .matcher(email)
                    .matches()
    }

    // Start authentication loading state
    private fun startLoading() {

        _uiState.update { state ->

            state.copy(
                isLoading = true,
                errorMessage = null
            )
        }
    }

    // Display safe authentication errors
    private fun showError(message: String) {

        _uiState.update { state ->

            state.copy(
                isLoading = false,
                errorMessage = message
            )
        }
    }

    // Convert Firebase exceptions into user-friendly messages
    private fun getAuthErrorMessage(
        exception: Exception,
        isRegistration: Boolean
    ): String {

        return when (exception) {

            is FirebaseNetworkException -> {
                "No network connection. Please try again."
            }

            is FirebaseTooManyRequestsException -> {
                "Too many attempts. Please try again later."
            }

            is FirebaseAuthWeakPasswordException -> {
                "Please choose a stronger password."
            }

            else -> {

                if (isRegistration) {
                    "Unable to create an account. " +
                            "Please check your details and try again."
                } else {
                    "Unable to sign in. " +
                            "Please check your email and password."
                }
            }
        }
    }

    // Clear authentication error message
    fun clearError() {

        _uiState.update { state ->

            state.copy(
                errorMessage = null
            )
        }
    }

    // Remove Firebase listener when ViewModel is destroyed
    override fun onCleared() {

        isCleared = true

        repository.removeAuthStateListener(authStateListener)

        super.onCleared()
    }
}