package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PayMeshDatabase
import com.example.data.model.BankAccountEntity
import com.example.data.model.ContactEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.WeeklySpendingSummary
import com.example.data.preferences.PayMeshPreferences
import com.example.data.preferences.PayMeshSettings
import com.example.data.repository.PayMeshRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class PayMeshUiState(
    val isLoading: Boolean = true,
    val accounts: List<BankAccountEntity> = emptyList(),
    val selectedAccount: BankAccountEntity? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val contacts: List<ContactEntity> = emptyList(),
    val settings: PayMeshSettings = PayMeshSettings(),
    val weeklySummary: WeeklySpendingSummary = WeeklySpendingSummary(
        totalPaise = 0L,
        txnCount = 0,
        dayTotalsPaise = List(7) { 0L },
        dayDotCounts = listOf(3, 3, 1, 5, 2, 3, 1),
        peakDayIndex = 3
    ),
    val waitingTransactions: List<TransactionEntity> = emptyList(),
    val recentPaidTransactions: List<TransactionEntity> = emptyList(),
    val isRefreshingBalance: Boolean = false,
    val lastReceiptTransaction: TransactionEntity? = null,
    val selectedHistoryDayIndex: Int? = null,
    val snackbarMessage: String? = null
)

class PayMeshViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PayMeshRepository

    private val isRefreshing = MutableStateFlow(false)
    private val lastReceipt = MutableStateFlow<TransactionEntity?>(null)
    private val selectedDay = MutableStateFlow<Int?>(null)
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent = _toastEvent.asSharedFlow()

    val uiState: StateFlow<PayMeshUiState>

    init {
        val db = PayMeshDatabase.getInstance(application)
        val prefs = PayMeshPreferences(application)
        repository = PayMeshRepository(db.payMeshDao(), prefs)

        viewModelScope.launch {
            repository.ensureSeeded()
        }

        uiState = combine(
            repository.accountsFlow,
            repository.transactionsFlow,
            repository.contactsFlow,
            repository.settingsFlow,
            isRefreshing,
            lastReceipt,
            selectedDay
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val accounts = args[0] as List<BankAccountEntity>
            @Suppress("UNCHECKED_CAST")
            val transactions = args[1] as List<TransactionEntity>
            @Suppress("UNCHECKED_CAST")
            val contacts = args[2] as List<ContactEntity>
            val settings = args[3] as PayMeshSettings
            val refreshing = args[4] as Boolean
            val receipt = args[5] as TransactionEntity?
            val dayIdx = args[6] as Int?

            val activeAccount = accounts.firstOrNull { it.id == settings.selectedAccountId }
                ?: accounts.firstOrNull()

            val waiting = transactions.filter { it.status == TransactionStatus.WAITING }
            val paidOrReceived = transactions.filter {
                it.status == TransactionStatus.PAID || it.status == TransactionStatus.RECEIVED
            }
            val recentForHome = paidOrReceived.filter { !it.isCredit }.take(2)
            val weeklyTxns = transactions.filter { !it.isCredit && it.status == TransactionStatus.PAID }
            val weeklySummary = buildWeeklySummary(weeklyTxns)

            PayMeshUiState(
                isLoading = false,
                accounts = accounts,
                selectedAccount = activeAccount,
                transactions = transactions,
                contacts = contacts,
                settings = settings,
                weeklySummary = weeklySummary,
                waitingTransactions = waiting,
                recentPaidTransactions = recentForHome,
                isRefreshingBalance = refreshing,
                lastReceiptTransaction = receipt,
                selectedHistoryDayIndex = dayIdx
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PayMeshUiState()
        )
    }

    private fun buildWeeklySummary(paidOutTxns: List<TransactionEntity>): WeeklySpendingSummary {
        val totals = MutableList(7) { 0L }
        paidOutTxns.forEach { txn ->
            val idx = txn.dayOfWeekIndex.coerceIn(0, 6)
            totals[idx] += txn.amountPaise
        }
        val maxVal = totals.maxOrNull()?.coerceAtLeast(1L) ?: 1L
        val peakIdx = totals.indexOfFirst { it == maxVal }.takeIf { it >= 0 } ?: 3

        // Visual baseline matches PayMesh dot-matrix rhythm while scaling with real spending
        val dotCounts = totals.mapIndexed { idx, value ->
            when {
                value == 0L -> if (idx == 0 || idx == 1 || idx == 5) 2 else 1
                else -> ((value.toFloat() / maxVal.toFloat()) * 4f).roundToInt() + 1
            }.coerceIn(1, 5)
        }
        return WeeklySpendingSummary(
            totalPaise = paidOutTxns.sumOf { it.amountPaise },
            txnCount = paidOutTxns.size,
            dayTotalsPaise = totals,
            dayDotCounts = if (paidOutTxns.isEmpty()) listOf(1, 1, 1, 1, 1, 1, 1) else dotCounts,
            peakDayIndex = peakIdx
        )
    }

    fun selectAccount(accountId: Long) {
        viewModelScope.launch {
            repository.selectAccount(accountId)
            val chosen = uiState.value.accounts.firstOrNull { it.id == accountId }
            if (chosen != null) {
                _toastEvent.emit("Switched to ${chosen.bankCode} •• ${chosen.lastFour} (${chosen.simLabel})")
            }
        }
    }

    fun refreshBalance() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            delay(850)
            val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            val channel = uiState.value.settings.preferredChannel
            repository.markSynced("Checked via $channel · $timeStr")
            isRefreshing.value = false
            _toastEvent.emit("Balance verified via $channel at $timeStr")
        }
    }

    fun submitPayment(
        payeeName: String,
        payeeUpi: String,
        amountRupees: Long,
        note: String,
        queueOffline: Boolean,
        onComplete: (TransactionEntity) -> Unit
    ) {
        val activeAccount = uiState.value.selectedAccount ?: return
        viewModelScope.launch {
            val txn = repository.submitPayment(
                account = activeAccount,
                payeeName = payeeName,
                payeeUpi = payeeUpi,
                amountRupees = amountRupees,
                note = note,
                queueOffline = queueOffline,
                preferredChannel = uiState.value.settings.preferredChannel
            )
            lastReceipt.value = txn
            onComplete(txn)
        }
    }

    fun retryWaitingTransaction(txn: TransactionEntity) {
        viewModelScope.launch {
            val targetAccount = uiState.value.accounts.firstOrNull { it.id == txn.accountId }
                ?: uiState.value.selectedAccount
            repository.dispatchWaitingTransaction(
                txn = txn,
                account = targetAccount,
                preferredChannel = uiState.value.settings.preferredChannel
            )
            _toastEvent.emit("${txn.counterpartyName} payment confirmed via ${uiState.value.settings.preferredChannel}")
        }
    }

    fun cancelWaitingTransaction(txn: TransactionEntity) {
        viewModelScope.launch {
            repository.cancelWaitingTransaction(txn.id)
            _toastEvent.emit("Removed queued payment to ${txn.counterpartyName}")
        }
    }

    fun addBankAccount(
        bankName: String,
        bankCode: String,
        lastFour: String,
        simLabel: String,
        balanceRupees: Long
    ) {
        viewModelScope.launch {
            repository.addBankAccount(bankName, bankCode, lastFour, simLabel, balanceRupees)
            _toastEvent.emit("Linked $bankName •• $lastFour on $simLabel")
        }
    }

    fun selectHistoryDay(index: Int?) {
        selectedDay.value = if (selectedDay.value == index) null else index
    }

    fun setPreferredChannel(channel: String) = viewModelScope.launch {
        repository.updateChannel(channel)
        _toastEvent.emit("Primary channel set to $channel")
    }

    fun setSmsFallback(enabled: Boolean) = viewModelScope.launch { repository.updateSmsFallback(enabled) }
    fun setMaskBalance(enabled: Boolean) = viewModelScope.launch { repository.updateMaskBalance(enabled) }
    fun setRequireBiometric(enabled: Boolean) = viewModelScope.launch { repository.updateRequireBiometric(enabled) }
    fun setAutoRetry(enabled: Boolean) = viewModelScope.launch { repository.updateAutoRetry(enabled) }
    fun setOfflineLimit(rupees: Long) = viewModelScope.launch { repository.updateOfflineLimit(rupees) }

    fun resetDemoData() = viewModelScope.launch {
        repository.resetDemoData()
        _toastEvent.emit("Demo balance & transactions restored")
    }
}
