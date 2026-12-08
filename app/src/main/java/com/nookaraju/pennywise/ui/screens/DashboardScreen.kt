package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.nookaraju.pennywise.ui.theme.*
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseUiState
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.preview.PennyWisePreviewData
import androidx.compose.ui.tooling.preview.Preview
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    onAddTransaction: () -> Unit = {},
    pennyWiseViewModel: PennyWiseViewModel
) {

    // Observe real financial data from Room
    val uiState by pennyWiseViewModel.uiState
        .collectAsStateWithLifecycle()

    val isSaving by pennyWiseViewModel.isSaving
        .collectAsStateWithLifecycle()

    DashboardScreenContent(
        uiState = uiState,
        isSaving = isSaving,
        onAddTransaction = onAddTransaction
    )
}

@Composable
internal fun DashboardScreenContent(
    uiState: PennyWiseUiState,
    isSaving: Boolean = false,
    onAddTransaction: () -> Unit = {}
) {

    val isDataAvailable =
        !uiState.isLoading && !uiState.hasLoadError

    // Overall financial calculations
    val totalIncome = uiState.totalIncomeInPence

    val totalExpenses = uiState.totalExpensesInPence

    val totalBalance = uiState.balanceInPence

    // Current month budget calculations
    val monthlyBudget = uiState.monthlyBudgetInPence

    val monthlyExpenses = uiState.monthlyExpensesInPence

    val remainingBudget = uiState.remainingBudgetInPence

    // Calculate budget utilisation
    val budgetRatio = if (monthlyBudget > 0) {

        monthlyExpenses.toDouble() /
                monthlyBudget.toDouble()

    } else {
        0.0
    }

    val budgetProgress = budgetRatio
        .coerceIn(0.0, 1.0)
        .toFloat()

    val budgetPercentage = NumberFormat
        .getPercentInstance(Locale.UK)
        .apply {
            maximumFractionDigits = 1
        }
        .format(budgetRatio)

    // Budget status colour
    val budgetColor = when {

        budgetRatio >= 1.0 -> ExpenseRed

        budgetRatio >= 0.9 -> Amber

        else -> Teal
    }

    // Retrieve the latest five transactions
    val recentTransactions = remember(uiState.transactions) {

        uiState.transactions
            .sortedWith(
                compareByDescending<
                    com.nookaraju.pennywise.data.local.entity.TransactionEntity
                > { it.date }
                    .thenByDescending { it.id }
            )
            .take(5)
    }

    // Current month label
    val currentMonth = SimpleDateFormat(
        "MMMM yyyy",
        Locale.UK
    ).format(Date())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Header
        Column {

            Row {

                Text(
                    text = "Penny",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Wise",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = Teal
                )
            }

            Text(
                text = "Manage your money smarter",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Dynamic balance card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Navy
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Total Balance",
                    color = Color(0xFFCBD5E1)
                )

                Text(
                    text = if (isDataAvailable) {

                        formatDashboardCurrency(totalBalance)

                    } else {
                        "--"
                    },
                    color = if (
                        isDataAvailable && totalBalance < 0
                    ) {
                        Color(0xFFFCA5A5)
                    } else {
                        Color.White
                    },
                    style = MaterialTheme.typography.displayLarge
                )

                HorizontalDivider(
                    color = Color(0xFF334155)
                )

                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "\u2197 Income",
                            color = Color(0xFF86EFAC)
                        )

                        Text(
                            text = if (isDataAvailable) {

                                formatDashboardCurrency(totalIncome)

                            } else {
                                "--"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "\u2198 Expenses",
                            color = Color(0xFFFCA5A5)
                        )

                        Text(
                            text = if (isDataAvailable) {

                                formatDashboardCurrency(totalExpenses)

                            } else {
                                "--"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Text(
                    text = "All-time financial summary",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        // Dynamic monthly budget card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Monthly Budget",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (isDataAvailable) {

                            "$budgetPercentage used"

                        } else {
                            "--"
                        },
                        color = if (isDataAvailable) {

                            budgetColor

                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = currentMonth,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = if (isDataAvailable) {

                            "${formatDashboardCurrency(monthlyExpenses)} spent"

                        } else {
                            "-- spent"
                        },
                        color = budgetColor,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isDataAvailable) {

                            formatDashboardCurrency(monthlyBudget)

                        } else {
                            "--"
                        }
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        if (isDataAvailable) {
                            budgetProgress
                        } else {
                            0f
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = budgetColor,
                    trackColor = BorderGray
                )

                Text(
                    text = when {

                        !isDataAvailable -> {
                            "Budget information unavailable"
                        }

                        remainingBudget < 0 -> {
                            "${formatDashboardCurrency(-remainingBudget)} over budget"
                        }

                        else -> {
                            "${formatDashboardCurrency(remainingBudget)} remaining"
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (
                        isDataAvailable && remainingBudget < 0
                    ) {
                        ExpenseRed
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )

                // Display budget warnings
                if (isDataAvailable) {

                    when {

                        budgetRatio > 1.0 -> {

                            Text(
                                text = "You have exceeded your monthly budget.",
                                color = ExpenseRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        budgetRatio == 1.0 -> {

                            Text(
                                text = "You have reached your monthly budget.",
                                color = ExpenseRed,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        budgetRatio >= 0.9 -> {

                            Text(
                                text = "You are approaching your monthly budget limit.",
                                color = Amber,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Add transaction button
        Button(
            onClick = onAddTransaction,
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Navy
            )
        ) {

            Text(
                text = "+ Add Transaction",
                fontWeight = FontWeight.SemiBold
            )
        }

        // Recent transactions heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Recent Transactions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )

            if (isDataAvailable) {

                Text(
                    text = "Latest ${recentTransactions.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Display loading, error or transaction data
        when {

            uiState.isLoading -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator(
                        color = Teal
                    )
                }
            }

            uiState.hasLoadError -> {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {

                    Text(
                        text = "Unable to load financial data. Please restart the application.",
                        modifier = Modifier.padding(20.dp),
                        color =
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            recentTransactions.isEmpty() -> {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surface
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "No transactions yet",
                            style =
                                MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Add your first income or expense to get started.",
                            style =
                                MaterialTheme.typography.bodySmall,
                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            else -> {

                recentTransactions.forEach { transaction ->

                    key(transaction.id) {

                        val isIncome =
                            transaction.type == "Income"

                        val amountText =
                            (if (isIncome) "+" else "-") +
                                    formatDashboardCurrency(
                                        transaction.amountInPence
                                    )

                        val formattedDate = remember(
                            transaction.date
                        ) {

                            SimpleDateFormat(
                                "dd MMM yyyy",
                                Locale.UK
                            ).format(Date(transaction.date))
                        }

                        DashboardTransactionItem(

                            symbol = transaction.description
                                .take(1)
                                .uppercase(Locale.UK),

                            name = transaction.description,

                            category = transaction.category,

                            date = formattedDate,

                            amount = amountText,

                            isIncome = isIncome
                        )
                    }
                }
            }
        }
    }
}

// Individual dashboard transaction card
@Composable
private fun DashboardTransactionItem(
    symbol: String,
    name: String,
    category: String,
    date: String,
    amount: String,
    isIncome: Boolean
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = Teal.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = symbol,
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = name,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = category,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = date,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = amount,
                color = if (isIncome) {
                    IncomeGreen
                } else {
                    ExpenseRed
                },
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// Convert integer pence into UK currency
private fun formatDashboardCurrency(
    amountInPence: Long
): String {

    return NumberFormat
        .getCurrencyInstance(Locale.UK)
        .format(
            BigDecimal.valueOf(amountInPence, 2)
        )
}


// Standard Dashboard previews
@PennyWisePreviews
@Composable
private fun DashboardScreenPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.populated
        )
    }
}

// Empty Dashboard preview
@Preview(
    name = "Dashboard - Empty",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DashboardEmptyPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.empty
        )
    }
}

// Loading Dashboard preview
@Preview(
    name = "Dashboard - Loading",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DashboardLoadingPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.loading
        )
    }
}

// Dashboard approaching budget limit
@Preview(
    name = "Dashboard - Near Budget",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DashboardNearBudgetPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.nearBudget
        )
    }
}

// Dashboard exceeding budget limit
@Preview(
    name = "Dashboard - Over Budget",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DashboardOverBudgetPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.overBudget
        )
    }
}

// Dashboard error preview
@Preview(
    name = "Dashboard - Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DashboardErrorPreview() {

    PennyWiseTheme {

        DashboardScreenContent(
            uiState = PennyWisePreviewData.error
        )
    }
}
