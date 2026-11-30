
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onCancel: () -> Unit = {}
) {

    var transactionType by rememberSaveable {
        mutableStateOf("Expense")
    }

    var amount by rememberSaveable {
        mutableStateOf("")
    }

    var description by rememberSaveable {
        mutableStateOf("")
    }

    var category by rememberSaveable {
        mutableStateOf("")
    }

    var notes by rememberSaveable {
        mutableStateOf("")
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var showConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    val expenseCategories = listOf(
        "Food",
        "Shopping",
        "Travel",
        "Housing",
        "Bills",
        "Entertainment",
        "Health",
        "Education",
        "Other"
    )

    val incomeCategories = listOf(
        "Salary",
        "Freelance",
        "Business",
        "Gift",
        "Other"
    )

    val categories = if (transactionType == "Income") {
        incomeCategories
    } else {
        expenseCategories
    }

    val validAmount = amount.toDoubleOrNull()?.let {
        it.isFinite() && it > 0
    } ?: false

    val isFormValid =
        validAmount &&
                description.isNotBlank() &&
                category.isNotBlank()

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
                text = "Add Transaction",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Record your income or expenses",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Income and expense selection
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            listOf("Income", "Expense").forEach { type ->

                Button(
                    onClick = {
                        transactionType = type
                        category = ""
                    },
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
                            "↗ Income"
                        else
                            "↘ Expense"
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
                        if (value.matches(
                                Regex("[0-9]{0,9}(\\.[0-9]{0,2})?")
                            )) {
                            amount = value
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    prefix = {
                        Text(
                            text = "£",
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

        // Description
        Text(
            text = "Description",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = description,
            onValueChange = {
                description = it
            },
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
                expanded = !expanded
            }
        ) {

            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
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

        // Optional notes
        Text(
            text = "Notes (Optional)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = notes,
            onValueChange = {
                notes = it
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Add additional details")
            },
            minLines = 3,
            shape = RoundedCornerShape(14.dp)
        )

        // Save transaction
        Button(
            onClick = {
                showConfirmation = true
            },
            enabled = isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal,
                contentColor = Navy
            )
        ) {
            Text(
                text = "Save Transaction",
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Cancel")
        }
    }

    // Temporary confirmation for Sprint 2
    if (showConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },
            title = {
                Text("Transaction Preview")
            },
            text = {
                Text(
                    "Type: $transactionType\n" +
                            "Amount: £$amount\n" +
                            "Description: $description\n" +
                            "Category: $category\n" +
                            "Notes: $notes\n\n" +
                            "Database storage will be added in Sprint 3."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}
