package com.example.data.repository

import com.example.data.local.PayMeshDao
import com.example.data.local.PayMeshSeedData
import com.example.data.model.BankAccountEntity
import com.example.data.model.ConfirmationMode
import com.example.data.model.ContactEntity
import com.example.data.model.PreferredStartMode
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
        if (dao.getBankAccountsOnce().isEmpty()) seedFreshData()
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
        prefs.setLastSyncedLabel("Confirmed by bank just now")
    }

    suspend fun selectAccount(accountId: Long) = prefs.setSelectedAccountId(accountId)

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

    suspend fun recordPaymentOutcome(
        account: BankAccountEntity,
        payeeName: String,
        payeeUpi: String,
        amountRupees: Long,
        note: String,
        status: TransactionStatus,
        verificationSource: String,
        jioFirst: Boolean
    ): TransactionEntity {
        val amountPaise = amountRupees * 100L
        val routePrefix = if (jioFirst && account.simLabel.contains("1")) "Bank call · Jio" else "Auto bank route"
        val channelLabel = when (status) {
            TransactionStatus.WAITING -> "Weak signal · ${account.simLabel}"
            TransactionStatus.FAILED -> "Call interrupted · ${account.simLabel}"
            else -> "$routePrefix · ${account.simLabel}"
        }
        val utr = if (status == TransactionStatus.WAITING) {
            "PMQ${Random.nextInt(10000000, 99999999)}"
        } else {
            "435${Random.nextInt(100000000, 999999999)}"
        }
        val cal = Calendar.getInstance()
        val dayIdx = ((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7)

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
            note = note.trim(),
            verificationSource = verificationSource
        )
        val insertedId = dao.insertTransaction(txn)

        if (status == TransactionStatus.PAID) {
            val newBalance = (account.balancePaise - amountPaise).coerceAtLeast(0L)
            dao.updateAccountBalance(account.id, newBalance)
        }
        return txn.copy(id = insertedId)
    }

    suspend fun updateTransactionOutcome(
        txn: TransactionEntity,
        account: BankAccountEntity?,
        newStatus: TransactionStatus,
        verificationSource: String
    ) {
        val sim = account?.simLabel ?: "SIM 1"
        val channel = when (newStatus) {
            TransactionStatus.PAID -> "Bank call · $sim"
            TransactionStatus.FAILED -> "Not confirmed · $sim"
            else -> "Pending · $sim"
        }
        dao.updateTransactionStatus(txn.id, newStatus, channel, verificationSource)
        if (newStatus == TransactionStatus.PAID && txn.status != TransactionStatus.PAID && account != null) {
            val newBalance = (account.balancePaise - txn.amountPaise).coerceAtLeast(0L)
            dao.updateAccountBalance(account.id, newBalance)
        }
    }

    suspend fun cancelWaitingTransaction(txnId: Long) = dao.deleteTransactionById(txnId)
    suspend fun markSynced(label: String) = prefs.setLastSyncedLabel(label)
    suspend fun setConfirmationMode(mode: ConfirmationMode) = prefs.setConfirmationMode(mode)
    suspend fun setPreferredStartMode(mode: PreferredStartMode) = prefs.setPreferredStartMode(mode)
    suspend fun setJioCallRouteFirst(enabled: Boolean) = prefs.setJioCallRouteFirst(enabled)
    suspend fun setAutoFallbackEnabled(enabled: Boolean) = prefs.setAutoFallbackEnabled(enabled)
    suspend fun setMaskBalance(enabled: Boolean) = prefs.setMaskBalance(enabled)
    suspend fun setRequireAppLock(enabled: Boolean) = prefs.setRequireAppLock(enabled)
    suspend fun setPaymentAlerts(enabled: Boolean) = prefs.setPaymentAlerts(enabled)
    suspend fun setWeakSignalAlerts(enabled: Boolean) = prefs.setWeakSignalAlerts(enabled)
    suspend fun setLanguage(lang: String) = prefs.setLanguage(lang)
    suspend fun setOfflineLimit(rupees: Long) = prefs.setOfflineLimit(rupees)
    suspend fun completeOnboarding(userName: String, selectedAccountId: Long?) {
        if (userName.isNotBlank()) prefs.setUserName(userName.trim())
        if (selectedAccountId != null) prefs.setSelectedAccountId(selectedAccountId)
        prefs.setOnboardingCompleted(true)
    }
    suspend fun setOnboardingCompleted(done: Boolean) = prefs.setOnboardingCompleted(done)
}
