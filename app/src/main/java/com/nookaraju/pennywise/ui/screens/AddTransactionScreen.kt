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
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.validation.FinancialValidator
import java.math.BigDecimal
import com.nookaraju.pennywise.ui.preview.PennyWisePreviews
import com.nookaraju.pennywise.ui.theme.PennyWiseTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    isSaving: Boolean = false,
    onCancel: () -> Unit = {},
    initialTransaction: TransactionEntity? = null,
    receiptAccountId: String? = null,
    onSaveTransaction: (
        String,
        Long,
        String,
        String,
        String,
        String?
    ) -> Unit
) {

    // Identify whether the form is in Add or Edit mode
    val isEditMode = initialTransaction != null
    val transactionId = initialTransaction?.id

    // Transaction form state
    var transactionType by rememberSaveable(transactionId) {
        mutableStateOf(initialTransaction?.type ?: "Expense")
    }

    var amount by rememberSaveable(transactionId) {
        mutableStateOf(
            initialTransaction?.let {
                BigDecimal.valueOf(it.amountInPence, 2)
                    .toPlainString()
            } ?: ""
        )
    }

    var description by rememberSaveable(transactionId) {
        mutableStateOf(initialTransaction?.description ?: "")
    }

    var category by rememberSaveable(transactionId) {
        mutableStateOf(initialTransaction?.category ?: "")
    }

    var notes by rememberSaveable(transactionId) {
        mutableStateOf(initialTransaction?.notes ?: "")
    }

    var receiptFileName by rememberSaveable(transactionId) {
        mutableStateOf(initialTransaction?.receiptFileName)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    // Retrieve supported categories from shared validator
    val categories =
        FinancialValidator.categoriesFor(transactionType)

    // Convert pounds into integer pence safely
    val amountInPence =
        FinancialValidator.parseAmount(amount)

    // Validate transaction details using shared rules
    val isFormValid =
        amountInPence != null &&
        FinancialValidator.isValidType(transactionType) &&
        description.isNotBlank() &&
        description.trim().length <=
                FinancialValidator.MAX_DESCRIPTION_LENGTH &&
        FinancialValidator.isValidCategory(
            transactionType,
            category
        ) &&
        notes.trim().length <=
                FinancialValidator.MAX_NOTES_LENGTH

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        // Screen heading
        Column {

            Text(
                text = if (isEditMode)
                    "Edit Transaction"
                else
                    "Add Transaction",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = if (isEditMode)
                    "Update your saved transaction"
                else
                    "Record your income or expenses",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Income and expense selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            FinancialValidator.transactionTypes.forEach { type ->

                Button(
                    onClick = {
                        if (transactionType != type) {
                            transactionType = type
                            category = ""
                        }
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            if (transactionType == type)
                                Navy
                            else
                                MaterialTheme.colorScheme.surface,
                        contentColor =
                            if (transactionType == type)
                                Color.White
                            else
                                MaterialTheme.colorScheme.onSurface
                    )
                ) {

                    Text(
                        text = if (type == "Income")
                            "\u2197 Income"
                        else
                            "\u2198 Expense"
                    )
                }
            }
        }

        // Amount card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Navy
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Text(
                    text = "Enter Amount",
                    color = Color(0xFFCBD5E1)
                )

                OutlinedTextField(
                    value = amount,

                    onValueChange = { value ->

                        // Apply shared amount input validation
                        if (
                            FinancialValidator.isValidAmountInput(value)
                        ) {
                            amount = value
                        }
                    },

                    enabled = !isSaving,

                    modifier = Modifier.fillMaxWidth(),

                    prefix = {

                        Text(
                            text = "\u00A3",
                            color = Color.White
                        )
                    },

                    placeholder = {

                        Text(
                            text = "0.00",
                            color = Color(0xFF94A3B8)
                        )
                    },

                    textStyle = MaterialTheme.typography.headlineLarge,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    singleLine = true,

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Teal,
                        focusedBorderColor = Teal,
                        unfocusedBorderColor = Color(0xFF475569)
                    ),

                    shape = RoundedCornerShape(14.dp)
                )
            }
        }

        // Transaction description
        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = description,

            onValueChange = {

                // Apply shared description length limit
                if (
                    it.length <=
                    FinancialValidator.MAX_DESCRIPTION_LENGTH
                ) {
                    description = it
                }
            },

            enabled = !isSaving,

            modifier = Modifier.fillMaxWidth(),

            placeholder = {
                Text("e.g. Weekly groceries")
            },

            singleLine = true,

            shape = RoundedCornerShape(14.dp)
        )

        // Category selection
        Text(
            text = "Category",
            style = MaterialTheme.typography.titleMedium
        )

        ExposedDropdownMenuBox(
            expanded = expanded,

            onExpandedChange = {

                if (!isSaving) {
                    expanded = !expanded
                }
            }
        ) {

            OutlinedTextField(
                value = category,

                onValueChange = {},

                enabled = !isSaving,

                readOnly = true,

                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled = !isSaving),

                placeholder = {
                    Text("Select category")
                },

                trailingIcon = {

                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },

                shape = RoundedCornerShape(14.dp)
            )

            ExposedDropdownMenu(
                expanded = expanded,

                onDismissRequest = {
                    expanded = false
                }
            ) {

                categories.forEach { item ->

                    DropdownMenuItem(
                        text = {
                            Text(item)
                        },

                        onClick = {
                            category = item
                            expanded = false
                        }
                    )
                }
            }
        }

        // Optional transaction notes
        Text(
            text = "Notes (Optional)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = notes,

            onValueChange = {

                // Apply shared notes length limit
                if (
                    it.length <=
                    FinancialValidator.MAX_NOTES_LENGTH
                ) {
                    notes = it
                }
            },

            enabled = !isSaving,

            modifier = Modifier.fillMaxWidth(),

            placeholder = {
                Text("Add additional details")
            },

            minLines = 3,

            shape = RoundedCornerShape(14.dp)
        )

        // Optional receipt attachment for expenses
        if (
            transactionType == "Expense" &&
            receiptAccountId != null
        ) {

            ReceiptCaptureControl(
                userId = receiptAccountId,
                receiptFileName = receiptFileName,
                onReceiptChanged = { fileName ->
                    receiptFileName = fileName
                },
                enabled = !isSaving
            )
        }

        // Save or update transaction
        Button(
            onClick = {

                val pence = amountInPence

                if (
                    pence != null &&
                    isFormValid &&
                    !isSaving
                ) {

                    expanded = false

                    onSaveTransaction(
                        transactionType,
                        pence,
                        description.trim(),
                        category,
                        notes.trim(),
                        if (transactionType == "Expense") {
                            receiptFileName
                        } else {
                            null
                        }
                    )
                }
            },

            enabled = isFormValid && !isSaving,

            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),

            shape = RoundedCornerShape(16.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Navy
            )
        ) {

            if (isSaving) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    if (isEditMode)
                        "Updating..."
                    else
                        "Saving..."
                )

            } else {

                Text(
                    text = if (isEditMode)
                        "Update Transaction"
                    else
                        "Save Transaction",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Cancel transaction
        OutlinedButton(
            onClick = onCancel,

            enabled = !isSaving,

            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),

            shape = RoundedCornerShape(16.dp)
        ) {

            Text("Cancel")
        }
    }
}


// Add Transaction previews
@PennyWisePreviews
@Composable
private fun AddTransactionScreenPreview() {

    PennyWiseTheme {

        AddTransactionScreen(
            isSaving = false,
            onCancel = {},
            initialTransaction = null,
            onSaveTransaction = { _, _, _, _, _, _ -> }
        )
    }
}

// Edit Transaction previews
@PennyWisePreviews
@Composable
private fun EditTransactionScreenPreview() {

    val sampleTransaction = TransactionEntity(
        id = 1L,
        type = "Expense",
        amountInPence = 15000L,
        description = "Weekly groceries",
        category = "Food",
        notes = "Sample transaction for UI preview"
    )

    PennyWiseTheme {

        AddTransactionScreen(
            isSaving = false,
            onCancel = {},
            initialTransaction = sampleTransaction,
            onSaveTransaction = { _, _, _, _, _, _ -> }
        )
    }
}
