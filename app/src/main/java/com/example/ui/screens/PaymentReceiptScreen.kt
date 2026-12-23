package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TransactionEntity
import com.example.data.model.TransactionStatus
import com.example.data.model.formatInr
import com.example.ui.components.DarkBorderedCard
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintPillBg
import com.example.ui.theme.MintPillBorder
import com.example.ui.theme.MintReady
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary

@Composable
fun PaymentReceiptScreen(
    transaction: TransactionEntity?,
    onDoneClick: () -> Unit,
    onViewHistoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }
    val scale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.7f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "receiptBadgeScale"
    )

    val isWaiting = transaction?.status == TransactionStatus.WAITING
    val accent = if (isWaiting) AmberPeach else MintReady

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .scale(scale)
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(if (isWaiting) BronzeBadgeBg else MintPillBg)
                    .border(2.dp, if (isWaiting) BronzeBadgeBorder else MintPillBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isWaiting) Icons.Filled.HourglassTop else Icons.Filled.Check,
                    contentDescription = if (isWaiting) "Queued offline" else "Payment successful",
                    tint = accent,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = if (isWaiting) "Queued offline" else "Payment sent",
                style = MaterialTheme.typography.headlineSmall.copy(color = accent)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatInr(transaction?.amountPaise ?: 0L),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontSize = 44.sp,
                    color = TextPrimary
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "to ${transaction?.counterpartyName ?: "Payee"}",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(28.dp))

            DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailLine("UPI ID", transaction?.counterpartyUpi ?: "-", mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    DetailLine("Reference", transaction?.utrRef ?: "-", mono = true)
                    HorizontalDivider(color = HairlineBorder)
                    DetailLine("Channel", transaction?.channelLabel ?: "*99# USSD")
                    if (!transaction?.note.isNullOrBlank()) {
                        HorizontalDivider(color = HairlineBorder)
                        DetailLine("Note", transaction?.note ?: "")
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = onDoneClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("receipt_done_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmberPeach,
                    contentColor = TextOnAmber
                )
            ) {
                Text(
                    text = "Back to Home",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = TextOnAmber,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onViewHistoryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, HairlineBorder)
            ) {
                Text("View in history", color = TextPrimary)
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String, mono: Boolean = false) {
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
                color = TextPrimary
            )
        )
    }
}
