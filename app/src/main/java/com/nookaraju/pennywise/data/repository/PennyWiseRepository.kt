package com.nookaraju.pennywise.data.repository

import com.nookaraju.pennywise.data.local.dao.TransactionDao
import com.nookaraju.pennywise.data.local.dao.BudgetDao
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.validation.FinancialValidator
import kotlinx.coroutines.flow.Flow

class PennyWiseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {

    // Retrieve all transactions
    val allTransactions: Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    // Retrieve total income
    val totalIncome: Flow<Long> =
        transactionDao.getTotalIncome()

    // Retrieve total expenses
    val totalExpenses: Flow<Long> =
        transactionDao.getTotalExpenses()

    // Retrieve monthly budget
    val monthlyBudget: Flow<BudgetEntity?> =
        budgetDao.getBudget()

    // Save a new transaction
    suspend fun insertTransaction(
        transaction: TransactionEntity
    ): Long {

        require(transaction.id == 0L) {
            "Invalid new transaction ID."
        }

        val validatedTransaction =
            FinancialValidator.validateTransaction(transaction)

        return transactionDao.insertTransaction(
            validatedTransaction
        )
    }

    // Update an existing transaction
    suspend fun updateTransaction(
        transaction: TransactionEntity
    ) {

        require(transaction.id > 0) {
            "Invalid transaction ID."
        }

        val validatedTransaction =
            FinancialValidator.validateTransaction(transaction)

        transactionDao.updateTransaction(
            validatedTransaction
        )
    }

    // Delete an existing transaction
    suspend fun deleteTransaction(
        transaction: TransactionEntity
    ) {

        require(transaction.id > 0) {
            "Invalid transaction ID."
        }

        transactionDao.deleteTransaction(transaction)
    }

    // Retrieve a transaction by ID
    suspend fun getTransactionById(
        id: Long
    ): TransactionEntity? {

        require(id > 0) {
            "Invalid transaction ID."
        }

        return transactionDao.getTransactionById(id)
    }

    // Filter transactions by type
    fun getTransactionsByType(
        type: String
    ): Flow<List<TransactionEntity>> {

        require(FinancialValidator.isValidType(type)) {
            "Invalid transaction type."
        }

        return transactionDao.getTransactionsByType(type)
    }

    // Save or update the monthly budget
    suspend fun saveBudget(amountInPence: Long) {

        FinancialValidator.validateBudget(amountInPence)

        val budget = BudgetEntity(
            id = 1,
            monthlyBudgetInPence = amountInPence,
            updatedAt = System.currentTimeMillis()
        )

        budgetDao.saveBudget(budget)
    }
}