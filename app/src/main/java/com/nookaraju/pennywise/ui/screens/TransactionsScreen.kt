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
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseViewModel
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseUiState
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.preview.PennyWisePreviewData
import androidx.compose.ui.tooling.preview.Preview
import com.nookaraju.pennywise.ui.theme.*
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionsScreen(
    onAddTransaction: () -> Unit = {},
    pennyWiseViewModel: PennyWiseViewModel,
    onEditTransaction: (TransactionEntity) -> Unit = {},
    onTransactionDeleted: () -> Unit = {}
) {

    // Observe real financial data from Room
    val uiState by pennyWiseViewModel.uiState
        .collectAsStateWithLifecycle()

    val isSaving by pennyWiseViewModel.isSaving
        .collectAsStateWithLifecycle()

    TransactionsScreenContent(
        uiState = uiState,
        isSaving = isSaving,
        onAddTransaction = onAddTransaction,
        onEditTransaction = onEditTransaction,
        onTransactionDeleted = onTransactionDeleted,
        onDeleteTransaction = { transaction, onSuccess ->
            pennyWiseViewModel.deleteTransaction(
                transaction = transaction,
                onSuccess = onSuccess
            )
        }
    )
}

@Composable
internal fun TransactionsScreenContent(
    uiState: PennyWiseUiState,
    isSaving: Boolean = false,
    initialSearchQuery: String = "",
    initialFilter: String = "All",
    initialSelectedTransactionId: Long? = null,
    initialDeleteConfirmation: Boolean = false,
    onAddTransaction: () -> Unit = {},
    onEditTransaction: (TransactionEntity) -> Unit = {},
    onTransactionDeleted: () -> Unit = {},
    onDeleteTransaction: (
        TransactionEntity,
        () -> Unit
    ) -> Unit = { _, _ -> }
) {

    // Search and filter state
    var searchQuery by rememberSaveable {
        mutableStateOf(initialSearchQuery)
    }

    var selectedFilter by rememberSaveable {
        mutableStateOf(initialFilter)
    }

    // Selected transaction state
    var selectedTransactionId by rememberSaveable {
        mutableStateOf<Long?>(initialSelectedTransactionId)
    }

    var showDeleteConfirmation by rememberSaveable {
        mutableStateOf(initialDeleteConfirmation)
    }

    // Retrieve saved transactions
    val transactions = uiState.transactions

    val selectedTransaction = transactions.firstOrNull {
        it.id == selectedTransactionId
    }

    // Close transaction dialog
    fun closeTransactionDetails() {
        selectedTransactionId = null
        showDeleteConfirmation = false
    }

    // Clear selection if transaction no longer exists
    LaunchedEffect(
        transactions,
        uiState.isLoading,
        uiState.hasLoadError,
        selectedTransactionId
    ) {
        if (
            !uiState.isLoading &&
            !uiState.hasLoadError &&
            selectedTransactionId != null &&
            selectedTransaction == null
        ) {
            closeTransactionDetails()
        }
    }

    // Search and filter database records
    val filteredTransactions = remember(
        transactions,
        searchQuery,
        selectedFilter
    ) {

        transactions.filter { transaction ->

            val query = searchQuery.trim()

            val matchesSearch =
                transaction.description.contains(
                    query,
                    ignoreCase = true
                ) ||
                transaction.category.contains(
                    query,
                    ignoreCase = true
                ) ||
                transaction.notes.contains(
                    query,
                    ignoreCase = true
                )

            val matchesFilter = when (selectedFilter) {

                "Income" -> transaction.type == "Income"

                "Expenses" -> transaction.type == "Expense"

                else -> true
            }

            matchesSearch && matchesFilter
        }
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

        // Dynamic income and expense summary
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
                        text = if (
                            uiState.isLoading ||
                            uiState.hasLoadError
                        ) {
                            "--"
                        } else {
                            formatTransactionCurrency(
                                uiState.totalIncomeInPence
                            )
                        },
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
                        text = if (
                            uiState.isLoading ||
                            uiState.hasLoadError
                        ) {
                            "--"
                        } else {
                            formatTransactionCurrency(
                                uiState.totalExpensesInPence
                            )
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }

        // Search saved transactions
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
            },
            enabled = !isSaving,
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

            listOf(
                "All",
                "Income",
                "Expenses"
            ).forEach { filter ->

                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                    },
                    enabled = !isSaving,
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

        // Transaction history heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Transaction History",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )

            if (!uiState.isLoading && !uiState.hasLoadError) {

                Text(
                    text = "${filteredTransactions.size} records",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (
            !uiState.isLoading &&
            !uiState.hasLoadError &&
            filteredTransactions.isNotEmpty()
        ) {

            Text(
                text = "Tap a transaction to view, edit or delete.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Loading state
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

            // Database loading error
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
                        text = "Unable to load transactions. Please restart the application.",
                        modifier = Modifier.padding(20.dp),
                        color =
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            // Empty database state
            transactions.isEmpty() -> {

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

            // No matching search results
            filteredTransactions.isEmpty() -> {

                Text(
                    text = "No matching transactions found",
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
            }

            // Display actual Room transactions
            else -> {

                filteredTransactions.forEach { transaction ->

                    key(transaction.id) {

                        TransactionHistoryItem(
                            transaction = transaction,
                            enabled = !isSaving,
                            onClick = {
                                selectedTransactionId =
                                    transaction.id

                                showDeleteConfirmation = false
                            }
                        )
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
    }

    // Transaction details and delete confirmation
    selectedTransaction?.let { transaction ->

        if (showDeleteConfirmation) {

            DeleteTransactionDialog(
                transaction = transaction,
                isSaving = isSaving,
                onCancel = {

                    if (!isSaving) {
                        showDeleteConfirmation = false
                    }
                },
                onConfirm = {

                    if (!isSaving) {

                        onDeleteTransaction(transaction) {
                            closeTransactionDetails()
                            onTransactionDeleted()
                        }
                    }
                }
            )

        } else {

            TransactionDetailsDialog(
                transaction = transaction,
                isSaving = isSaving,
                onDismiss = {

                    if (!isSaving) {
                        closeTransactionDetails()
                    }
                },
                onEdit = {

                    if (!isSaving) {

                        closeTransactionDetails()

                        onEditTransaction(transaction)
                    }
                },
                onDelete = {

                    if (!isSaving) {
                        showDeleteConfirmation = true
                    }
                }
            )
        }
    }
}

// Individual clickable transaction card
@Composable
private fun TransactionHistoryItem(
    transaction: TransactionEntity,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val isIncome = transaction.type == "Income"

    val amountText =
        if (isIncome) {
            "+" + formatTransactionCurrency(
                transaction.amountInPence
            )
        } else {
            "-" + formatTransactionCurrency(
                transaction.amountInPence
            )
        }

    val formattedDate = remember(transaction.date) {

        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.UK
        ).format(Date(transaction.date))
    }

    Card(
        onClick = onClick,
        enabled = enabled,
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

            // Transaction initial icon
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
                    text = transaction.description
                        .take(1)
                        .uppercase(Locale.UK),
                    color = Teal,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            // Transaction information
            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = transaction.description,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = transaction.category,
                    style = MaterialTheme.typography.bodySmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Transaction amount
            Text(
                text = amountText,
                color = if (isIncome) {
                    IncomeGreen
                } else {
                    ExpenseRed
                },
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = "\u203A",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Display complete transaction details
@Composable
private fun TransactionDetailsDialog(
    transaction: TransactionEntity,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val isIncome = transaction.type == "Income"

    val formattedDate = remember(transaction.date) {

        SimpleDateFormat(
            "dd MMM yyyy, HH:mm",
            Locale.UK
        ).format(Date(transaction.date))
    }

    AlertDialog(
        onDismissRequest = {

            if (!isSaving) {
                onDismiss()
            }
        },

        title = {
            Text("Transaction Details")
        },

        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Transaction amount summary
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Navy
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = transaction.type,
                            color = Color(0xFFCBD5E1),
                            style =
                                MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text =
                                (if (isIncome) "+" else "-") +
                                formatTransactionCurrency(
                                    transaction.amountInPence
                                ),
                            color = if (isIncome) {
                                Color(0xFF86EFAC)
                            } else {
                                Color(0xFFFCA5A5)
                            },
                            style =
                                MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                TransactionDetailField(
                    label = "Description",
                    value = transaction.description
                )

                HorizontalDivider()

                TransactionDetailField(
                    label = "Category",
                    value = transaction.category
                )

                HorizontalDivider()

                TransactionDetailField(
                    label = "Date and Time",
                    value = formattedDate
                )

                HorizontalDivider()

                TransactionDetailField(
                    label = "Notes",
                    value = transaction.notes.ifBlank {
                        "No additional notes"
                    }
                )

                // Edit and delete actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Button(
                        onClick = onEdit,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Teal,
                            contentColor = Navy
                        )
                    ) {

                        Text(
                            text = "Edit",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onDelete,
                        enabled = !isSaving,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                            ButtonDefaults.outlinedButtonColors(
                                contentColor =
                                    MaterialTheme.colorScheme.error
                            )
                    ) {

                        Text(
                            text = "Delete",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {

                Text("Close")
            }
        },

        shape = RoundedCornerShape(24.dp)
    )
}

// Reusable transaction information field
@Composable
private fun TransactionDetailField(
    label: String,
    value: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

// Confirm permanent transaction deletion
@Composable
private fun DeleteTransactionDialog(
    transaction: TransactionEntity,
    isSaving: Boolean,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {

    AlertDialog(
        onDismissRequest = {

            if (!isSaving) {
                onCancel()
            }
        },

        title = {

            Text(
                text = "Delete Transaction?",
                color = MaterialTheme.colorScheme.error
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Are you sure you want to delete this transaction?"
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = transaction.description,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = formatTransactionCurrency(
                                transaction.amountInPence
                            ),
                            style =
                                MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = transaction.category,
                            style =
                                MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Text(
                    text = "This action cannot be undone.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )

                if (isSaving) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Teal
                        )

                        Text("Deleting transaction...")
                    }
                }
            }
        },

        confirmButton = {

            Button(
                onClick = onConfirm,
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        MaterialTheme.colorScheme.error,
                    contentColor =
                        MaterialTheme.colorScheme.onError
                )
            ) {

                Text(
                    text = if (isSaving) {
                        "Deleting..."
                    } else {
                        "Delete"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                onClick = onCancel,
                enabled = !isSaving
            ) {

                Text("Cancel")
            }
        },

        shape = RoundedCornerShape(24.dp)
    )
}

// Convert integer pence into UK currency
private fun formatTransactionCurrency(
    amountInPence: Long
): String {

    val amountInPounds =
        BigDecimal.valueOf(amountInPence, 2)

    return NumberFormat
        .getCurrencyInstance(Locale.UK)
        .format(amountInPounds)
}


// Standard Transactions Screen previews
@PennyWisePreviews
@Composable
private fun TransactionsScreenPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated
        )
    }
}

// Empty transactions preview
@Preview(
    name = "Transactions - Empty",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsEmptyPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.empty
        )
    }
}

// Loading transactions preview
@Preview(
    name = "Transactions - Loading",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsLoadingPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.loading
        )
    }
}

// Transaction loading error preview
@Preview(
    name = "Transactions - Error",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsErrorPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.error
        )
    }
}

// Income filter preview
@Preview(
    name = "Transactions - Income Filter",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsIncomePreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialFilter = "Income"
        )
    }
}

// Expense filter preview
@Preview(
    name = "Transactions - Expense Filter",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsExpensePreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialFilter = "Expenses"
        )
    }
}

// Matching search results preview
@Preview(
    name = "Transactions - Search Results",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsSearchPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialSearchQuery = "Groceries"
        )
    }
}

// No matching search results preview
@Preview(
    name = "Transactions - No Results",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionsNoResultsPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialSearchQuery = "Unknown transaction"
        )
    }
}

// Transaction details dialog preview
@Preview(
    name = "Transaction Details",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun TransactionDetailsPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialSelectedTransactionId =
                PennyWisePreviewData.transactions.first().id
        )
    }
}

// Delete confirmation dialog preview
@Preview(
    name = "Delete Transaction Confirmation",
    showBackground = true,
    showSystemUi = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DeleteTransactionPreview() {

    PennyWiseTheme {

        TransactionsScreenContent(
            uiState = PennyWisePreviewData.populated,
            initialSelectedTransactionId =
                PennyWisePreviewData.transactions.first().id,
            initialDeleteConfirmation = true
        )
    }
}
