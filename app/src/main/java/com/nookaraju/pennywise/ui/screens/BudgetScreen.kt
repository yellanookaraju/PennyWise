package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseUiState
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.preview.PennyWisePreviewData
import androidx.compose.ui.tooling.preview.Preview
import com.nookaraju.pennywise.data.validation.FinancialValidator
import com.nookaraju.pennywise.ui.theme.*
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// Format money using UK currency
private fun formatBudgetMoney(amountInPence: Long): String {

    return NumberFormat
        .getCurrencyInstance(Locale.UK)
        .format(BigDecimal.valueOf(amountInPence, 2))
}

// Format budget percentage
private fun formatBudgetPercentage(value: Double): String {

    return NumberFormat.getNumberInstance(Locale.UK).apply {
        maximumFractionDigits = 1
    }.format(value)
}

@Composable
fun BudgetScreen(
    pennyWiseViewModel: PennyWiseViewModel
) {

    val uiState by pennyWiseViewModel.uiState
        .collectAsStateWithLifecycle()

    val isSaving by pennyWiseViewModel.isSaving
        .collectAsStateWithLifecycle()

    val errorMessage by pennyWiseViewModel.errorMessage
        .collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        pennyWiseViewModel.refreshMonth()
    }

    BudgetScreenContent(
        uiState = uiState,
        isSaving = isSaving,
        errorMessage = errorMessage,
        onClearError = {
            pennyWiseViewModel.clearError()
        },
        onUpdateBudget = { amount, onSuccess ->
            pennyWiseViewModel.updateBudget(
                amountInPence = amount,
                onSuccess = onSuccess
            )
        }
    )
}

@Composable
internal fun BudgetScreenContent(
    uiState: PennyWiseUiState,
    isSaving: Boolean = false,
    errorMessage: String? = null,
    initialShowEditDialog: Boolean = false,
    initialBudgetInput: String = "",
    initialSuccessMessage: Boolean = false,
    onClearError: () -> Unit = {},
    onUpdateBudget: (
        Long,
        () -> Unit
    ) -> Unit = { _, _ -> }
) {

    var showEditDialog by rememberSaveable {
        mutableStateOf(initialShowEditDialog)
    }

    var newBudget by rememberSaveable {
        mutableStateOf(initialBudgetInput)
    }

    var successMessage by rememberSaveable {
        mutableStateOf(initialSuccessMessage)
    }



    val monthlyBudget = uiState.monthlyBudgetInPence

    val totalSpent = uiState.monthlyExpensesInPence

    val remainingBudget = uiState.remainingBudgetInPence

    val budgetProgress = if (monthlyBudget > 0) {
        totalSpent.toDouble() / monthlyBudget.toDouble()
    } else {
        0.0
    }

    val percentageUsed = formatBudgetPercentage(
        budgetProgress * 100
    )

    val categorySpending = uiState.categorySpending
        .entries
        .sortedByDescending { it.value }

    val currentMonth = SimpleDateFormat(
        "MMMM yyyy",
        Locale.UK
    ).format(Date())

    val progressColor = when {
        budgetProgress >= 1.0 -> ExpenseRed
        budgetProgress >= 0.9 -> Amber
        else -> Teal
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Screen heading
        Column {

            Text(
                text = "Budget",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Plan your spending wisely",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Loading state
        if (uiState.isLoading) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator(color = Teal)
            }

            return@Column
        }

        // Database loading error
        if (uiState.hasLoadError) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {

                Text(
                    text = "Unable to load budget information. " +
                            "Please restart the application.",
                    modifier = Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }

            return@Column
        }

        // Monthly budget overview
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Navy
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Monthly Budget",
                    color = Color(0xFFCBD5E1)
                )

                Text(
                    text = currentMonth,
                    color = Color(0xFFCBD5E1),
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = formatBudgetMoney(monthlyBudget),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )

                LinearProgressIndicator(
                    progress = {
                        budgetProgress
                            .coerceIn(0.0, 1.0)
                            .toFloat()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    color = progressColor,
                    trackColor = Color(0xFF334155)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "${formatBudgetMoney(totalSpent)} spent",
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "$percentageUsed% used",
                        color = progressColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Spent and remaining budget cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            BudgetSummaryCard(
                title = "Total Spent",
                amount = formatBudgetMoney(totalSpent),
                amountColor = ExpenseRed,
                modifier = Modifier.weight(1f)
            )

            BudgetSummaryCard(
                title = if (remainingBudget < 0)
                    "Over Budget"
                else
                    "Remaining",
                amount = formatBudgetMoney(
                    abs(remainingBudget)
                ),
                amountColor = if (remainingBudget < 0)
                    ExpenseRed
                else
                    Teal,
                modifier = Modifier.weight(1f)
            )
        }

        // Edit budget button
        Button(
            onClick = {

                onClearError()

                successMessage = false

                newBudget = BigDecimal
                    .valueOf(monthlyBudget, 2)
                    .stripTrailingZeros()
                    .toPlainString()

                showEditDialog = true
            },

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
                text = "Edit Monthly Budget",
                fontWeight = FontWeight.SemiBold
            )
        }

        // Successful budget update
        if (successMessage) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Teal.copy(alpha = 0.12f)
                )
            ) {

                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Monthly budget updated successfully.",
                        color = Teal,
                        modifier = Modifier.weight(1f),
                        fontWeight = FontWeight.Medium
                    )

                    TextButton(
                        onClick = {
                            successMessage = false
                        }
                    ) {

                        Text("Dismiss")
                    }
                }
            }
        }

        // Dynamic category spending
        Text(
            text = "Category Spending",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Actual spending by category this month",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Empty category state
        if (categorySpending.isEmpty()) {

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
                        text = "No expenses recorded",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Your category spending will appear " +
                                "here when you add expenses.",
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

        } else {

            categorySpending.forEach { item ->

                CategorySpendingCard(
                    category = item.key,
                    spentInPence = item.value,
                    totalSpentInPence = totalSpent,
                    monthlyBudgetInPence = monthlyBudget
                )
            }
        }

        // Budget status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor =
                    progressColor.copy(alpha = 0.12f)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Budget Status",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = when {

                        remainingBudget < 0 ->
                            "You have exceeded your monthly budget by " +
                                    formatBudgetMoney(
                                        -remainingBudget
                                    ) + "."

                        remainingBudget == 0L ->
                            "You have reached your monthly budget limit."

                        budgetProgress >= 0.9 ->
                            "You are close to your monthly budget limit. " +
                                    "Monitor your remaining expenses."

                        totalSpent == 0L ->
                            "You have not recorded any expenses " +
                                    "this month."

                        else ->
                            "You are within your monthly budget. " +
                                    "Keep tracking your expenses!"
                    },

                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    // Edit monthly budget dialog
    if (showEditDialog) {

        // Use shared financial validation
        val validAmount =
            FinancialValidator.parseAmount(newBudget)

        AlertDialog(
            onDismissRequest = {

                if (!isSaving) {
                    showEditDialog = false
                    onClearError()
                }
            },

            title = {
                Text("Edit Monthly Budget")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "Enter your new monthly spending limit."
                    )

                    OutlinedTextField(
                        value = newBudget,

                        onValueChange = { value ->

                            // Use shared amount input rules
                            if (
                                FinancialValidator
                                    .isValidAmountInput(value)
                            ) {

                                newBudget = value

                                onClearError()
                            }
                        },

                        label = {
                            Text("Monthly Budget")
                        },

                        prefix = {
                            Text("\u00A3")
                        },

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),

                        singleLine = true,

                        enabled = !isSaving,

                        isError =
                            newBudget.isNotEmpty() &&
                                    validAmount == null,

                        supportingText = {

                            if (
                                newBudget.isNotEmpty() &&
                                validAmount == null
                            ) {

                                Text(
                                    "Enter a valid amount greater than zero."
                                )
                            }
                        }
                    )

                    Text(
                        text = "Your budget will be saved on this device " +
                                "and applied across all PennyWise screens.",
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Safe error message
                    if (errorMessage != null) {

                        Text(
                            text = errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Saving indicator
                    if (isSaving) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Teal,
                                strokeWidth = 2.dp
                            )

                            Text("Saving budget...")
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled =
                        validAmount != null && !isSaving,

                    onClick = {

                        validAmount?.let { amount ->

                            onUpdateBudget(amount) {
                                showEditDialog = false
                                successMessage = true
                            }
                        }
                    }
                ) {

                    Text(
                        if (isSaving)
                            "Saving..."
                        else
                            "Update"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isSaving,

                    onClick = {

                        showEditDialog = false

                        onClearError()
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

// Reusable budget summary card
@Composable
private fun BudgetSummaryCard(
    title: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Reusable category spending card
@Composable
private fun CategorySpendingCard(
    category: String,
    spentInPence: Long,
    totalSpentInPence: Long,
    monthlyBudgetInPence: Long
) {

    val spendingShare = if (totalSpentInPence > 0) {
        spentInPence.toDouble() /
                totalSpentInPence.toDouble()
    } else {
        0.0
    }

    val budgetShare = if (monthlyBudgetInPence > 0) {
        spentInPence.toDouble() /
                monthlyBudgetInPence.toDouble()
    } else {
        0.0
    }

    val barColor = when {
        budgetShare >= 1.0 -> ExpenseRed
        budgetShare >= 0.9 -> Amber
        else -> Teal
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            color = Teal.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = category
                            .take(1)
                            .uppercase(Locale.UK),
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
                        text = category,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = formatBudgetPercentage(
                            spendingShare * 100
                        ) + "% of monthly expenses",
                        style = MaterialTheme.typography.bodySmall,
                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = formatBudgetMoney(spentInPence),
                    fontWeight = FontWeight.SemiBold,
                    color = ExpenseRed
                )
            }

            LinearProgressIndicator(
                progress = {
                    budgetShare
                        .coerceIn(0.0, 1.0)
                        .toFloat()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = barColor,
                trackColor = Color(0xFFE2E8F0)
            )

            Text(
                text = formatBudgetPercentage(
                    budgetShare * 100
                ) + "% of your monthly budget",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


// Standard Budget Screen previews
@PennyWisePreviews
@Composable
private fun BudgetScreenPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated
        )
    }
}

// Default budget without expenses
@Preview(
    name = "Budget - Default",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetDefaultPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.empty
        )
    }
}

// Multiple spending categories
@Preview(
    name = "Budget - Multiple Categories",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetCategoriesPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.multipleCategories
        )
    }
}

// Approaching the budget limit
@Preview(
    name = "Budget - Near Limit",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetNearLimitPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.nearBudget
        )
    }
}

// Exactly 100 percent of budget used
@Preview(
    name = "Budget - Limit Reached",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetLimitReachedPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated.copy(
                monthlyBudgetInPence = 15000L,
                remainingBudgetInPence = 0L
            )
        )
    }
}

// Exceeded budget limit
@Preview(
    name = "Budget - Over Limit",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetOverLimitPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.overBudget
        )
    }
}

// Loading state
@Preview(
    name = "Budget - Loading",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetLoadingPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.loading
        )
    }
}

// Database error state
@Preview(
    name = "Budget - Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetErrorPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.error
        )
    }
}

// Edit budget dialog
@Preview(
    name = "Budget - Edit Dialog",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetEditDialogPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialShowEditDialog = true,
            initialBudgetInput = "1200"
        )
    }
}

// Invalid budget amount
@Preview(
    name = "Budget - Validation Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetValidationPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialShowEditDialog = true,
            initialBudgetInput = "0"
        )
    }
}

// Budget saving state
@Preview(
    name = "Budget - Saving",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetSavingPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated,
            isSaving = true,
            initialShowEditDialog = true,
            initialBudgetInput = "1500"
        )
    }
}

// Budget save failure
@Preview(
    name = "Budget - Save Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetSaveErrorPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialShowEditDialog = true,
            initialBudgetInput = "1500",
            errorMessage =
                "Unable to complete the operation. Please try again."
        )
    }
}

// Successful budget update
@Preview(
    name = "Budget - Update Success",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun BudgetSuccessPreview() {

    PennyWiseTheme {

        BudgetScreenContent(
            uiState = PennyWisePreviewData.populated.copy(
                monthlyBudgetInPence = 150000L,
                remainingBudgetInPence = 135000L
            ),
            initialSuccessMessage = true
        )
    }
}
