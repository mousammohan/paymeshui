package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ConfirmationMode
import com.example.data.model.PreferredStartMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.payMeshDataStore: DataStore<Preferences> by preferencesDataStore(name = "paymesh_prefs")

data class PayMeshSettings(
    val confirmationMode: ConfirmationMode = ConfirmationMode.SMS_AUTO_CONFIRM,
    val preferredStartMode: PreferredStartMode = PreferredStartMode.SCAN_AND_PAY,
    val jioCallRouteFirst: Boolean = true,
    val autoFallbackEnabled: Boolean = true,
    val maskBalanceByDefault: Boolean = false,
    val requireAppLock: Boolean = true,
    val paymentAlertsEnabled: Boolean = true,
    val weakSignalAlertsEnabled: Boolean = true,
    val language: String = "English",
    val offlineTxnLimitRupees: Long = 5000L,
    val selectedAccountId: Long = 1L,
    val lastSyncedLabel: String = "Confirmed just now",
    val hasCompletedOnboarding: Boolean = false,
    val userName: String = "Arjun Kulkarni"
)

class PayMeshPreferences(private val context: Context) {
    private object Keys {
        val CONFIRM_MODE = stringPreferencesKey("confirm_mode")
        val START_MODE = stringPreferencesKey("start_mode")
        val JIO_FIRST = booleanPreferencesKey("jio_first")
        val AUTO_FALLBACK = booleanPreferencesKey("auto_fallback")
        val MASK_BALANCE = booleanPreferencesKey("mask_balance")
        val REQUIRE_LOCK = booleanPreferencesKey("require_lock")
        val PAY_ALERTS = booleanPreferencesKey("pay_alerts")
        val SIGNAL_ALERTS = booleanPreferencesKey("signal_alerts")
        val LANGUAGE = stringPreferencesKey("language")
        val OFFLINE_LIMIT = longPreferencesKey("offline_limit")
        val SELECTED_ACCOUNT_ID = longPreferencesKey("selected_account_id")
        val LAST_SYNCED = stringPreferencesKey("last_synced")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val settingsFlow: Flow<PayMeshSettings> = context.payMeshDataStore.data.map { prefs ->
        val cMode = runCatching {
            ConfirmationMode.valueOf(prefs[Keys.CONFIRM_MODE] ?: ConfirmationMode.SMS_AUTO_CONFIRM.name)
        }.getOrDefault(ConfirmationMode.SMS_AUTO_CONFIRM)

        val sMode = runCatching {
            PreferredStartMode.valueOf(prefs[Keys.START_MODE] ?: PreferredStartMode.SCAN_AND_PAY.name)
        }.getOrDefault(PreferredStartMode.SCAN_AND_PAY)

        PayMeshSettings(
            confirmationMode = cMode,
            preferredStartMode = sMode,
            jioCallRouteFirst = prefs[Keys.JIO_FIRST] ?: true,
            autoFallbackEnabled = prefs[Keys.AUTO_FALLBACK] ?: true,
            maskBalanceByDefault = prefs[Keys.MASK_BALANCE] ?: false,
            requireAppLock = prefs[Keys.REQUIRE_LOCK] ?: true,
            paymentAlertsEnabled = prefs[Keys.PAY_ALERTS] ?: true,
            weakSignalAlertsEnabled = prefs[Keys.SIGNAL_ALERTS] ?: true,
            language = prefs[Keys.LANGUAGE] ?: "English",
            offlineTxnLimitRupees = prefs[Keys.OFFLINE_LIMIT] ?: 5000L,
            selectedAccountId = prefs[Keys.SELECTED_ACCOUNT_ID] ?: 1L,
            lastSyncedLabel = prefs[Keys.LAST_SYNCED] ?: "Confirmed just now",
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            userName = prefs[Keys.USER_NAME] ?: "Arjun Kulkarni"
        )
    }

    suspend fun setSelectedAccountId(id: Long) = edit { it[Keys.SELECTED_ACCOUNT_ID] = id }
    suspend fun setConfirmationMode(mode: ConfirmationMode) = edit { it[Keys.CONFIRM_MODE] = mode.name }
    suspend fun setPreferredStartMode(mode: PreferredStartMode) = edit { it[Keys.START_MODE] = mode.name }
    suspend fun setJioCallRouteFirst(enabled: Boolean) = edit { it[Keys.JIO_FIRST] = enabled }
    suspend fun setAutoFallbackEnabled(enabled: Boolean) = edit { it[Keys.AUTO_FALLBACK] = enabled }
    suspend fun setMaskBalance(enabled: Boolean) = edit { it[Keys.MASK_BALANCE] = enabled }
    suspend fun setRequireAppLock(enabled: Boolean) = edit { it[Keys.REQUIRE_LOCK] = enabled }
    suspend fun setPaymentAlerts(enabled: Boolean) = edit { it[Keys.PAY_ALERTS] = enabled }
    suspend fun setWeakSignalAlerts(enabled: Boolean) = edit { it[Keys.SIGNAL_ALERTS] = enabled }
    suspend fun setLanguage(lang: String) = edit { it[Keys.LANGUAGE] = lang }
    suspend fun setOfflineLimit(rupees: Long) = edit { it[Keys.OFFLINE_LIMIT] = rupees }
    suspend fun setLastSyncedLabel(label: String) = edit { it[Keys.LAST_SYNCED] = label }
    suspend fun setOnboardingCompleted(done: Boolean) = edit { it[Keys.ONBOARDING_DONE] = done }
    suspend fun setUserName(name: String) = edit { it[Keys.USER_NAME] = name }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.payMeshDataStore.edit(block)
    }
}
