
package com.nookaraju.pennywise.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // Save a new transaction
    @Insert
    suspend fun insertTransaction(
        transaction: TransactionEntity
    ): Long

    // Update an existing transaction
    @Update
    suspend fun updateTransaction(
        transaction: TransactionEntity
    )

    // Delete a transaction
    @Delete
    suspend fun deleteTransaction(
        transaction: TransactionEntity
    )

    // Retrieve all transactions
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // Retrieve a specific transaction
    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    // Retrieve transactions by type
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC, id DESC")
    fun getTransactionsByType(
        type: String
    ): Flow<List<TransactionEntity>>

    // Calculate total income
    @Query("SELECT COALESCE(SUM(amountInPence), 0) FROM transactions WHERE type = 'Income'")
    fun getTotalIncome(): Flow<Long>

    // Calculate total expenses
    @Query("SELECT COALESCE(SUM(amountInPence), 0) FROM transactions WHERE type = 'Expense'")
    fun getTotalExpenses(): Flow<Long>
}
