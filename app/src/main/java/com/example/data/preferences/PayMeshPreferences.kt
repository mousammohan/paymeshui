package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.payMeshDataStore: DataStore<Preferences> by preferencesDataStore(name = "paymesh_prefs")

data class PayMeshSettings(
    val preferredChannel: String = "*99# USSD",
    val smsFallbackEnabled: Boolean = true,
    val maskBalanceByDefault: Boolean = false,
    val requireBiometricOnPay: Boolean = true,
    val autoRetryQueue: Boolean = true,
    val offlineTxnLimitRupees: Long = 5000L,
    val selectedAccountId: Long = 1L,
    val lastSyncedLabel: String = "Synced just now"
)

class PayMeshPreferences(private val context: Context) {
    private object Keys {
        val PREFERRED_CHANNEL = stringPreferencesKey("preferred_channel")
        val SMS_FALLBACK = booleanPreferencesKey("sms_fallback")
        val MASK_BALANCE = booleanPreferencesKey("mask_balance")
        val REQUIRE_BIOMETRIC = booleanPreferencesKey("require_biometric")
        val AUTO_RETRY = booleanPreferencesKey("auto_retry")
        val OFFLINE_LIMIT = longPreferencesKey("offline_limit")
        val SELECTED_ACCOUNT_ID = longPreferencesKey("selected_account_id")
        val LAST_SYNCED = stringPreferencesKey("last_synced")
    }

    val settingsFlow: Flow<PayMeshSettings> = context.payMeshDataStore.data.map { prefs ->
        PayMeshSettings(
            preferredChannel = prefs[Keys.PREFERRED_CHANNEL] ?: "*99# USSD",
            smsFallbackEnabled = prefs[Keys.SMS_FALLBACK] ?: true,
            maskBalanceByDefault = prefs[Keys.MASK_BALANCE] ?: false,
            requireBiometricOnPay = prefs[Keys.REQUIRE_BIOMETRIC] ?: true,
            autoRetryQueue = prefs[Keys.AUTO_RETRY] ?: true,
            offlineTxnLimitRupees = prefs[Keys.OFFLINE_LIMIT] ?: 5000L,
            selectedAccountId = prefs[Keys.SELECTED_ACCOUNT_ID] ?: 1L,
            lastSyncedLabel = prefs[Keys.LAST_SYNCED] ?: "Synced just now"
        )
    }

    suspend fun setSelectedAccountId(accountId: Long) {
        context.payMeshDataStore.edit { it[Keys.SELECTED_ACCOUNT_ID] = accountId }
    }

    suspend fun setPreferredChannel(channel: String) {
        context.payMeshDataStore.edit { it[Keys.PREFERRED_CHANNEL] = channel }
    }

    suspend fun setSmsFallback(enabled: Boolean) {
        context.payMeshDataStore.edit { it[Keys.SMS_FALLBACK] = enabled }
    }

    suspend fun setMaskBalance(enabled: Boolean) {
        context.payMeshDataStore.edit { it[Keys.MASK_BALANCE] = enabled }
    }

    suspend fun setRequireBiometric(enabled: Boolean) {
        context.payMeshDataStore.edit { it[Keys.REQUIRE_BIOMETRIC] = enabled }
    }

    suspend fun setAutoRetryQueue(enabled: Boolean) {
        context.payMeshDataStore.edit { it[Keys.AUTO_RETRY] = enabled }
    }

    suspend fun setOfflineLimit(rupees: Long) {
        context.payMeshDataStore.edit { it[Keys.OFFLINE_LIMIT] = rupees }
    }

    suspend fun setLastSyncedLabel(label: String) {
        context.payMeshDataStore.edit { it[Keys.LAST_SYNCED] = label }
    }
}
