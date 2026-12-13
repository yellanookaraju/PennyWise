package com.nookaraju.pennywise.data.repository

import androidx.room.withTransaction
import com.nookaraju.pennywise.data.local.PennyWiseDatabase
import com.nookaraju.pennywise.data.local.dao.TransactionDao
import com.nookaraju.pennywise.data.local.dao.BudgetDao
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.local.entity.PendingDeletionEntity
import com.nookaraju.pennywise.data.validation.FinancialValidator
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class PennyWiseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao,
    private val database: PennyWiseDatabase? = null
) {

    val allTransactions: Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions()

    val totalIncome: Flow<Long> =
        transactionDao.getTotalIncome()

    val totalExpenses: Flow<Long> =
        transactionDao.getTotalExpenses()

    val monthlyBudget: Flow<BudgetEntity?> =
        budgetDao.getBudget()

    private suspend fun <T> atomicOperation(
        operation: suspend () -> T
    ): T {
        return if (database != null) {
            database.withTransaction {
                operation()
            }
        } else {
            operation()
        }
    }

    // Insert a new transaction with a persistent cloud ID
    suspend fun insertTransaction(
        transaction: TransactionEntity
    ): Long {

        require(transaction.id == 0L) {
            "Invalid new transaction ID."
        }

        val validatedTransaction =
            FinancialValidator.validateTransaction(transaction)

        val newTransaction = validatedTransaction.copy(
            cloudId = UUID.randomUUID().toString(),
            syncState = "LOCAL_ONLY",
            updatedAt = System.currentTimeMillis()
        )

        return transactionDao.insertTransaction(
            newTransaction
        )
    }

    // Update a transaction without changing its cloud ID
    suspend fun updateTransaction(
        transaction: TransactionEntity
    ) {

        require(transaction.id > 0) {
            "Invalid transaction ID."
        }

        val validatedTransaction =
            FinancialValidator.validateTransaction(transaction)

        atomicOperation {

            val existingTransaction =
                transactionDao.getTransactionById(
                    transaction.id
                ) ?: throw IllegalArgumentException(
                    "Transaction does not exist."
                )

            val nextSyncState =
                if (existingTransaction.syncState == "LOCAL_ONLY") {
                    "LOCAL_ONLY"
                } else {
                    "PENDING"
                }

            val updatedTransaction =
                validatedTransaction.copy(
                    cloudId = existingTransaction.cloudId,
                    syncState = nextSyncState,
                    updatedAt = maxOf(
                        System.currentTimeMillis(),
                        existingTransaction.updatedAt + 1
                    )
                )

            transactionDao.updateTransaction(
                updatedTransaction
            )
        }
    }

    // Delete locally and preserve pending cloud deletions
    suspend fun deleteTransaction(
        transaction: TransactionEntity
    ) {

        require(transaction.id > 0) {
            "Invalid transaction ID."
        }

        atomicOperation {

            val existingTransaction =
                transactionDao.getTransactionById(
                    transaction.id
                ) ?: return@atomicOperation

            if (existingTransaction.syncState != "LOCAL_ONLY") {

                val activeDatabase = checkNotNull(database) {
                    "Database required for cloud deletion."
                }

                activeDatabase.syncDao().savePendingDeletion(
                    PendingDeletionEntity(
                        cloudId = existingTransaction.cloudId
                    )
                )
            }

            transactionDao.deleteTransaction(
                existingTransaction
            )
        }
    }

    // Retrieve a transaction by its local ID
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

        atomicOperation {

            val existingBudget = budgetDao.getCurrentBudget()

            val nextSyncState =
                if (
                    existingBudget == null ||
                    existingBudget.syncState == "LOCAL_ONLY"
                ) {
                    "LOCAL_ONLY"
                } else {
                    "PENDING"
                }

            val budget = BudgetEntity(
                id = 1,
                monthlyBudgetInPence = amountInPence,
                updatedAt = maxOf(
                    System.currentTimeMillis(),
                    (existingBudget?.updatedAt ?: 0L) + 1
                ),
                syncState = nextSyncState
            )

            budgetDao.saveBudget(budget)
        }
    }
}
