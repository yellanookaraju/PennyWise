package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.firebase.auth.FirebaseAuth
import com.nookaraju.pennywise.data.security.BiometricAuthManager
import com.nookaraju.pennywise.data.security.BiometricPreferences
import com.nookaraju.pennywise.ui.theme.Teal

@Composable
fun BiometricSessionGate(
    userId: String,
    onLogout: () -> Unit,
    content: @Composable (
        Boolean,
        (Boolean) -> Unit
    ) -> Unit
) {

    val activity = LocalContext.current as FragmentActivity

    val preferences = remember(userId) {
        BiometricPreferences(activity, userId)
    }

    val manager = remember(activity) {
        BiometricAuthManager(activity)
    }

    var enabled by remember(userId) {
        mutableStateOf(preferences.isEnabled())
    }

    var unlocked by remember(userId) {
        mutableStateOf(!preferences.isEnabled())
    }

    var authenticating by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var active by remember {
        mutableStateOf(true)
    }

    DisposableEffect(activity, userId) {

        active = true

        val observer = LifecycleEventObserver { _, event ->

            if (event == Lifecycle.Event.ON_STOP && enabled) {
                unlocked = false
            }
        }

        activity.lifecycle.addObserver(observer)

        onDispose {
            active = false
            activity.lifecycle.removeObserver(observer)
        }
    }

    fun authenticate(onVerified: () -> Unit) {

        if (authenticating) return

        if (FirebaseAuth.getInstance().currentUser?.uid != userId) {
            return
        }

        authenticating = true
        errorMessage = null

        manager.authenticate(

            onSuccess = {

                authenticating = false

                if (
                    active &&
                    FirebaseAuth.getInstance().currentUser?.uid == userId &&
                    activity.lifecycle.currentState.isAtLeast(
                        Lifecycle.State.STARTED
                    )
                ) {
                    errorMessage = null
                    onVerified()
                }
            },

            onError = { message ->

                authenticating = false

                if (active) {
                    errorMessage = message
                }
            },

            onFailed = {
                errorMessage = "Authentication not recognised. Try again."
            }
        )
    }

    fun changeProtection(newValue: Boolean) {

        if (newValue == enabled) return

        authenticate {

            preferences.setEnabled(newValue)

            enabled = newValue
            unlocked = true
        }
    }

    val sessionStateHolder = rememberSaveableStateHolder()

    if (enabled && !unlocked) {

        BiometricLockScreen(
            isAuthenticating = authenticating,
            errorMessage = errorMessage,

            onUnlock = {
                authenticate {
                    unlocked = true
                }
            },

            onLogout = onLogout
        )

    } else {

        sessionStateHolder.SaveableStateProvider(
            key = userId
        ) {
            content(
                enabled,
                { newValue ->
                    changeProtection(newValue)
                }
            )
        }

        if (!errorMessage.isNullOrBlank() && !authenticating) {

            AlertDialog(
                onDismissRequest = {
                    errorMessage = null
                },

                title = {
                    Text("Biometric Security")
                },

                text = {
                    Text(errorMessage.orEmpty())
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            errorMessage = null
                        }
                    ) {
                        Text("OK", color = Teal)
                    }
                }
            )
        }
    }
}