package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionEntity
import com.example.data.model.formatInr
import com.example.data.model.formatInrSplit
import com.example.data.model.formatSignedInr
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.MonogramAvatar
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CardSurfaceInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintReady
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PayMeshUiState

@Composable
fun BalanceScreen(
    state: PayMeshUiState,
    onSelectAccount: (Long) -> Unit,
    onRefreshBalance: () -> Unit,
    onToggleMask: (Boolean) -> Unit,
    onAddAccountClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = state.selectedAccount
    val (wholeAmt, decAmt) = formatInrSplit(active?.balancePaise ?: 0L)
    val totalAllAccounts = state.accounts.sumOf { it.balancePaise }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Balance", style = MaterialTheme.typography.headlineLarge)
                        Text(
                            text = state.settings.lastSyncedLabel,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(
                        onClick = { onToggleMask(!state.settings.maskBalanceByDefault) },
                        modifier = Modifier.testTag("toggle_balance_mask_button")
                    ) {
                        Icon(
                            imageVector = if (state.settings.maskBalanceByDefault) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = "Toggle balance visibility",
                            tint = AmberPeach
                        )
                    }
                }

                // Active account hero mesh card
                HeroBalanceCard(
                    bankShortLabel = active?.shortChipLabel ?: "HDFC •• 4821 · SIM 1",
                    wholeAmount = wholeAmt,
                    decimalAmount = decAmt,
                    isMasked = state.settings.maskBalanceByDefault,
                    isRefreshing = state.isRefreshingBalance,
                    onAccountClick = {},
                    onRefreshClick = onRefreshBalance
                )

                // Combined balance summary pill
                DarkBorderedCard(cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Combined balance", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            Text(
                                text = "${state.accounts.size} linked accounts",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Text(
                            text = if (state.settings.maskBalanceByDefault) "₹••,•••" else formatInr(totalAllAccounts),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                color = AmberPeach
                            )
                        )
                    }
                }

                // All linked banks list
                Text(
                    text = "Linked bank accounts",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.accounts.forEach { acc ->
                        val isSelected = acc.id == active?.id
                        Surface(
                            onClick = { onSelectAccount(acc.id) },
                            shape = RoundedCornerShape(22.dp),
                            color = if (isSelected) CardSurfaceElevated else CardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) AmberPeach.copy(alpha = 0.65f) else HairlineBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(BronzeBadgeBg)
                                        .border(1.dp, BronzeBadgeBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.AccountBalance,
                                        contentDescription = acc.bankName,
                                        tint = AmberPeach,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${acc.bankName} •• ${acc.lastFour}", style = MaterialTheme.typography.titleSmall)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(Icons.Filled.SimCard, contentDescription = null, tint = MintReady, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "${acc.simLabel} · ${acc.upiId}",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = JetBrainsMono,
                                                fontSize = 11.sp
                                            ),
                                            color = TextMuted
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (state.settings.maskBalanceByDefault) "₹••,•••" else formatInr(acc.balancePaise),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSans,
                                            color = TextPrimary
                                        )
                                    )
                                    if (isSelected) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Icon(Icons.Filled.Check, contentDescription = "Primary", tint = MintReady, modifier = Modifier.size(12.dp))
                                            Text("Active", style = MaterialTheme.typography.labelSmall.copy(color = MintReady))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onAddAccountClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("balance_add_account_button"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Link another bank account", color = AmberPeach)
                }

                // Inline Mini Statement
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Mini statement",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        state.transactions.take(5).forEachIndexed { idx, txn ->
                            Surface(
                                onClick = { onTransactionClick(txn) },
                                shape = RoundedCornerShape(14.dp),
                                color = CardSurfaceInset
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MonogramAvatar(initials = txn.initials, size = 36.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(txn.counterpartyName, style = MaterialTheme.typography.titleSmall)
                                        Text("${txn.dateBucket} · ${txn.status.label}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                    Text(
                                        text = formatSignedInr(txn.amountPaise, txn.isCredit),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = PlusJakartaSans,
                                            color = if (txn.isCredit) MintReady else TextPrimary
                                        )
                                    )
                                }
                            }
                            if (idx < state.transactions.take(5).lastIndex) {
                                HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
