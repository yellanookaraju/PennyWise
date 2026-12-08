package com.nookaraju.pennywise.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.nookaraju.pennywise.data.local.dao.TransactionDao
import com.nookaraju.pennywise.data.local.dao.BudgetDao
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import java.security.MessageDigest

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class PennyWiseDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    companion object {

        // Existing Sprint 3 database
        @Volatile
        private var INSTANCE: PennyWiseDatabase? = null

        // Separate database instances for authenticated users
        private val userDatabases =
            mutableMapOf<String, PennyWiseDatabase>()

        // Existing database connection
        // Temporarily retained during authentication integration
        fun getDatabase(
            context: Context
        ): PennyWiseDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PennyWiseDatabase::class.java,
                    "pennywise_database"
                )
                    .build()
                    .also { database ->

                        INSTANCE = database
                    }
            }
        }

        // Retrieve a database for a specific authenticated user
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
                    ).build()
                }
            }
        }

        // Generate a safe database filename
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

        // Close a user's database without deleting records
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