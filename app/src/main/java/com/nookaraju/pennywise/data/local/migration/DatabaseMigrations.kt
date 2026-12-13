
package com.nookaraju.pennywise.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.UUID

object DatabaseMigrations {

    val MIGRATION_2_3 = object : Migration(2, 3) {

        override fun migrate(db: SupportSQLiteDatabase) {

            // Add persistent cloud identifiers
            db.execSQL(
                """
                ALTER TABLE transactions
                ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''
                """.trimIndent()
            )

            // Add transaction synchronisation state
            db.execSQL(
                """
                ALTER TABLE transactions
                ADD COLUMN syncState TEXT NOT NULL
                DEFAULT 'LOCAL_ONLY'
                """.trimIndent()
            )

            // Add transaction modification timestamp
            db.execSQL(
                """
                ALTER TABLE transactions
                ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0
                """.trimIndent()
            )

            // Retrieve existing transaction IDs
            val transactionIds = mutableListOf<Long>()

            db.query("SELECT id FROM transactions").use { cursor ->

                val idIndex = cursor.getColumnIndexOrThrow("id")

                while (cursor.moveToNext()) {
                    transactionIds.add(cursor.getLong(idIndex))
                }
            }

            // Assign a unique cloud identifier to each existing record
            for (transactionId in transactionIds) {

                db.execSQL(
                    """
                    UPDATE transactions
                    SET cloudId = ?,
                        updatedAt = date
                    WHERE id = ?
                    """.trimIndent(),
                    arrayOf<Any>(
                        UUID.randomUUID().toString(),
                        transactionId
                    )
                )
            }

            // Prevent duplicate cloud identifiers
            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS
                index_transactions_cloudId
                ON transactions (cloudId)
                """.trimIndent()
            )

            // Add budget synchronisation state
            db.execSQL(
                """
                ALTER TABLE budgets
                ADD COLUMN syncState TEXT NOT NULL
                DEFAULT 'LOCAL_ONLY'
                """.trimIndent()
            )

            // Create durable pending deletion table
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS pending_deletions (
                    cloudId TEXT NOT NULL,
                    deletedAt INTEGER NOT NULL,
                    PRIMARY KEY(cloudId)
                )
                """.trimIndent()
            )
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {

        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL(
                "ALTER TABLE transactions ADD COLUMN receiptFileName TEXT"
            )
        }
    }
}
