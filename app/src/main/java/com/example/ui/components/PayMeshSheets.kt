package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SimCard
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
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.ErrorBg
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintPillBg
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
                        text = "Select SIM & bank for *99# offline UPI",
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
                            Spacer(modifier = Modifier.height(2.dp))
                            if (isSelected) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Active",
                                        tint = MintReady,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Active",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MintReady)
                                    )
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
fun UpiPinBottomSheet(
    title: String,
    subtitle: String,
    amountLabel: String,
    bankLabel: String,
    onPinConfirmed: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pin by remember { mutableStateOf("") }
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "DEL")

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
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Secure UPI PIN",
                        tint = AmberPeach,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = amountLabel,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSans,
                        color = AmberPeach
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$subtitle · $bankLabel",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = "Enter 4-digit UPI PIN",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(4) { index ->
                    val filled = index < pin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (filled) AmberPeach else Color.Transparent)
                            .border(
                                width = 1.5.dp,
                                color = if (filled) AmberPeach else HairlineBorderStrong,
                                shape = CircleShape
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Numeric Keypad
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                keys.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { key ->
                            when (key) {
                                "" -> Spacer(modifier = Modifier.weight(1f).height(56.dp))
                                "DEL" -> Surface(
                                    onClick = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .testTag("pin_backspace"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardSurfaceInset,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Delete digit",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                else -> Surface(
                                    onClick = {
                                        if (pin.length < 4) {
                                            val updated = pin + key
                                            pin = updated
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(56.dp)
                                        .testTag("pin_key_$key"),
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardSurfaceElevated,
                                    border = BorderStroke(1.dp, HairlineBorder)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = PlusJakartaSans,
                                                fontWeight = FontWeight.SemiBold,
                                                color = TextPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { if (pin.length == 4) onPinConfirmed(pin) },
                enabled = pin.length == 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("pin_confirm_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPeach,
                    contentColor = TextOnAmber,
                    disabledContainerColor = BronzeBadgeBg,
                    disabledContentColor = TextMuted
                )
            ) {
                Text(
                    text = "Confirm via *99#",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (pin.length == 4) TextOnAmber else TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailSheet(
    transaction: TransactionEntity,
    onRetryWaiting: (TransactionEntity) -> Unit,
    onCancelWaiting: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isWaiting = transaction.status == TransactionStatus.WAITING
    val isFailed = transaction.status == TransactionStatus.FAILED
    val statusColor = when (transaction.status) {
        TransactionStatus.PAID, TransactionStatus.RECEIVED -> MintReady
        TransactionStatus.WAITING -> AmberPeach
        TransactionStatus.FAILED -> ErrorCoral
    }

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
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isWaiting -> BronzeBadgeBg
                            isFailed -> ErrorBg
                            else -> MintPillBg
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isWaiting -> Icons.Filled.HourglassTop
                        isFailed -> Icons.Filled.Close
                        else -> Icons.Filled.CheckCircle
                    },
                    contentDescription = transaction.status.label,
                    tint = statusColor,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = formatSignedInr(transaction.amountPaise, transaction.isCredit),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = PlusJakartaSans,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${transaction.counterpartyName} · ${transaction.status.label}",
                style = MaterialTheme.typography.bodyMedium.copy(color = statusColor)
            )

            Spacer(modifier = Modifier.height(20.dp))

            DarkBorderedCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                backgroundColor = CardSurfaceInset
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ReceiptRow("UPI ID", transaction.counterpartyUpi, mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    ReceiptRow("UTR Reference", transaction.utrRef, mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    ReceiptRow("Channel", transaction.channelLabel)
                    HorizontalDivider(color = HairlineBorder)
                    ReceiptRow("When", transaction.dateBucket)
                    if (transaction.note.isNotBlank()) {
                        HorizontalDivider(color = HairlineBorder)
                        ReceiptRow("Note", transaction.note)
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (isWaiting) {
                Button(
                    onClick = {
                        onRetryWaiting(transaction)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("retry_waiting_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPeach,
                        contentColor = TextOnAmber
                    )
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Check status & dispatch now", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onCancelWaiting(transaction)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cancel_waiting_button"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral)
                ) {
                    Text("Cancel queued payment")
                }
            } else {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPeach,
                        contentColor = TextOnAmber
                    )
                ) {
                    Text("Done", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, mono: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (mono) JetBrainsMono else PlusJakartaSans,
                fontSize = if (mono) 12.sp else 13.sp,
                color = TextPrimary
            )
        )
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
                    Text("Mini statement", style = MaterialTheme.typography.headlineSmall)
                    Text("$accountLabel · $balanceLabel", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            transactions.take(5).forEach { txn ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPeach,
                    contentColor = TextOnAmber
                )
            ) {
                Text("Open full history", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber))
            }
            Spacer(modifier = Modifier.height(12.dp))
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
                "Add a secondary UPI bank account for offline *99# routing",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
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
