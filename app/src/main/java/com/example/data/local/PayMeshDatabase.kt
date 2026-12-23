package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.BankAccountEntity
import com.example.data.model.ContactEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus

class PayMeshConverters {
    @TypeConverter
    fun fromStatus(status: TransactionStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): TransactionStatus =
        runCatching { TransactionStatus.valueOf(value) }.getOrDefault(TransactionStatus.PAID)
}

@Database(
    entities = [
        BankAccountEntity::class,
        TransactionEntity::class,
        ContactEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(PayMeshConverters::class)
abstract class PayMeshDatabase : RoomDatabase() {
    abstract fun payMeshDao(): PayMeshDao

    companion object {
        @Volatile
        private var INSTANCE: PayMeshDatabase? = null

        fun getInstance(context: Context): PayMeshDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PayMeshDatabase::class.java,
                    "paymesh_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object PayMeshSeedData {
    fun initialAccounts(): List<BankAccountEntity> = listOf(
        BankAccountEntity(
            bankName = "HDFC Bank",
            bankCode = "HDFC",
            lastFour = "4821",
            simLabel = "SIM 1",
            upiId = "arjun.k@hdfcbank",
            balancePaise = 4285000L, // ₹42,850.00
            isPrimary = true
        ),
        BankAccountEntity(
            bankName = "ICICI Bank",
            bankCode = "ICICI",
            lastFour = "9042",
            simLabel = "SIM 2",
            upiId = "arjun.k@icici",
            balancePaise = 1842050L, // ₹18,420.50
            isPrimary = false
        ),
        BankAccountEntity(
            bankName = "SBI",
            bankCode = "SBI",
            lastFour = "1173",
            simLabel = "SIM 1",
            upiId = "arjun.k@oksbi",
            balancePaise = 934000L, // ₹9,340.00
            isPrimary = false
        )
    )

    fun initialContacts(): List<ContactEntity> = listOf(
        ContactEntity(name = "Aarav Mehta", initials = "AM", phone = "98201 44219", upiId = "aarav.mehta@okhdfc", isFavorite = true),
        ContactEntity(name = "Ananya Sharma", initials = "AS", phone = "98112 78034", upiId = "ananya.s@ybl", isFavorite = true),
        ContactEntity(name = "Rohan Kapoor", initials = "RK", phone = "99004 51287", upiId = "rohan.k@icici", isFavorite = true),
        ContactEntity(name = "Blue Tokai Coffee", initials = "BT", phone = "Merchant QR", upiId = "bluetokai@hdfcbank", isFavorite = false),
        ContactEntity(name = "Priya Nair", initials = "PN", phone = "97654 21809", upiId = "priyanair@oksbi", isFavorite = false),
        ContactEntity(name = "Vikram Desai", initials = "VD", phone = "98450 66102", upiId = "vikram.d@okaxis", isFavorite = false)
    )

    fun initialTransactions(primaryAccountId: Long): List<TransactionEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 24 * hour
        return listOf(
            // Most recent Paid #1 (matches Home screenshot exactly)
            TransactionEntity(
                counterpartyName = "Aarav Mehta",
                counterpartyUpi = "aarav.mehta@okhdfc",
                initials = "AM",
                amountPaise = 50000L, // ₹500
                isCredit = false,
                status = TransactionStatus.PAID,
                dateBucket = "Today",
                dayOfWeekIndex = 3, // Thursday (peak orange bar)
                timestampMillis = now - 2 * hour,
                utrRef = "435812904411",
                channelLabel = "*99# USSD · SIM 1",
                accountId = primaryAccountId,
                note = "Lunch split"
            ),
            // Most recent Paid #2 (matches Home screenshot exactly)
            TransactionEntity(
                counterpartyName = "Blue Tokai Coffee",
                counterpartyUpi = "bluetokai@hdfcbank",
                initials = "BT",
                amountPaise = 24000L, // ₹240
                isCredit = false,
                status = TransactionStatus.PAID,
                dateBucket = "Yesterday",
                dayOfWeekIndex = 5, // Saturday
                timestampMillis = now - 1 * day - 3 * hour,
                utrRef = "435788231109",
                channelLabel = "*99# USSD · SIM 1",
                accountId = primaryAccountId,
                note = "Cold brew"
            ),
            // 1 Waiting offline queued payment (matches "1 Waiting" card)
            TransactionEntity(
                counterpartyName = "Ananya Sharma",
                counterpartyUpi = "ananya.s@ybl",
                initials = "AS",
                amountPaise = 35000L, // ₹350
                isCredit = false,
                status = TransactionStatus.WAITING,
                dateBucket = "Today",
                dayOfWeekIndex = 4, // Friday
                timestampMillis = now - 40 * 60_000L,
                utrRef = "PMQ99018442",
                channelLabel = "Queued · SMS Fallback",
                accountId = primaryAccountId,
                note = "Cab fare (waiting for signal)"
            ),
            // 3 more Paid txns this week so Total = 500 + 240 + 200 + 180 + 120 = ₹1,240 across 5 TXNS!
            TransactionEntity(
                counterpartyName = "Fresh Mart Express",
                counterpartyUpi = "freshmart@icici",
                initials = "FM",
                amountPaise = 20000L, // ₹200
                isCredit = false,
                status = TransactionStatus.PAID,
                dateBucket = "Earlier",
                dayOfWeekIndex = 0, // Mon
                timestampMillis = now - 2 * day,
                utrRef = "435644091287",
                channelLabel = "*99# USSD · SIM 1",
                accountId = primaryAccountId,
                note = "Groceries"
            ),
            TransactionEntity(
                counterpartyName = "Delhi Metro Rail",
                counterpartyUpi = "dmrc.pay@sbi",
                initials = "DM",
                amountPaise = 18000L, // ₹180
                isCredit = false,
                status = TransactionStatus.PAID,
                dateBucket = "Earlier",
                dayOfWeekIndex = 1, // Tue
                timestampMillis = now - 3 * day,
                utrRef = "435519820412",
                channelLabel = "*99# USSD · SIM 1",
                accountId = primaryAccountId,
                note = "Smart card top-up"
            ),
            TransactionEntity(
                counterpartyName = "Rohan Kapoor",
                counterpartyUpi = "rohan.k@icici",
                initials = "RK",
                amountPaise = 12000L, // ₹120
                isCredit = false,
                status = TransactionStatus.PAID,
                dateBucket = "Earlier",
                dayOfWeekIndex = 4, // Fri
                timestampMillis = now - 4 * day,
                utrRef = "435402119833",
                channelLabel = "*99# USSD · SIM 1",
                accountId = primaryAccountId,
                note = "Tea & snacks"
            ),
            // Incoming credit for History richness (not counted in weekly spend)
            TransactionEntity(
                counterpartyName = "Priya Nair",
                counterpartyUpi = "priyanair@oksbi",
                initials = "PN",
                amountPaise = 150000L, // +₹1,500
                isCredit = true,
                status = TransactionStatus.RECEIVED,
                dateBucket = "Earlier",
                dayOfWeekIndex = 2, // Wed
                timestampMillis = now - 5 * day,
                utrRef = "435289770144",
                channelLabel = "UPI Credit · SIM 1",
                accountId = primaryAccountId,
                note = "Weekend trip settle"
            )
        )
    }
}
