package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.formatInr
import com.example.data.model.formatSignedInr
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CardSurfaceInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintReady
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSwitcherSheet(
    accounts: List<BankAccountEntity>,
    selectedAccountId: Long,
    onSelect: (Long) -> Unit,
    onAddAccountClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(HairlineBorderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Linked bank accounts",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Choose bank and SIM for mobile signal payments",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            accounts.forEach { account ->
                val isSelected = account.id == selectedAccountId
                Surface(
                    onClick = {
                        onSelect(account.id)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("switch_account_${account.bankCode}"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) CardSurfaceElevated else CardSurfaceInset,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) AmberPeach.copy(alpha = 0.6f) else HairlineBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(BronzeBadgeBg)
                                .border(1.dp, BronzeBadgeBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountBalance,
                                contentDescription = account.bankName,
                                tint = AmberPeach,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${account.bankName} •• ${account.lastFour}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SimCard,
                                    contentDescription = "SIM slot",
                                    tint = MintReady,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${account.simLabel} · ${account.upiId}",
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
                                text = formatInr(account.balancePaise),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = PlusJakartaSans,
                                    color = TextPrimary
                                )
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Filled.Check, contentDescription = "Active", tint = MintReady, modifier = Modifier.size(13.dp))
                                    Text("Active", style = MaterialTheme.typography.labelSmall.copy(color = MintReady))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onAddAccountClick()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("add_bank_account_sheet_btn"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberPeach)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Link another bank account", style = MaterialTheme.typography.labelLarge.copy(color = AmberPeach))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasteBankSmsSheet(
    onSubmitUnverified: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var smsText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(HairlineBorderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Paste bank SMS", style = MaterialTheme.typography.headlineSmall)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = BronzeBadgeBg,
                border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Pasted or shared SMS messages are marked Unverified. Confirm directly with your bank before paying again.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                    )
                }
            }

            OutlinedTextField(
                value = smsText,
                onValueChange = { smsText = it },
                placeholder = { Text("Paste bank debit/confirmation message here…", color = TextMuted) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorderStrong,
                    cursorColor = AmberPeach
                )
            )

            Button(
                onClick = {
                    onSubmitUnverified(smsText.trim())
                    onDismiss()
                },
                enabled = smsText.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPeach,
                    contentColor = TextOnAmber
                )
            ) {
                Text("Save as unverified", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBankAccountSheet(
    onAdd: (bankName: String, bankCode: String, lastFour: String, simLabel: String, balanceRupees: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var bankName by remember { mutableStateOf("") }
    var lastFour by remember { mutableStateOf("") }
    var selectedSim by remember { mutableStateOf("SIM 1") }
    var openingBalance by remember { mutableStateOf("18500") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface,
        contentColor = TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(HairlineBorderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Link bank account", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Add a bank account paired with the SIM registered to it.",
                style = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = bankName,
                onValueChange = { bankName = it },
                label = { Text("Bank name (e.g. Axis Bank)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorderStrong,
                    focusedLabelColor = AmberPeach,
                    unfocusedLabelColor = TextMuted,
                    cursorColor = AmberPeach
                )
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = lastFour,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) lastFour = it },
                    label = { Text("Last 4 digits") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorderStrong,
                        focusedLabelColor = AmberPeach,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = AmberPeach
                    )
                )
                OutlinedTextField(
                    value = openingBalance,
                    onValueChange = { if (it.all(Char::isDigit)) openingBalance = it },
                    label = { Text("Balance (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorderStrong,
                        focusedLabelColor = AmberPeach,
                        unfocusedLabelColor = TextMuted,
                        cursorColor = AmberPeach
                    )
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("SIM 1", "SIM 2").forEach { sim ->
                    val selected = selectedSim == sim
                    Surface(
                        onClick = { selectedSim = sim },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) BronzeBadgeBg else CardSurfaceInset,
                        border = BorderStroke(
                            1.dp,
                            if (selected) AmberPeach else HairlineBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = sim,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) AmberPeach else TextSecondary
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val cleanName = bankName.trim().ifEmpty { "Axis Bank" }
                    val code = cleanName.take(4).uppercase()
                    val digits = lastFour.ifEmpty { "7734" }.padStart(4, '0')
                    val rupees = openingBalance.toLongOrNull() ?: 18500L
                    onAdd(cleanName, code, digits, selectedSim, rupees)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPeach,
                    contentColor = TextOnAmber
                )
            ) {
                Text("Link account", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiniStatementSheet(
    accountLabel: String,
    balanceLabel: String,
    transactions: List<TransactionEntity>,
    onSeeAllClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Mini statement", style = MaterialTheme.typography.headlineSmall)
            Text("$accountLabel · $balanceLabel", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(14.dp))
            transactions.take(5).forEach { txn ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonogramAvatar(initials = txn.initials, size = 38.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(txn.counterpartyName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${txn.dateBucket} · ${txn.status.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (txn.status == TransactionStatus.WAITING) AmberPeach else TextMuted
                        )
                    }
                    Text(
                        text = formatSignedInr(txn.amountPaise, txn.isCredit),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSans,
                            color = if (txn.isCredit) MintReady else TextPrimary
                        )
                    )
                }
                HorizontalDivider(color = HairlineBorder)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    onDismiss()
                    onSeeAllClick()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
            ) {
                Text("Open full statement", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
