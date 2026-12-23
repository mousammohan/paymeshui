package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

enum class TransactionStatus(val label: String) {
    PAID("Paid"),
    WAITING("Waiting"),
    RECEIVED("Received"),
    FAILED("Failed")
}

enum class ConfirmationMode(val title: String, val shortLabel: String, val description: String) {
    SMS_AUTO_CONFIRM(
        title = "SMS auto-confirm",
        shortLabel = "Auto SMS",
        description = "Confirm automatically when your bank SMS or call arrives."
    ),
    NO_SMS_SHARE_PASTE(
        title = "No-SMS share / paste",
        shortLabel = "Share / Paste",
        description = "Manually share or paste bank messages (shown as unverified)."
    )
}

enum class PreferredStartMode(val label: String, val subtitle: String) {
    SCAN_AND_PAY("Scan and pay", "Open QR camera faster for shop payments"),
    PAY_CONTACT("Pay a contact", "Jump straight to mobile number or contacts")
}

enum class PaySource {
    QR, PHONE, CONTACT
}

@Entity(tableName = "bank_accounts")
data class BankAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bankName: String,
    val bankCode: String,
    val lastFour: String,
    val simLabel: String,
    val upiId: String,
    val balancePaise: Long,
    val isPrimary: Boolean = false
) {
    val shortChipLabel: String
        get() = "$bankCode •• $lastFour · $simLabel"
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val counterpartyName: String,
    val counterpartyUpi: String,
    val initials: String,
    val amountPaise: Long,
    val isCredit: Boolean = false,
    val status: TransactionStatus = TransactionStatus.PAID,
    val dateBucket: String,
    val dayOfWeekIndex: Int, // 0 = Mon .. 6 = Sun
    val timestampMillis: Long,
    val utrRef: String,
    val channelLabel: String,
    val accountId: Long,
    val note: String = "",
    val verificationSource: String = "Bank confirmation call / SMS"
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val initials: String,
    val phone: String,
    val upiId: String,
    val isFavorite: Boolean = false
)

data class MerchantQrPreset(
    val name: String,
    val upiId: String,
    val initials: String,
    val defaultAmountRupees: Long,
    val category: String
)

data class NotificationItem(
    val id: Long,
    val title: String,
    val body: String,
    val timeLabel: String,
    val isUnread: Boolean,
    val kind: NotificationKind
)

enum class NotificationKind {
    CONFIRMED, WAITING, ROUTE, SECURITY
}

data class BankOption(
    val name: String,
    val code: String,
    val suffixSample: String
)

data class PendingPaymentDraft(
    val payeeName: String = "",
    val payeePhone: String = "",
    val payeeUpi: String = "",
    val amountRupees: Long = 0L,
    val note: String = "",
    val source: PaySource = PaySource.PHONE,
    val isFailureRetry: Boolean = false
)

data class WeeklySpendingSummary(
    val totalPaise: Long,
    val txnCount: Int,
    val dayTotalsPaise: List<Long>,
    val dayDotCounts: List<Int>,
    val peakDayIndex: Int,
    val dayLabels: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
)

fun formatInr(paise: Long): String {
    val whole = paise / 100
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(whole)}"
}

fun formatInrSplit(paise: Long): Pair<String, String> {
    val whole = paise / 100
    val dec = kotlin.math.abs(paise % 100)
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(whole)}" to ".${dec.toString().padStart(2, '0')}"
}

fun formatSignedInr(paise: Long, isCredit: Boolean): String {
    val formatted = formatInr(paise)
    return if (isCredit) "+$formatted" else "-$formatted"
}

fun computeInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "PM"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

val DefaultMerchantQrPresets = listOf(
    MerchantQrPreset("Blue Tokai Coffee", "bluetokai@hdfcbank", "BT", 240, "Café"),
    MerchantQrPreset("Fresh Mart Express", "freshmart@icici", "FM", 480, "Groceries"),
    MerchantQrPreset("Delhi Metro Rail", "dmrc.pay@sbi", "DM", 150, "Transit"),
    MerchantQrPreset("Chai Point", "chaipoint@okaxis", "CP", 110, "Snacks")
)

val SupportedIndianBanks = listOf(
    BankOption("HDFC Bank", "HDFC", "4821"),
    BankOption("ICICI Bank", "ICICI", "9042"),
    BankOption("State Bank of India", "SBI", "1173"),
    BankOption("Axis Bank", "AXIS", "7734"),
    BankOption("Kotak Mahindra", "KOTAK", "3209"),
    BankOption("Punjab National Bank", "PNB", "5518"),
    BankOption("Bank of Baroda", "BOB", "6104"),
    BankOption("Canara Bank", "CAN", "2095"),
    BankOption("IndusInd Bank", "INDUS", "8841"),
    BankOption("Union Bank of India", "UBI", "4410"),
    BankOption("IDFC FIRST Bank", "IDFC", "7392"),
    BankOption("Federal Bank", "FED", "1836")
)

val DefaultNotifications = listOf(
    NotificationItem(
        id = 1,
        title = "Aarav Mehta confirmed · ₹500",
        body = "Confirmed by your bank SMS. No action needed.",
        timeLabel = "2h ago",
        isUnread = true,
        kind = NotificationKind.CONFIRMED
    ),
    NotificationItem(
        id = 2,
        title = "1 payment waiting · ₹350",
        body = "Ananya Sharma transfer is waiting for bank confirmation. Do not pay again.",
        timeLabel = "40m ago",
        isUnread = true,
        kind = NotificationKind.WAITING
    ),
    NotificationItem(
        id = 3,
        title = "Jio call route ready",
        body = "SIM 1 is set as your primary mobile signal route with automatic fallback.",
        timeLabel = "Today",
        isUnread = false,
        kind = NotificationKind.ROUTE
    ),
    NotificationItem(
        id = 4,
        title = "Blue Tokai Coffee confirmed · ₹240",
        body = "Verified via bank call confirmation.",
        timeLabel = "Yesterday",
        isUnread = false,
        kind = NotificationKind.CONFIRMED
    ),
    NotificationItem(
        id = 5,
        title = "PIN stays with your bank",
        body = "PayMesh never asks for, sees, or stores your UPI PIN.",
        timeLabel = "Earlier",
        isUnread = false,
        kind = NotificationKind.SECURITY
    )
)
