package com.nookaraju.pennywise.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

@Preview(
    name = "Light Mode",
    group = "PennyWise",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852,
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Dark Mode",
    group = "PennyWise",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Compact Mobile",
    group = "PennyWise",
    showBackground = true,
    widthDp = 320,
    heightDp = 640
)
@Preview(
    name = "Landscape",
    group = "PennyWise",
    showBackground = true,
    widthDp = 852,
    heightDp = 393
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.FUNCTION,
    AnnotationTarget.ANNOTATION_CLASS
)
annotation class PennyWisePreviews