package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.theme.Teal

@Composable
fun BiometricLockScreen(
    isAuthenticating: Boolean,
    errorMessage: String?,
    onUnlock: () -> Unit,
    onLogout: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "PennyWise",
                color = Teal,
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(Modifier.height(48.dp))

            Text(
                text = "Unlock PennyWise",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Authenticate to securely access your financial records.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(32.dp))

            if (isAuthenticating) {

                CircularProgressIndicator(color = Teal)

            } else {

                Button(
                    onClick = onUnlock,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Teal
                    )
                ) {
                    Text("Unlock with Biometrics")
                }
            }

            if (!errorMessage.isNullOrBlank()) {

                Spacer(Modifier.height(16.dp))

                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = onLogout,
                enabled = !isAuthenticating
            ) {
                Text("Sign out", color = Teal)
            }

            Spacer(Modifier.height(32.dp))

            Text(
                text = "Protected by Android device security",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}