package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BankAccountEntity
import com.example.data.model.ContactEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface PayMeshDao {
    @Query("SELECT * FROM bank_accounts ORDER BY isPrimary DESC, id ASC")
    fun observeBankAccounts(): Flow<List<BankAccountEntity>>

    @Query("SELECT * FROM bank_accounts ORDER BY isPrimary DESC, id ASC")
    suspend fun getBankAccountsOnce(): List<BankAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccount(account: BankAccountEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBankAccounts(accounts: List<BankAccountEntity>)

    @Update
    suspend fun updateBankAccount(account: BankAccountEntity)

    @Query("UPDATE bank_accounts SET balancePaise = :balancePaise WHERE id = :accountId")
    suspend fun updateAccountBalance(accountId: Long, balancePaise: Long)

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Query("UPDATE transactions SET status = :status, channelLabel = :channel, verificationSource = :verificationSource WHERE id = :txnId")
    suspend fun updateTransactionStatus(
        txnId: Long,
        status: TransactionStatus,
        channel: String,
        verificationSource: String
    )

    @Query("DELETE FROM transactions WHERE id = :txnId")
    suspend fun deleteTransactionById(txnId: Long)

    @Query("SELECT * FROM contacts ORDER BY isFavorite DESC, name ASC")
    fun observeContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<ContactEntity>)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM bank_accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM contacts")
    suspend fun clearContacts()
}
