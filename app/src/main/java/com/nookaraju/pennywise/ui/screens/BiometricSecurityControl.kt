package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.theme.Teal

@Composable
fun BiometricSecurityControl(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    isSaving: Boolean = false
) {

    var showDialog by remember {
        mutableStateOf(false)
    }

    TextButton(
        enabled = !isSaving,
        onClick = {
            showDialog = true
        }
    ) {
        Text(
            text = "Security",
            color = Teal
        )
    }

    if (showDialog) {

        AlertDialog(

            onDismissRequest = {
                showDialog = false
            },

            title = {
                Text("Biometric Security")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        if (enabled) {
                            "Biometric protection is enabled."
                        } else {
                            "Biometric protection is disabled."
                        }
                    )

                    Text(
                        "Protect access to your financial records " +
                        "using your device's biometric authentication."
                    )

                    Text(
                        "Your fingerprint data is managed by Android " +
                        "and is not stored by PennyWise.",

                        style = MaterialTheme.typography.bodySmall
                    )

                    Button(
                        onClick = {

                            showDialog = false

                            onEnabledChange(!enabled)
                        },

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            if (enabled) {
                                "Disable Biometric Protection"
                            } else {
                                "Enable Biometric Protection"
                            }
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        showDialog = false
                    }
                ) {
                    Text("Done")
                }
            }
        )
    }
}