package com.nookaraju.pennywise.data.sync

import androidx.room.withTransaction
import com.google.firebase.auth.FirebaseAuth
import com.nookaraju.pennywise.data.cloud.FirestoreRepository
import com.nookaraju.pennywise.data.local.PennyWiseDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

enum class SyncStatus {
    IDLE,
    SYNCING,
    SYNCED,
    PENDING,
    OFFLINE,
    ERROR
}

class SyncCoordinator(
    private val database: PennyWiseDatabase,
    private val userId: String,
    private val cloudRepository: FirestoreRepository,
    private val isSyncEnabled: () -> Boolean
) {

    private val syncDao = database.syncDao()
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val syncMutex = Mutex()

    private val _status = MutableStateFlow(SyncStatus.IDLE)
    val status = _status.asStateFlow()

    private val _lastSyncedAt = MutableStateFlow<Long?>(null)
    val lastSyncedAt = _lastSyncedAt.asStateFlow()

    fun markOffline() {
        _status.value = SyncStatus.OFFLINE
    }

    private fun ensureActiveSession() {
        check(firebaseAuth.currentUser?.uid == userId) {
            "An authenticated session is required."
        }

        check(isSyncEnabled()) {
            "Cloud synchronisation is disabled."
        }
    }

    suspend fun synchronise(): Boolean =
        syncMutex.withLock {

            if (
                !isSyncEnabled() ||
                firebaseAuth.currentUser?.uid != userId
            ) {
                _status.value = SyncStatus.IDLE
                return@withLock false
            }

            _status.value = SyncStatus.SYNCING

            try {

                val completed = withTimeoutOrNull(30000L) {

                    ensureActiveSession()

                    uploadPendingTransactions()
                    uploadPendingBudget()
                    processPendingDeletions()
                    downloadCloudTransactions()
                    downloadCloudBudget()

                    ensureActiveSession()

                    true
                } ?: false

                if (!completed) {
                    _status.value = SyncStatus.PENDING
                    return@withLock false
                }

                val hasPendingChanges =
                    syncDao.getPendingTransactions().isNotEmpty() ||
                    syncDao.getPendingBudget() != null ||
                    syncDao.getPendingDeletions().isNotEmpty()

                if (hasPendingChanges) {

                    _status.value = SyncStatus.PENDING

                } else {

                    _lastSyncedAt.value =
                        System.currentTimeMillis()

                    _status.value = SyncStatus.SYNCED
                }

                !hasPendingChanges

            } catch (exception: CancellationException) {

                _status.value = SyncStatus.PENDING
                throw exception

            } catch (exception: Exception) {

                _status.value = SyncStatus.ERROR
                false
            }
        }

    private suspend fun uploadPendingTransactions() {

        val pendingTransactions =
            syncDao.getPendingTransactions()

        for (transaction in pendingTransactions) {

            ensureActiveSession()

            if (
                syncDao.hasPendingDeletion(
                    transaction.cloudId
                )
            ) {
                continue
            }

            cloudRepository.saveTransaction(
                cloudId = transaction.cloudId,
                transaction = transaction
            )

            ensureActiveSession()

            syncDao.updateTransactionSyncState(
                cloudId = transaction.cloudId,
                syncState = "SYNCED",
                expectedUpdatedAt = transaction.updatedAt
            )
        }
    }

    private suspend fun uploadPendingBudget() {

        ensureActiveSession()

        val budget =
            syncDao.getPendingBudget() ?: return

        cloudRepository.saveBudget(budget)

        ensureActiveSession()

        syncDao.updateBudgetSyncState(
            syncState = "SYNCED",
            expectedUpdatedAt = budget.updatedAt
        )
    }

    private suspend fun processPendingDeletions() {

        val pendingDeletions =
            syncDao.getPendingDeletions()

        for (deletion in pendingDeletions) {

            ensureActiveSession()

            cloudRepository.deleteTransaction(
                deletion.cloudId
            )

            ensureActiveSession()

            syncDao.removePendingDeletion(
                cloudId = deletion.cloudId,
                expectedDeletedAt = deletion.deletedAt
            )
        }
    }

    private suspend fun downloadCloudTransactions() {

        ensureActiveSession()

        val cloudTransactions =
            cloudRepository.getTransactions()

        ensureActiveSession()

        database.withTransaction {

            for (cloudRecord in cloudTransactions) {

                ensureActiveSession()

                if (
                    syncDao.hasPendingDeletion(
                        cloudRecord.cloudId
                    )
                ) {
                    continue
                }

                val existingTransaction =
                    syncDao.getTransactionByCloudId(
                        cloudRecord.cloudId
                    )

                if (existingTransaction == null) {

                    transactionDao.insertTransaction(
                        cloudRecord.transaction.copy(
                            id = 0L,
                            cloudId = cloudRecord.cloudId,
                            syncState = "SYNCED",
                            updatedAt = System.currentTimeMillis()
                        )
                    )

                } else if (
                    existingTransaction.syncState == "SYNCED"
                ) {

                    transactionDao.updateTransaction(
                        existingTransaction.copy(
                            type = cloudRecord.transaction.type,
                            amountInPence =
                                cloudRecord.transaction.amountInPence,
                            description =
                                cloudRecord.transaction.description,
                            category =
                                cloudRecord.transaction.category,
                            notes =
                                cloudRecord.transaction.notes,
                            date =
                                cloudRecord.transaction.date
                        )
                    )
                }
            }
        }
    }

    private suspend fun downloadCloudBudget() {

        ensureActiveSession()

        val cloudBudget =
            cloudRepository.getBudget() ?: return

        ensureActiveSession()

        database.withTransaction {

            ensureActiveSession()

            val localBudget =
                budgetDao.getCurrentBudget()

            if (
                localBudget == null ||
                (
                    localBudget.syncState == "SYNCED" &&
                    cloudBudget.updatedAt > localBudget.updatedAt
                )
            ) {

                budgetDao.saveBudget(
                    cloudBudget.copy(
                        syncState = "SYNCED"
                    )
                )
            }
        }
    }
}
