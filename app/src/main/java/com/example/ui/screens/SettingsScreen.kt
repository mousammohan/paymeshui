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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.computeInitials
import com.example.ui.components.DarkBorderedCard
import com.example.ui.components.MonogramAvatar
import com.example.ui.components.OfflineModeBadge
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.CardSurface
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PayMeshUiState

/** Screen 28: Settings Hub linking cleanly to 29, 30, 31, 32 and Notifications (11) */
@Composable
fun SettingsScreen(
    state: PayMeshUiState,
    onOpenBankSim: () -> Unit,
    onOpenLanguageAlerts: () -> Unit,
    onOpenSecurityPrivacy: () -> Unit,
    onOpenHelpAbout: () -> Unit,
    onOpenNotifications: () -> Unit,
    onReplayWelcomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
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

                // Profile Card
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonogramAvatar(initials = computeInitials(settings.userName), size = 54.dp, filledAmber = true)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(settings.userName, style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = state.selectedAccount?.upiId ?: "arjun.k@hdfcbank",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono, color = AmberPeach)
                            )
                            Text(
                                text = "${state.selectedAccount?.shortChipLabel ?: "HDFC •• 4821 · SIM 1"} · ${settings.confirmationMode.shortLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                // Sub-screen navigation hub (29–32 + 11)
                DarkBorderedCard(cornerRadius = 24.dp, backgroundColor = CardSurface) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        SettingsNavRow(
                            icon = Icons.Filled.AccountBalance,
                            title = "Bank & SIM settings",
                            subtitle = "Jio route priority, fallback, linked accounts",
                            onClick = onOpenBankSim,
                            testTag = "settings_nav_bank_sim"
                        )
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Filled.Language,
                            title = "Language & alerts",
                            subtitle = "${settings.language} · ${settings.confirmationMode.title}",
                            onClick = onOpenLanguageAlerts,
                            testTag = "settings_nav_language"
                        )
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Filled.Notifications,
                            title = "Notifications",
                            subtitle = if (state.unreadNotificationCount > 0) "${state.unreadNotificationCount} unread alerts" else "All caught up",
                            onClick = onOpenNotifications,
                            testTag = "settings_nav_notifications"
                        )
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Filled.Shield,
                            title = "Security & privacy",
                            subtitle = "Zero internet, PIN safety, limits & app lock",
                            onClick = onOpenSecurityPrivacy,
                            testTag = "settings_nav_security"
                        )
                        HorizontalDivider(color = HairlineBorder, modifier = Modifier.padding(horizontal = 16.dp))
                        SettingsNavRow(
                            icon = Icons.Filled.HelpOutline,
                            title = "Help & about",
                            subtitle = "FAQs, troubleshooting · PayMesh v1.0",
                            onClick = onOpenHelpAbout,
                            testTag = "settings_nav_help"
                        )
                    }
                }

                OutlinedButton(
                    onClick = onReplayWelcomeClick,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("replay_welcome_button"),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = AmberPeach, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Replay welcome pages", color = AmberPeach)
                }

                Text(
                    text = "PayMesh v1.0",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        color = CardSurface,
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = title, tint = AmberPeach, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary)
        }
    }
}
