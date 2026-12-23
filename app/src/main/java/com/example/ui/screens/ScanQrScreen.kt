package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.data.model.DefaultMerchantQrPresets
import com.example.data.model.MerchantQrPreset
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.OfflineModeBadge
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.CardSurfaceInset
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScanQrScreen(
    activeAccount: BankAccountEntity?,
    onMerchantQrSelected: (MerchantQrPreset) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMyQr by remember { mutableStateOf(false) }
    var torchOn by remember { mutableStateOf(false) }
    var galleryStatus by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            galleryStatus = "QR image loaded · Tap a merchant below or confirm"
            onMerchantQrSelected(DefaultMerchantQrPresets.first())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("scan_qr_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                OfflineModeBadge(label = "Offline QR Ready")
                IconButton(
                    onClick = { torchOn = !torchOn },
                    modifier = Modifier.testTag("scan_qr_torch_button")
                ) {
                    Icon(
                        imageVector = if (torchOn) Icons.Filled.FlashlightOn else Icons.Filled.FlashlightOff,
                        contentDescription = if (torchOn) "Turn off flashlight" else "Turn on flashlight",
                        tint = if (torchOn) AmberPeach else TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mode switcher: Scan QR | My QR
            Surface(
                shape = RoundedCornerShape(50),
                color = CardSurface,
                border = BorderStroke(1.dp, HairlineBorder),
                modifier = Modifier.fillMaxWidth(0.76f)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    QrModePill(
                        label = "Scan QR",
                        icon = Icons.Filled.QrCodeScanner,
                        selected = !showMyQr,
                        onClick = { showMyQr = false },
                        modifier = Modifier.weight(1f)
                    )
                    QrModePill(
                        label = "My QR",
                        icon = Icons.Filled.QrCode2,
                        selected = showMyQr,
                        onClick = { showMyQr = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!showMyQr) {
                // Viewfinder Card
                ScanViewfinderBox(
                    torchOn = torchOn,
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = galleryStatus ?: "Align any UPI QR code inside the frame",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (galleryStatus != null) AmberPeach else TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Gallery picker button (zero-permission PickVisualMedia)
                Surface(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(50),
                    color = CardSurfaceElevated,
                    border = BorderStroke(1.dp, HairlineBorderStrong),
                    modifier = Modifier.testTag("pick_qr_gallery_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = "Pick QR from gallery",
                            tint = AmberPeach,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Upload QR from gallery",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Instant Merchant QR Presets for smooth offline demo testing
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Detected nearby QR codes",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(DefaultMerchantQrPresets) { preset ->
                            DarkBorderedCard(
                                cornerRadius = 18.dp,
                                backgroundColor = CardSurface,
                                onClick = { onMerchantQrSelected(preset) },
                                modifier = Modifier.testTag("qr_preset_${preset.initials}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(BronzeBadgeBg)
                                            .border(1.dp, BronzeBadgeBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = preset.initials,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = AmberPeach,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = preset.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${preset.category} · ₹${preset.defaultAmountRupees}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                // My QR Display for receiving payments offline
                val upiId = activeAccount?.upiId ?: "arjun.k@hdfcbank"
                val bankLabel = activeAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1"

                DarkBorderedCard(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    cornerRadius = 28.dp,
                    backgroundColor = CardSurface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Arjun Kulkarni",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = upiId,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMono,
                                color = AmberPeach
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Box(
                            modifier = Modifier
                                .size(216.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xFFF6F1EC))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DeterministicQrCanvas(
                                payload = upiId,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = bankLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBackClick,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberPeach,
                        contentColor = TextOnAmber
                    )
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextOnAmber,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun QrModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(42.dp),
        shape = RoundedCornerShape(50),
        color = if (selected) AmberPeach else Color.Transparent
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) TextOnAmber else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    color = if (selected) TextOnAmber else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}

@Composable
private fun ScanViewfinderBox(
    torchOn: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val lineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineFraction"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(30.dp))
            .background(if (torchOn) Color(0xFF1F1711) else CardSurfaceInset)
            .border(1.dp, HairlineBorder, RoundedCornerShape(30.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            val w = size.width
            val h = size.height
            val corner = 34.dp.toPx()
            val stroke = 4.dp.toPx()

            // Corner brackets in warm amber-peach
            // Top-left
            drawLine(AmberPeach, Offset(0f, corner), Offset(0f, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(AmberPeach, Offset(0f, 0f), Offset(corner, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
            // Top-right
            drawLine(AmberPeach, Offset(w - corner, 0f), Offset(w, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(AmberPeach, Offset(w, 0f), Offset(w, corner), strokeWidth = stroke, cap = StrokeCap.Round)
            // Bottom-left
            drawLine(AmberPeach, Offset(0f, h - corner), Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(AmberPeach, Offset(0f, h), Offset(corner, h), strokeWidth = stroke, cap = StrokeCap.Round)
            // Bottom-right
            drawLine(AmberPeach, Offset(w - corner, h), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
            drawLine(AmberPeach, Offset(w, h - corner), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)

            // Animated horizontal scan laser line
            val y = h * lineFraction
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, AmberPeach.copy(alpha = 0.22f), Color.Transparent),
                    startY = y - 24.dp.toPx(),
                    endY = y + 24.dp.toPx()
                ),
                topLeft = Offset(8.dp.toPx(), y - 24.dp.toPx()),
                size = Size(w - 16.dp.toPx(), 48.dp.toPx())
            )
            drawLine(
                color = AmberPeach,
                start = Offset(10.dp.toPx(), y),
                end = Offset(w - 10.dp.toPx(), y),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Subtle center target reticle hint
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, AmberPeach.copy(alpha = 0.16f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.QrCode2,
                contentDescription = null,
                tint = AmberPeach.copy(alpha = 0.2f),
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

@Composable
private fun DeterministicQrCanvas(
    payload: String,
    modifier: Modifier = Modifier
) {
    val gridSize = 21
    val darkColor = Color(0xFF140D08)
    Canvas(modifier = modifier) {
        val cell = size.width / gridSize
        val seed = payload.hashCode()

        fun isFinder(r: Int, c: Int): Boolean {
            return (r < 7 && c < 7) || (r < 7 && c >= gridSize - 7) || (r >= gridSize - 7 && c < 7)
        }

        for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
                if (isFinder(r, c)) continue
                val hash = (r * 31 + c * 17 + seed) xor (r * c + 7)
                if ((hash and 1) == 0 || (r + c) % 5 == 0) {
                    drawRoundRect(
                        color = darkColor,
                        topLeft = Offset(c * cell + 0.5f, r * cell + 0.5f),
                        size = Size(cell - 1f, cell - 1f),
                        cornerRadius = CornerRadius(cell * 0.22f, cell * 0.22f)
                    )
                }
            }
        }

        fun drawFinder(startR: Int, startC: Int) {
            val left = startC * cell
            val top = startR * cell
            drawRoundRect(
                color = darkColor,
                topLeft = Offset(left, top),
                size = Size(7 * cell, 7 * cell),
                cornerRadius = CornerRadius(cell * 1.1f, cell * 1.1f)
            )
            drawRoundRect(
                color = Color(0xFFF6F1EC),
                topLeft = Offset(left + cell, top + cell),
                size = Size(5 * cell, 5 * cell),
                cornerRadius = CornerRadius(cell * 0.6f, cell * 0.6f)
            )
            drawRoundRect(
                color = AmberPeach,
                topLeft = Offset(left + 2 * cell, top + 2 * cell),
                size = Size(3 * cell, 3 * cell),
                cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f)
            )
        }

        drawFinder(0, 0)
        drawFinder(0, gridSize - 7)
        drawFinder(gridSize - 7, 0)
    }
}
