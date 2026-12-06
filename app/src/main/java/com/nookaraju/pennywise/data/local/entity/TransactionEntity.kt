
package com.nookaraju.pennywise.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: String,

    val amountInPence: Long,

    val description: String,

    val category: String,

    val notes: String = "",

    val date: Long = System.currentTimeMillis()
)
