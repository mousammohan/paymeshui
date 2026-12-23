package com.example.data.repository

import com.example.data.local.PayMeshDao
import com.example.data.local.PayMeshSeedData
import com.example.data.model.BankAccountEntity
import com.example.data.model.ContactEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.computeInitials
import com.example.data.preferences.PayMeshPreferences
import com.example.data.preferences.PayMeshSettings
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import kotlin.random.Random

class PayMeshRepository(
    private val dao: PayMeshDao,
    private val prefs: PayMeshPreferences
) {
    val accountsFlow: Flow<List<BankAccountEntity>> = dao.observeBankAccounts()
    val transactionsFlow: Flow<List<TransactionEntity>> = dao.observeTransactions()
    val contactsFlow: Flow<List<ContactEntity>> = dao.observeContacts()
    val settingsFlow: Flow<PayMeshSettings> = prefs.settingsFlow

    suspend fun ensureSeeded() {
        val existing = dao.getBankAccountsOnce()
        if (existing.isEmpty()) {
            seedFreshData()
        }
    }

    suspend fun resetDemoData() {
        dao.clearTransactions()
        dao.clearContacts()
        dao.clearAccounts()
        seedFreshData()
    }

    private suspend fun seedFreshData() {
        val seedAccounts = PayMeshSeedData.initialAccounts()
        val primaryId = dao.insertBankAccount(seedAccounts.first())
        if (seedAccounts.size > 1) {
            dao.insertBankAccounts(seedAccounts.drop(1))
        }
        dao.insertContacts(PayMeshSeedData.initialContacts())
        dao.insertTransactions(PayMeshSeedData.initialTransactions(primaryId))
        prefs.setSelectedAccountId(primaryId)
        prefs.setLastSyncedLabel("Synced via *99# just now")
    }

    suspend fun selectAccount(accountId: Long) {
        prefs.setSelectedAccountId(accountId)
    }

    suspend fun addBankAccount(
        bankName: String,
        bankCode: String,
        lastFour: String,
        simLabel: String,
        balanceRupees: Long
    ): Long {
        val id = dao.insertBankAccount(
            BankAccountEntity(
                bankName = bankName,
                bankCode = bankCode,
                lastFour = lastFour,
                simLabel = simLabel,
                upiId = "arjun.k@${bankCode.lowercase()}bank",
                balancePaise = balanceRupees * 100L,
                isPrimary = false
            )
        )
        prefs.setSelectedAccountId(id)
        return id
    }

    suspend fun submitPayment(
        account: BankAccountEntity,
        payeeName: String,
        payeeUpi: String,
        amountRupees: Long,
        note: String,
        queueOffline: Boolean,
        preferredChannel: String
    ): TransactionEntity {
        val amountPaise = amountRupees * 100L
        val status = if (queueOffline) TransactionStatus.WAITING else TransactionStatus.PAID
        val channelLabel = if (queueOffline) {
            "Queued · SMS Fallback"
        } else {
            "$preferredChannel · ${account.simLabel}"
        }
        val utr = if (queueOffline) {
            "PMQ${Random.nextInt(10000000, 99999999)}"
        } else {
            "435${Random.nextInt(100000000, 999999999)}"
        }
        val cal = Calendar.getInstance()
        val dayIdx = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7) // Mon=0..Sun=6

        val txn = TransactionEntity(
            counterpartyName = payeeName.trim().ifEmpty { payeeUpi.substringBefore("@") },
            counterpartyUpi = payeeUpi.trim(),
            initials = computeInitials(payeeName.ifEmpty { payeeUpi }),
            amountPaise = amountPaise,
            isCredit = false,
            status = status,
            dateBucket = "Today",
            dayOfWeekIndex = dayIdx,
            timestampMillis = System.currentTimeMillis(),
            utrRef = utr,
            channelLabel = channelLabel,
            accountId = account.id,
            note = note.trim()
        )
        val insertedId = dao.insertTransaction(txn)

        if (!queueOffline) {
            val newBalance = (account.balancePaise - amountPaise).coerceAtLeast(0L)
            dao.updateAccountBalance(account.id, newBalance)
        }
        return txn.copy(id = insertedId)
    }

    suspend fun dispatchWaitingTransaction(
        txn: TransactionEntity,
        account: BankAccountEntity?,
        preferredChannel: String
    ) {
        val sim = account?.simLabel ?: "SIM 1"
        dao.updateTransactionStatus(txn.id, TransactionStatus.PAID, "$preferredChannel · $sim")
        if (account != null) {
            val newBalance = (account.balancePaise - txn.amountPaise).coerceAtLeast(0L)
            dao.updateAccountBalance(account.id, newBalance)
        }
    }

    suspend fun cancelWaitingTransaction(txnId: Long) {
        dao.deleteTransactionById(txnId)
    }

    suspend fun markSynced(label: String) {
        prefs.setLastSyncedLabel(label)
    }

    suspend fun updateChannel(channel: String) = prefs.setPreferredChannel(channel)
    suspend fun updateSmsFallback(enabled: Boolean) = prefs.setSmsFallback(enabled)
    suspend fun updateMaskBalance(enabled: Boolean) = prefs.setMaskBalance(enabled)
    suspend fun updateRequireBiometric(enabled: Boolean) = prefs.setRequireBiometric(enabled)
    suspend fun updateAutoRetry(enabled: Boolean) = prefs.setAutoRetryQueue(enabled)
    suspend fun updateOfflineLimit(rupees: Long) = prefs.setOfflineLimit(rupees)
}
