package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.PayMeshBackButton
import com.example.ui.components.PayMeshCapsuleButton
import com.example.ui.components.PayMeshOutlinedPillButton
import com.example.ui.components.iosPressScale
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.AmberPeachBright
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.CardSurfaceInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.HeroBurntAmber
import com.example.ui.theme.HeroCopperGlow
import com.example.ui.theme.InterFamily
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MintPillBg
import com.example.ui.theme.MintPillBorder
import com.example.ui.theme.MintReady
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private val WarmSetupAmber = Color(0xFFEA8E4C)
private val SelectedTileBg = Color(0xFF28190E)
private val SelectedTileBorder = Color(0xFFAD6834)

data class CarrierOption(
    val name: String,
    val hint: String
)

private val CarrierOptions = listOf(
    CarrierOption("Airtel", "Mobile signal"),
    CarrierOption("Jio", "Voice route"),
    CarrierOption("Vi", "Mobile signal"),
    CarrierOption("BSNL", "Mobile signal")
)

data class SetupBankTile(
    val displayName: String,
    val fullName: String,
    val code: String,
    val sampleLastFour: String
)

private val SetupBankTiles = listOf(
    SetupBankTile("SBI", "State Bank of India", "SBI", "1173"),
    SetupBankTile("HDFC", "HDFC Bank", "HDFC", "4821"),
    SetupBankTile("ICICI", "ICICI Bank", "ICICI", "9042"),
    SetupBankTile("Axis", "Axis Bank", "AXIS", "7734"),
    SetupBankTile("PNB", "Punjab National Bank", "PNB", "5518"),
    SetupBankTile("Bank of\nBaroda", "Bank of Baroda", "BOB", "6104"),
    SetupBankTile("Canara", "Canara Bank", "CAN", "2095"),
    SetupBankTile("Kotak", "Kotak Mahindra Bank", "KOTAK", "3209"),
    SetupBankTile("Federal", "Federal Bank", "FED", "1836"),
    SetupBankTile("Other", "Other Bank", "BANK", "4012")
)

private fun normalizeCarrier(label: String?): String {
    val clean = label?.trim().orEmpty()
    return CarrierOptions.firstOrNull { clean.contains(it.name, ignoreCase = true) }?.name ?: "Jio"
}

/** Screen 06: Choose Bank + Carrier (Airtel / Jio / Vi / BSNL only, no SIM 1 / SIM 2) */
@Composable
fun SetupBankCarrierScreen(
    selectedAccount: BankAccountEntity?,
    selectedCarrierName: String,
    onSelectCarrier: (String) -> Unit,
    onSelectBankAndCarrier: (bankName: String, bankCode: String, lastFour: String, carrierName: String) -> Unit,
    onOpenMoreBanks: () -> Unit,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var carrier by remember(selectedCarrierName) { mutableStateOf(normalizeCarrier(selectedCarrierName)) }
    var selectedBankCode by remember { mutableStateOf(selectedAccount?.bankCode ?: "HDFC") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredBanks = remember(searchQuery) {
        if (searchQuery.isBlank()) SetupBankTiles
        else SetupBankTiles.filter {
            it.displayName.contains(searchQuery, ignoreCase = true) ||
                it.fullName.contains(searchQuery, ignoreCase = true) ||
                it.code.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
        ) {
            // Top bar: Back circle | Title + Subtitle | SETUP tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    PayMeshBackButton(onClick = onBackClick, testTag = "setup_06_back")
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Choose bank + network",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.5.sp,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Pick your mobile network and bank once.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFamily,
                                fontSize = 12.5.sp,
                                color = TextSecondary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "STEP 06",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        letterSpacing = 0.8.sp,
                        color = AmberPeach
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Carrier name selector (Airtel / Jio / Vi / BSNL only — zero SIM 1 / SIM 2)
            Text(
                text = "Mobile network",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    fontSize = 13.sp
                ),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CarrierOptions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { option ->
                            val isSelected = carrier == option.name
                            CarrierSelectorCard(
                                name = option.name,
                                selected = isSelected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    carrier = option.name
                                    onSelectCarrier(option.name)
                                },
                                testTag = "setup_carrier_${option.name.lowercase()}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Outer Frosted Card with Search + 2-column 10-bank pill grid
            DarkBorderedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                cornerRadius = 28.dp,
                backgroundColor = Color(0xCC110D0A),
                borderColor = HairlineBorderStrong.copy(alpha = 0.65f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    // Search pill input
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF0A0705),
                        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search bank",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = InterFamily,
                                    color = TextPrimary,
                                    fontSize = 14.5.sp
                                ),
                                cursorBrush = SolidColor(AmberPeach),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Search your bank",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = InterFamily,
                                                color = TextSecondary.copy(alpha = 0.75f),
                                                fontSize = 14.5.sp
                                            )
                                        )
                                    }
                                    inner()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("setup_bank_search")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2-Column Bank Pill Grid
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        filteredBanks.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { bank ->
                                    val isSelected = selectedBankCode.equals(bank.code, ignoreCase = true)
                                    BankPillTile(
                                        bank = bank,
                                        selected = isSelected,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            if (bank.code == "BANK") {
                                                onOpenMoreBanks()
                                            } else {
                                                selectedBankCode = bank.code
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Compact inline setup workflow help hint
            SetupHelpHintStrip(
                text = "Next: enable Scan & pay, then run a quick ₹1 test."
            )

            Spacer(modifier = Modifier.height(12.dp))

            PayMeshCapsuleButton(
                label = "Continue",
                onClick = {
                    val chosen = SetupBankTiles.firstOrNull {
                        it.code.equals(selectedBankCode, ignoreCase = true)
                    } ?: SetupBankTiles.first()
                    onSelectBankAndCarrier(
                        chosen.fullName,
                        chosen.code,
                        chosen.sampleLastFour,
                        carrier
                    )
                    onContinueClick()
                },
                testTag = "setup_bank_continue"
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CarrierSelectorCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) SelectedTileBg.copy(alpha = 0.94f) else Color(0xCC110D0A),
        label = "carrierBgColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SelectedTileBorder else HairlineBorderStrong.copy(alpha = 0.55f),
        label = "carrierBorderColor"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .iosPressScale(interactionSource, 0.955f)
            .height(58.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.25.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.SignalCellularAlt,
                    contentDescription = name,
                    tint = if (selected) AmberPeach else TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = TextPrimary
                    ),
                    maxLines = 1
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Selected",
                    tint = AmberPeach,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .border(1.4.dp, HairlineBorderStrong, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun BankPillTile(
    bank: SetupBankTile,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (selected) SelectedTileBg else Color(0xCC0C0907),
        label = "bankTileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SelectedTileBorder else HairlineBorderStrong.copy(alpha = 0.55f),
        label = "bankTileBorder"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .iosPressScale(interactionSource, 0.96f)
            .height(56.dp)
            .testTag("setup_bank_${bank.code}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.25.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = bank.displayName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary
                ),
                maxLines = 2,
                textAlign = if (bank.displayName.contains("\n")) TextAlign.Center else TextAlign.Start,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = if (selected) "Selected" else "Available",
                tint = AmberPeach.copy(alpha = if (selected) 1f else 0.9f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

/** Screen 07: Setup Payments — Scan and pay / Pay a contact with Not set up / Ready + workflow help */
@Composable
fun SetupPaymentsScreen(
    activeAccount: BankAccountEntity?,
    carrierName: String,
    scanAndPayReady: Boolean,
    payContactReady: Boolean,
    onScanAndPayClick: () -> Unit,
    onPayContactClick: () -> Unit,
    onFinishSetupClick: () -> Unit,
    onSkipClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val carrier = normalizeCarrier(carrierName)
    val chipLabel = if (activeAccount != null) {
        "${activeAccount.bankCode}  ·  $carrier"
    } else {
        "HDFC  ·  $carrier"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f)
        ) {
            // Top Row: Back button + Bank · Carrier pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PayMeshBackButton(onClick = onBackClick, testTag = "setup_07_back")
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x8814100C),
                    border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = chipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.6.sp,
                            color = TextPrimary.copy(alpha = 0.92f)
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.45f))

            // Two-tone big headline
            Text(
                text = "Finish",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 39.sp,
                    lineHeight = 43.sp,
                    letterSpacing = (-1.0).sp,
                    color = TextPrimary
                )
            )
            Text(
                text = "setup.",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 39.sp,
                    lineHeight = 43.sp,
                    letterSpacing = (-1.0).sp,
                    color = WarmSetupAmber
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Enable both ways to pay without internet.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = InterFamily,
                    fontSize = 15.sp,
                    color = TextSecondary.copy(alpha = 0.9f)
                )
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Card 1: Scan and pay
            SetupPaymentMethodCard(
                title = "Scan and pay",
                subtitle = "Pay any shop QR code",
                icon = Icons.Outlined.QrCode2,
                isReady = scanAndPayReady,
                statusText = if (scanAndPayReady) "Ready" else "Not set up",
                iconBoxBg = if (scanAndPayReady) MintPillBg else BronzeBadgeBg,
                iconBoxBorder = if (scanAndPayReady) MintPillBorder else SelectedTileBorder.copy(alpha = 0.65f),
                iconTint = if (scanAndPayReady) MintReady else AmberPeach,
                onClick = onScanAndPayClick,
                testTag = "setup_scan_and_pay_card"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Card 2: Pay a contact
            SetupPaymentMethodCard(
                title = "Pay a contact",
                subtitle = "Send to number or UPI ID",
                icon = Icons.Outlined.PersonOutline,
                isReady = payContactReady,
                statusText = if (payContactReady) "Ready" else "Not set up",
                iconBoxBg = if (payContactReady) MintPillBg else BronzeBadgeBg,
                iconBoxBorder = if (payContactReady) MintPillBorder else SelectedTileBorder.copy(alpha = 0.65f),
                iconTint = if (payContactReady) MintReady else AmberPeach,
                onClick = onPayContactClick,
                testTag = "setup_pay_contact_card"
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Setup Help Workflow Guide Card
            DarkBorderedCard(
                cornerRadius = 22.dp,
                backgroundColor = Color(0x99120D0A),
                borderColor = HairlineBorderStrong.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Setup help",
                            tint = AmberPeach,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "How setup works",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                        )
                    }
                    Text(
                        text = "1. Tap either option  ·  2. Complete quick bank setup  ·  3. Confirm with a ₹1 test.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = InterFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = TextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PayMeshCapsuleButton(
                label = if (scanAndPayReady && payContactReady) "Run ₹1 setup test" else "Set up now",
                onClick = onFinishSetupClick,
                testTag = "setup_payments_finish"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSkipClick)
                    .padding(vertical = 10.dp)
                    .testTag("setup_payments_skip"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Skip for now",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.5.sp,
                        color = TextPrimary.copy(alpha = 0.9f)
                    )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SetupPaymentMethodCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isReady: Boolean,
    statusText: String,
    iconBoxBg: Color,
    iconBoxBorder: Color,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    DarkBorderedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        cornerRadius = 26.dp,
        backgroundColor = Color(0xCC110D0A),
        borderColor = HairlineBorderStrong.copy(alpha = 0.65f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(iconBoxBg)
                    .border(1.dp, iconBoxBorder, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        color = TextPrimary
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = InterFamily,
                        fontSize = 13.sp,
                        color = TextSecondary
                    ),
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isReady) MintPillBg else Color(0xFF0A0705),
                border = BorderStroke(
                    1.dp,
                    if (isReady) MintPillBorder else HairlineBorderStrong.copy(alpha = 0.8f)
                )
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = InterFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = if (isReady) MintReady else TextPrimary.copy(alpha = 0.85f)
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

/**
 * Clean full-screen iOS-style Setup Calling Popup shown between Screen 07 and Screen 08.
 * UI only: no technical codes, no dialpad, no in-app PIN input.
 */
@Composable
fun SetupCallingFullScreenPopup(
    activeAccount: BankAccountEntity?,
    carrierName: String,
    targetMethodLabel: String,
    onCompleteToTest: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val carrier = normalizeCarrier(carrierName)
    var stage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(1400)
        stage = 1
        delay(1600)
        stage = 2
    }

    val infinite = rememberInfiniteTransition(label = "setupFullPulse")
    val pulseScale by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "setupPulseScale"
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "setupPulseAlpha"
    )

    val statusText = when (stage) {
        0 -> "Connecting on $carrier"
        1 -> "Confirming with your bank"
        else -> "Ready for ₹1 test"
    }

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
                        center = Offset(size.width * 0.5f, size.height * 0.40f),
                        radius = size.width * 0.96f
                    ),
                    radius = size.width * 0.96f,
                    center = Offset(size.width * 0.5f, size.height * 0.40f)
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Subtle iOS pill header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x6616100C),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = targetMethodLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSans,
                            color = TextSecondary,
                            fontSize = 12.sp
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x6616100C),
                    border = BorderStroke(1.dp, SelectedTileBorder.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "${activeAccount?.bankCode ?: "HDFC"} · $carrier",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            color = AmberPeach,
                            fontSize = 11.5.sp
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            // Center clean pulsing orb + "Setting up…"
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(168.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(148.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(AmberPeach.copy(alpha = pulseAlpha))
                    )
                    Box(
                        modifier = Modifier
                            .size(98.dp)
                            .clip(CircleShape)
                            .background(BronzeBadgeBg)
                            .border(2.dp, AmberPeachBright.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (stage < 2) Icons.Outlined.Call else Icons.Outlined.CheckCircle,
                            contentDescription = statusText,
                            tint = if (stage < 2) AmberPeach else MintReady,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = TextPrimary)) { append("Setting ") }
                        withStyle(SpanStyle(color = WarmSetupAmber)) { append("up…") }
                    },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 38.sp,
                        letterSpacing = (-0.9).sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        color = AmberPeachBright
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 3-step clean progress dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { idx ->
                        val active = idx <= stage
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 24.dp else 7.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (stage == 2 && active) MintReady
                                    else if (active) AmberPeach
                                    else Color(0xFF4A3B31)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x7014100C),
                    border = BorderStroke(1.dp, MintPillBorder.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = "Protected",
                            tint = MintReady,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "PIN stays with your bank",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextPrimary.copy(alpha = 0.92f),
                                fontSize = 12.5.sp
                            )
                        )
                    }
                }
            }

            // Bottom UI controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PayMeshCapsuleButton(
                    label = if (stage < 2) "Continue to ₹1 test" else "Start ₹1 test",
                    onClick = onCompleteToTest,
                    testTag = "setup_calling_continue"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCancelClick)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge.copy(color = TextMuted)
                    )
                }
            }
        }
    }
}

/** Screen 08: Setup Test ₹1 — clean iOS-feel test flow before Home (09) */
@Composable
fun SetupTestScreen(
    activeAccount: BankAccountEntity?,
    carrierName: String,
    onBackClick: () -> Unit,
    onRunOneRupeeTestClick: () -> Unit,
    onAlreadySetUpClick: () -> Unit,
    onNotWorkingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val carrier = normalizeCarrier(carrierName)
    var completedCount by remember { mutableIntStateOf(2) }
    val allDone = completedCount >= 3

    LaunchedEffect(Unit) {
        delay(2200)
        completedCount = 3
    }

    val infinite = rememberInfiniteTransition(label = "setupTestSync")
    val spinAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "syncSpin"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )

    val accountDesc = if (activeAccount != null) {
        "Ready to test ${activeAccount.bankCode} •• ${activeAccount.lastFour} on $carrier"
    } else {
        "Ready to test HDFC •• 4821 on $carrier"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Back circle + SETUP TEST ₹1 pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PayMeshBackButton(onClick = onBackClick, testTag = "setup_08_back")
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x8814100C),
                    border = BorderStroke(
                        1.dp,
                        if (allDone) MintPillBorder else SelectedTileBorder.copy(alpha = 0.72f)
                    )
                ) {
                    Text(
                        text = if (allDone) "TEST ₹1 READY" else "CHECKING LINK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.9.sp,
                            color = if (allDone) MintReady else AmberPeach
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Concentric warm halo rings around sync icon
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .drawBehind {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    HeroCopperGlow.copy(alpha = 0.35f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.minDimension * 0.65f * haloScale
                            ),
                            radius = size.minDimension * 0.65f * haloScale,
                            center = center
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .scale(haloScale)
                        .clip(CircleShape)
                        .border(1.dp, SelectedTileBorder.copy(alpha = 0.48f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(98.dp)
                        .clip(CircleShape)
                        .border(1.dp, SelectedTileBorder.copy(alpha = 0.62f), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF472A14),
                                    Color(0xFF28180D)
                                )
                            )
                        )
                        .border(1.dp, SelectedTileBorder.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Outlined.CheckCircle else Icons.Outlined.Sync,
                        contentDescription = if (allDone) "Ready for ₹1 test" else "Checking link",
                        tint = if (allDone) MintReady else AmberPeach,
                        modifier = Modifier
                            .size(32.dp)
                            .rotate(if (allDone) 0f else spinAngle)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Two-tone headline: "Setup Test ₹1"
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) { append("Setup Test ") }
                    withStyle(SpanStyle(color = WarmSetupAmber)) { append("₹1") }
                },
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 36.sp,
                    letterSpacing = (-0.9).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = accountDesc,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = InterFamily,
                    fontSize = 14.5.sp,
                    color = TextSecondary
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Single rounded card with 3 rows + hairline dividers
            DarkBorderedCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 26.dp,
                backgroundColor = Color(0xCC110D0A),
                borderColor = HairlineBorderStrong.copy(alpha = 0.65f)
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                    SetupStatusRow(
                        label = "Checking $carrier",
                        isDone = completedCount >= 1
                    )
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.8f))
                    SetupStatusRow(
                        label = "Connecting to bank",
                        isDone = completedCount >= 2
                    )
                    HorizontalDivider(color = HairlineBorder.copy(alpha = 0.8f))
                    SetupStatusRow(
                        label = "₹1 test ready",
                        isDone = completedCount >= 3
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            SetupHelpHintStrip(
                text = "Try a ₹1 self-test to confirm everything works before paying shops."
            )

            Spacer(modifier = Modifier.weight(1f))

            // Primary: Run ₹1 test (UI preview) + Secondary: It's already set up / It isn't working
            PayMeshCapsuleButton(
                label = "Run ₹1 test",
                onClick = onRunOneRupeeTestClick,
                testTag = "setup_test_run_1_rupee"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PayMeshOutlinedPillButton(
                    label = "It’s already set up",
                    onClick = onAlreadySetUpClick,
                    height = 50.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "setup_test_finish"
                )
                PayMeshOutlinedPillButton(
                    label = "It isn’t working",
                    onClick = onNotWorkingClick,
                    textColor = TextSecondary,
                    borderColor = HairlineBorder,
                    height = 50.dp,
                    modifier = Modifier.weight(1f),
                    testTag = "setup_test_not_working"
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SetupHelpHintStrip(text: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0x88140F0B),
        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = AmberPeach,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = InterFamily,
                    color = TextSecondary,
                    fontSize = 12.5.sp
                )
            )
        }
    }
}

@Composable
private fun SetupStatusRow(
    label: String,
    isDone: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isDone) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Done",
                    tint = MintReady,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .border(1.7.dp, AmberPeach, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "Working",
                        tint = AmberPeach,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.5.sp,
                    color = TextPrimary
                )
            )
        }
        Text(
            text = if (isDone) "DONE" else "WORKING",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                letterSpacing = 0.9.sp,
                color = if (isDone) MintReady else AmberPeach
            )
        )
    }
}
