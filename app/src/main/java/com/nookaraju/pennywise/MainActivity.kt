
package com.nookaraju.pennywise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.screens.*
import com.nookaraju.pennywise.ui.theme.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PennyWiseTheme {
                PennyWiseApp()
            }
        }
    }
}

private data class NavigationItem(
    val route: String,
    val label: String
)

@Composable
fun PennyWiseApp() {

    var currentScreen by rememberSaveable {
        mutableStateOf("splash")
    }

    var previousScreen by rememberSaveable {
        mutableStateOf("dashboard")
    }

    val stateHolder = rememberSaveableStateHolder()

    val navigationItems = listOf(
        NavigationItem("dashboard", "Home"),
        NavigationItem("transactions", "Activity"),
        NavigationItem("add", "Add"),
        NavigationItem("insights", "Insights"),
        NavigationItem("budget", "Budget")
    )

    fun openAddTransaction() {
        if (currentScreen != "add") {
            previousScreen = currentScreen
            currentScreen = "add"
        }
    }

    fun closeAddTransaction() {
        stateHolder.removeState("add")
        currentScreen = previousScreen
    }

    BackHandler(
        enabled = currentScreen != "dashboard" &&
                currentScreen != "splash"
    ) {
        if (currentScreen == "add") {
            closeAddTransaction()
        } else {
            currentScreen = "dashboard"
        }
    }

    if (currentScreen == "splash") {

        SplashScreen(
            onSplashFinished = {
                currentScreen = "dashboard"
            }
        )

    } else {

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,

            contentWindowInsets = WindowInsets(0, 0, 0, 0),

            bottomBar = {

                if (currentScreen != "add") {

                    NavigationBar(
                        containerColor =
                            MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {

                        navigationItems.forEach { item ->

                            NavigationBarItem(

                                selected =
                                    currentScreen == item.route,

                                onClick = {

                                    if (item.route == "add") {
                                        openAddTransaction()
                                    } else {
                                        currentScreen = item.route
                                    }
                                },

                                icon = {
                                    PennyWiseNavigationIcon(
                                        route = item.route
                                    )
                                },

                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme
                                            .typography.labelSmall
                                    )
                                },

                                alwaysShowLabel = true,

                                colors =
                                    NavigationBarItemDefaults.colors(

                                        selectedIconColor = Teal,

                                        selectedTextColor = Teal,

                                        indicatorColor =
                                            Teal.copy(alpha = 0.12f),

                                        unselectedIconColor =
                                            MaterialTheme.colorScheme
                                                .onSurfaceVariant,

                                        unselectedTextColor =
                                            MaterialTheme.colorScheme
                                                .onSurfaceVariant
                                    )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {

                stateHolder.SaveableStateProvider(
                    key = currentScreen
                ) {

                    when (currentScreen) {

                        "dashboard" -> DashboardScreen(
                            onAddTransaction = {
                                openAddTransaction()
                            }
                        )

                        "transactions" -> TransactionsScreen(
                            onAddTransaction = {
                                openAddTransaction()
                            }
                        )

                        "add" -> AddTransactionScreen(
                            onCancel = {
                                closeAddTransaction()
                            }
                        )

                        "insights" -> InsightsScreen()

                        "budget" -> BudgetScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun PennyWiseNavigationIcon(
    route: String
) {

    val iconColor = LocalContentColor.current

    Canvas(
        modifier = Modifier.size(24.dp)
    ) {

        val unit = size.width / 24f
        val lineWidth = 1.8.dp.toPx()

        fun line(
            x1: Float,
            y1: Float,
            x2: Float,
            y2: Float
        ) {
            drawLine(
                color = iconColor,
                start = Offset(x1 * unit, y1 * unit),
                end = Offset(x2 * unit, y2 * unit),
                strokeWidth = lineWidth,
                cap = StrokeCap.Round
            )
        }

        when (route) {

            "dashboard" -> {

                val house = Path().apply {
                    moveTo(3f * unit, 11f * unit)
                    lineTo(12f * unit, 3f * unit)
                    lineTo(21f * unit, 11f * unit)
                    lineTo(19f * unit, 11f * unit)
                    lineTo(19f * unit, 21f * unit)
                    lineTo(5f * unit, 21f * unit)
                    lineTo(5f * unit, 11f * unit)
                    close()
                }

                drawPath(
                    path = house,
                    color = iconColor,
                    style = Stroke(width = lineWidth)
                )

                line(10f, 21f, 10f, 15f)
                line(10f, 15f, 14f, 15f)
                line(14f, 15f, 14f, 21f)
            }

            "transactions" -> {

                line(4f, 7f, 20f, 7f)
                line(16f, 3f, 20f, 7f)
                line(16f, 11f, 20f, 7f)

                line(20f, 17f, 4f, 17f)
                line(8f, 13f, 4f, 17f)
                line(8f, 21f, 4f, 17f)
            }

            "add" -> {

                drawCircle(
                    color = iconColor,
                    radius = 9f * unit,
                    style = Stroke(width = lineWidth)
                )

                line(7f, 12f, 17f, 12f)
                line(12f, 7f, 12f, 17f)
            }

            "insights" -> {

                line(3f, 21f, 21f, 21f)

                drawRect(
                    color = iconColor,
                    topLeft = Offset(5f * unit, 13f * unit),
                    size = Size(3f * unit, 6f * unit)
                )

                drawRect(
                    color = iconColor,
                    topLeft = Offset(11f * unit, 8f * unit),
                    size = Size(3f * unit, 11f * unit)
                )

                drawRect(
                    color = iconColor,
                    topLeft = Offset(17f * unit, 3f * unit),
                    size = Size(3f * unit, 16f * unit)
                )
            }

            "budget" -> {

                drawRoundRect(
                    color = iconColor,
                    topLeft = Offset(3f * unit, 5f * unit),
                    size = Size(18f * unit, 15f * unit),
                    cornerRadius =
                        androidx.compose.ui.geometry.CornerRadius(
                            3f * unit
                        ),
                    style = Stroke(width = lineWidth)
                )

                line(15f, 10f, 21f, 10f)
                line(15f, 15f, 21f, 15f)
                line(15f, 10f, 15f, 15f)

                drawCircle(
                    color = iconColor,
                    radius = 0.9f * unit,
                    center = Offset(
                        18f * unit,
                        12.5f * unit
                    )
                )
            }
        }
    }
}
