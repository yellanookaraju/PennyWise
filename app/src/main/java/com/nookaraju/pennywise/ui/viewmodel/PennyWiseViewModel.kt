package com.nookaraju.pennywise.ui.viewmodel

import androidx.room.withTransaction
import com.nookaraju.pennywise.data.cloud.FirestoreRepository
import com.nookaraju.pennywise.data.sync.CloudSyncPreferences
import com.nookaraju.pennywise.data.sync.SyncCoordinator
import com.nookaraju.pennywise.data.sync.SyncStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

import android.app.Application
import com.nookaraju.pennywise.data.network.NetworkMonitor
import com.nookaraju.pennywise.data.receipt.ReceiptStorage
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.nookaraju.pennywise.data.local.PennyWiseDatabase
import com.nookaraju.pennywise.data.local.entity.TransactionEntity
import com.nookaraju.pennywise.data.repository.PennyWiseRepository
import com.nookaraju.pennywise.data.validation.FinancialValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

// Shared financial data for PennyWise screens
data class PennyWiseUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val totalIncomeInPence: Long = 0,
    val totalExpensesInPence: Long = 0,
    val balanceInPence: Long = 0,
    val monthlyExpensesInPence: Long = 0,
    val monthlyBudgetInPence: Long = 100000,
    val remainingBudgetInPence: Long = 100000,
    val categorySpending: Map<String, Long> = emptyMap(),
    val isLoading: Boolean = true,
    val hasLoadError: Boolean = false
)

class PennyWiseViewModel(
    application: Application,
    private val userId: String
) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "PennyWiseDB"
    }

    private val firebaseAuth = FirebaseAuth.getInstance()

    val receiptAccountId: String
        get() = userId

    private val receiptStorage =
        ReceiptStorage(application, userId)

    private fun validateReceipt(
        transaction: TransactionEntity
    ) {

        transaction.receiptFileName?.let { fileName ->

            require(transaction.type == "Expense") {
                "Receipts are supported for expenses only."
            }

            require(receiptStorage.receiptExists(fileName)) {
                "Receipt file is unavailable."
            }
        }
    }

    init {
        require(userId.isNotBlank()) {
            "A valid user ID is required."
        }

        check(firebaseAuth.currentUser?.uid == userId) {
            "An authenticated session is required."
        }
    }

    // Initialise account-specific Room database
    private val database =
        PennyWiseDatabase.getUserDatabase(
            context = application,
            userId = userId
        )

    // Initialise repository
    private val repository = PennyWiseRepository(
        database.transactionDao(),
        database.budgetDao(),
        database
    )

    // Error message state
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage = _errorMessage.asStateFlow()

    // Saving state
    private val _isSaving = MutableStateFlow(false)

    val isSaving = _isSaving.asStateFlow()

    // Current month reference
    private val _monthReference =
        MutableStateFlow(System.currentTimeMillis())

    // Track whether the original session remains active
    private val _sessionActive = MutableStateFlow(true)

    private val authStateListener =
        FirebaseAuth.AuthStateListener { auth ->

            if (auth.currentUser?.uid != userId) {

                _sessionActive.value = false

                _errorMessage.value = null
            }
        }

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    // Check the current authenticated session
    private fun hasValidSession(): Boolean {

        return _sessionActive.value &&
                firebaseAuth.currentUser?.uid == userId
    }

    // Observe account-specific financial data
    val uiState: StateFlow<PennyWiseUiState> =
        combine(
            repository.allTransactions,
            repository.monthlyBudget,
            _monthReference,
            _sessionActive
        ) { transactions, budget, monthReference, active ->

            if (!active || !hasValidSession()) {

                PennyWiseUiState(
                    isLoading = false
                )

            } else {

                val income = transactions
                    .filter { it.type == "Income" }
                    .sumOf { it.amountInPence }

                val expenses = transactions
                    .filter { it.type == "Expense" }
                    .sumOf { it.amountInPence }

                val monthlyTransactions =
                    transactions.filter {
                        isSameMonth(
                            it.date,
                            monthReference
                        )
                    }

                val monthlyExpenses =
                    monthlyTransactions.filter {
                        it.type == "Expense"
                    }

                val monthlySpent =
                    monthlyExpenses.sumOf {
                        it.amountInPence
                    }

                val monthlyBudget =
                    budget?.monthlyBudgetInPence
                        ?: 100000L

                val categorySpending =
                    monthlyExpenses
                        .groupBy { it.category }
                        .mapValues { (_, items) ->

                            items.sumOf {
                                it.amountInPence
                            }
                        }

                PennyWiseUiState(
                    transactions = transactions,
                    totalIncomeInPence = income,
                    totalExpensesInPence = expenses,
                    balanceInPence = income - expenses,
                    monthlyExpensesInPence = monthlySpent,
                    monthlyBudgetInPence = monthlyBudget,
                    remainingBudgetInPence =
                        monthlyBudget - monthlySpent,
                    categorySpending = categorySpending,
                    isLoading = false
                )
            }

        }.catch { exception ->

            if (exception is CancellationException) {
                throw exception
            }

            Log.e(
                TAG,
                "Unable to load financial data"
            )

            if (hasValidSession()) {

                _errorMessage.value =
                    "Unable to load financial data."
            }

            emit(
                PennyWiseUiState(
                    isLoading = false,
                    hasLoadError = true
                )
            )

        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(
                stopTimeoutMillis = 0,
                replayExpirationMillis = 0
            ),
            initialValue = PennyWiseUiState()
        )


    // Account-specific cloud synchronisation
    private val cloudPreferences =
        CloudSyncPreferences(application, userId)

    private val _cloudSyncEnabled =
        MutableStateFlow(cloudPreferences.isEnabled())

    val cloudSyncEnabled =
        _cloudSyncEnabled.asStateFlow()

    private val syncCoordinator =
        SyncCoordinator(
            database = database,
            userId = userId,
            cloudRepository = FirestoreRepository(userId),
            isSyncEnabled = {
                _cloudSyncEnabled.value
            }
        )

    val cloudSyncStatus = syncCoordinator.status
    val lastSyncedAt = syncCoordinator.lastSyncedAt

    private val networkMonitor = NetworkMonitor(application)

    private var networkJob: Job? = null

    private var syncJob: Job? = null
    private var retryJob: Job? = null

    fun setCloudSyncEnabled(enabled: Boolean) {

        if (!hasValidSession()) return

        cloudPreferences.setEnabled(enabled)
        _cloudSyncEnabled.value = enabled

        if (enabled) {
            syncNow()
        } else {
            syncJob?.cancel()
        }
    }

    fun syncNow() {

        if (!hasValidSession()) return
        if (!_cloudSyncEnabled.value) return
        if (!networkMonitor.isOnline()) {
            syncCoordinator.markOffline()
            return
        }

        if (syncJob?.isActive == true) return

        syncJob = viewModelScope.launch {

            try {

                database.withTransaction {

                    if (
                        hasValidSession() &&
                        _cloudSyncEnabled.value
                    ) {
                        database.syncDao()
                            .queueLocalTransactions()

                        database.syncDao()
                            .queueLocalBudget()
                    }
                }

                if (
                    hasValidSession() &&
                    _cloudSyncEnabled.value
                ) {
                    if (networkMonitor.isOnline()) {
                        syncCoordinator.synchronise()
                    } else {
                        syncCoordinator.markOffline()
                    }
                }

            } catch (exception: CancellationException) {
                throw exception

            } catch (exception: Exception) {

                if (hasValidSession()) {
                    _errorMessage.value =
                        "Cloud sync unavailable. Local records are safe."
                }
            }
        }
    }

    // Monitor connectivity during the authenticated session
    init {
        networkJob = viewModelScope.launch {

            networkMonitor.connectivity.collect { online ->

                if (hasValidSession() && _cloudSyncEnabled.value) {

                    if (online) {

                        syncJob?.join()

                        if (hasValidSession() &&
                            _cloudSyncEnabled.value &&
                            networkMonitor.isOnline()
                        ) {
                            syncNow()
                        }

                    } else {

                        syncJob?.cancel()
                        syncJob?.join()
                        syncCoordinator.markOffline()
                    }
                }
            }
        }
    }

    // Retry synchronisation during an active app session
    init {

        retryJob = viewModelScope.launch {

            while (isActive && hasValidSession()) {

                if (_cloudSyncEnabled.value) {
                    syncNow()
                }

                delay(30000L)
            }
        }
    }

    // Add a new transaction
    fun addTransaction(
        type: String,
        amountInPence: Long,
        description: String,
        category: String,
        notes: String = "",
        receiptFileName: String? = null,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Insert transaction",
            onSuccess = onSuccess
        ) {

            val transaction = TransactionEntity(
                type = type,
                amountInPence = amountInPence,
                description = description,
                category = category,
                notes = notes,
                receiptFileName = receiptFileName
            )

            val validatedTransaction =
                FinancialValidator.validateTransaction(
                    transaction
                )

            validateReceipt(validatedTransaction)

            repository.insertTransaction(
                validatedTransaction
            )

            refreshMonth()
        }
    }

    // Update an existing transaction
    fun updateTransaction(
        transaction: TransactionEntity,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Update transaction",
            onSuccess = onSuccess
        ) {

            require(transaction.id > 0) {
                "Invalid transaction ID."
            }

            val validatedTransaction =
                FinancialValidator.validateTransaction(
                    transaction
                )

            validateReceipt(validatedTransaction)

            val previousReceipt =
                repository.getTransactionById(
                    transaction.id
                )?.receiptFileName

            repository.updateTransaction(
                validatedTransaction
            )

            if (
                previousReceipt != null &&
                previousReceipt != validatedTransaction.receiptFileName
            ) {
                deleteUnusedReceipt(previousReceipt)
            }

            refreshMonth()
        }
    }

    // Delete an existing transaction
    fun deleteTransaction(
        transaction: TransactionEntity,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Delete transaction",
            onSuccess = onSuccess
        ) {

            require(transaction.id > 0) {
                "Invalid transaction ID."
            }

            val previousReceipt =
                repository.getTransactionById(
                    transaction.id
                )?.receiptFileName

            repository.deleteTransaction(transaction)

            previousReceipt?.let {
                deleteUnusedReceipt(it)
            }

            refreshMonth()
        }
    }

    // Save monthly budget
    fun updateBudget(
        amountInPence: Long,
        onSuccess: () -> Unit = {}
    ) {

        executeDatabaseOperation(
            operationName = "Update budget",
            onSuccess = onSuccess
        ) {

            FinancialValidator.validateBudget(
                amountInPence
            )

            repository.saveBudget(amountInPence)

            refreshMonth()
        }
    }

    private suspend fun deleteUnusedReceipt(
        fileName: String
    ) {
        try {
            kotlinx.coroutines.withContext(
                kotlinx.coroutines.Dispatchers.IO
            ) {
                if (hasValidSession()) {

                    val transactions =
                        repository.allTransactions.first()

                    if (
                        transactions.none {
                            it.receiptFileName == fileName
                        }
                    ) {
                        if (!receiptStorage.deleteReceipt(fileName)) {
                            Log.w(TAG, "Receipt cleanup incomplete")
                        }
                    }
                }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.w(TAG, "Receipt cleanup incomplete")
        }
    }

    // Refresh current month
    fun refreshMonth() {

        if (hasValidSession()) {

            _monthReference.value =
                System.currentTimeMillis()
        }
    }

    // Clear displayed error message
    fun clearError() {

        _errorMessage.value = null
    }

    // Execute database operations safely
    private fun executeDatabaseOperation(
        operationName: String,
        onSuccess: () -> Unit = {},
        operation: suspend () -> Unit
    ) {

        // Prevent operations outside the original session
        if (!hasValidSession()) {

            _errorMessage.value =
                "Your session has ended. Please sign in again."

            return
        }

        // Prevent duplicate submissions
        if (_isSaving.value) {
            return
        }

        _isSaving.value = true
        _errorMessage.value = null

        viewModelScope.launch {

            var operationSuccessful = false

            try {

                if (!hasValidSession()) {
                    return@launch
                }

                operation()

                operationSuccessful = true
                syncNow()

            } catch (exception: CancellationException) {

                throw exception

            } catch (exception: IllegalArgumentException) {

                Log.w(
                    TAG,
                    "$operationName validation failed"
                )

                if (hasValidSession()) {

                    _errorMessage.value =
                        "Invalid information. Please check your input."
                }

            } catch (exception: Exception) {

                Log.e(
                    TAG,
                    "$operationName failed"
                )

                if (hasValidSession()) {

                    _errorMessage.value =
                        "Unable to complete the operation. Please try again."
                }

            } finally {

                _isSaving.value = false
            }

            // Only update the UI for the active session
            if (operationSuccessful && hasValidSession()) {

                try {

                    onSuccess()

                } catch (exception: CancellationException) {

                    throw exception

                } catch (exception: Exception) {

                    Log.e(
                        TAG,
                        "Operation saved but UI callback failed"
                    )

                    _errorMessage.value =
                        "Data saved, but the screen could not update."
                }
            }
        }
    }

    // Check whether a transaction belongs
    // to the current month
    private fun isSameMonth(
        timestamp: Long,
        referenceTimestamp: Long
    ): Boolean {

        val current = Calendar.getInstance().apply {
            timeInMillis = referenceTimestamp
        }

        val transactionDate = Calendar.getInstance().apply {
            timeInMillis = timestamp
        }

        return current.get(Calendar.YEAR) ==
                transactionDate.get(Calendar.YEAR) &&
                current.get(Calendar.MONTH) ==
                transactionDate.get(Calendar.MONTH)
    }

    // Remove authentication listener
    override fun onCleared() {
        networkJob?.cancel()
        syncJob?.cancel()
        retryJob?.cancel()

        _sessionActive.value = false

        firebaseAuth.removeAuthStateListener(
            authStateListener
        )

        super.onCleared()
    }

    // Factory for creating an account-specific ViewModel
    class Factory(
        private val application: Application,
        private val userId: String
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(
            modelClass: Class<T>
        ): T {

            if (
                modelClass == PennyWiseViewModel::class.java
            ) {

                return PennyWiseViewModel(
                    application = application,
                    userId = userId
                ) as T
            }

            throw IllegalArgumentException(
                "Unknown ViewModel class."
            )
        }
    }
}

