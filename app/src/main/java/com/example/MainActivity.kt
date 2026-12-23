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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.TransactionEntity
import com.example.data.model.formatInr
import com.example.ui.components.AccountSwitcherSheet
import com.example.ui.components.AddBankAccountSheet
import com.example.ui.components.FloatingBottomNavBar
import com.example.ui.components.MiniStatementSheet
import com.example.ui.components.PayMeshBackground
import com.example.ui.components.TransactionDetailSheet
import com.example.ui.screens.BalanceScreen
import com.example.ui.screens.HistoryFilter
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PayContactScreen
import com.example.ui.screens.PaymentReceiptScreen
import com.example.ui.screens.ScanQrScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.PayMeshTheme
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.PayMeshViewModel
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

private const val ROUTE_HOME = "home"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_HISTORY_WAITING = "history_waiting"
private const val ROUTE_BALANCE = "balance"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_SCAN_QR = "scan_qr"
private const val ROUTE_PAY_CONTACT = "pay_contact?name={name}&upi={upi}&amount={amount}"
private const val ROUTE_RECEIPT = "receipt"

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
    var showMiniStatement by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showBottomBar = currentRoute in setOf(
        ROUTE_HOME,
        ROUTE_HISTORY,
        ROUTE_HISTORY_WAITING,
        ROUTE_BALANCE,
        ROUTE_SETTINGS
    )

    val activeBottomTabRoute = when (currentRoute) {
        ROUTE_HISTORY_WAITING -> ROUTE_HISTORY
        else -> currentRoute
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigatePayContact(name: String = "", upi: String = "", amount: String = "") {
        val encName = URLEncoder.encode(name, StandardCharsets.UTF_8.name())
        val encUpi = URLEncoder.encode(upi, StandardCharsets.UTF_8.name())
        val encAmt = URLEncoder.encode(amount, StandardCharsets.UTF_8.name())
        navController.navigate("pay_contact?name=$encName&upi=$encUpi&amount=$encAmt")
    }

    PayMeshBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                enterTransition = { fadeIn(animationSpec = tween(220)) },
                exitTransition = { fadeOut(animationSpec = tween(180)) }
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        state = state,
                        onAccountSwitcherClick = { showAccountSwitcher = true },
                        onRefreshClick = { viewModel.refreshBalance() },
                        onScanQrClick = { navController.navigate(ROUTE_SCAN_QR) },
                        onPayContactClick = { navigatePayContact() },
                        onBalanceClick = { navigateTopTab(ROUTE_BALANCE) },
                        onMiniStatementClick = { showMiniStatement = true },
                        onWeeklyAnalyticsClick = { navigateTopTab(ROUTE_HISTORY) },
                        onWaitingCardClick = { navController.navigate(ROUTE_HISTORY_WAITING) },
                        onSeeAllHistoryClick = { navigateTopTab(ROUTE_HISTORY) },
                        onTransactionClick = { selectedTransaction = it },
                        onProfileClick = { navigateTopTab(ROUTE_SETTINGS) }
                    )
                }

                composable(ROUTE_HISTORY) {
                    HistoryScreen(
                        state = state,
                        initialFilter = HistoryFilter.ALL,
                        onSelectDay = { viewModel.selectHistoryDay(it) },
                        onTransactionClick = { selectedTransaction = it },
                        onRetryWaitingClick = { viewModel.retryWaitingTransaction(it) }
                    )
                }

                composable(ROUTE_HISTORY_WAITING) {
                    HistoryScreen(
                        state = state,
                        initialFilter = HistoryFilter.WAITING,
                        onSelectDay = { viewModel.selectHistoryDay(it) },
                        onTransactionClick = { selectedTransaction = it },
                        onRetryWaitingClick = { viewModel.retryWaitingTransaction(it) }
                    )
                }

                composable(ROUTE_BALANCE) {
                    BalanceScreen(
                        state = state,
                        onSelectAccount = { viewModel.selectAccount(it) },
                        onRefreshBalance = { viewModel.refreshBalance() },
                        onToggleMask = { viewModel.setMaskBalance(it) },
                        onAddAccountClick = { showAddBankSheet = true },
                        onTransactionClick = { selectedTransaction = it }
                    )
                }

                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onChannelSelected = { viewModel.setPreferredChannel(it) },
                        onSmsFallbackChanged = { viewModel.setSmsFallback(it) },
                        onMaskBalanceChanged = { viewModel.setMaskBalance(it) },
                        onBiometricChanged = { viewModel.setRequireBiometric(it) },
                        onAutoRetryChanged = { viewModel.setAutoRetry(it) },
                        onOfflineLimitChanged = { viewModel.setOfflineLimit(it) },
                        onResetDemoClick = { viewModel.resetDemoData() }
                    )
                }

                composable(ROUTE_SCAN_QR) {
                    ScanQrScreen(
                        activeAccount = state.selectedAccount,
                        onMerchantQrSelected = { preset ->
                            navController.popBackStack()
                            navigatePayContact(
                                name = preset.name,
                                upi = preset.upiId,
                                amount = preset.defaultAmountRupees.toString()
                            )
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(
                    route = ROUTE_PAY_CONTACT,
                    arguments = listOf(
                        navArgument("name") { type = NavType.StringType; defaultValue = "" },
                        navArgument("upi") { type = NavType.StringType; defaultValue = "" },
                        navArgument("amount") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { entry ->
                    val name = URLDecoder.decode(entry.arguments?.getString("name").orEmpty(), StandardCharsets.UTF_8.name())
                    val upi = URLDecoder.decode(entry.arguments?.getString("upi").orEmpty(), StandardCharsets.UTF_8.name())
                    val amount = URLDecoder.decode(entry.arguments?.getString("amount").orEmpty(), StandardCharsets.UTF_8.name())

                    PayContactScreen(
                        contacts = state.contacts,
                        activeAccount = state.selectedAccount,
                        initialName = name,
                        initialUpi = upi,
                        initialAmount = amount,
                        offlineLimitRupees = state.settings.offlineTxnLimitRupees,
                        onSwitchAccountClick = { showAccountSwitcher = true },
                        onSubmitPayment = { payeeName, payeeUpi, amt, note, queueOffline, onComplete ->
                            viewModel.submitPayment(payeeName, payeeUpi, amt, note, queueOffline, onComplete)
                        },
                        onPaymentDone = {
                            navController.navigate(ROUTE_RECEIPT) {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(ROUTE_RECEIPT) {
                    PaymentReceiptScreen(
                        transaction = state.lastReceiptTransaction,
                        onDoneClick = {
                            navController.navigate(ROUTE_HOME) {
                                popUpTo(ROUTE_HOME) { inclusive = true }
                            }
                        },
                        onViewHistoryClick = {
                            navController.navigate(ROUTE_HISTORY) {
                                popUpTo(ROUTE_HOME) { inclusive = false }
                            }
                        }
                    )
                }
            }

            // Floating Capsule Bottom Navigation Bar
            if (showBottomBar) {
                FloatingBottomNavBar(
                    currentRoute = activeBottomTabRoute,
                    onNavigate = { route -> navigateTopTab(route) },
                    onScanQrClick = { navController.navigate(ROUTE_SCAN_QR) },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            // Snackbar positioned cleanly above floating nav bar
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

    if (showMiniStatement) {
        MiniStatementSheet(
            accountLabel = state.selectedAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1",
            balanceLabel = formatInr(state.selectedAccount?.balancePaise ?: 0L),
            transactions = state.transactions,
            onSeeAllClick = { navigateTopTab(ROUTE_HISTORY) },
            onDismiss = { showMiniStatement = false }
        )
    }

    selectedTransaction?.let { txn ->
        TransactionDetailSheet(
            transaction = txn,
            onRetryWaiting = { viewModel.retryWaitingTransaction(it) },
            onCancelWaiting = { viewModel.cancelWaitingTransaction(it) },
            onDismiss = { selectedTransaction = null }
        )
    }
}
