
package com.nookaraju.pennywise.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.local.entity.PendingDeletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {

    // Retrieve transactions waiting for synchronisation
    @Query(
        """
        SELECT * FROM transactions
        WHERE syncState IN ('PENDING', 'FAILED')
        ORDER BY updatedAt ASC
        """
    )
    suspend fun getPendingTransactions(): List<TransactionEntity>

    // Retrieve a transaction using its cloud identifier
    @Query(
        """
        SELECT * FROM transactions
        WHERE cloudId = :cloudId
        LIMIT 1
        """
    )
    suspend fun getTransactionByCloudId(
        cloudId: String
    ): TransactionEntity?

    // Update synchronisation state after cloud operations
    @Query(
        """
        UPDATE transactions
        SET syncState = :syncState
        WHERE cloudId = :cloudId
        AND updatedAt = :expectedUpdatedAt
        """
    )
    suspend fun updateTransactionSyncState(
        cloudId: String,
        syncState: String,
        expectedUpdatedAt: Long
    ): Int

    // Retrieve pending budget changes
    @Query(
        """
        SELECT * FROM budgets
        WHERE id = 1
        AND syncState IN ('PENDING', 'FAILED')
        LIMIT 1
        """
    )
    suspend fun getPendingBudget(): BudgetEntity?

    // Update budget synchronisation state
    @Query(
        """
        UPDATE budgets
        SET syncState = :syncState
        WHERE id = 1
        AND updatedAt = :expectedUpdatedAt
        """
    )
    suspend fun updateBudgetSyncState(
        syncState: String,
        expectedUpdatedAt: Long
    ): Int

    // Store a pending cloud deletion
    @Upsert
    suspend fun savePendingDeletion(
        deletion: PendingDeletionEntity
    )

    // Retrieve pending cloud deletions
    @Query(
        """
        SELECT * FROM pending_deletions
        ORDER BY deletedAt ASC
        """
    )
    suspend fun getPendingDeletions(): List<PendingDeletionEntity>

    // Check whether a cloud record is awaiting deletion
    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM pending_deletions
            WHERE cloudId = :cloudId
        )
        """
    )
    suspend fun hasPendingDeletion(
        cloudId: String
    ): Boolean

    // Remove a deletion after successful cloud confirmation
    @Query(
        """
        DELETE FROM pending_deletions
        WHERE cloudId = :cloudId
        AND deletedAt = :expectedDeletedAt
        """
    )
    suspend fun removePendingDeletion(
        cloudId: String,
        expectedDeletedAt: Long
    ): Int

    // Observe pending transaction synchronisation count
    @Query(
        """
        SELECT COUNT(*) FROM transactions
        WHERE syncState IN ('PENDING', 'FAILED')
        """
    )
    fun observePendingTransactionCount(): Flow<Int>

    // Observe pending budget synchronisation count
    @Query(
        """
        SELECT COUNT(*) FROM budgets
        WHERE syncState IN ('PENDING', 'FAILED')
        """
    )
    fun observePendingBudgetCount(): Flow<Int>

    // Observe pending deletion count
    @Query("SELECT COUNT(*) FROM pending_deletions")
    fun observePendingDeletionCount(): Flow<Int>

    // Queue local transactions after explicit consent
    @Query("UPDATE transactions SET syncState = 'PENDING' WHERE syncState = 'LOCAL_ONLY'")
    suspend fun queueLocalTransactions()

    // Queue local budget after explicit consent
    @Query("UPDATE budgets SET syncState = 'PENDING' WHERE syncState = 'LOCAL_ONLY'")
    suspend fun queueLocalBudget()
}

