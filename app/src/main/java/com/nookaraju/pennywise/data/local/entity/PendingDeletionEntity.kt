
package com.nookaraju.pennywise.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_deletions")
data class PendingDeletionEntity(

    @PrimaryKey
    val cloudId: String,

    val deletedAt: Long = System.currentTimeMillis()
)
