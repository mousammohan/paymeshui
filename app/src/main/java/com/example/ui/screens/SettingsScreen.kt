package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.OfflineModeBadge
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CardSurfaceElevated
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PayMeshUiState
import kotlin.math.roundToLong

@Composable
fun SettingsScreen(
    state: PayMeshUiState,
    onChannelSelected: (String) -> Unit,
    onSmsFallbackChanged: (Boolean) -> Unit,
    onMaskBalanceChanged: (Boolean) -> Unit,
    onBiometricChanged: (Boolean) -> Unit,
    onAutoRetryChanged: (Boolean) -> Unit,
    onOfflineLimitChanged: (Long) -> Unit,
    onResetDemoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val channels = listOf("*99# USSD", "SMS Pay", "UPI Lite")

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
                    Text("Settings", style = MaterialTheme.typography.headlineLarge)
                    OfflineModeBadge(label = "No internet needed")
                }

                // Profile card
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonogramAvatar(initials = "AK", size = 54.dp, filledAmber = true)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Arjun Kulkarni", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = state.selectedAccount?.upiId ?: "arjun.k@hdfcbank",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    color = AmberPeach
                                )
                            )
                            Text(
                                text = "SIM 1 & SIM 2 registered for *99#",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                // Offline Channel Selection
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Offline payment channel",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Choose how PayMesh routes payments without mobile data",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            channels.forEach { channel ->
                                val selected = settings.preferredChannel == channel
                                Surface(
                                    onClick = { onChannelSelected(channel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("channel_${channel.replace(" ", "_")}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) AmberPeach else BronzeBadgeBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) AmberPeach else HairlineBorder
                                    )
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = channel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (selected) TextOnAmber else TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Offline Limit Slider
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Per-transaction offline limit",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "₹${settings.offlineTxnLimitRupees}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSans,
                                    color = AmberPeach
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Slider(
                            value = settings.offlineTxnLimitRupees.toFloat(),
                            onValueChange = { onOfflineLimitChanged(((it / 500f).roundToLong() * 500L).coerceIn(500L, 10000L)) },
                            valueRange = 500f..10000f,
                            colors = SliderDefaults.colors(
                                thumbColor = AmberPeach,
                                activeTrackColor = AmberPeach,
                                inactiveTrackColor = CardSurfaceElevated
                            ),
                            modifier = Modifier.testTag("offline_limit_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("₹500", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text("₹10,000", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                }

                // Security & Automation Toggles
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        SettingToggleRow(
                            icon = Icons.Filled.Sms,
                            title = "SMS fallback gateway",
                            subtitle = "Queue payment if *99# session drops",
                            checked = settings.smsFallbackEnabled,
                            onCheckedChange = onSmsFallbackChanged,
                            testTag = "toggle_sms_fallback"
                        )
                        HorizontalDivider(color = HairlineBorder)
                        SettingToggleRow(
                            icon = Icons.Filled.Refresh,
                            title = "Auto-retry waiting queue",
                            subtitle = "Dispatch queued packets on signal return",
                            checked = settings.autoRetryQueue,
                            onCheckedChange = onAutoRetryChanged,
                            testTag = "toggle_auto_retry"
                        )
                        HorizontalDivider(color = HairlineBorder)
                        SettingToggleRow(
                            icon = Icons.Filled.VisibilityOff,
                            title = "Mask balance on home",
                            subtitle = "Hide exact ₹ amount until tapped",
                            checked = settings.maskBalanceByDefault,
                            onCheckedChange = onMaskBalanceChanged,
                            testTag = "toggle_mask_balance"
                        )
                        HorizontalDivider(color = HairlineBorder)
                        SettingToggleRow(
                            icon = Icons.Filled.Fingerprint,
                            title = "Biometric confirmation",
                            subtitle = "Require device unlock before UPI PIN",
                            checked = settings.requireBiometricOnPay,
                            onCheckedChange = onBiometricChanged,
                            testTag = "toggle_biometric"
                        )
                    }
                }

                OutlinedButton(
                    onClick = onResetDemoClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_demo_button"),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, HairlineBorder)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore default demo data", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = AmberPeach,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnAmber,
                checkedTrackColor = AmberPeach,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = CardSurfaceElevated
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
