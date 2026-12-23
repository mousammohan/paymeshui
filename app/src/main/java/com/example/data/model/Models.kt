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
    val note: String = ""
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
