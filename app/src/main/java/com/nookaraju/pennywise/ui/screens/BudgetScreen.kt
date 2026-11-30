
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
import com.nookaraju.pennywise.ui.theme.*
import java.util.Locale

private data class CategoryBudget(
    val category: String,
    val spent: Double,
    val limit: Double
)

private fun formatMoney(amount: Double): String {
    return String.format(Locale.UK, "£%,.2f", amount)
}

@Composable
fun BudgetScreen() {

    var monthlyBudget by rememberSaveable {
        mutableStateOf(1000.0)
    }

    var showEditDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var newBudget by rememberSaveable {
        mutableStateOf("")
    }

    // Temporary sample data for Sprint 2
    val totalSpent = 750.0

    val remainingBudget = monthlyBudget - totalSpent

    val budgetProgress =
        (totalSpent / monthlyBudget).toFloat()

    val percentageUsed =
        (budgetProgress * 100).toInt()

    val categoryBudgets = listOf(
        CategoryBudget("Housing", 650.0, 700.0),
        CategoryBudget("Shopping", 45.0, 100.0),
        CategoryBudget("Food", 30.0, 100.0),
        CategoryBudget("Travel", 25.0, 100.0)
    )

    val progressColor = when {
        budgetProgress >= 1f -> ExpenseRed
        budgetProgress >= 0.9f -> Amber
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
                    text = formatMoney(monthlyBudget),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )

                LinearProgressIndicator(
                    progress = {
                        budgetProgress.coerceIn(0f, 1f)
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
                        text = "${formatMoney(totalSpent)} spent",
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

        // Spent and remaining cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            BudgetSummaryCard(
                title = "Total Spent",
                amount = formatMoney(totalSpent),
                amountColor = ExpenseRed,
                modifier = Modifier.weight(1f)
            )

            BudgetSummaryCard(
                title = if (remainingBudget < 0)
                    "Over Budget"
                else
                    "Remaining",
                amount = formatMoney(
                    kotlin.math.abs(remainingBudget)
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
                newBudget = monthlyBudget.toString()
                showEditDialog = true
            },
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

        // Category budgets
        Text(
            text = "Category Budgets",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "Sample category allocations",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        categoryBudgets.forEach { item ->

            CategoryBudgetCard(item)
        }

        // Budget status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = progressColor.copy(alpha = 0.12f)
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
                                    formatMoney(-remainingBudget) + "."

                        remainingBudget == 0.0 ->
                            "You have reached your monthly budget limit."

                        budgetProgress >= 0.9f ->
                            "You are close to your monthly budget limit. " +
                                    "Monitor your remaining expenses."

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

        val validBudget = newBudget.toDoubleOrNull()?.let {
            it.isFinite() && it > 0
        } ?: false

        AlertDialog(
            onDismissRequest = {
                showEditDialog = false
            },

            title = {
                Text("Edit Monthly Budget")
            },

            text = {

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("Enter your new monthly spending limit.")

                    OutlinedTextField(
                        value = newBudget,
                        onValueChange = { value ->
                            if (value.matches(
                                    Regex("[0-9]{0,9}(\\.[0-9]{0,2})?")
                                )) {
                                newBudget = value
                            }
                        },
                        label = {
                            Text("Monthly Budget")
                        },
                        prefix = {
                            Text("£")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = validBudget,
                    onClick = {
                        monthlyBudget = newBudget.toDouble()
                        showEditDialog = false
                    }
                ) {
                    Text("Update")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showEditDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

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

@Composable
private fun CategoryBudgetCard(
    item: CategoryBudget
) {

    val progress = (item.spent / item.limit).toFloat()

    val remaining = item.limit - item.spent

    val barColor = when {
        progress >= 1f -> ExpenseRed
        progress >= 0.9f -> Amber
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

                Text(
                    text = item.category,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "${formatMoney(item.spent)} / " +
                            formatMoney(item.limit),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            LinearProgressIndicator(
                progress = {
                    progress.coerceIn(0f, 1f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = barColor,
                trackColor = Color(0xFFE2E8F0)
            )

            Text(
                text = if (remaining >= 0)
                    "${formatMoney(remaining)} remaining"
                else
                    "${formatMoney(-remaining)} over budget",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
