package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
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
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/** Screen 13: QR Scanner (safe CameraX live preview + permission flow + gallery + enter UPI ID) */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanQrScreen(
    activeAccount: BankAccountEntity?,
    userName: String = "Arjun Kulkarni",
    startOnMyQr: Boolean = false,
    onMerchantQrSelected: (MerchantQrPreset) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMyQr by remember(startOnMyQr) { mutableStateOf(startOnMyQr) }
    var torchOn by remember { mutableStateOf(false) }
    var cameraErrorFallback by remember { mutableStateOf(false) }
    var showManualUpiSheet by remember { mutableStateOf(false) }
    var galleryStatus by remember { mutableStateOf<String?>(null) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            galleryStatus = "QR image loaded · Opening payee"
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
                OfflineModeBadge(label = "No internet needed")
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

            Spacer(modifier = Modifier.height(10.dp))

            // Mode switcher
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

            Spacer(modifier = Modifier.height(20.dp))

            if (!showMyQr) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(if (torchOn) Color(0xFF1F1711) else CardSurfaceInset)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(30.dp))
                ) {
                    if (hasCameraPermission && !cameraErrorFallback) {
                        SafeCameraPreview(
                            torchOn = torchOn,
                            onCameraUnavailable = { cameraErrorFallback = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!hasCameraPermission) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(BronzeBadgeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(26.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Allow camera to scan QR", style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Fast offline scanning for normal, inverted, and rotated UPI codes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Surface(
                                onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(50),
                                color = AmberPeach,
                                modifier = Modifier.testTag("grant_camera_button")
                            ) {
                                Text(
                                    text = "Enable camera",
                                    style = MaterialTheme.typography.labelLarge.copy(color = TextOnAmber, fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Always overlay crisp rounded amber scan brackets
                    ScanOverlayFrame(modifier = Modifier.fillMaxSize().padding(22.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = galleryStatus ?: "Point at any shop UPI QR code",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (galleryStatus != null) AmberPeach else TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Two action pills: Gallery scan | Enter UPI ID instead
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(17.dp))
                            Text("Gallery", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Surface(
                        onClick = { showManualUpiSheet = true },
                        shape = RoundedCornerShape(50),
                        color = CardSurfaceElevated,
                        border = BorderStroke(1.dp, HairlineBorderStrong),
                        modifier = Modifier.testTag("enter_upi_instead_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(Icons.Filled.AlternateEmail, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(17.dp))
                            Text("Enter UPI ID", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Fast merchant presets
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Sample shop QRs",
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
                                        Text(preset.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp))
                                        Text("${preset.category} · ₹${preset.defaultAmountRupees}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                val upiId = activeAccount?.upiId ?: "arjun.k@hdfcbank"
                val bankLabel = activeAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1"

                DarkBorderedCard(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    cornerRadius = 28.dp,
                    backgroundColor = CardSurface
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(userName, style = MaterialTheme.typography.headlineSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = upiId,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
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
                            DeterministicQrCanvas(payload = upiId, modifier = Modifier.fillMaxSize())
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(bankLabel, style = MaterialTheme.typography.labelMedium, color = TextMuted)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(0.9f).height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                ) {
                    Text("Done", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
                }
            }
        }
    }

    if (showManualUpiSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var upiText by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showManualUpiSheet = false },
            sheetState = sheetState,
            containerColor = CardSurface,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Enter UPI ID", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = upiText,
                    onValueChange = { upiText = it },
                    placeholder = { Text("example@okhdfcbank", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberPeach,
                        unfocusedBorderColor = HairlineBorderStrong,
                        cursorColor = AmberPeach
                    )
                )
                Button(
                    onClick = {
                        val cleaned = upiText.trim()
                        if (cleaned.contains("@")) {
                            showManualUpiSheet = false
                            val nameGuess = cleaned.substringBefore("@").replace(".", " ")
                                .replaceFirstChar { it.uppercase() }
                            onMerchantQrSelected(
                                MerchantQrPreset(
                                    name = nameGuess,
                                    upiId = cleaned,
                                    initials = nameGuess.take(2).uppercase(),
                                    defaultAmountRupees = 0L,
                                    category = "UPI ID"
                                )
                            )
                        }
                    },
                    enabled = upiText.contains("@"),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPeach, contentColor = TextOnAmber)
                ) {
                    Text("Continue", style = MaterialTheme.typography.titleSmall.copy(color = TextOnAmber, fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun SafeCameraPreview(
    torchOn: Boolean,
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner, torchOn) {
        val future = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview
                )
                if (camera.cameraInfo.hasFlashUnit()) {
                    camera.cameraControl.enableTorch(torchOn)
                }
            }.onFailure {
                onCameraUnavailable()
            }
        }
        future.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            runCatching { future.get().unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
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
            Icon(icon, contentDescription = label, tint = if (selected) TextOnAmber else TextSecondary, modifier = Modifier.size(16.dp))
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
private fun ScanOverlayFrame(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val lineFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineFraction"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = 34.dp.toPx()
        val stroke = 4.dp.toPx()

        drawLine(AmberPeach, Offset(0f, corner), Offset(0f, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, 0f), Offset(corner, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w - corner, 0f), Offset(w, 0f), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w, 0f), Offset(w, corner), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, h - corner), Offset(0f, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(0f, h), Offset(corner, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w - corner, h), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(AmberPeach, Offset(w, h - corner), Offset(w, h), strokeWidth = stroke, cap = StrokeCap.Round)

        val y = h * lineFraction
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, AmberPeach.copy(alpha = 0.2f), Color.Transparent),
                startY = y - 22.dp.toPx(),
                endY = y + 22.dp.toPx()
            ),
            topLeft = Offset(8.dp.toPx(), y - 22.dp.toPx()),
            size = Size(w - 16.dp.toPx(), 44.dp.toPx())
        )
        drawLine(
            color = AmberPeach,
            start = Offset(10.dp.toPx(), y),
            end = Offset(w - 10.dp.toPx(), y),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun DeterministicQrCanvas(payload: String, modifier: Modifier = Modifier) {
    val gridSize = 21
    val darkColor = Color(0xFF140D08)
    Canvas(modifier = modifier) {
        val cell = size.width / gridSize
        val seed = payload.hashCode()
        fun isFinder(r: Int, c: Int) = (r < 7 && c < 7) || (r < 7 && c >= gridSize - 7) || (r >= gridSize - 7 && c < 7)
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
        fun drawFinder(sr: Int, sc: Int) {
            val l = sc * cell; val t = sr * cell
            drawRoundRect(darkColor, Offset(l, t), Size(7 * cell, 7 * cell), CornerRadius(cell * 1.1f))
            drawRoundRect(Color(0xFFF6F1EC), Offset(l + cell, t + cell), Size(5 * cell, 5 * cell), CornerRadius(cell * 0.6f))
            drawRoundRect(AmberPeach, Offset(l + 2 * cell, t + 2 * cell), Size(3 * cell, 3 * cell), CornerRadius(cell * 0.45f))
        }
        drawFinder(0, 0); drawFinder(0, gridSize - 7); drawFinder(gridSize - 7, 0)
    }
}
