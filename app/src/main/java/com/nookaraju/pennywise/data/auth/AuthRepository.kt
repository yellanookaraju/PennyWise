package com.nookaraju.pennywise.data.auth

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

class AuthRepository(
    private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    // Retrieve the currently signed-in user
    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    // Check whether a user is signed in
    val isUserLoggedIn: Boolean
        get() = currentUser != null

    // Retrieve the authenticated user's unique ID
    val currentUserId: String?
        get() = currentUser?.uid

    // Register a new user using email and password
    fun registerUser(
        email: String,
        password: String,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        firebaseAuth
            .createUserWithEmailAndPassword(
                email.trim(),
                password
            )
            .addOnCompleteListener { task ->

                val user = if (task.isSuccessful) {
                    task.result?.user
                } else {
                    null
                }

                if (task.isSuccessful && user != null) {

                    onSuccess(user)

                } else {

                    onFailure(
                        task.exception
                            ?: IllegalStateException(
                                "Registration failed."
                            )
                    )
                }
            }
    }

    // Sign in an existing user
    fun loginUser(
        email: String,
        password: String,
        onSuccess: (FirebaseUser) -> Unit,
        onFailure: (Exception) -> Unit
    ) {

        firebaseAuth
            .signInWithEmailAndPassword(
                email.trim(),
                password
            )
            .addOnCompleteListener { task ->

                val user = if (task.isSuccessful) {
                    task.result?.user
                } else {
                    null
                }

                if (task.isSuccessful && user != null) {

                    onSuccess(user)

                } else {

                    onFailure(
                        task.exception
                            ?: IllegalStateException(
                                "Login failed."
                            )
                    )
                }
            }
    }

    // Sign out the current user
    fun logoutUser() {

        firebaseAuth.signOut()
    }

    // Observe authentication session changes
    fun addAuthStateListener(
        listener: FirebaseAuth.AuthStateListener
    ) {

        firebaseAuth.addAuthStateListener(listener)
    }

    // Remove listener when no longer required
    fun removeAuthStateListener(
        listener: FirebaseAuth.AuthStateListener
    ) {

        firebaseAuth.removeAuthStateListener(listener)
    }
}