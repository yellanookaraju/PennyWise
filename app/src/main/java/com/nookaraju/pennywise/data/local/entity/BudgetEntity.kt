
package com.nookaraju.pennywise.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(

    @PrimaryKey
    val id: Int = 1,

    val monthlyBudgetInPence: Long = 100000,

    val updatedAt: Long = System.currentTimeMillis()
)
