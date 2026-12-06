package com.nookaraju.pennywise.data.validation

import com.nookaraju.pennywise.data.local.entity.TransactionEntity

object FinancialValidator {

    // Financial limits based on the existing UI
    const val MAX_AMOUNT_IN_PENCE = 99_999_999_999L
    const val MAX_DESCRIPTION_LENGTH = 100
    const val MAX_NOTES_LENGTH = 500

    // Supported transaction types
    val transactionTypes = listOf(
        "Income",
        "Expense"
    )

    // Supported expense categories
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

    // Supported income categories
    val incomeCategories = listOf(
        "Salary",
        "Freelance",
        "Business",
        "Gift",
        "Other"
    )

    // Retrieve categories for a transaction type
    fun categoriesFor(type: String): List<String> {

        return when (type) {
            "Income" -> incomeCategories
            "Expense" -> expenseCategories
            else -> emptyList()
        }
    }

    // Allow valid input while the user is typing
    fun isValidAmountInput(value: String): Boolean {

        return value.matches(
            Regex("[0-9]{0,9}(\\.[0-9]{0,2})?")
        )
    }

    // Validate an amount stored in pence
    fun isValidAmount(amountInPence: Long): Boolean {

        return amountInPence in 1L..MAX_AMOUNT_IN_PENCE
    }

    // Convert pounds into integer pence safely
    fun parseAmount(value: String): Long? {

        if (!isValidAmountInput(value)) {
            return null
        }

        return runCatching {

            value.toBigDecimal()
                .movePointRight(2)
                .longValueExact()

        }.getOrNull()?.takeIf {
            isValidAmount(it)
        }
    }

    // Validate a transaction type
    fun isValidType(type: String): Boolean {

        return type in transactionTypes
    }

    // Validate a category against its transaction type
    fun isValidCategory(
        type: String,
        category: String
    ): Boolean {

        return category in categoriesFor(type)
    }

    // Validate and clean transaction details
    fun validateTransaction(
        transaction: TransactionEntity
    ): TransactionEntity {

        val cleanedTransaction = transaction.copy(
            description = transaction.description.trim(),
            category = transaction.category.trim(),
            notes = transaction.notes.trim()
        )

        require(isValidType(cleanedTransaction.type)) {
            "Invalid transaction type."
        }

        require(
            isValidAmount(cleanedTransaction.amountInPence)
        ) {
            "Enter a valid transaction amount."
        }

        require(
            cleanedTransaction.description.isNotBlank()
        ) {
            "Please enter a description."
        }

        require(
            cleanedTransaction.description.length <=
                    MAX_DESCRIPTION_LENGTH
        ) {
            "Description cannot exceed 100 characters."
        }

        require(
            isValidCategory(
                cleanedTransaction.type,
                cleanedTransaction.category
            )
        ) {
            "Please select a valid category."
        }

        require(
            cleanedTransaction.notes.length <=
                    MAX_NOTES_LENGTH
        ) {
            "Notes cannot exceed 500 characters."
        }

        require(cleanedTransaction.date > 0) {
            "Invalid transaction date."
        }

        return cleanedTransaction
    }

    // Validate monthly budget
    fun validateBudget(amountInPence: Long) {

        require(isValidAmount(amountInPence)) {
            "Enter a valid monthly budget."
        }
    }
}