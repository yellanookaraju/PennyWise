
package com.nookaraju.pennywise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nookaraju.pennywise.ui.theme.*

private data class SampleTransaction(
    val name: String,
    val category: String,
    val amount: String,
    val isIncome: Boolean
)

@Composable
fun TransactionsScreen(
    onAddTransaction: () -> Unit = {}
) {

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf("All")
    }

    // Temporary sample data for Sprint 2
    val transactions = remember {
        listOf(
            SampleTransaction(
                "Groceries", "Shopping", "-£45.00", false
            ),
            SampleTransaction(
                "Salary", "Income", "+£3,200.00", true
            ),
            SampleTransaction(
                "Transport", "Travel", "-£25.00", false
            ),
            SampleTransaction(
                "Restaurant", "Food", "-£30.00", false
            ),
            SampleTransaction(
                "Rent", "Housing", "-£650.00", false
            )
        )
    }

    val filteredTransactions = transactions.filter { transaction ->

        val matchesSearch =
            transaction.name.contains(searchQuery, ignoreCase = true) ||
                    transaction.category.contains(searchQuery, ignoreCase = true)

        val matchesFilter = when (selectedFilter) {
            "Income" -> transaction.isIncome
            "Expenses" -> !transaction.isIncome
            else -> true
        }

        matchesSearch && matchesFilter
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Screen heading
        Column {
            Text(
                text = "Transactions",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Track your income and expenses",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Income and expense summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Navy
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Total Income",
                        color = Color(0xFF86EFAC),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "£3,200.00",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Total Expenses",
                        color = Color(0xFFFCA5A5),
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "£750.00",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        // Search field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search transactions")
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        // Transaction filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Income", "Expenses").forEach { filter ->

                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                    },
                    label = {
                        Text(filter)
                    },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Teal,
                        selectedLabelColor = Navy
                    )
                )
            }
        }

        Text(
            text = "Transaction History",
            style = MaterialTheme.typography.titleLarge
        )

        // Transaction list
        if (filteredTransactions.isEmpty()) {

            Text(
                text = "No transactions found",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 20.dp)
            )

        } else {

            filteredTransactions.forEach { transaction ->

                TransactionHistoryItem(transaction)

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
    }
}

@Composable
private fun TransactionHistoryItem(
    transaction: SampleTransaction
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
                    text = transaction.name.take(1),
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = transaction.name,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = transaction.amount,
                color = if (transaction.isIncome) {
                    IncomeGreen
                } else {
                    ExpenseRed
                },
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
