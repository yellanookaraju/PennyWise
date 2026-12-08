package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nookaraju.pennywise.ui.theme.Navy
import com.nookaraju.pennywise.ui.theme.Teal
import com.nookaraju.pennywise.ui.viewmodel.AuthViewModel
import com.nookaraju.pennywise.ui.viewmodel.AuthUiState
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.theme.PennyWiseTheme
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun AuthScreen(
    authViewModel: AuthViewModel
) {

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    AuthScreenContent(
        uiState = uiState,
        onLogin = { email, password ->
            authViewModel.login(email, password)
        },
        onRegister = { email, password, confirmPassword ->
            authViewModel.register(
                email,
                password,
                confirmPassword
            )
        },
        onClearError = {
            authViewModel.clearError()
        }
    )
}

@Composable
private fun AuthScreenContent(
    uiState: AuthUiState,
    initialRegistration: Boolean = false,
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String, String) -> Unit = { _, _, _ -> },
    onClearError: () -> Unit = {}
) {

    var isRegistration by remember(initialRegistration) {
        mutableStateOf(initialRegistration)
    }

    var email by remember {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    val isBusy =
        uiState.isLoading || uiState.isInitializing

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center
        ) {

            // PennyWise branding
            Text(
                text = buildAnnotatedString {

                    withStyle(
                        SpanStyle(
                            color = MaterialTheme
                                .colorScheme.onBackground
                        )
                    ) {
                        append("Penny")
                    }

                    withStyle(
                        SpanStyle(color = Teal)
                    ) {
                        append("Wise")
                    }
                },

                fontSize = 38.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Manage your money smarter",

                color = MaterialTheme
                    .colorScheme.onSurfaceVariant,

                style = MaterialTheme.typography.bodyMedium,

                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            Card(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth(),

                shape = RoundedCornerShape(24.dp),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp)
                ) {

                    Text(
                        text = if (isRegistration) {
                            "Create account"
                        } else {
                            "Welcome back"
                        },

                        style = MaterialTheme
                            .typography.headlineSmall,

                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (isRegistration) {
                            "Start your financial journey"
                        } else {
                            "Sign in to your account"
                        },

                        color = MaterialTheme
                            .colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(24.dp))

                    // Email address
                    OutlinedTextField(
                        value = email,

                        onValueChange = {
                            email = it
                            onClearError()
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Email address")
                        },

                        placeholder = {
                            Text("Enter your email")
                        },

                        singleLine = true,

                        enabled = !isBusy,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    // Password
                    OutlinedTextField(
                        value = password,

                        onValueChange = {
                            password = it
                            onClearError()
                        },

                        modifier = Modifier.fillMaxWidth(),

                        label = {
                            Text("Password")
                        },

                        singleLine = true,

                        enabled = !isBusy,

                        visualTransformation =
                            if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),

                        trailingIcon = {

                            TextButton(
                                onClick = {
                                    passwordVisible =
                                        !passwordVisible
                                },

                                enabled = !isBusy
                            ) {

                                Text(
                                    if (passwordVisible) {
                                        "Hide"
                                    } else {
                                        "Show"
                                    }
                                )
                            }
                        },

                        shape = RoundedCornerShape(12.dp)
                    )

                    // Registration-only fields
                    if (isRegistration) {

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Use at least 8 characters.",

                            style = MaterialTheme
                                .typography.bodySmall,

                            color = MaterialTheme
                                .colorScheme.onSurfaceVariant
                        )

                        Spacer(Modifier.height(16.dp))

                        OutlinedTextField(
                            value = confirmPassword,

                            onValueChange = {
                                confirmPassword = it
                                onClearError()
                            },

                            modifier = Modifier.fillMaxWidth(),

                            label = {
                                Text("Confirm password")
                            },

                            singleLine = true,

                            enabled = !isBusy,

                            visualTransformation =
                                if (confirmPasswordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },

                            keyboardOptions = KeyboardOptions(
                                keyboardType =
                                    KeyboardType.Password
                            ),

                            trailingIcon = {

                                TextButton(
                                    onClick = {
                                        confirmPasswordVisible =
                                            !confirmPasswordVisible
                                    },

                                    enabled = !isBusy
                                ) {

                                    Text(
                                        if (confirmPasswordVisible) {
                                            "Hide"
                                        } else {
                                            "Show"
                                        }
                                    )
                                }
                            },

                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Authentication error message
                    uiState.errorMessage?.let { message ->

                        Spacer(Modifier.height(16.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),

                            color = MaterialTheme
                                .colorScheme.errorContainer,

                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Text(
                                text = message,

                                modifier = Modifier.padding(12.dp),

                                color = MaterialTheme
                                    .colorScheme.onErrorContainer,

                                style = MaterialTheme
                                    .typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Submit button
                    Button(
                        onClick = {

                            if (isRegistration) {

                                onRegister(email, password, confirmPassword)

                            } else {

                                onLogin(email, password)
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),

                        enabled = !isBusy,

                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal,
                            contentColor =
                                androidx.compose.ui.graphics.Color.White
                        )
                    ) {

                        if (isBusy) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),

                                strokeWidth = 2.dp,

                                color = MaterialTheme
                                    .colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.width(10.dp))

                            Text("Please wait...")

                        } else {

                            Text(
                                text = if (isRegistration) {
                                    "Create Account"
                                } else {
                                    "Sign In"
                                },

                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Switch between login and registration
                    Column(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = if (isRegistration) {
                                "Already have an account?"
                            } else {
                                "Don't have an account?"
                            },

                            style = MaterialTheme
                                .typography.bodySmall
                        )

                        TextButton(
                            onClick = {

                                isRegistration =
                                    !isRegistration

                                password = ""

                                confirmPassword = ""

                                passwordVisible = false

                                confirmPasswordVisible = false

                                onClearError()
                            },

                            enabled = !isBusy
                        ) {

                            Text(
                                text = if (isRegistration) {
                                    "Sign In"
                                } else {
                                    "Create Account"
                                },

                                color = Teal,

                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Your money. Your control.",

                style = MaterialTheme.typography.bodySmall,

                color = MaterialTheme
                    .colorScheme.onSurfaceVariant
            )
        }
    }
}


// Login Screen previews
@PennyWisePreviews
@Composable
private fun LoginScreenPreview() {

    PennyWiseTheme {

        AuthScreenContent(
            uiState = AuthUiState(
                isInitializing = false
            ),
            initialRegistration = false
        )
    }
}

// Registration Screen previews
@PennyWisePreviews
@Composable
private fun RegistrationScreenPreview() {

    PennyWiseTheme {

        AuthScreenContent(
            uiState = AuthUiState(
                isInitializing = false
            ),
            initialRegistration = true
        )
    }
}

// Authentication validation error preview
@Preview(
    name = "Login Validation Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun LoginErrorPreview() {

    PennyWiseTheme {

        AuthScreenContent(
            uiState = AuthUiState(
                isInitializing = false,
                errorMessage = "Please enter a valid email address."
            )
        )
    }
}

// Authentication loading preview
@Preview(
    name = "Authentication Loading",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun AuthenticationLoadingPreview() {

    PennyWiseTheme {

        AuthScreenContent(
            uiState = AuthUiState(
                isInitializing = false,
                isLoading = true
            )
        )
    }
}
