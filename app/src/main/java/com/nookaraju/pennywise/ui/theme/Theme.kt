
package com.nookaraju.pennywise.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = Navy,
    secondary = Amber,
    onSecondary = Navy,
    tertiary = Navy,
    background = LightBackground,
    onBackground = PrimaryText,
    surface = White,
    onSurface = PrimaryText,
    onSurfaceVariant = SecondaryText,
    error = ExpenseRed,
    outline = BorderGray
)

private val DarkColorScheme = darkColorScheme(
    primary = Teal,
    onPrimary = Navy,
    secondary = Amber,
    onSecondary = Navy,
    tertiary = Amber,
    background = Navy,
    onBackground = White,
    surface = DarkSurface,
    onSurface = White,
    onSurfaceVariant = BorderGray,
    error = ExpenseRed,
    outline = SecondaryText
)

@Composable
fun PennyWiseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
