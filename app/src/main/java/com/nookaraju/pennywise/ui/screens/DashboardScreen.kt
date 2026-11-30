
package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.theme.*

@Composable
fun DashboardScreen(
    onAddTransaction: () -> Unit = {}
) {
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

        // Balance card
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
                    text = "£2,450.00",
                    color = Color.White,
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
                            text = "↗ Income",
                            color = Color(0xFF86EFAC)
                        )
                        Text(
                            text = "£3,200.00",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "↘ Expenses",
                            color = Color(0xFFFCA5A5)
                        )
                        Text(
                            text = "£750.00",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Monthly budget card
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
                Text(
                    text = "Monthly Budget",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "£750 spent",
                        color = Teal,
                        fontWeight = FontWeight.Bold
                    )

                    Text(text = "£1,000")
                }

                LinearProgressIndicator(
                    progress = { 0.75f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = Teal,
                    trackColor = BorderGray
                )

                Text(
                    text = "£250 remaining",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Add transaction button
        Button(
            onClick = onAddTransaction,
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

        // Recent transactions
        Text(
            text = "Recent Transactions",
            style = MaterialTheme.typography.titleLarge
        )

        DashboardTransactionItem(
            symbol = "G",
            name = "Groceries",
            category = "Shopping",
            amount = "-£45.00",
            isIncome = false
        )

        DashboardTransactionItem(
            symbol = "S",
            name = "Salary",
            category = "Income",
            amount = "+£3,200.00",
            isIncome = true
        )

        DashboardTransactionItem(
            symbol = "T",
            name = "Transport",
            category = "Travel",
            amount = "-£25.00",
            isIncome = false
        )
    }
}

@Composable
private fun DashboardTransactionItem(
    symbol: String,
    name: String,
    category: String,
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

            Spacer(modifier = Modifier.width(12.dp))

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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
