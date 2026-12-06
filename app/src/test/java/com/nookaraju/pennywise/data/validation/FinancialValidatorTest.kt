package com.nookaraju.pennywise.data.validation

import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import org.junit.Assert.*
import org.junit.Test

class FinancialValidatorTest {

    // Create sample transaction for testing
    private fun validTransaction(): TransactionEntity {
        return TransactionEntity(
            type = "Expense",
            amountInPence = 2500L,
            description = "Weekly groceries",
            category = "Shopping",
            notes = "Test transaction"
        )
    }

    // Test 1: Valid whole number amount
    @Test
    fun validWholeAmount_isConvertedToPence() {
        assertEquals(
            2500L,
            FinancialValidator.parseAmount("25")
        )
    }

    // Test 2: Valid decimal amount
    @Test
    fun validDecimalAmount_isConvertedToPence() {
        assertEquals(
            4550L,
            FinancialValidator.parseAmount("45.50")
        )
    }

    // Test 3: Minimum valid amount
    @Test
    fun minimumAmount_isAccepted() {
        assertEquals(
            1L,
            FinancialValidator.parseAmount("0.01")
        )
    }

    // Test 4: Maximum valid amount
    @Test
    fun maximumAmount_isAccepted() {
        assertEquals(
            FinancialValidator.MAX_AMOUNT_IN_PENCE,
            FinancialValidator.parseAmount("999999999.99")
        )
    }

    // Test 5: Empty amount
    @Test
    fun emptyAmount_isRejected() {
        assertNull(
            FinancialValidator.parseAmount("")
        )
    }

    // Test 6: Zero amount
    @Test
    fun zeroAmount_isRejected() {
        assertNull(
            FinancialValidator.parseAmount("0.00")
        )
    }

    // Test 7: Negative amount
    @Test
    fun negativeAmount_isRejected() {
        assertNull(
            FinancialValidator.parseAmount("-50")
        )
    }

    // Test 8: Alphabetical amount
    @Test
    fun alphabeticalAmount_isRejected() {
        assertNull(
            FinancialValidator.parseAmount("abc")
        )
    }

    // Test 9: Invalid decimal precision
    @Test
    fun excessiveDecimalPlaces_areRejected() {
        assertNull(
            FinancialValidator.parseAmount("25.999")
        )
    }

    // Test 10: Amount above maximum limit
    @Test
    fun amountAboveMaximum_isRejected() {
        assertNull(
            FinancialValidator.parseAmount("1000000000")
        )
    }

    // Test 11: Valid transaction types
    @Test
    fun validTransactionTypes_areAccepted() {
        assertTrue(
            FinancialValidator.isValidType("Income")
        )

        assertTrue(
            FinancialValidator.isValidType("Expense")
        )
    }

    // Test 12: Invalid transaction type
    @Test
    fun invalidTransactionType_isRejected() {
        assertFalse(
            FinancialValidator.isValidType("Unknown")
        )
    }

    // Test 13: Valid expense category
    @Test
    fun validExpenseCategory_isAccepted() {
        assertTrue(
            FinancialValidator.isValidCategory(
                "Expense",
                "Shopping"
            )
        )
    }

    // Test 14: Valid income category
    @Test
    fun validIncomeCategory_isAccepted() {
        assertTrue(
            FinancialValidator.isValidCategory(
                "Income",
                "Salary"
            )
        )
    }

    // Test 15: Incorrect category for transaction type
    @Test
    fun incorrectCategory_isRejected() {
        assertFalse(
            FinancialValidator.isValidCategory(
                "Income",
                "Shopping"
            )
        )

        assertFalse(
            FinancialValidator.isValidCategory(
                "Expense",
                "Salary"
            )
        )
    }

    // Test 16: Valid transaction
    @Test
    fun validTransaction_isAccepted() {
        val transaction = validTransaction()

        val result =
            FinancialValidator.validateTransaction(
                transaction
            )

        assertEquals(transaction, result)
    }

    // Test 17: Empty description
    @Test(expected = IllegalArgumentException::class)
    fun emptyDescription_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                description = ""
            )
        )
    }

    // Test 18: Whitespace description
    @Test(expected = IllegalArgumentException::class)
    fun whitespaceDescription_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                description = "   "
            )
        )
    }

    // Test 19: Description above maximum length
    @Test(expected = IllegalArgumentException::class)
    fun excessiveDescriptionLength_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                description = "A".repeat(101)
            )
        )
    }

    // Test 20: Notes above maximum length
    @Test(expected = IllegalArgumentException::class)
    fun excessiveNotesLength_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                notes = "A".repeat(501)
            )
        )
    }

    // Test 21: Invalid transaction amount
    @Test(expected = IllegalArgumentException::class)
    fun invalidTransactionAmount_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                amountInPence = -100L
            )
        )
    }

    // Test 22: Missing transaction category
    @Test(expected = IllegalArgumentException::class)
    fun missingCategory_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                category = ""
            )
        )
    }

    // Test 23: Invalid transaction date
    @Test(expected = IllegalArgumentException::class)
    fun invalidTransactionDate_isRejected() {
        FinancialValidator.validateTransaction(
            validTransaction().copy(
                date = 0L
            )
        )
    }

    // Test 24: Whitespace is removed
    @Test
    fun transactionText_isTrimmed() {
        val result =
            FinancialValidator.validateTransaction(
                validTransaction().copy(
                    description = "  Groceries  ",
                    category = "  Shopping  ",
                    notes = "  Tesco  "
                )
            )

        assertEquals("Groceries", result.description)
        assertEquals("Shopping", result.category)
        assertEquals("Tesco", result.notes)
    }

    // Test 25: Valid monthly budget
    @Test
    fun validBudget_isAccepted() {
        FinancialValidator.validateBudget(150000L)
    }

    // Test 26: Zero monthly budget
    @Test(expected = IllegalArgumentException::class)
    fun zeroBudget_isRejected() {
        FinancialValidator.validateBudget(0L)
    }

    // Test 27: Negative monthly budget
    @Test(expected = IllegalArgumentException::class)
    fun negativeBudget_isRejected() {
        FinancialValidator.validateBudget(-100L)
    }

    // Test 28: Budget above maximum limit
    @Test(expected = IllegalArgumentException::class)
    fun excessiveBudget_isRejected() {
        FinancialValidator.validateBudget(
            FinancialValidator.MAX_AMOUNT_IN_PENCE + 1L
        )
    }

    // Test 29: Minimum monthly budget
    @Test
    fun minimumBudget_isAccepted() {
        FinancialValidator.validateBudget(1L)
    }

    // Test 30: Maximum monthly budget
    @Test
    fun maximumBudget_isAccepted() {
        FinancialValidator.validateBudget(
            FinancialValidator.MAX_AMOUNT_IN_PENCE
        )
    }
}