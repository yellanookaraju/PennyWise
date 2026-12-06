package com.nookaraju.pennywise.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.nookaraju.pennywise.data.local.dao.TransactionDao
import com.nookaraju.pennywise.data.local.dao.BudgetDao
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.repository.PennyWiseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PennyWiseDatabaseTest {

    private lateinit var database: PennyWiseDatabase
    private lateinit var transactionDao: TransactionDao
    private lateinit var budgetDao: BudgetDao
    private lateinit var repository: PennyWiseRepository

    @Before
    fun setup() {
        val context =
            InstrumentationRegistry.getInstrumentation()
                .targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            PennyWiseDatabase::class.java
        ).build()

        transactionDao = database.transactionDao()
        budgetDao = database.budgetDao()

        repository = PennyWiseRepository(
            transactionDao,
            budgetDao
        )
    }

    @After
    fun cleanup() {
        database.close()
    }

    private fun expense(
        amount: Long = 2500L
    ): TransactionEntity {
        return TransactionEntity(
            type = "Expense",
            amountInPence = amount,
            description = "Test groceries",
            category = "Shopping",
            notes = "Database test"
        )
    }

    private fun income(
        amount: Long = 150000L
    ): TransactionEntity {
        return TransactionEntity(
            type = "Income",
            amountInPence = amount,
            description = "Test salary",
            category = "Salary",
            notes = "Database test"
        )
    }

    // Test 1: Empty database
    @Test
    fun emptyDatabase_hasNoTransactions() = runBlocking {
        val transactions =
            transactionDao.getAllTransactions().first()

        assertTrue(transactions.isEmpty())
    }

    // Test 2: Insert expense
    @Test
    fun insertExpense_savesTransaction() = runBlocking {
        val id =
            transactionDao.insertTransaction(expense())

        val saved =
            transactionDao.getTransactionById(id)

        assertNotNull(saved)
        assertEquals("Expense", saved?.type)
        assertEquals(2500L, saved?.amountInPence)
    }

    // Test 3: Insert income
    @Test
    fun insertIncome_savesTransaction() = runBlocking {
        val id =
            transactionDao.insertTransaction(income())

        val saved =
            transactionDao.getTransactionById(id)

        assertNotNull(saved)
        assertEquals("Income", saved?.type)
        assertEquals(150000L, saved?.amountInPence)
    }

    // Test 4: Retrieve multiple transactions
    @Test
    fun retrieveTransactions_returnsAllRecords() = runBlocking {
        transactionDao.insertTransaction(income())
        transactionDao.insertTransaction(expense())

        val transactions =
            transactionDao.getAllTransactions().first()

        assertEquals(2, transactions.size)
    }

    // Test 5: Update transaction
    @Test
    fun updateTransaction_changesStoredValues() = runBlocking {
        val id =
            transactionDao.insertTransaction(expense())

        val original =
            transactionDao.getTransactionById(id)!!

        transactionDao.updateTransaction(
            original.copy(
                amountInPence = 5000L,
                description = "Updated groceries"
            )
        )

        val updated =
            transactionDao.getTransactionById(id)

        assertEquals(5000L, updated?.amountInPence)
        assertEquals(
            "Updated groceries",
            updated?.description
        )
    }

    // Test 6: Delete transaction
    @Test
    fun deleteTransaction_removesRecord() = runBlocking {
        val id =
            transactionDao.insertTransaction(expense())

        val saved =
            transactionDao.getTransactionById(id)!!

        transactionDao.deleteTransaction(saved)

        assertNull(
            transactionDao.getTransactionById(id)
        )
    }

    // Test 7: Income filtering
    @Test
    fun incomeFilter_returnsOnlyIncome() = runBlocking {
        transactionDao.insertTransaction(income())
        transactionDao.insertTransaction(expense())

        val results =
            transactionDao
                .getTransactionsByType("Income")
                .first()

        assertEquals(1, results.size)
        assertEquals("Income", results.first().type)
    }

    // Test 8: Expense filtering
    @Test
    fun expenseFilter_returnsOnlyExpenses() = runBlocking {
        transactionDao.insertTransaction(income())
        transactionDao.insertTransaction(expense())

        val results =
            transactionDao
                .getTransactionsByType("Expense")
                .first()

        assertEquals(1, results.size)
        assertEquals("Expense", results.first().type)
    }

    // Test 9: Total income
    @Test
    fun totalIncome_isCalculatedCorrectly() = runBlocking {
        transactionDao.insertTransaction(income(150000L))
        transactionDao.insertTransaction(income(50000L))
        transactionDao.insertTransaction(expense(2500L))

        assertEquals(
            200000L,
            transactionDao.getTotalIncome().first()
        )
    }

    // Test 10: Total expenses
    @Test
    fun totalExpenses_areCalculatedCorrectly() = runBlocking {
        transactionDao.insertTransaction(expense(2500L))
        transactionDao.insertTransaction(expense(7500L))
        transactionDao.insertTransaction(income())

        assertEquals(
            10000L,
            transactionDao.getTotalExpenses().first()
        )
    }

    // Test 11: Balance using database totals
    @Test
    fun balanceFromDatabaseTotals_isCorrect() = runBlocking {
        transactionDao.insertTransaction(income(150000L))
        transactionDao.insertTransaction(expense(25000L))

        val totalIncome =
            transactionDao.getTotalIncome().first()

        val totalExpenses =
            transactionDao.getTotalExpenses().first()

        val balance = totalIncome - totalExpenses

        assertEquals(125000L, balance)
    }

    // Test 12: Empty database totals
    @Test
    fun emptyDatabase_returnsZeroTotals() = runBlocking {
        assertEquals(
            0L,
            transactionDao.getTotalIncome().first()
        )

        assertEquals(
            0L,
            transactionDao.getTotalExpenses().first()
        )
    }

    // Test 13: Save monthly budget
    @Test
    fun saveBudget_storesMonthlyLimit() = runBlocking {
        budgetDao.saveBudget(
            BudgetEntity(
                id = 1,
                monthlyBudgetInPence = 150000L
            )
        )

        val budget = budgetDao.getBudget().first()

        assertNotNull(budget)
        assertEquals(
            150000L,
            budget?.monthlyBudgetInPence
        )
    }

    // Test 14: Update monthly budget
    @Test
    fun updateBudget_replacesPreviousLimit() = runBlocking {
        budgetDao.saveBudget(
            BudgetEntity(
                id = 1,
                monthlyBudgetInPence = 100000L
            )
        )

        budgetDao.saveBudget(
            BudgetEntity(
                id = 1,
                monthlyBudgetInPence = 150000L
            )
        )

        val budget = budgetDao.getBudget().first()

        assertEquals(
            150000L,
            budget?.monthlyBudgetInPence
        )
    }

    // Test 15: Repository rejects invalid amount
    @Test
    fun repositoryRejectsInvalidAmount() = runBlocking {
        try {
            repository.insertTransaction(
                expense(-100L)
            )

            fail("Invalid transaction was accepted")
        } catch (exception: IllegalArgumentException) {
            assertTrue(
                transactionDao
                    .getAllTransactions()
                    .first()
                    .isEmpty()
            )
        }
    }

    // Test 16: Repository rejects invalid category
    @Test
    fun repositoryRejectsInvalidCategory() = runBlocking {
        try {
            repository.insertTransaction(
                expense().copy(category = "Salary")
            )

            fail("Invalid category was accepted")
        } catch (exception: IllegalArgumentException) {
            assertTrue(
                transactionDao
                    .getAllTransactions()
                    .first()
                    .isEmpty()
            )
        }
    }

    // Test 17: Repository rejects invalid budget
    @Test
    fun repositoryRejectsInvalidBudget() = runBlocking {
        try {
            repository.saveBudget(0L)

            fail("Invalid budget was accepted")
        } catch (exception: IllegalArgumentException) {
            assertNull(
                budgetDao.getBudget().first()
            )
        }
    }

    // Test 18: Repository saves valid transaction
    @Test
    fun repositorySavesValidTransaction() = runBlocking {
        val id =
            repository.insertTransaction(expense())

        val saved =
            repository.getTransactionById(id)

        assertNotNull(saved)
        assertEquals(2500L, saved?.amountInPence)
    }

    // Test 19: Repository saves valid budget
    @Test
    fun repositorySavesValidBudget() = runBlocking {
        repository.saveBudget(150000L)

        val budget =
            repository.monthlyBudget.first()

        assertEquals(
            150000L,
            budget?.monthlyBudgetInPence
        )
    }

    // Test 20: Repository cleans transaction text
    @Test
    fun repositoryTrimsTransactionText() = runBlocking {
        val id = repository.insertTransaction(
            expense().copy(
                description = "  Groceries  ",
                notes = "  Tesco  "
            )
        )

        val saved =
            repository.getTransactionById(id)

        assertEquals("Groceries", saved?.description)
        assertEquals("Tesco", saved?.notes)
    }
}