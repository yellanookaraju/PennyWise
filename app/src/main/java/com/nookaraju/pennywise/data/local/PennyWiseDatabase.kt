package com.nookaraju.pennywise.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nookaraju.pennywise.data.local.dao.TransactionDao
import com.nookaraju.pennywise.data.local.dao.BudgetDao
import com.nookaraju.pennywise.data.local.dao.SyncDao
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.local.entity.PendingDeletionEntity
import com.nookaraju.pennywise.data.local.migration.DatabaseMigrations
import java.security.MessageDigest

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class,
        PendingDeletionEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class PennyWiseDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    abstract fun syncDao(): SyncDao

    companion object {

        @Volatile
        private var INSTANCE: PennyWiseDatabase? = null

        private val userDatabases =
            mutableMapOf<String, PennyWiseDatabase>()

        fun getDatabase(
            context: Context
        ): PennyWiseDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PennyWiseDatabase::class.java,
                    "pennywise_database"
                )
                    .addMigrations(
                        DatabaseMigrations.MIGRATION_2_3,
                        DatabaseMigrations.MIGRATION_3_4
                    )
                    .build()
                    .also { database ->
                        INSTANCE = database
                    }
            }
        }

        fun getUserDatabase(
            context: Context,
            userId: String
        ): PennyWiseDatabase {

            require(userId.isNotBlank()) {
                "A valid user ID is required."
            }

            val databaseName = createDatabaseName(userId)

            return synchronized(this) {

                userDatabases.getOrPut(databaseName) {

                    Room.databaseBuilder(
                        context.applicationContext,
                        PennyWiseDatabase::class.java,
                        databaseName
                    )
                        .addMigrations(
                            DatabaseMigrations.MIGRATION_2_3,
                        DatabaseMigrations.MIGRATION_3_4
                        )
                        .build()
                }
            }
        }

        private fun createDatabaseName(
            userId: String
        ): String {

            val hashedUserId = MessageDigest
                .getInstance("SHA-256")
                .digest(userId.toByteArray(Charsets.UTF_8))
                .joinToString("") { byte ->
                    "%02x".format(byte.toInt() and 0xff)
                }

            return "pennywise_user_$hashedUserId"
        }

        fun closeUserDatabase(userId: String) {

            require(userId.isNotBlank()) {
                "A valid user ID is required."
            }

            val databaseName = createDatabaseName(userId)

            synchronized(this) {

                userDatabases
                    .remove(databaseName)
                    ?.close()
            }
        }
    }
}
