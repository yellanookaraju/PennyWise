
package com.nookaraju.pennywise.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    // Retrieve the current monthly budget
    @Query("SELECT * FROM budgets WHERE id = 1 LIMIT 1")
    fun getBudget(): Flow<BudgetEntity?>

    // Create or update the monthly budget
    @Upsert
    suspend fun saveBudget(budget: BudgetEntity)
}
