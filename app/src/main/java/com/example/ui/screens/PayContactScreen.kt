package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.data.model.ContactEntity
import com.example.data.model.TransactionEntity
import com.example.data.model.formatInr
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.UpiPinBottomSheet
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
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

@Composable
fun PayContactScreen(
    contacts: List<ContactEntity>,
    activeAccount: BankAccountEntity?,
    initialName: String = "",
    initialUpi: String = "",
    initialAmount: String = "",
    offlineLimitRupees: Long = 5000L,
    onSwitchAccountClick: () -> Unit,
    onSubmitPayment: (
        payeeName: String,
        payeeUpi: String,
        amountRupees: Long,
        note: String,
        queueOffline: Boolean,
        onComplete: (TransactionEntity) -> Unit
    ) -> Unit,
    onPaymentDone: (TransactionEntity) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var payeeName by remember { mutableStateOf(initialName) }
    var payeeUpi by remember { mutableStateOf(initialUpi) }
    var amountText by remember { mutableStateOf(initialAmount) }
    var note by remember { mutableStateOf("") }
    var queueOffline by remember { mutableStateOf(false) }
    var showPinSheet by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val hasSelectedPayee = payeeUpi.isNotBlank()
    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) contacts
        else contacts.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.phone.contains(searchQuery, ignoreCase = true) ||
                it.upiId.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (hasSelectedPayee && initialUpi.isBlank()) {
                                payeeName = ""
                                payeeUpi = ""
                                validationError = null
                            } else {
                                onBackClick()
                            }
                        },
                        modifier = Modifier.testTag("pay_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = if (hasSelectedPayee) "Send money" else "Pay contact",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Offline via *99# USSD or SMS queue",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (!hasSelectedPayee) {
                    // Search / Manual UPI Entry
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Enter phone number or UPI ID", color = TextMuted) },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = AmberPeach)
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("contact_search_input"),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurface,
                            unfocusedContainerColor = CardSurface,
                            focusedBorderColor = AmberPeach,
                            unfocusedBorderColor = HairlineBorder,
                            cursorColor = AmberPeach
                        )
                    )

                    if (searchQuery.trim().length >= 5) {
                        Surface(
                            onClick = {
                                val raw = searchQuery.trim()
                                val normalizedUpi = if (raw.contains("@")) raw else "${raw.replace(" ", "")}@upi"
                                payeeName = if (raw.contains("@")) raw.substringBefore("@") else raw
                                payeeUpi = normalizedUpi
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = BronzeBadgeBg,
                            border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Pay \"$searchQuery\"", style = MaterialTheme.typography.titleSmall.copy(color = AmberPeach))
                                    Text("Tap to enter amount", style = MaterialTheme.typography.bodySmall)
                                }
                                Text("Continue →", style = MaterialTheme.typography.labelLarge.copy(color = AmberPeach))
                            }
                        }
                    }

                    // Favorites Row
                    Text(
                        text = "Frequent",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(contacts.filter { it.isFavorite }) { c ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        payeeName = c.name
                                        payeeUpi = c.upiId
                                    }
                                    .padding(vertical = 6.dp)
                                    .testTag("fav_contact_${c.initials}")
                            ) {
                                MonogramAvatar(initials = c.initials, size = 48.dp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = c.name.substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // All contacts list
                    DarkBorderedCard(cornerRadius = 24.dp) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredContacts.forEach { contact ->
                                Surface(
                                    onClick = {
                                        payeeName = contact.name
                                        payeeUpi = contact.upiId
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = CardSurfaceInset,
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("contact_row_${contact.initials}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MonogramAvatar(initials = contact.initials, size = 40.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(contact.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${contact.phone} · ${contact.upiId}",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = JetBrainsMono,
                                                    fontSize = 11.sp
                                                ),
                                                color = TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Payee Header Card
                    DarkBorderedCard(cornerRadius = 22.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonogramAvatar(
                                initials = payeeName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").ifEmpty { "PM" },
                                size = 46.dp,
                                filledAmber = true
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(payeeName.ifEmpty { "UPI Payee" }, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = payeeUpi,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = JetBrainsMono,
                                        color = AmberPeach
                                    )
                                )
                            }
                        }
                    }

                    // Big Amount Input Card
                    DarkBorderedCard(cornerRadius = 26.dp, backgroundColor = CardSurface) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Enter amount (Max ₹$offlineLimitRupees offline)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "₹",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = PlusJakartaSans,
                                        color = AmberPeach,
                                        fontSize = 38.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                BasicTextField(
                                    value = amountText,
                                    onValueChange = { raw ->
                                        val cleaned = raw.filter(Char::isDigit).take(6)
                                        amountText = cleaned
                                        validationError = null
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = PlusJakartaSans,
                                        fontSize = 42.sp,
                                        color = TextPrimary
                                    ),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    cursorBrush = SolidColor(AmberPeach),
                                    decorationBox = { inner ->
                                        if (amountText.isEmpty()) {
                                            Text(
                                                "0",
                                                style = MaterialTheme.typography.displayLarge.copy(
                                                    fontFamily = PlusJakartaSans,
                                                    fontSize = 42.sp,
                                                    color = TextMuted.copy(alpha = 0.4f)
                                                )
                                            )
                                        }
                                        inner()
                                    },
                                    modifier = Modifier.testTag("pay_amount_input")
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(100L, 250L, 500L, 1000L).forEach { preset ->
                                    Surface(
                                        onClick = {
                                            amountText = preset.toString()
                                            validationError = null
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (amountText == preset.toString()) BronzeBadgeBg else CardSurfaceInset,
                                        border = BorderStroke(
                                            1.dp,
                                            if (amountText == preset.toString()) AmberPeach else HairlineBorder
                                        ),
                                        modifier = Modifier.testTag("chip_amount_$preset")
                                    ) {
                                        Text(
                                            text = "₹$preset",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (amountText == preset.toString()) AmberPeach else TextSecondary
                                            ),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Note field
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Add a note (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = CardSurface,
                            unfocusedContainerColor = CardSurface,
                            focusedBorderColor = AmberPeach,
                            unfocusedBorderColor = HairlineBorder,
                            cursorColor = AmberPeach
                        )
                    )

                    // Queue offline toggle
                    DarkBorderedCard(cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(BronzeBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (queueOffline) Icons.Filled.HourglassTop else Icons.Filled.SignalCellularAlt,
                                    contentDescription = null,
                                    tint = if (queueOffline) AmberPeach else MintReady,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Queue offline if no signal",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (queueOffline) "Saved as Waiting for SMS retry" else "Instant *99# USSD dispatch",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Switch(
                                checked = queueOffline,
                                onCheckedChange = { queueOffline = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextOnAmber,
                                    checkedTrackColor = AmberPeach,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = CardSurfaceElevated
                                ),
                                modifier = Modifier.testTag("queue_offline_switch")
                            )
                        }
                    }

                    // Paying account pill
                    Surface(
                        onClick = onSwitchAccountClick,
                        shape = RoundedCornerShape(18.dp),
                        color = CardSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Bal: ${formatInr(activeAccount?.balancePaise ?: 0L)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Switch account", tint = TextSecondary)
                        }
                    }

                    if (validationError != null) {
                        Text(
                            text = validationError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            val amount = amountText.toLongOrNull() ?: 0L
                            when {
                                amount <= 0L -> validationError = "Enter an amount greater than ₹0"
                                amount > offlineLimitRupees -> validationError = "Exceeds offline limit of ₹$offlineLimitRupees"
                                activeAccount != null && !queueOffline && amount * 100L > activeAccount.balancePaise ->
                                    validationError = "Insufficient balance in ${activeAccount.bankCode}"
                                else -> showPinSheet = true
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("pay_proceed_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmberPeach,
                            contentColor = TextOnAmber
                        )
                    ) {
                        Text(
                            text = if (queueOffline) {
                                "Queue ₹${amountText.ifEmpty { "0" }} offline"
                            } else {
                                "Pay ₹${amountText.ifEmpty { "0" }} now"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextOnAmber,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    if (showPinSheet) {
        val amount = amountText.toLongOrNull() ?: 0L
        UpiPinBottomSheet(
            title = if (queueOffline) "Authorize Offline Queue" else "Authorize Payment",
            subtitle = "To $payeeName",
            amountLabel = "₹$amount",
            bankLabel = activeAccount?.shortChipLabel ?: "HDFC •• 4821",
            onPinConfirmed = {
                showPinSheet = false
                onSubmitPayment(
                    payeeName.ifEmpty { payeeUpi.substringBefore("@") },
                    payeeUpi,
                    amount,
                    note,
                    queueOffline,
                    onPaymentDone
                )
            },
            onDismiss = { showPinSheet = false }
        )
    }
}
