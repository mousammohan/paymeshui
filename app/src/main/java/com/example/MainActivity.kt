package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.model.PaySource
import com.example.data.model.PendingPaymentDraft
import com.example.data.model.TransactionEntity
import com.example.ui.components.AccountSwitcherSheet
import com.example.ui.components.AddBankAccountSheet
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.PasteBankSmsSheet
import com.example.ui.components.PayMeshBackground
import com.example.ui.screens.AfterScanScreen
import com.example.ui.screens.BalanceCheckScreen
import com.example.ui.screens.BalanceResultScreen
import com.example.ui.screens.BalanceScreen
import com.example.ui.screens.BankSelectionScreen
import com.example.ui.screens.BankSimSettingsScreen
import com.example.ui.screens.ConfirmPaymentScreen
import com.example.ui.screens.ContactSelectionScreen
import com.example.ui.screens.HelpAboutScreen
import com.example.ui.screens.HistoryFilter
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageAlertsScreen
import com.example.ui.screens.MiniStatementScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PayPhoneNumberScreen
import com.example.ui.screens.PayingPopupScreen
import com.example.ui.screens.PaymentFailedScreen
import com.example.ui.screens.PaymentSuccessScreen
import com.example.ui.screens.PaymentWaitingScreen
import com.example.ui.screens.QuickActionsScreen
import com.example.ui.screens.ScanQrScreen
import com.example.ui.screens.SecurityPrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupBankCarrierScreen
import com.example.ui.screens.SetupCallingFullScreenPopup
import com.example.ui.screens.SetupPaymentsScreen
import com.example.ui.screens.SetupTestScreen
import com.example.ui.screens.TransactionDetailsScreen
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.PayMeshTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.PayMeshViewModel

// Complete 32-screen PayMesh route registry
private const val ROUTE_ONBOARDING_01_05 = "onboarding_01_05"
private const val ROUTE_SETUP_BANK_SIM_06 = "setup_bank_sim_06"
private const val ROUTE_SETUP_PAYMENTS_07 = "setup_payments_07"
private const val ROUTE_SETUP_CALLING_POPUP = "setup_calling_popup"
private const val ROUTE_SETUP_TEST_08 = "setup_test_08"
private const val ROUTE_HOME = "home"                          // 09 Main Dashboard
private const val ROUTE_MINI_STATEMENT_10 = "mini_statement_10"
private const val ROUTE_NOTIFICATIONS_11 = "notifications_11"
private const val ROUTE_QUICK_ACTIONS_12 = "quick_actions_12"
private const val ROUTE_SCAN_QR_13 = "scan_qr_13"
private const val ROUTE_MY_QR_13 = "my_qr_13"
private const val ROUTE_AFTER_SCAN_14 = "after_scan_14"
private const val ROUTE_CONFIRM_PAY_15_20 = "confirm_payment_15_20"
private const val ROUTE_PAYING_POPUP_16 = "paying_popup_16"
private const val ROUTE_SUCCESS_17 = "payment_success_17"
private const val ROUTE_PAY_PHONE_18 = "pay_phone_18"
private const val ROUTE_CONTACTS_19 = "contact_selection_19"
private const val ROUTE_FAILED_21 = "payment_failed_21"
private const val ROUTE_BANK_SELECT_22 = "bank_selection_22"
private const val ROUTE_BALANCE = "balance"                    // Balance tab
private const val ROUTE_BALANCE_CHECK_23 = "balance_check_23"
private const val ROUTE_BALANCE_RESULT_24 = "balance_result_24"
private const val ROUTE_HISTORY = "history"                    // 25 Transaction History
private const val ROUTE_TXN_DETAILS_26 = "txn_details_26"
private const val ROUTE_WAITING_27 = "payment_waiting_27"
private const val ROUTE_SETTINGS = "settings"                  // 28 Settings Hub
private const val ROUTE_SETTINGS_BANK_SIM_29 = "settings_bank_sim_29"
private const val ROUTE_SETTINGS_LANG_ALERTS_30 = "settings_lang_alerts_30"
private const val ROUTE_SETTINGS_SECURITY_31 = "settings_security_31"
private const val ROUTE_SETTINGS_HELP_32 = "settings_help_32"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            PayMeshTheme {
                PayMeshApp()
            }
        }
    }
}

@Composable
fun PayMeshApp(viewModel: PayMeshViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME
    val snackbarHostState = remember { SnackbarHostState() }

    var showAccountSwitcher by remember { mutableStateOf(false) }
    var showAddBankSheet by remember { mutableStateOf(false) }
    var selectedCarrierName by remember { mutableStateOf("Jio") }
    var setupTargetMethod by remember { mutableStateOf("Scan and pay") }
    var scanAndPayReady by remember { mutableStateOf(false) }
    var payContactReady by remember { mutableStateOf(true) }
    var smsTargetTxn by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { msg -> snackbarHostState.showSnackbar(msg) }
    }

    val showBottomBar = currentRoute in setOf(ROUTE_HOME, ROUTE_HISTORY, ROUTE_BALANCE, ROUTE_SETTINGS)

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    PayMeshBackground {
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize())
        } else {
            val startDestination = if (state.settings.hasCompletedOnboarding) {
                ROUTE_HOME
            } else {
                ROUTE_ONBOARDING_01_05
            }

            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                    enterTransition = { fadeIn(animationSpec = tween(220)) },
                    exitTransition = { fadeOut(animationSpec = tween(180)) }
                ) {
                    // Screens 01–05: Welcome Guide
                    composable(ROUTE_ONBOARDING_01_05) {
                        OnboardingScreen(
                            state = state,
                            onSmsFallbackChanged = {},
                            onBiometricChanged = {},
                            onComplete = { _, _ ->
                                navController.navigate(ROUTE_SETUP_BANK_SIM_06)
                            }
                        )
                    }

                    // Screen 06: Choose Bank + Carrier (Airtel / Jio / Vi / BSNL)
                    composable(ROUTE_SETUP_BANK_SIM_06) {
                        SetupBankCarrierScreen(
                            selectedAccount = state.selectedAccount,
                            selectedCarrierName = selectedCarrierName,
                            onSelectCarrier = { selectedCarrierName = it },
                            onSelectBankAndCarrier = { bankName, bankCode, lastFour, carrier ->
                                selectedCarrierName = carrier
                                viewModel.selectOrCreateBankAndSim(bankName, bankCode, lastFour, carrier)
                            },
                            onOpenMoreBanks = { navController.navigate(ROUTE_BANK_SELECT_22) },
                            onBackClick = { navController.popBackStack() },
                            onContinueClick = { navController.navigate(ROUTE_SETUP_PAYMENTS_07) }
                        )
                    }

                    // Screen 07: Setup Payments → Full-screen Setting up… popup → 08 Setup Test ₹1
                    composable(ROUTE_SETUP_PAYMENTS_07) {
                        SetupPaymentsScreen(
                            activeAccount = state.selectedAccount,
                            carrierName = selectedCarrierName,
                            scanAndPayReady = scanAndPayReady,
                            payContactReady = payContactReady,
                            onScanAndPayClick = {
                                setupTargetMethod = "Scan and pay"
                                navController.navigate(ROUTE_SETUP_CALLING_POPUP)
                            },
                            onPayContactClick = {
                                setupTargetMethod = "Pay a contact"
                                payContactReady = true
                                navController.navigate(ROUTE_SETUP_CALLING_POPUP)
                            },
                            onFinishSetupClick = {
                                if (scanAndPayReady && payContactReady) {
                                    navController.navigate(ROUTE_SETUP_TEST_08)
                                } else {
                                    setupTargetMethod = "Scan and pay"
                                    navController.navigate(ROUTE_SETUP_CALLING_POPUP)
                                }
                            },
                            onSkipClick = {
                                viewModel.completeOnboarding(state.settings.userName, state.selectedAccount?.id)
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Full-screen iOS Setup Calling Popup between 07 and 08
                    composable(ROUTE_SETUP_CALLING_POPUP) {
                        SetupCallingFullScreenPopup(
                            activeAccount = state.selectedAccount,
                            carrierName = selectedCarrierName,
                            targetMethodLabel = setupTargetMethod,
                            onCompleteToTest = {
                                if (setupTargetMethod == "Scan and pay") scanAndPayReady = true
                                else payContactReady = true
                                navController.navigate(ROUTE_SETUP_TEST_08) {
                                    popUpTo(ROUTE_SETUP_CALLING_POPUP) { inclusive = true }
                                }
                            },
                            onCancelClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 08: Setup Test ₹1 → Home (09)
                    composable(ROUTE_SETUP_TEST_08) {
                        SetupTestScreen(
                            activeAccount = state.selectedAccount,
                            carrierName = selectedCarrierName,
                            onBackClick = { navController.popBackStack() },
                            onRunOneRupeeTestClick = {
                                scanAndPayReady = true
                                payContactReady = true
                                viewModel.completeOnboarding(state.settings.userName, state.selectedAccount?.id)
                                viewModel.updateDraft(
                                    PendingPaymentDraft(
                                        payeeName = "Setup Test (Self)",
                                        payeeUpi = state.selectedAccount?.upiId ?: "self@upi",
                                        amountRupees = 1L,
                                        note = "Setup ₹1 check",
                                        source = PaySource.CONTACT
                                    )
                                )
                                navController.navigate(ROUTE_PAYING_POPUP_16) {
                                    popUpTo(ROUTE_SETUP_TEST_08) { inclusive = true }
                                }
                            },
                            onAlreadySetUpClick = {
                                scanAndPayReady = true
                                payContactReady = true
                                viewModel.completeOnboarding(state.settings.userName, state.selectedAccount?.id)
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            onNotWorkingClick = { navController.navigate(ROUTE_SETTINGS_HELP_32) }
                        )
                    }

                    // Screen 09: Main Dashboard
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            state = state,
                            onAccountSwitcherClick = { showAccountSwitcher = true },
                            onRefreshClick = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onScanQrClick = { navController.navigate(ROUTE_SCAN_QR_13) },
                            onPayContactClick = {
                                viewModel.updateDraft(PendingPaymentDraft(source = PaySource.PHONE))
                                navController.navigate(ROUTE_PAY_PHONE_18)
                            },
                            onBalanceClick = { navigateTopTab(ROUTE_BALANCE) },
                            onMiniStatementClick = { navController.navigate(ROUTE_MINI_STATEMENT_10) },
                            onWeeklyAnalyticsClick = { navigateTopTab(ROUTE_HISTORY) },
                            onWaitingCardClick = { navController.navigate(ROUTE_WAITING_27) },
                            onSeeAllHistoryClick = { navigateTopTab(ROUTE_HISTORY) },
                            onTransactionClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            },
                            onProfileClick = { navigateTopTab(ROUTE_SETTINGS) }
                        )
                    }

                    // Screen 10: Mini Statement
                    composable(ROUTE_MINI_STATEMENT_10) {
                        MiniStatementScreen(
                            activeAccount = state.selectedAccount,
                            transactions = state.transactions,
                            weeklyTotalPaise = state.weeklySummary.totalPaise,
                            onTransactionClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            },
                            onFullHistoryClick = { navigateTopTab(ROUTE_HISTORY) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 11: Notifications
                    composable(ROUTE_NOTIFICATIONS_11) {
                        NotificationsScreen(
                            notifications = state.notifications,
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 12: Quick Actions
                    composable(ROUTE_QUICK_ACTIONS_12) {
                        QuickActionsScreen(
                            waitingCount = state.waitingTransactions.size,
                            onScanQr = { navController.navigate(ROUTE_SCAN_QR_13) },
                            onPayPhone = {
                                viewModel.updateDraft(PendingPaymentDraft(source = PaySource.PHONE))
                                navController.navigate(ROUTE_PAY_PHONE_18)
                            },
                            onChooseContact = { navController.navigate(ROUTE_CONTACTS_19) },
                            onCheckBalance = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onMiniStatement = { navController.navigate(ROUTE_MINI_STATEMENT_10) },
                            onMyQr = { navController.navigate(ROUTE_MY_QR_13) },
                            onWaitingQueue = { navController.navigate(ROUTE_WAITING_27) },
                            onPasteSms = { smsTargetTxn = state.waitingTransactions.firstOrNull() },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 13: QR Scanner & My QR
                    composable(ROUTE_SCAN_QR_13) {
                        ScanQrScreen(
                            activeAccount = state.selectedAccount,
                            userName = state.settings.userName,
                            startOnMyQr = false,
                            onMerchantQrSelected = { preset ->
                                viewModel.updateDraft(
                                    PendingPaymentDraft(
                                        payeeName = preset.name,
                                        payeeUpi = preset.upiId,
                                        amountRupees = preset.defaultAmountRupees,
                                        source = PaySource.QR
                                    )
                                )
                                navController.navigate(ROUTE_AFTER_SCAN_14)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                    composable(ROUTE_MY_QR_13) {
                        ScanQrScreen(
                            activeAccount = state.selectedAccount,
                            userName = state.settings.userName,
                            startOnMyQr = true,
                            onMerchantQrSelected = {},
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 14: After Scan
                    composable(ROUTE_AFTER_SCAN_14) {
                        AfterScanScreen(
                            draft = state.pendingDraft,
                            activeAccount = state.selectedAccount,
                            offlineLimitRupees = state.settings.offlineTxnLimitRupees,
                            onContinue = { updated ->
                                viewModel.updateDraft(updated)
                                navController.navigate(ROUTE_CONFIRM_PAY_15_20)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screens 15 & 20: Confirm Payment / Confirm Contact Payment
                    composable(ROUTE_CONFIRM_PAY_15_20) {
                        ConfirmPaymentScreen(
                            draft = state.pendingDraft,
                            activeAccount = state.selectedAccount,
                            confirmationMode = state.settings.confirmationMode,
                            onSwitchBankClick = { showAccountSwitcher = true },
                            onConfirmAndCall = {
                                navController.navigate(ROUTE_PAYING_POPUP_16)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 16: Clean Full-Screen Paying Popup
                    composable(ROUTE_PAYING_POPUP_16) {
                        PayingPopupScreen(
                            draft = state.pendingDraft,
                            activeAccount = state.selectedAccount,
                            onFinishOutcome = { status, source, failMsg, onRecorded ->
                                viewModel.finishPayingFlow(status, source, failMsg, onRecorded)
                            },
                            onConfirmed = {
                                navController.navigate(ROUTE_SUCCESS_17) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            },
                            onWaiting = {
                                navController.navigate(ROUTE_WAITING_27) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            },
                            onFailed = {
                                navController.navigate(ROUTE_FAILED_21) {
                                    popUpTo(ROUTE_HOME) { inclusive = false }
                                }
                            }
                        )
                    }

                    // Screen 17: Payment Success
                    composable(ROUTE_SUCCESS_17) {
                        PaymentSuccessScreen(
                            transaction = state.activeOutcomeTransaction,
                            onDoneClick = {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_HOME) { inclusive = true }
                                }
                            },
                            onViewDetailsClick = {
                                state.activeOutcomeTransaction?.let { viewModel.openTransactionDetail(it) }
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            }
                        )
                    }

                    // Screen 18: Pay a Phone Number
                    composable(ROUTE_PAY_PHONE_18) {
                        PayPhoneNumberScreen(
                            draft = state.pendingDraft,
                            activeAccount = state.selectedAccount,
                            offlineLimitRupees = state.settings.offlineTxnLimitRupees,
                            onChooseFromContacts = { navController.navigate(ROUTE_CONTACTS_19) },
                            onContinue = { updated ->
                                viewModel.updateDraft(updated)
                                navController.navigate(ROUTE_CONFIRM_PAY_15_20)
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 19: Contact Selection
                    composable(ROUTE_CONTACTS_19) {
                        ContactSelectionScreen(
                            contacts = state.contacts,
                            onContactSelected = { contact ->
                                viewModel.updateDraft(
                                    state.pendingDraft.copy(
                                        payeeName = contact.name,
                                        payeePhone = contact.phone.filter(Char::isDigit).take(10),
                                        payeeUpi = contact.upiId,
                                        source = PaySource.CONTACT
                                    )
                                )
                                if (navController.previousBackStackEntry?.destination?.route == ROUTE_PAY_PHONE_18) {
                                    navController.popBackStack()
                                } else {
                                    navController.navigate(ROUTE_PAY_PHONE_18)
                                }
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 21: Payment Failed
                    composable(ROUTE_FAILED_21) {
                        PaymentFailedScreen(
                            draft = state.pendingDraft,
                            reason = state.lastFailureReason,
                            onRetryClick = { navController.navigate(ROUTE_PAYING_POPUP_16) },
                            onCheckBalanceClick = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onHomeClick = {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(ROUTE_HOME) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Screen 22: Bank Selection
                    composable(ROUTE_BANK_SELECT_22) {
                        BankSelectionScreen(
                            onBankPicked = { bank, sim ->
                                viewModel.addBankAccount(
                                    bankName = bank.name,
                                    bankCode = bank.code,
                                    lastFour = bank.suffixSample,
                                    simLabel = sim,
                                    balanceRupees = 24500L
                                )
                                navController.popBackStack()
                            },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Balance Tab
                    composable(ROUTE_BALANCE) {
                        BalanceScreen(
                            state = state,
                            onSelectAccount = { viewModel.selectAccount(it) },
                            onRefreshBalance = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onToggleMask = { viewModel.setMaskBalance(it) },
                            onAddAccountClick = { navController.navigate(ROUTE_BANK_SELECT_22) },
                            onTransactionClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            }
                        )
                    }

                    // Screen 23: Balance Check
                    composable(ROUTE_BALANCE_CHECK_23) {
                        BalanceCheckScreen(
                            activeAccount = state.selectedAccount,
                            onResultReady = {
                                viewModel.refreshBalance()
                                navController.navigate(ROUTE_BALANCE_RESULT_24) {
                                    popUpTo(ROUTE_BALANCE_CHECK_23) { inclusive = true }
                                }
                            },
                            onCancelClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 24: Balance Result
                    composable(ROUTE_BALANCE_RESULT_24) {
                        BalanceResultScreen(
                            activeAccount = state.selectedAccount,
                            onMiniStatementClick = { navController.navigate(ROUTE_MINI_STATEMENT_10) },
                            onDoneClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 25: Transaction History
                    composable(ROUTE_HISTORY) {
                        HistoryScreen(
                            state = state,
                            initialFilter = HistoryFilter.ALL,
                            onSelectDay = { viewModel.selectHistoryDay(it) },
                            onTransactionClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            },
                            onRetryWaitingClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_WAITING_27)
                            }
                        )
                    }

                    // Screen 26: Transaction Details
                    composable(ROUTE_TXN_DETAILS_26) {
                        TransactionDetailsScreen(
                            transaction = state.selectedTransactionDetail,
                            onConfirmWaiting = { viewModel.markWaitingConfirmed(it, fromPastedSms = false) },
                            onPasteSmsClick = { smsTargetTxn = it },
                            onMarkFailed = { viewModel.markWaitingFailed(it) },
                            onCheckBalanceClick = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 27: Payment Waiting
                    composable(ROUTE_WAITING_27) {
                        PaymentWaitingScreen(
                            waitingTransactions = state.waitingTransactions,
                            onConfirmWaiting = { viewModel.markWaitingConfirmed(it, fromPastedSms = false) },
                            onPasteSmsClick = { smsTargetTxn = it },
                            onTransactionClick = {
                                viewModel.openTransactionDetail(it)
                                navController.navigate(ROUTE_TXN_DETAILS_26)
                            },
                            onCheckBalanceClick = { navController.navigate(ROUTE_BALANCE_CHECK_23) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 28: Settings Hub
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            state = state,
                            onOpenBankSim = { navController.navigate(ROUTE_SETTINGS_BANK_SIM_29) },
                            onOpenLanguageAlerts = { navController.navigate(ROUTE_SETTINGS_LANG_ALERTS_30) },
                            onOpenSecurityPrivacy = { navController.navigate(ROUTE_SETTINGS_SECURITY_31) },
                            onOpenHelpAbout = { navController.navigate(ROUTE_SETTINGS_HELP_32) },
                            onOpenNotifications = { navController.navigate(ROUTE_NOTIFICATIONS_11) },
                            onReplayWelcomeClick = {
                                viewModel.replayOnboarding()
                                navController.navigate(ROUTE_ONBOARDING_01_05) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    // Screen 29: Bank & SIM Settings
                    composable(ROUTE_SETTINGS_BANK_SIM_29) {
                        BankSimSettingsScreen(
                            state = state,
                            onSelectAccount = { viewModel.selectAccount(it) },
                            onJioFirstChanged = { viewModel.setJioCallRouteFirst(it) },
                            onAutoFallbackChanged = { viewModel.setAutoFallbackEnabled(it) },
                            onOpenBankSelection = { navController.navigate(ROUTE_BANK_SELECT_22) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 30: Language & Alerts
                    composable(ROUTE_SETTINGS_LANG_ALERTS_30) {
                        LanguageAlertsScreen(
                            state = state,
                            onLanguageSelected = { viewModel.setLanguage(it) },
                            onConfirmationModeChanged = { viewModel.setConfirmationMode(it) },
                            onPaymentAlertsChanged = { viewModel.setPaymentAlerts(it) },
                            onWeakSignalAlertsChanged = { viewModel.setWeakSignalAlerts(it) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 31: Security & Privacy
                    composable(ROUTE_SETTINGS_SECURITY_31) {
                        SecurityPrivacyScreen(
                            state = state,
                            onMaskBalanceChanged = { viewModel.setMaskBalance(it) },
                            onAppLockChanged = { viewModel.setRequireAppLock(it) },
                            onOfflineLimitChanged = { viewModel.setOfflineLimit(it) },
                            onResetDemoClick = { viewModel.resetDemoData() },
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    // Screen 32: Help & About
                    composable(ROUTE_SETTINGS_HELP_32) {
                        HelpAboutScreen(onBackClick = { navController.popBackStack() })
                    }
                }

                // Floating Capsule Bottom Nav Bar (Home / History / Scan / Balance / Settings)
                if (showBottomBar) {
                    FloatingBottomNavBar(
                        currentRoute = currentRoute,
                        onNavigate = { route -> navigateTopTab(route) },
                        onScanQrClick = { navController.navigate(ROUTE_SCAN_QR_13) },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (showBottomBar) 90.dp else 18.dp, start = 16.dp, end = 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CardSurfaceElevated,
                        contentColor = TextPrimary,
                        actionColor = AmberPeach,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }
    }

    if (showAccountSwitcher) {
        AccountSwitcherSheet(
            accounts = state.accounts,
            selectedAccountId = state.selectedAccount?.id ?: 1L,
            onSelect = { viewModel.selectAccount(it) },
            onAddAccountClick = { showAddBankSheet = true },
            onDismiss = { showAccountSwitcher = false }
        )
    }

    if (showAddBankSheet) {
        AddBankAccountSheet(
            onAdd = { name, code, lastFour, sim, bal ->
                viewModel.addBankAccount(name, code, lastFour, sim, bal)
            },
            onDismiss = { showAddBankSheet = false }
        )
    }

    smsTargetTxn?.let { txn ->
        PasteBankSmsSheet(
            onSubmitUnverified = {
                viewModel.markWaitingConfirmed(txn, fromPastedSms = true)
            },
            onDismiss = { smsTargetTxn = null }
        )
    }
}
