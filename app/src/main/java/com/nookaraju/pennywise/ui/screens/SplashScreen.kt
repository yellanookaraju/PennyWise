package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.theme.Navy
import com.nookaraju.pennywise.ui.theme.Teal
import com.nookaraju.pennywise.ui.theme.PennyWiseTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {

    // Detect Android Studio Preview mode
    val isPreview = LocalInspectionMode.current

    // Run splash navigation only in the actual application
    if (!isPreview) {

        LaunchedEffect(Unit) {

            delay(2000)

            onSplashFinished()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .safeDrawingPadding()
    ) {

        Column(
            modifier = Modifier.align(Alignment.Center),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            // PennyWise logo
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(
                        color = Teal,
                        shape = RoundedCornerShape(24.dp)
                    ),

                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "\u00A3",
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Application name
            Text(
                text = buildAnnotatedString {

                    withStyle(
                        SpanStyle(
                            color = Color.White
                        )
                    ) {
                        append("Penny")
                    }

                    withStyle(
                        SpanStyle(
                            color = Teal
                        )
                    ) {
                        append("Wise")
                    }
                },

                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            // Application tagline
            Text(
                text = "Smart money. Better decisions.",
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp
            )

            Spacer(
                modifier = Modifier.height(40.dp)
            )

            // Loading indicator
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = Teal,
                strokeWidth = 3.dp
            )
        }

        // Footer
        Text(
            text = "Your personal expense tracker",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }
}

// Android Studio Compose Preview
@PennyWisePreviews
@Composable
private fun SplashScreenPreview() {

    PennyWiseTheme {

        SplashScreen(
            onSplashFinished = {}
        )
    }
}