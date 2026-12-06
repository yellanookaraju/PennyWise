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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.ui.screens.*
import com.nookaraju.pennywise.ui.theme.*
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel
import kotlinx.coroutines.launch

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
fun PennyWiseApp(
    pennyWiseViewModel: PennyWiseViewModel = viewModel()
) {

    // Observe shared financial data
    val uiState by pennyWiseViewModel.uiState
        .collectAsStateWithLifecycle()

    // Observe database operation status
    val isSaving by pennyWiseViewModel.isSaving
        .collectAsStateWithLifecycle()

    val errorMessage by pennyWiseViewModel.errorMessage
        .collectAsStateWithLifecycle()

    // Notification state
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val coroutineScope = rememberCoroutineScope()

    // Current navigation screen
    var currentScreen by rememberSaveable {
        mutableStateOf("splash")
    }

    var previousScreen by rememberSaveable {
        mutableStateOf("dashboard")
    }

    // Store the ID of the transaction being edited
    var editingTransactionId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    // Retrieve the original transaction from Room data
    val editingTransaction = uiState.transactions.firstOrNull {
        it.id == editingTransactionId
    }

    val stateHolder = rememberSaveableStateHolder()

    // Display success notifications
    fun showSuccessMessage(message: String) {

        coroutineScope.launch {

            snackbarHostState
                .currentSnackbarData
                ?.dismiss()

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
                withDismissAction = true
            )
        }
    }

    // Display database errors
    LaunchedEffect(errorMessage) {

        errorMessage?.let { message ->

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Long,
                withDismissAction = true
            )

            pennyWiseViewModel.clearError()
        }
    }

    val navigationItems = listOf(
        NavigationItem("dashboard", "Home"),
        NavigationItem("transactions", "Activity"),
        NavigationItem("add", "Add"),
        NavigationItem("insights", "Insights"),
        NavigationItem("budget", "Budget")
    )

    // Open an empty transaction form
    fun openAddTransaction() {

        if (currentScreen != "add" && !isSaving) {

            previousScreen = currentScreen

            editingTransactionId = null

            stateHolder.removeState("add")

            currentScreen = "add"
        }
    }

    // Open an existing transaction in edit mode
    fun openEditTransaction(
        transaction: TransactionEntity
    ) {

        if (currentScreen != "add" && !isSaving) {

            previousScreen = currentScreen

            editingTransactionId = transaction.id

            stateHolder.removeState("add")

            currentScreen = "add"
        }
    }

    // Close transaction form
    fun closeAddTransaction() {

        stateHolder.removeState("add")

        editingTransactionId = null

        currentScreen = previousScreen
    }

    // Handle Android back navigation
    BackHandler(
        enabled = currentScreen != "dashboard" &&
                currentScreen != "splash"
    ) {

        if (!isSaving) {

            if (currentScreen == "add") {

                closeAddTransaction()

            } else {

                currentScreen = "dashboard"
            }
        }
    }

    // Splash screen
    if (currentScreen == "splash") {

        SplashScreen(
            onSplashFinished = {

                pennyWiseViewModel.refreshMonth()

                currentScreen = "dashboard"
            }
        )

    } else {

        Scaffold(
            modifier = Modifier.fillMaxSize(),

            containerColor =
                MaterialTheme.colorScheme.background,

            // Keep notifications above system navigation
            snackbarHost = {

                SnackbarHost(
                    hostState = snackbarHostState,

                    modifier = if (currentScreen == "add") {

                        Modifier
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(bottom = 12.dp)

                    } else {

                        Modifier.padding(bottom = 8.dp)
                    }
                )
            },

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

                                    if (!isSaving) {

                                        pennyWiseViewModel.refreshMonth()

                                        if (item.route == "add") {

                                            openAddTransaction()

                                        } else {

                                            currentScreen = item.route
                                        }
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

                        // Dashboard screen
                        "dashboard" -> DashboardScreen(

                            onAddTransaction = {

                                openAddTransaction()
                            }
                        )

                        // Transactions screen
                        "transactions" -> TransactionsScreen(

                            pennyWiseViewModel =
                                pennyWiseViewModel,

                            onAddTransaction = {

                                openAddTransaction()
                            },

                            onEditTransaction = { transaction ->

                                openEditTransaction(transaction)
                            },

                            onTransactionDeleted = {

                                showSuccessMessage(
                                    "Transaction deleted successfully"
                                )
                            }
                        )

                        // Add or Edit Transaction screen
                        "add" -> {

                            when {

                                // Wait for Room data when restoring edit mode
                                editingTransactionId != null &&
                                        uiState.isLoading -> {

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .safeDrawingPadding(),

                                        contentAlignment =
                                            androidx.compose.ui.Alignment.Center
                                    ) {

                                        CircularProgressIndicator(
                                            color = Teal
                                        )
                                    }
                                }

                                // Prevent editing a missing transaction
                                editingTransactionId != null &&
                                        editingTransaction == null -> {

                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .safeDrawingPadding()
                                            .padding(24.dp),

                                        verticalArrangement =
                                            Arrangement.Center,

                                        horizontalAlignment =
                                            androidx.compose.ui.Alignment.CenterHorizontally
                                    ) {

                                        Text(
                                            text = if (
                                                uiState.hasLoadError
                                            ) {
                                                "Unable to load transaction."
                                            } else {
                                                "Transaction not found."
                                            },

                                            style = MaterialTheme
                                                .typography.titleLarge
                                        )

                                        Spacer(
                                            Modifier.height(16.dp)
                                        )

                                        Button(
                                            onClick = {
                                                closeAddTransaction()
                                            },

                                            enabled = !isSaving
                                        ) {

                                            Text("Go Back")
                                        }
                                    }
                                }

                                // Display transaction form
                                else -> {

                                    AddTransactionScreen(

                                        isSaving = isSaving,

                                        initialTransaction =
                                            editingTransaction,

                                        onCancel = {

                                            if (!isSaving) {

                                                closeAddTransaction()
                                            }
                                        },

                                        onSaveTransaction = {
                                            type,
                                            amount,
                                            description,
                                            category,
                                            notes ->

                                            val originalTransaction =
                                                editingTransaction

                                            if (
                                                editingTransactionId == null
                                            ) {

                                                // Create a new transaction
                                                pennyWiseViewModel
                                                    .addTransaction(

                                                        type = type,

                                                        amountInPence =
                                                            amount,

                                                        description =
                                                            description,

                                                        category =
                                                            category,

                                                        notes = notes,

                                                        onSuccess = {

                                                            closeAddTransaction()

                                                            showSuccessMessage(
                                                                "Transaction saved successfully"
                                                            )
                                                        }
                                                    )

                                            } else if (
                                                originalTransaction != null
                                            ) {

                                                // Preserve original ID and date
                                                val updatedTransaction =
                                                    originalTransaction.copy(

                                                        type = type,

                                                        amountInPence =
                                                            amount,

                                                        description =
                                                            description,

                                                        category =
                                                            category,

                                                        notes = notes
                                                    )

                                                // Update existing Room record
                                                pennyWiseViewModel
                                                    .updateTransaction(

                                                        transaction =
                                                            updatedTransaction,

                                                        onSuccess = {

                                                            closeAddTransaction()

                                                            showSuccessMessage(
                                                                "Transaction updated successfully"
                                                            )
                                                        }
                                                    )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // Insights screen
                        "insights" -> InsightsScreen()

                        // Budget screen
                        "budget" -> BudgetScreen()
                    }
                }
            }
        }
    }
}

// Custom navigation icons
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

                start = Offset(
                    x1 * unit,
                    y1 * unit
                ),

                end = Offset(
                    x2 * unit,
                    y2 * unit
                ),

                strokeWidth = lineWidth,

                cap = StrokeCap.Round
            )
        }

        when (route) {

            // Home icon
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

                    style = Stroke(
                        width = lineWidth
                    )
                )

                line(10f, 21f, 10f, 15f)

                line(10f, 15f, 14f, 15f)

                line(14f, 15f, 14f, 21f)
            }

            // Transactions icon
            "transactions" -> {

                line(4f, 7f, 20f, 7f)

                line(16f, 3f, 20f, 7f)

                line(16f, 11f, 20f, 7f)

                line(20f, 17f, 4f, 17f)

                line(8f, 13f, 4f, 17f)

                line(8f, 21f, 4f, 17f)
            }

            // Add transaction icon
            "add" -> {

                drawCircle(
                    color = iconColor,

                    radius = 9f * unit,

                    style = Stroke(
                        width = lineWidth
                    )
                )

                line(7f, 12f, 17f, 12f)

                line(12f, 7f, 12f, 17f)
            }

            // Insights icon
            "insights" -> {

                line(3f, 21f, 21f, 21f)

                drawRect(
                    color = iconColor,

                    topLeft = Offset(
                        5f * unit,
                        15f * unit
                    ),

                    size = Size(
                        3f * unit,
                        6f * unit
                    ),

                    style = Stroke(
                        width = lineWidth
                    )
                )

                drawRect(
                    color = iconColor,

                    topLeft = Offset(
                        11f * unit,
                        8f * unit
                    ),

                    size = Size(
                        3f * unit,
                        13f * unit
                    ),

                    style = Stroke(
                        width = lineWidth
                    )
                )

                drawRect(
                    color = iconColor,

                    topLeft = Offset(
                        17f * unit,
                        3f * unit
                    ),

                    size = Size(
                        3f * unit,
                        18f * unit
                    ),

                    style = Stroke(
                        width = lineWidth
                    )
                )
            }

            // Budget icon
            "budget" -> {

                drawRoundRect(
                    color = iconColor,

                    topLeft = Offset(
                        3f * unit,
                        5f * unit
                    ),

                    size = Size(
                        18f * unit,
                        15f * unit
                    ),

                    cornerRadius =
                        androidx.compose.ui.geometry.CornerRadius(
                            3f * unit
                        ),

                    style = Stroke(
                        width = lineWidth
                    )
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