package com.nookaraju.pennywise.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nookaraju.pennywise.data.local.PennyWiseDatabase
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.repository.PennyWiseRepository
import com.nookaraju.pennywise.data.validation.FinancialValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

// Shared financial data for PennyWise screens
data class PennyWiseUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val totalIncomeInPence: Long = 0,
    val totalExpensesInPence: Long = 0,
    val balanceInPence: Long = 0,
    val monthlyExpensesInPence: Long = 0,
    val monthlyBudgetInPence: Long = 100000,
    val remainingBudgetInPence: Long = 100000,
    val categorySpending: Map<String, Long> = emptyMap(),
    val isLoading: Boolean = true,
    val hasLoadError: Boolean = false
)

class PennyWiseViewModel(
    application: Application
) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "PennyWiseDB"
    }

    // Initialise Room database
    private val database =
        PennyWiseDatabase.getDatabase(application)

    // Initialise repository
    private val repository = PennyWiseRepository(
        database.transactionDao(),
        database.budgetDao()
    )

    // Error message state
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage = _errorMessage.asStateFlow()

    // Saving state
    private val _isSaving = MutableStateFlow(false)

    val isSaving = _isSaving.asStateFlow()

    // Current month reference
    private val _monthReference =
        MutableStateFlow(System.currentTimeMillis())

    // Observe financial data
    val uiState: StateFlow<PennyWiseUiState> =
        combine(
            repository.allTransactions,
            repository.monthlyBudget,
            _monthReference
        ) { transactions, budget, monthReference ->

            val income = transactions
                .filter { it.type == "Income" }
                .sumOf { it.amountInPence }

            val expenses = transactions
                .filter { it.type == "Expense" }
                .sumOf { it.amountInPence }

            val monthlyTransactions = transactions.filter {
                isSameMonth(it.date, monthReference)
            }

            val monthlyExpenses = monthlyTransactions.filter {
                it.type == "Expense"
            }

            val monthlySpent = monthlyExpenses.sumOf {
                it.amountInPence
            }

            val monthlyBudget =
                budget?.monthlyBudgetInPence ?: 100000L

            val categorySpending = monthlyExpenses
                .groupBy { it.category }
                .mapValues { (_, items) ->
                    items.sumOf { it.amountInPence }
                }

            PennyWiseUiState(
                transactions = transactions,
                totalIncomeInPence = income,
                totalExpensesInPence = expenses,
                balanceInPence = income - expenses,
                monthlyExpensesInPence = monthlySpent,
                monthlyBudgetInPence = monthlyBudget,
                remainingBudgetInPence =
                    monthlyBudget - monthlySpent,
                categorySpending = categorySpending,
                isLoading = false
            )

        }.catch { exception ->

            if (exception is CancellationException) {
                throw exception
            }

            // Avoid logging sensitive financial information
            Log.e(TAG, "Unable to load financial data")

            _errorMessage.value =
                "Unable to load financial data."

            emit(
                PennyWiseUiState(
                    isLoading = false,
                    hasLoadError = true
                )
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PennyWiseUiState()
        )

    // Add a new transaction
    fun addTransaction(
        type: String,
        amountInPence: Long,
        description: String,
        category: String,
        notes: String = "",
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Insert transaction",
            onSuccess = onSuccess
        ) {

            val transaction = TransactionEntity(
                type = type,
                amountInPence = amountInPence,
                description = description,
                category = category,
                notes = notes
            )

            // Apply shared financial validation
            val validatedTransaction =
                FinancialValidator.validateTransaction(
                    transaction
                )

            repository.insertTransaction(
                validatedTransaction
            )

            refreshMonth()
        }
    }

    // Update an existing transaction
    fun updateTransaction(
        transaction: TransactionEntity,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Update transaction",
            onSuccess = onSuccess
        ) {

            require(transaction.id > 0) {
                "Invalid transaction ID."
            }

            val validatedTransaction =
                FinancialValidator.validateTransaction(
                    transaction
                )

            repository.updateTransaction(
                validatedTransaction
            )

            refreshMonth()
        }
    }

    // Delete an existing transaction
    fun deleteTransaction(
        transaction: TransactionEntity,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Delete transaction",
            onSuccess = onSuccess
        ) {

            require(transaction.id > 0) {
                "Invalid transaction ID."
            }

            repository.deleteTransaction(transaction)

            refreshMonth()
        }
    }

    // Save monthly budget
    fun updateBudget(
        amountInPence: Long,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Update budget",
            onSuccess = onSuccess
        ) {

            // Apply shared budget validation
            FinancialValidator.validateBudget(
                amountInPence
            )

            repository.saveBudget(amountInPence)

            refreshMonth()
        }
    }

    // Refresh current month
    fun refreshMonth() {

        _monthReference.value =
            System.currentTimeMillis()
    }

    // Clear displayed error message
    fun clearError() {

        _errorMessage.value = null
    }

    // Execute database operations safely
    private fun executeDatabaseOperation(
        operationName: String,
        onSuccess: () -> Unit = {},
        operation: suspend () -> Unit
    ) {

        // Prevent duplicate submissions
        if (_isSaving.value) {
            return
        }

        _isSaving.value = true
        _errorMessage.value = null

        viewModelScope.launch {

            var operationSuccessful = false

            try {

                operation()

                operationSuccessful = true

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: IllegalArgumentException) {

                // Do not expose internal exception details
                Log.w(
                    TAG,
                    "$operationName validation failed"
                )

                _errorMessage.value =
                    "Invalid information. Please check your input."

            } catch (exception: Exception) {

                // Log only a general operation failure
                Log.e(
                    TAG,
                    "$operationName failed"
                )

                _errorMessage.value =
                    "Unable to complete the operation. Please try again."

            } finally {

                _isSaving.value = false
            }

            // Handle UI navigation separately
            // from database errors
            if (operationSuccessful) {

                try {

                    onSuccess()

                } catch (exception: CancellationException) {

                    throw exception

                } catch (exception: Exception) {

                    Log.e(
                        TAG,
                        "Operation saved but UI callback failed"
                    )

                    _errorMessage.value =
                        "Data saved, but the screen could not update."
                }
            }
        }
    }

    // Check whether a transaction belongs
    // to the current month
    private fun isSameMonth(
        timestamp: Long,
        referenceTimestamp: Long
    ): Boolean {

        val current = Calendar.getInstance().apply {
            timeInMillis = referenceTimestamp
        }

        val transactionDate = Calendar.getInstance().apply {
            timeInMillis = timestamp
        }

        return current.get(Calendar.YEAR) ==
                transactionDate.get(Calendar.YEAR) &&
                current.get(Calendar.MONTH) ==
                transactionDate.get(Calendar.MONTH)
    }
}