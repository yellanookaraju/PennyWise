package com.nookaraju.pennywise.ui.preview

import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.ui.viewmodel.PennyWiseUiState
import java.util.Calendar

object PennyWisePreviewData {

    // Generate sample dates relative to the current month
    private fun sampleDate(
        hour: Int,
        monthsAgo: Int = 0
    ): Long {

        return Calendar.getInstance().apply {

            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, -monthsAgo)

            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

        }.timeInMillis
    }

    // Standard sample transactions
    val transactions = listOf(

        TransactionEntity(
            id = 2L,
            type = "Expense",
            amountInPence = 15000L,
            description = "Weekly Groceries",
            category = "Food",
            notes = "Sample grocery expense",
            date = sampleDate(12)
        ),

        TransactionEntity(
            id = 1L,
            type = "Income",
            amountInPence = 250000L,
            description = "Monthly Salary",
            category = "Salary",
            notes = "Sample monthly income",
            date = sampleDate(9)
        )
    )

    // Standard financial state
    val populated = PennyWiseUiState(
        transactions = transactions,
        totalIncomeInPence = 250000L,
        totalExpensesInPence = 15000L,
        balanceInPence = 235000L,
        monthlyExpensesInPence = 15000L,
        monthlyBudgetInPence = 120000L,
        remainingBudgetInPence = 105000L,
        categorySpending = mapOf(
            "Food" to 15000L
        ),
        isLoading = false,
        hasLoadError = false
    )

    // Empty financial state
    val empty = PennyWiseUiState(
        isLoading = false
    )

    // Loading state
    val loading = PennyWiseUiState(
        isLoading = true
    )

    // Error state
    val error = PennyWiseUiState(
        isLoading = false,
        hasLoadError = true
    )

    // Near budget limit
    val nearBudget = populated.copy(
        monthlyBudgetInPence = 16000L,
        remainingBudgetInPence = 1000L
    )

    // Over budget limit
    val overBudget = populated.copy(
        monthlyBudgetInPence = 10000L,
        remainingBudgetInPence = -5000L
    )

    // Additional current month expenses
    private val additionalExpenses = listOf(

        TransactionEntity(
            id = 3L,
            type = "Expense",
            amountInPence = 45000L,
            description = "Monthly Rent",
            category = "Housing",
            notes = "Sample housing expense",
            date = sampleDate(13)
        ),

        TransactionEntity(
            id = 4L,
            type = "Expense",
            amountInPence = 8000L,
            description = "Transport",
            category = "Travel",
            notes = "Sample travel expense",
            date = sampleDate(14)
        ),

        TransactionEntity(
            id = 5L,
            type = "Expense",
            amountInPence = 12000L,
            description = "Clothing",
            category = "Shopping",
            notes = "Sample shopping expense",
            date = sampleDate(15)
        ),

        TransactionEntity(
            id = 6L,
            type = "Expense",
            amountInPence = 6000L,
            description = "Utility Bills",
            category = "Bills",
            notes = "Sample utility expense",
            date = sampleDate(16)
        )
    )

    // Previous five months of spending
    private val historicalExpenses = listOf(
        42000L,
        58000L,
        51000L,
        68000L,
        62000L
    ).mapIndexed { index, amount ->

        TransactionEntity(
            id = 100L + index,
            type = "Expense",
            amountInPence = amount,
            description = "Historical Sample Expense",
            category = "Other",
            notes = "Preview data only",
            date = sampleDate(
                hour = 12,
                monthsAgo = 5 - index
            )
        )
    }

    // Calculate a consistent preview financial state
    private fun createFinancialState(
        records: List<TransactionEntity>,
        budget: Long = 120000L
    ): PennyWiseUiState {

        val monthStart = Calendar.getInstance().apply {

            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

        }

        val nextMonthStart = (
            monthStart.clone() as Calendar
        ).apply {
            add(Calendar.MONTH, 1)
        }.timeInMillis

        val income = records
            .filter { it.type == "Income" }
            .sumOf { it.amountInPence }

        val expenses = records
            .filter { it.type == "Expense" }
            .sumOf { it.amountInPence }

        val monthlyExpenses = records.filter {

            it.type == "Expense" &&
                    it.date >= monthStart.timeInMillis &&
                    it.date < nextMonthStart
        }

        val monthlySpent = monthlyExpenses.sumOf {
            it.amountInPence
        }

        val categories = monthlyExpenses
            .groupBy { it.category }
            .mapValues { (_, items) ->

                items.sumOf {
                    it.amountInPence
                }
            }

        return PennyWiseUiState(
            transactions = records.sortedWith(
                compareByDescending<TransactionEntity> {
                    it.date
                }.thenByDescending {
                    it.id
                }
            ),
            totalIncomeInPence = income,
            totalExpensesInPence = expenses,
            balanceInPence = income - expenses,
            monthlyExpensesInPence = monthlySpent,
            monthlyBudgetInPence = budget,
            remainingBudgetInPence = budget - monthlySpent,
            categorySpending = categories,
            isLoading = false,
            hasLoadError = false
        )
    }

    // Multiple spending categories
    val multipleCategories = createFinancialState(
        records = transactions + additionalExpenses
    )

    // Six-month spending history
    val sixMonthHistory = createFinancialState(
        records = transactions +
                additionalExpenses +
                historicalExpenses
    )

    // Income without expenses
    val incomeOnly = createFinancialState(
        records = transactions.filter {
            it.type == "Income"
        }
    )
}