package com.nookaraju.pennywise.ui.screens

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nookaraju.pennywise.PennyWiseApp
import com.nookaraju.pennywise.ui.theme.Teal
import com.nookaraju.pennywise.ui.viewmodel.AuthViewModel
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel

@Composable
fun AuthNavigation(
    authViewModel: AuthViewModel = viewModel()
) {

    val authState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    var splashFinished by remember {
        mutableStateOf(false)
    }

    val userId = authState.userId

    when {

        // Display the original PennyWise splash screen
        !splashFinished -> {

            SplashScreen(
                onSplashFinished = {
                    splashFinished = true
                }
            )
        }

        // Wait for Firebase session restoration
        authState.isInitializing ||
                authState.isLoading &&
                authState.isLoggedIn -> {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),

                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(
                    color = Teal
                )
            }
        }

        // Display authentication screen
        !authState.isLoggedIn ||
                userId.isNullOrBlank() -> {

            AuthScreen(
                authViewModel = authViewModel
            )
        }

        // Create an isolated financial session
        else -> {

            key(userId) {

                AuthenticatedSession(
                    userId = userId,

                    onLogout = {
                        authViewModel.logout()
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedSession(
    userId: String,
    onLogout: () -> Unit
) {

    val application =
        LocalContext.current.applicationContext
                as Application

    // Create a separate ViewModel store for this session
    val sessionOwner = remember(userId) {

        object : ViewModelStoreOwner {

            override val viewModelStore =
                ViewModelStore()
        }
    }

    // Clear financial ViewModels when the session ends
    DisposableEffect(sessionOwner) {

        onDispose {

            sessionOwner.viewModelStore.clear()
        }
    }

    val factory = remember(application, userId) {

        PennyWiseViewModel.Factory(
            application = application,
            userId = userId
        )
    }

    val pennyWiseViewModel: PennyWiseViewModel =
        viewModel(
            viewModelStoreOwner = sessionOwner,
            factory = factory
        )

    BiometricSessionGate(
        userId = userId,
        onLogout = onLogout
    ) { biometricEnabled, onBiometricEnabledChange ->

        PennyWiseApp(
            pennyWiseViewModel = pennyWiseViewModel,
            onLogout = onLogout,
            biometricEnabled = biometricEnabled,
            onBiometricEnabledChange = onBiometricEnabledChange
        )
    }
}