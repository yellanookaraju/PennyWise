package com.nookaraju.pennywise.data.security

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class BiometricAuthManager(
    private val activity: FragmentActivity
) {

    private val biometricManager =
        BiometricManager.from(activity)

    private val authenticators =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        } else {

            BiometricManager.Authenticators.BIOMETRIC_STRONG
        }

    fun isAuthenticationAvailable(): Boolean {

        return biometricManager.canAuthenticate(
            authenticators
        ) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun authenticate(
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
        onFailed: () -> Unit = {}
    ) {

        if (!isAuthenticationAvailable()) {

            onError(
                "Biometric authentication is unavailable. " +
                "Check your device security settings."
            )

            return
        }

        val executor =
            ContextCompat.getMainExecutor(activity)

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,

            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    onSuccess()
                }

                override fun onAuthenticationError(
                    errorCode: Int,
                    errString: CharSequence
                ) {
                    super.onAuthenticationError(
                        errorCode,
                        errString
                    )

                    onError(errString.toString())
                }

                override fun onAuthenticationFailed() {

                    super.onAuthenticationFailed()

                    onFailed()
                }
            }
        )

        val promptBuilder =
            BiometricPrompt.PromptInfo.Builder()
                .setTitle("Unlock PennyWise")
                .setSubtitle(
                    "Verify your identity to access financial records"
                )
                .setAllowedAuthenticators(authenticators)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {

            promptBuilder.setNegativeButtonText("Cancel")
        }

        biometricPrompt.authenticate(
            promptBuilder.build()
        )
    }
}