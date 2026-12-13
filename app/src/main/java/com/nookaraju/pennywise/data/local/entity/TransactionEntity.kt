
package com.nookaraju.pennywise.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["cloudId"], unique = true)
    ]
)
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val type: String,

    val amountInPence: Long,

    val description: String,

    val category: String,

    val notes: String = "",

    val date: Long = System.currentTimeMillis(),

    @ColumnInfo(defaultValue = "''")
    val cloudId: String = UUID.randomUUID().toString(),

    @ColumnInfo(defaultValue = "'LOCAL_ONLY'")
    val syncState: String = "LOCAL_ONLY",

    @ColumnInfo(defaultValue = "0")
    val updatedAt: Long = System.currentTimeMillis(),

    val receiptFileName: String? = null
)
