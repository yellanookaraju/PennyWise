
package com.nookaraju.pennywise.data.cloud

import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Source
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.local.entity.BudgetEntity
import com.nookaraju.pennywise.data.validation.FinancialValidator
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.util.UUID

// Represents a transaction stored in Cloud Firestore
data class CloudTransaction(
    val cloudId: String,
    val transaction: TransactionEntity
)

// Account-specific cloud repository
class FirestoreRepository(
    private val userId: String,
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(),
    private val firebaseAuth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    init {
        require(userId.isNotBlank()) {
            "A valid user ID is required."
        }

        require(!userId.contains("/")) {
            "Invalid user ID."
        }

        ensureAuthenticated()
    }

    // Account-specific Firestore document
    private val userDocument =
        firestore.collection("users")
            .document(userId)

    // Transaction collection
    private val transactionsCollection =
        userDocument.collection("transactions")

    // Monthly budget document
    private val budgetDocument =
        userDocument.collection("budgets")
            .document("monthly")

    // Verify the active authenticated account
    private fun ensureAuthenticated() {

        check(firebaseAuth.currentUser?.uid == userId) {
            "An authenticated session is required."
        }
    }

    // Generate a globally unique transaction identifier
    fun generateTransactionId(): String {
        ensureAuthenticated()
        return UUID.randomUUID().toString()
    }

    // Validate cloud document identifiers
    private fun validateCloudId(cloudId: String) {

        require(
            cloudId.matches(
                Regex(
                    "[0-9a-f]{8}-[0-9a-f]{4}-" +
                    "[0-9a-f]{4}-[0-9a-f]{4}-" +
                    "[0-9a-f]{12}"
                )
            )
        ) {
            "Invalid cloud transaction ID."
        }
    }

    // Create or update a cloud transaction
    suspend fun saveTransaction(
        cloudId: String,
        transaction: TransactionEntity
    ) {

        ensureAuthenticated()
        validateCloudId(cloudId)

        val validatedTransaction =
            FinancialValidator.validateTransaction(
                transaction
            )

        val transactionData = mapOf(
            "type" to validatedTransaction.type,
            "amountInPence" to
                validatedTransaction.amountInPence,
            "description" to
                validatedTransaction.description,
            "category" to
                validatedTransaction.category,
            "notes" to validatedTransaction.notes,
            "date" to validatedTransaction.date
        )

        transactionsCollection
            .document(cloudId)
            .set(transactionData)
            .awaitResult()

        ensureAuthenticated()
    }

    // Retrieve all transactions from the cloud server
    suspend fun getTransactions(): List<CloudTransaction> {

        ensureAuthenticated()

        val snapshot = transactionsCollection
            .get(Source.SERVER)
            .awaitResult()

        ensureAuthenticated()

        return snapshot.documents
            .map { document ->
                parseTransaction(document)
            }
            .sortedByDescending {
                it.transaction.date
            }
    }

    // Retrieve an individual cloud transaction
    suspend fun getTransaction(
        cloudId: String
    ): CloudTransaction? {

        ensureAuthenticated()
        validateCloudId(cloudId)

        val document = transactionsCollection
            .document(cloudId)
            .get(Source.SERVER)
            .awaitResult()

        ensureAuthenticated()

        return if (document.exists()) {
            parseTransaction(document)
        } else {
            null
        }
    }

    // Delete an account-specific cloud transaction
    suspend fun deleteTransaction(
        cloudId: String
    ) {

        ensureAuthenticated()
        validateCloudId(cloudId)

        transactionsCollection
            .document(cloudId)
            .delete()
            .awaitResult()

        ensureAuthenticated()
    }

    // Save or update the monthly budget
    suspend fun saveBudget(
        budget: BudgetEntity
    ) {

        ensureAuthenticated()

        require(budget.id == 1) {
            "Invalid budget ID."
        }

        FinancialValidator.validateBudget(
            budget.monthlyBudgetInPence
        )

        require(budget.updatedAt > 0) {
            "Invalid budget update date."
        }

        val budgetData = mapOf(
            "monthlyBudgetInPence" to
                budget.monthlyBudgetInPence,
            "updatedAt" to budget.updatedAt
        )

        budgetDocument
            .set(budgetData)
            .awaitResult()

        ensureAuthenticated()
    }

    // Retrieve the monthly budget from the cloud server
    suspend fun getBudget(): BudgetEntity? {

        ensureAuthenticated()

        val document = budgetDocument
            .get(Source.SERVER)
            .awaitResult()

        ensureAuthenticated()

        if (!document.exists()) {
            return null
        }

        val amount = document.getLong(
            "monthlyBudgetInPence"
        ) ?: error("Invalid cloud budget amount.")

        val updatedAt = document.getLong(
            "updatedAt"
        ) ?: error("Invalid cloud budget date.")

        FinancialValidator.validateBudget(amount)

        require(updatedAt > 0) {
            "Invalid budget update date."
        }

        return BudgetEntity(
            id = 1,
            monthlyBudgetInPence = amount,
            updatedAt = updatedAt
        )
    }

    // Convert Firestore documents into local entities
    private fun parseTransaction(
        document: DocumentSnapshot
    ): CloudTransaction {

        validateCloudId(document.id)

        val transaction = TransactionEntity(
            id = 0L,

            type = document.getString("type")
                ?: error("Invalid transaction type."),

            amountInPence =
                document.getLong("amountInPence")
                    ?: error("Invalid transaction amount."),

            description =
                document.getString("description")
                    ?: error("Invalid description."),

            category =
                document.getString("category")
                    ?: error("Invalid category."),

            notes =
                document.getString("notes")
                    ?: error("Invalid notes."),

            date = document.getLong("date")
                ?: error("Invalid transaction date.")
        )

        return CloudTransaction(
            cloudId = document.id,
            transaction =
                FinancialValidator.validateTransaction(
                    transaction
                )
        )
    }

    // Convert Firebase Tasks into coroutine operations
    private suspend fun <T> Task<T>.awaitResult(): T =
        suspendCancellableCoroutine { continuation ->

            addOnCompleteListener { task ->

                if (continuation.isActive) {

                    when {

                        task.isCanceled -> {
                            continuation.cancel()
                        }

                        task.isSuccessful -> {
                            continuation.resume(task.result)
                        }

                        else -> {
                            continuation.resumeWithException(
                                task.exception
                                    ?: IllegalStateException(
                                        "Cloud operation failed."
                                    )
                            )
                        }
                    }
                }
            }
        }
}
