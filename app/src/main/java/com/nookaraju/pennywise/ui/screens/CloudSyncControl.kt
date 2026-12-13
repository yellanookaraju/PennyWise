package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.data.sync.SyncStatus
import com.nookaraju.pennywise.ui.theme.Teal

@Composable
fun CloudSyncControl(
    enabled: Boolean,
    status: SyncStatus,
    onEnabledChange: (Boolean) -> Unit,
    onSyncNow: () -> Unit
) {

    var dialog by remember {
        mutableStateOf("none")
    }

    TextButton(
        onClick = {
            dialog = "settings"
        }
    ) {
        Text(
            text = when {
                !enabled -> "Cloud: Off"
                status == SyncStatus.OFFLINE -> "Cloud: Offline"
                status == SyncStatus.SYNCING -> "Syncing..."
                status == SyncStatus.SYNCED -> "Cloud: Synced"
                status == SyncStatus.ERROR -> "Cloud: Retry"
                else -> "Cloud: Pending"
            },
            color = Teal
        )
    }

    when (dialog) {

        "settings" -> {

            AlertDialog(
                onDismissRequest = {
                    dialog = "none"
                },

                title = {
                    Text("Cloud Synchronisation")
                },

                text = {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            if (enabled) {
                                "Cloud synchronisation is enabled."
                            } else {
                                "Your financial records are stored locally."
                            }
                        )

                        if (!enabled) {

                            Button(
                                onClick = {
                                    dialog = "consent"
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Enable Cloud Sync")
                            }

                        } else {

                            Text(
                                when (status) {
                                    SyncStatus.SYNCING ->
                                        "Synchronising records..."

                                    SyncStatus.SYNCED ->
                                        "Synchronisation successful."

                                    SyncStatus.OFFLINE ->
                                        "You are offline. Changes are saved locally and will synchronise when internet access returns."

                                    SyncStatus.ERROR ->
                                        "Synchronisation failed. Please retry."

                                    else ->
                                        "Waiting for synchronisation."
                                }
                            )

                            Button(
                                onClick = onSyncNow,

                                enabled =
                                    status != SyncStatus.SYNCING &&
                                    status != SyncStatus.OFFLINE,

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Sync Now")
                            }

                            OutlinedButton(
                                onClick = {
                                    onEnabledChange(false)
                                    dialog = "none"
                                },

                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Disable Cloud Sync")
                            }
                        }

                        Text(
                            "Disabling sync does not delete previously uploaded records. Transfers already started may still complete.",

                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            dialog = "none"
                        }
                    ) {
                        Text("Done")
                    }
                }
            )
        }

        "consent" -> {

            AlertDialog(
                onDismissRequest = {
                    dialog = "none"
                },

                title = {
                    Text("Enable Cloud Sync?")
                },

                text = {
                    Text(
                        "Your existing and future financial records, " +
                        "including income, expenses, descriptions, notes, " +
                        "dates and budgets, will be uploaded to Firebase " +
                        "under your signed-in account. Cloud records may " +
                        "also be downloaded to this device. You can " +
                        "disable synchronisation at any time."
                    )
                },

                confirmButton = {

                    Button(
                        onClick = {
                            dialog = "none"
                            onEnabledChange(true)
                        }
                    ) {
                        Text("Agree and Enable")
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            dialog = "settings"
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
