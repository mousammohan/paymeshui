package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PayMeshDatabase
import com.example.data.model.BankAccountEntity
import com.example.data.model.ConfirmationMode
import com.example.data.model.ContactEntity
import com.example.data.model.DefaultNotifications
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationKind
import com.example.data.model.PendingPaymentDraft
import com.example.data.model.PreferredStartMode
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
    val notifications: List<NotificationItem> = DefaultNotifications,
    val unreadNotificationCount: Int = 2,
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
    val pendingDraft: PendingPaymentDraft = PendingPaymentDraft(),
    val activeOutcomeTransaction: TransactionEntity? = null,
    val selectedTransactionDetail: TransactionEntity? = null,
    val lastFailureReason: String = "Bank confirmation did not arrive in time.",
    val selectedHistoryDayIndex: Int? = null
)

class PayMeshViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: PayMeshRepository

    private val isRefreshing = MutableStateFlow(false)
    private val pendingDraft = MutableStateFlow(PendingPaymentDraft())
    private val activeOutcome = MutableStateFlow<TransactionEntity?>(null)
    private val detailTxn = MutableStateFlow<TransactionEntity?>(null)
    private val failureReason = MutableStateFlow("Bank confirmation did not arrive in time.")
    private val selectedDay = MutableStateFlow<Int?>(null)
    private val notifications = MutableStateFlow(DefaultNotifications)

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent = _toastEvent.asSharedFlow()

    val uiState: StateFlow<PayMeshUiState>

    init {
        val db = PayMeshDatabase.getInstance(application)
        val prefs = PayMeshPreferences(application)
        repository = PayMeshRepository(db.payMeshDao(), prefs)

        viewModelScope.launch { repository.ensureSeeded() }

        uiState = combine(
            repository.accountsFlow,
            repository.transactionsFlow,
            repository.contactsFlow,
            repository.settingsFlow,
            isRefreshing,
            pendingDraft,
            activeOutcome,
            detailTxn,
            failureReason,
            selectedDay,
            notifications
        ) { args: Array<Any?> ->
            @Suppress("UNCHECKED_CAST")
            val accounts = args[0] as List<BankAccountEntity>
            @Suppress("UNCHECKED_CAST")
            val transactions = args[1] as List<TransactionEntity>
            @Suppress("UNCHECKED_CAST")
            val contacts = args[2] as List<ContactEntity>
            val settings = args[3] as PayMeshSettings
            val refreshing = args[4] as Boolean
            val draft = args[5] as PendingPaymentDraft
            val outcome = args[6] as TransactionEntity?
            val detail = args[7] as TransactionEntity?
            val fReason = args[8] as String
            val dayIdx = args[9] as Int?
            @Suppress("UNCHECKED_CAST")
            val notifs = args[10] as List<NotificationItem>

            val activeAccount = accounts.firstOrNull { it.id == settings.selectedAccountId }
                ?: accounts.firstOrNull()

            val waiting = transactions.filter { it.status == TransactionStatus.WAITING }
            val paidOrReceived = transactions.filter {
                it.status == TransactionStatus.PAID || it.status == TransactionStatus.RECEIVED
            }
            val recentForHome = paidOrReceived.filter { !it.isCredit }.take(2)
            val weeklyTxns = transactions.filter { !it.isCredit && it.status == TransactionStatus.PAID }

            val liveDetail = detail?.let { d -> transactions.firstOrNull { it.id == d.id } ?: d }

            PayMeshUiState(
                isLoading = false,
                accounts = accounts,
                selectedAccount = activeAccount,
                transactions = transactions,
                contacts = contacts,
                notifications = notifs,
                unreadNotificationCount = notifs.count { it.isUnread },
                settings = settings,
                weeklySummary = buildWeeklySummary(weeklyTxns, waiting.size),
                waitingTransactions = waiting,
                recentPaidTransactions = recentForHome,
                isRefreshingBalance = refreshing,
                pendingDraft = draft,
                activeOutcomeTransaction = outcome,
                selectedTransactionDetail = liveDetail,
                lastFailureReason = fReason,
                selectedHistoryDayIndex = dayIdx
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PayMeshUiState()
        )
    }

    private fun buildWeeklySummary(
        paidOutTxns: List<TransactionEntity>,
        waitingCount: Int = 0
    ): WeeklySpendingSummary {
        val totals = MutableList(7) { 0L }
        paidOutTxns.forEach { txn ->
            val idx = txn.dayOfWeekIndex.coerceIn(0, 6)
            totals[idx] += txn.amountPaise
        }
        val maxVal = totals.maxOrNull()?.coerceAtLeast(1L) ?: 1L
        val peakIdx = totals.indexOfFirst { it == maxVal }.takeIf { it >= 0 } ?: 2

        val dotCounts = totals.mapIndexed { idx, value ->
            when {
                value == 0L -> listOf(3, 2, 1, 4, 2, 3, 1)[idx]
                else -> ((value.toFloat() / maxVal.toFloat()) * 4f).roundToInt() + 1
            }.coerceIn(1, 5)
        }
        return WeeklySpendingSummary(
            totalPaise = paidOutTxns.sumOf { it.amountPaise },
            txnCount = paidOutTxns.size + waitingCount,
            dayTotalsPaise = totals,
            dayDotCounts = if (paidOutTxns.isEmpty()) listOf(1, 1, 1, 1, 1, 1, 1) else dotCounts,
            peakDayIndex = peakIdx
        )
    }

    fun updateDraft(draft: PendingPaymentDraft) {
        pendingDraft.value = draft
    }

    fun openTransactionDetail(txn: TransactionEntity) {
        detailTxn.value = txn
    }

    fun selectAccount(accountId: Long) = viewModelScope.launch {
        repository.selectAccount(accountId)
        val chosen = uiState.value.accounts.firstOrNull { it.id == accountId }
        if (chosen != null) {
            _toastEvent.emit("Active bank: ${chosen.bankCode} •• ${chosen.lastFour} (${chosen.simLabel})")
        }
    }

    fun refreshBalance() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            delay(900)
            val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
            repository.markSynced("Confirmed by bank · $timeStr")
            isRefreshing.value = false
            _toastEvent.emit("Balance updated from your bank at $timeStr")
        }
    }

    fun finishPayingFlow(
        status: TransactionStatus,
        verificationSource: String,
        failMessage: String = "Bank confirmation did not arrive in time.",
        onRecorded: (TransactionEntity) -> Unit
    ) {
        val draft = uiState.value.pendingDraft
        val account = uiState.value.selectedAccount ?: return
        failureReason.value = failMessage

        viewModelScope.launch {
            val recorded = repository.recordPaymentOutcome(
                account = account,
                payeeName = draft.payeeName.ifEmpty { draft.payeePhone.ifEmpty { draft.payeeUpi } },
                payeeUpi = draft.payeeUpi.ifEmpty { "${draft.payeePhone.replace(" ", "")}@upi" },
                amountRupees = draft.amountRupees,
                note = draft.note,
                status = status,
                verificationSource = verificationSource,
                jioFirst = uiState.value.settings.jioCallRouteFirst
            )
            activeOutcome.value = recorded
            detailTxn.value = recorded

            val notif = NotificationItem(
                id = System.currentTimeMillis(),
                title = when (status) {
                    TransactionStatus.PAID -> "${recorded.counterpartyName} confirmed · ₹${draft.amountRupees}"
                    TransactionStatus.WAITING -> "Waiting · ₹${draft.amountRupees} to ${recorded.counterpartyName}"
                    else -> "Payment not completed · ₹${draft.amountRupees}"
                },
                body = when (status) {
                    TransactionStatus.PAID -> verificationSource
                    TransactionStatus.WAITING -> "Do not pay again. Checking bank confirmation."
                    else -> failMessage
                },
                timeLabel = "Just now",
                isUnread = true,
                kind = when (status) {
                    TransactionStatus.PAID -> NotificationKind.CONFIRMED
                    TransactionStatus.WAITING -> NotificationKind.WAITING
                    else -> NotificationKind.ROUTE
                }
            )
            notifications.value = listOf(notif) + notifications.value
            onRecorded(recorded)
        }
    }

    fun markWaitingConfirmed(txn: TransactionEntity, fromPastedSms: Boolean = false) = viewModelScope.launch {
        val source = if (fromPastedSms) {
            "Unverified (pasted bank SMS)"
        } else {
            "Confirmed by bank SMS"
        }
        val acc = uiState.value.accounts.firstOrNull { it.id == txn.accountId } ?: uiState.value.selectedAccount
        repository.updateTransactionOutcome(txn, acc, TransactionStatus.PAID, source)
        _toastEvent.emit(
            if (fromPastedSms) "Saved as paid · Unverified pasted SMS"
            else "${txn.counterpartyName} confirmed by bank"
        )
    }

    fun markWaitingFailed(txn: TransactionEntity) = viewModelScope.launch {
        val acc = uiState.value.accounts.firstOrNull { it.id == txn.accountId } ?: uiState.value.selectedAccount
        repository.updateTransactionOutcome(txn, acc, TransactionStatus.FAILED, "Bank did not confirm")
        _toastEvent.emit("Marked failed — check balance before retrying")
    }

    fun cancelWaitingTransaction(txn: TransactionEntity) = viewModelScope.launch {
        repository.cancelWaitingTransaction(txn.id)
        _toastEvent.emit("Removed waiting item")
    }

    fun markAllNotificationsRead() {
        notifications.value = notifications.value.map { it.copy(isUnread = false) }
    }

    fun addBankAccount(
        bankName: String,
        bankCode: String,
        lastFour: String,
        simLabel: String,
        balanceRupees: Long
    ) = viewModelScope.launch {
        repository.addBankAccount(bankName, bankCode, lastFour, simLabel, balanceRupees)
        _toastEvent.emit("Linked $bankName •• $lastFour on $simLabel")
    }

    fun selectOrCreateBankAndSim(
        bankName: String,
        bankCode: String,
        lastFour: String,
        simLabel: String
    ) = viewModelScope.launch {
        val existing = uiState.value.accounts.firstOrNull {
            it.bankCode.equals(bankCode, ignoreCase = true)
        }
        if (existing != null) {
            repository.selectAccount(existing.id)
            _toastEvent.emit("Selected ${existing.bankCode} •• ${existing.lastFour} · $simLabel")
        } else {
            repository.addBankAccount(bankName, bankCode, lastFour, simLabel, 24500L)
            _toastEvent.emit("Selected $bankCode •• $lastFour · $simLabel")
        }
    }

    fun selectHistoryDay(index: Int?) {
        selectedDay.value = if (selectedDay.value == index) null else index
    }

    fun setConfirmationMode(mode: ConfirmationMode) = viewModelScope.launch {
        repository.setConfirmationMode(mode)
        _toastEvent.emit("Confirmation mode: ${mode.title}")
    }

    fun setPreferredStartMode(mode: PreferredStartMode) = viewModelScope.launch {
        repository.setPreferredStartMode(mode)
    }

    fun setJioCallRouteFirst(enabled: Boolean) = viewModelScope.launch { repository.setJioCallRouteFirst(enabled) }
    fun setAutoFallbackEnabled(enabled: Boolean) = viewModelScope.launch { repository.setAutoFallbackEnabled(enabled) }
    fun setMaskBalance(enabled: Boolean) = viewModelScope.launch { repository.setMaskBalance(enabled) }
    fun setRequireAppLock(enabled: Boolean) = viewModelScope.launch { repository.setRequireAppLock(enabled) }
    fun setPaymentAlerts(enabled: Boolean) = viewModelScope.launch { repository.setPaymentAlerts(enabled) }
    fun setWeakSignalAlerts(enabled: Boolean) = viewModelScope.launch { repository.setWeakSignalAlerts(enabled) }
    fun setLanguage(lang: String) = viewModelScope.launch {
        repository.setLanguage(lang)
        _toastEvent.emit("Language set to $lang")
    }
    fun setOfflineLimit(rupees: Long) = viewModelScope.launch { repository.setOfflineLimit(rupees) }

    fun completeOnboarding(userName: String, selectedAccountId: Long?) = viewModelScope.launch {
        repository.completeOnboarding(userName, selectedAccountId)
    }

    fun replayOnboarding() = viewModelScope.launch {
        repository.setOnboardingCompleted(false)
    }

    fun resetDemoData() = viewModelScope.launch {
        repository.resetDemoData()
        notifications.value = DefaultNotifications
        _toastEvent.emit("Demo data restored")
    }
}
