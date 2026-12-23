package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.data.model.ConfirmationMode
import com.example.data.model.PaySource
import com.example.data.model.PendingPaymentDraft
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.computeInitials
import com.example.data.model.formatInr
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.PayMeshBackButton
import com.example.ui.components.PayMeshCapsuleButton
import com.example.ui.components.PayMeshOutlinedPillButton
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.AmberPeachBright
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CardSurfaceInset
import com.example.ui.theme.ErrorBg
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HeroBurntAmber
import com.example.ui.theme.HeroCopperGlow
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintPillBg
import com.example.ui.theme.MintPillBorder
import com.example.ui.theme.MintReady
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/** Screen 14: After Scan (Payee verified + amount + wrapping rupee chips + sticky Continue) */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AfterScanScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    offlineLimitRupees: Long,
    onContinue: (PendingPaymentDraft) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amountText by remember(draft.amountRupees) {
        mutableStateOf(if (draft.amountRupees > 0) draft.amountRupees.toString() else "")
    }
    var note by remember(draft.note) { mutableStateOf(draft.note) }
    var warning by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PayMeshBackButton(onClick = onBackClick, testTag = "after_scan_back")
                Spacer(modifier = Modifier.width(12.dp))
                Text("Pay merchant", style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold))
            }

            // Payee card
            DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MonogramAvatar(initials = computeInitials(draft.payeeName), size = 48.dp, filledAmber = true)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(draft.payeeName.ifEmpty { "Merchant" }, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = draft.payeeUpi,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
                        )
                    }
                }
            }

            // Amount card
            DarkBorderedCard(cornerRadius = 26.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Amount in whole rupees", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("₹", style = MaterialTheme.typography.displayLarge.copy(color = AmberPeach, fontSize = 38.sp))
                        Spacer(modifier = Modifier.width(6.dp))
                        BasicTextField(
                            value = amountText,
                            onValueChange = { raw ->
                                amountText = raw.filter(Char::isDigit).take(6)
                                warning = null
                            },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, color = TextPrimary),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            cursorBrush = SolidColor(AmberPeach),
                            decorationBox = { inner ->
                                if (amountText.isEmpty()) {
                                    Text("0", style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp, color = TextMuted.copy(alpha = 0.4f)))
                                }
                                inner()
                            },
                            modifier = Modifier.testTag("after_scan_amount_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(50L, 100L, 200L, 500L, 1000L).forEach { chip ->
                            val selected = amountText == chip.toString()
                            Surface(
                                onClick = {
                                    amountText = chip.toString()
                                    warning = null
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) BronzeBadgeBg else CardSurfaceInset,
                                border = BorderStroke(1.dp, if (selected) AmberPeach else HairlineBorder)
                            ) {
                                Text(
                                    text = "₹$chip",
                                    style = MaterialTheme.typography.labelLarge.copy(color = if (selected) AmberPeach else TextSecondary),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface,
                    focusedBorderColor = AmberPeach,
                    unfocusedBorderColor = HairlineBorder,
                    cursorColor = AmberPeach
                )
            )

            if (warning != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorBg,
                    border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f))
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ErrorCoral, modifier = Modifier.size(18.dp))
                        Text(warning!!, style = MaterialTheme.typography.bodySmall.copy(color = ErrorCoral))
                    }
                }
            }
        }

        // Sticky bottom Continue CTA
        Surface(
            color = ObsidianBg.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, HairlineBorder.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                PayMeshCapsuleButton(
                    label = "Continue",
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        when {
                            amt <= 0L -> warning = "Enter an amount in whole rupees."
                            amt > offlineLimitRupees -> warning = "Maximum limit per payment is ₹$offlineLimitRupees."
                            activeAccount != null && amt * 100L > activeAccount.balancePaise -> warning = "Amount exceeds balance in ${activeAccount.bankCode}."
                            else -> onContinue(draft.copy(amountRupees = amt, note = note.trim(), source = PaySource.QR))
                        }
                    },
                    modifier = Modifier.widthIn(max = 540.dp),
                    testTag = "after_scan_continue_button"
                )
            }
        }
    }
}

/** Screens 15 & 20: Confirm Payment / Confirm Contact Payment (no dialpad codes, no in-app PIN) */
@Composable
fun ConfirmPaymentScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    confirmationMode: ConfirmationMode,
    onSwitchBankClick: () -> Unit,
    onConfirmAndCall: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isContact = draft.source != PaySource.QR

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp).weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PayMeshBackButton(onClick = onBackClick, testTag = "confirm_pay_back")
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isContact) "Confirm contact payment" else "Confirm payment",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold)
                )
            }

            // Big centered review card
            DarkBorderedCard(cornerRadius = 28.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MonogramAvatar(initials = computeInitials(draft.payeeName.ifEmpty { draft.payeePhone }), size = 56.dp, filledAmber = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(draft.payeeName.ifEmpty { draft.payeePhone }, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (draft.payeePhone.isNotBlank()) "+91 ${draft.payeePhone}" else draft.payeeUpi,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = formatInr(draft.amountRupees * 100L),
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = PlusJakartaSans, fontSize = 44.sp)
                    )
                    if (draft.note.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Note: ${draft.note}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            // Paying account selector
            Surface(
                onClick = onSwitchBankClick,
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(activeAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1", style = MaterialTheme.typography.titleSmall)
                        Text("Balance: ${formatInr(activeAccount?.balancePaise ?: 0L)}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Switch bank", tint = TextSecondary)
                }
            }

            // Bank PIN safety assurance (never asks/stores PIN inside app)
            DarkBorderedCard(cornerRadius = 20.dp, backgroundColor = CardSurfaceInset) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = MintReady, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "Enter UPI PIN only with your bank",
                            style = MaterialTheme.typography.titleSmall.copy(color = MintReady)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "PayMesh connects automatically over mobile signal and never sees or stores your PIN. Confirmation: ${confirmationMode.shortLabel}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PayMeshCapsuleButton(
                label = "Continue",
                onClick = onConfirmAndCall,
                testTag = "confirm_pay_auto_call_button"
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

/**
 * Screen 16: Clean Full-Screen Paying Popup
 * Exact rules:
 * - Full-screen gradient + pulse animation
 * - "Paying…", payee, amount big, bank + SIM small
 * - Status ONLY: Connecting to bank / Filling details automatically / Waiting for bank confirmation / Do not pay again
 * - NO technical codes, NO dialpad, NO in-app PIN input
 */
@Composable
fun PayingPopupScreen(
    draft: PendingPaymentDraft,
    activeAccount: BankAccountEntity?,
    onConfirmed: (TransactionEntity) -> Unit,
    onWaiting: (TransactionEntity) -> Unit,
    onFailed: () -> Unit,
    onFinishOutcome: (TransactionStatus, String, String, (TransactionEntity) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    // 0 = Connecting to bank (1–2s dial + connecting), 1 = Filling details automatically, 2 = Waiting for bank confirmation
    var stage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(2200)
        stage = 1
        delay(2400)
        stage = 2
    }

    val statusText = when (stage) {
        0 -> "Connecting to bank"
        1 -> "Filling details automatically"
        else -> "Waiting for bank confirmation"
    }

    val infinite = rememberInfiniteTransition(label = "payingPulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroCopperGlow.copy(alpha = 0.72f),
                            HeroBurntAmber.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.42f),
                        radius = size.width * 0.95f
                    ),
                    radius = size.width * 0.95f,
                    center = Offset(size.width * 0.5f, size.height * 0.42f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Pulsing ring orb
                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(AmberPeach.copy(alpha = pulseAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(BronzeBadgeBg)
                            .border(2.dp, AmberPeachBright.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Paying securely",
                            tint = AmberPeach,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = "Paying…",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = PlusJakartaSans,
                        color = AmberPeachBright
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = draft.payeeName.ifEmpty { draft.payeePhone },
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = formatInr(draft.amountRupees * 100L),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x6616100C),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = activeAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1",
                        style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(34.dp))

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        color = TextPrimary
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Prominent clean warning pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x88331B0E),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Do not pay again",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = AmberPeach,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }
            }

            // Clean outcome resolution buttons so the user can test bank confirmation paths without a live cellular bank call
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onFinishOutcome(TransactionStatus.PAID, "Confirmed by bank SMS", "") { txn ->
                            onConfirmed(txn)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("popup_bank_confirmed"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = MintPillBg, contentColor = MintReady),
                    border = BorderStroke(1.dp, MintPillBorder)
                ) {
                    Text("Bank confirmed payment", style = MaterialTheme.typography.labelLarge.copy(color = MintReady))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onFinishOutcome(TransactionStatus.WAITING, "Bank confirmation pending", "") { txn ->
                                onWaiting(txn)
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("popup_still_waiting"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                    ) {
                        Text("Weak signal · Wait", style = MaterialTheme.typography.labelMedium.copy(color = AmberPeach))
                    }
                    OutlinedButton(
                        onClick = {
                            onFinishOutcome(TransactionStatus.FAILED, "Bank call interrupted", "Bank confirmation did not arrive in time.") {
                                onFailed()
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp).testTag("popup_failed"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.45f))
                    ) {
                        Text("Call failed", style = MaterialTheme.typography.labelMedium.copy(color = ErrorCoral))
                    }
                }
            }
        }
    }
}

/** Screen 17: Payment Success */
@Composable
fun PaymentSuccessScreen(
    transaction: TransactionEntity?,
    onDoneClick: () -> Unit,
    onViewDetailsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val scale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "successScale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MintPillBg)
                    .border(2.dp, MintPillBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Payment successful", tint = MintReady, modifier = Modifier.size(42.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text("Payment successful", style = MaterialTheme.typography.headlineSmall.copy(color = MintReady))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatInr(transaction?.amountPaise ?: 0L),
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = PlusJakartaSans, fontSize = 46.sp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("to ${transaction?.counterpartyName ?: "Payee"}", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
            Spacer(modifier = Modifier.height(26.dp))

            DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoLine("Status", transaction?.verificationSource ?: "Confirmed by bank SMS", valueColor = MintReady)
                    HorizontalDivider(color = HairlineBorder)
                    InfoLine("UPI ID", transaction?.counterpartyUpi ?: "-", mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    InfoLine("Reference", transaction?.utrRef ?: "-", mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    InfoLine("Route", transaction?.channelLabel ?: "Bank call · SIM 1")
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            PayMeshCapsuleButton(
                label = "Done",
                onClick = onDoneClick,
                testTag = "success_done_button"
            )
            Spacer(modifier = Modifier.height(10.dp))
            PayMeshOutlinedPillButton(
                label = "View details",
                onClick = onViewDetailsClick,
                height = 52.dp,
                testTag = "success_details_button"
            )
        }
    }
}

/** Screen 21: Payment Failed */
@Composable
fun PaymentFailedScreen(
    draft: PendingPaymentDraft,
    reason: String,
    onRetryClick: () -> Unit,
    onCheckBalanceClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(ErrorBg)
                    .border(2.dp, ErrorCoral.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Payment failed", tint = ErrorCoral, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text("Payment not completed", style = MaterialTheme.typography.headlineSmall.copy(color = ErrorCoral))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatInr(draft.amountRupees * 100L),
                style = MaterialTheme.typography.displayLarge.copy(fontFamily = PlusJakartaSans, fontSize = 44.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(reason, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)

            Spacer(modifier = Modifier.height(22.dp))
            DarkBorderedCard(cornerRadius = 20.dp, backgroundColor = CardSurface) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Check your bank balance before paying again to avoid a duplicate transfer.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextPrimary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            PayMeshCapsuleButton(
                label = "Try again",
                onClick = onRetryClick,
                testTag = "failed_retry_button"
            )
            Spacer(modifier = Modifier.height(10.dp))
            PayMeshOutlinedPillButton(
                label = "Check bank balance",
                onClick = onCheckBalanceClick,
                textColor = AmberPeach,
                borderColor = AmberPeach.copy(alpha = 0.45f),
                height = 52.dp,
                testTag = "failed_check_balance_button"
            )
            Spacer(modifier = Modifier.height(8.dp))
            PayMeshOutlinedPillButton(
                label = "Back to Home",
                onClick = onHomeClick,
                textColor = TextSecondary,
                borderColor = HairlineBorder,
                height = 50.dp,
                testTag = "failed_home_button"
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String, mono: Boolean = false, valueColor: Color = TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        Text(
            value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = if (mono) JetBrainsMono else PlusJakartaSans,
                color = valueColor
            )
        )
    }
}
