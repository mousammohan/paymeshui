package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberPeach
import com.example.ui.theme.BronzeBadgeBg
import com.example.ui.theme.BronzeBadgeBorder
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DotActive
import com.example.ui.theme.DotEmpty
import com.example.ui.theme.DotInactive
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.HairlineBorderStrong
import com.example.ui.theme.HeroBurntAmber
import com.example.ui.theme.HeroCardBorder
import com.example.ui.theme.HeroCopperGlow
import com.example.ui.theme.HeroEspresso
import com.example.ui.theme.HeroTaupeSheen
import com.example.ui.theme.InterFamily
import com.example.ui.theme.MintPillBg
import com.example.ui.theme.MintPillBorder
import com.example.ui.theme.MintReady
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PillSurfaceDark
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnAmber
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WaitingDotAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PayMeshBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                // Subtle warm copper atmospheric glow behind top dashboard region
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroCopperGlow.copy(alpha = 0.22f),
                            HeroBurntAmber.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.2f),
                        radius = size.width * 0.85f
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 0.2f, size.height * 0.2f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroTaupeSheen.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.width * 0.65f
                    ),
                    radius = size.width * 0.65f,
                    center = Offset(size.width * 0.85f, size.height * 0.08f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun PayMeshLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(BronzeBadgeBg)
            .border(1.dp, HeroCardBorder.copy(alpha = 0.8f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.56f)) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = this.size.minDimension * 0.36f
            val nodeRadius = this.size.minDimension * 0.11f
            val spokeWidth = this.size.minDimension * 0.1f

            for (i in 0 until 6) {
                val angle = (i * 60.0 - 90.0) * PI / 180.0
                val end = Offset(
                    x = center.x + (radius * cos(angle)).toFloat(),
                    y = center.y + (radius * sin(angle)).toFloat()
                )
                drawLine(
                    color = AmberPeach,
                    start = center,
                    end = end,
                    strokeWidth = spokeWidth,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = AmberPeach,
                    radius = nodeRadius,
                    center = end
                )
            }
            drawCircle(
                color = AmberPeach,
                radius = nodeRadius * 1.25f,
                center = center
            )
            drawCircle(
                color = BronzeBadgeBg,
                radius = nodeRadius * 0.45f,
                center = center
            )
        }
    }
}

@Composable
fun OfflineModeBadge(
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = PillSurfaceDark.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(MintReady)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = InterFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = TextPrimary.copy(alpha = 0.92f)
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ReadyStatusPill(
    label: String = "Ready",
    isRefreshing: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dotColor by animateColorAsState(
        targetValue = if (isRefreshing) AmberPeach else MintReady,
        label = "readyDotColor"
    )
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (isRefreshing) BronzeBadgeBg.copy(alpha = 0.9f) else MintPillBg.copy(alpha = 0.85f),
        border = BorderStroke(
            1.dp,
            if (isRefreshing) AmberPeach.copy(alpha = 0.45f) else MintPillBorder.copy(alpha = 0.85f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = if (isRefreshing) "Syncing" else label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.5.sp,
                    color = dotColor
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun MonogramAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    filledAmber: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val baseModifier = modifier
        .let { if (onClick != null) it.minimumInteractiveComponentSize() else it }
        .size(size)
        .clip(CircleShape)
        .background(if (filledAmber) AmberPeach else BronzeBadgeBg)
        .border(
            width = if (filledAmber) 0.dp else 1.dp,
            color = if (filledAmber) Color.Transparent else BronzeBadgeBorder,
            shape = CircleShape
        )
        .let {
            if (onClick != null) {
                it.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onClick
                )
            } else it
        }

    Box(modifier = baseModifier, contentAlignment = Alignment.Center) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 42.dp) 14.sp else 13.sp,
                color = if (filledAmber) TextOnAmber else AmberPeach.copy(alpha = 0.85f)
            )
        )
    }
}

@Composable
fun HeroBalanceCard(
    bankShortLabel: String,
    wholeAmount: String,
    decimalAmount: String,
    isMasked: Boolean,
    isRefreshing: Boolean,
    onAccountClick: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(HeroEspresso)
            .drawBehind {
                // Warm copper/amber bloom from bottom-left behind the balance figure
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroCopperGlow.copy(alpha = 0.72f),
                            HeroBurntAmber.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.24f, size.height * 0.86f),
                        radius = size.width * 0.62f
                    ),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * 0.24f, size.height * 0.86f)
                )
                // Dusty taupe metallic sheen from top-right behind Ready pill
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            HeroTaupeSheen.copy(alpha = 0.62f),
                            HeroTaupeSheen.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.08f),
                        radius = size.width * 0.56f
                    ),
                    radius = size.width * 0.56f,
                    center = Offset(size.width * 0.88f, size.height * 0.08f)
                )
                // Soft dark vignette on right edge for crisp Refresh button legibility
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.28f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        HeroCardBorder.copy(alpha = 0.9f),
                        HeroTaupeSheen.copy(alpha = 0.65f),
                        HeroCopperGlow.copy(alpha = 0.5f)
                    )
                ),
                shape = cardShape
            )
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Row: Account/SIM Pill + Ready Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onAccountClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("account_switcher_pill"),
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.52f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.13f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = "Selected bank account",
                            tint = AmberPeach,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = bankShortLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = TextPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Switch account",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                ReadyStatusPill(
                    label = "Ready",
                    isRefreshing = isRefreshing
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Available balance",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary.copy(alpha = 0.92f),
                    fontSize = 13.5.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = if (isMasked) "₹••,•••" else wholeAmount,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 36.sp,
                            letterSpacing = (-1.2).sp,
                            color = TextPrimary
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = if (isMasked) ".••" else decimalAmount,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = TextMuted.copy(alpha = 0.95f)
                        ),
                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp),
                        maxLines = 1
                    )
                }

                Surface(
                    onClick = onRefreshClick,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_balance_button"),
                    shape = RoundedCornerShape(50),
                    color = ObsidianBg.copy(alpha = 0.52f),
                    border = BorderStroke(1.dp, AmberPeach.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = AmberPeach,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Refresh",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = AmberPeach,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DarkBorderedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    backgroundColor: Color = CardSurface,
    borderColor: Color = HairlineBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true),
                        onClick = onClick
                    )
                } else it
            },
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        content()
    }
}

@Composable
fun DotMatrixWeeklyChart(
    dayDotCounts: List<Int>,
    peakDayIndex: Int,
    modifier: Modifier = Modifier,
    dotSize: Dp = 6.dp,
    dotSpacing: Dp = 5.dp,
    maxDots: Int = 5,
    selectedDayIndex: Int? = null,
    onDayClick: ((Int) -> Unit)? = null
) {
    val activeIdx = selectedDayIndex ?: peakDayIndex
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        dayDotCounts.forEachIndexed { index, rawCount ->
            val count = rawCount.coerceIn(1, maxDots)
            val isHighlighted = index == activeIdx
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dotSpacing, Alignment.Bottom),
                modifier = Modifier
                    .weight(1f)
                    .let {
                        if (onDayClick != null) {
                            it
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onDayClick(index) }
                                .padding(vertical = 4.dp)
                        } else it
                    }
            ) {
                for (dot in maxDots downTo 1) {
                    val visible = dot <= count
                    Box(
                        modifier = Modifier
                            .size(dotSize)
                            .clip(CircleShape)
                            .background(
                                when {
                                    !visible -> Color.Transparent
                                    isHighlighted -> DotActive
                                    else -> DotInactive
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun PulsingAmberDot(
    modifier: Modifier = Modifier,
    size: Dp = 9.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waitingPulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(WaitingDotAmber.copy(alpha = alpha))
    )
}

enum class PayMeshTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    HISTORY("history", "History", Icons.Filled.History, Icons.Outlined.History),
    BALANCE("balance", "Balance", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun FloatingBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onScanQrClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp),
            shape = RoundedCornerShape(36.dp),
            color = Color(0xF0120E0B),
            border = BorderStroke(1.dp, HairlineBorderStrong.copy(alpha = 0.65f)),
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    tab = PayMeshTab.HOME,
                    selected = currentRoute == PayMeshTab.HOME.route,
                    onClick = { onNavigate(PayMeshTab.HOME.route) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = PayMeshTab.HISTORY,
                    selected = currentRoute == PayMeshTab.HISTORY.route,
                    onClick = { onNavigate(PayMeshTab.HISTORY.route) },
                    modifier = Modifier.weight(1f)
                )

                // Prominent Center Amber QR FAB inside capsule pill
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(AmberPeach)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true),
                            onClick = onScanQrClick
                        )
                        .semantics { contentDescription = "Scan QR to pay" }
                        .testTag("nav_scan_qr_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = "Scan QR",
                        tint = TextOnAmber,
                        modifier = Modifier.size(24.dp)
                    )
                }

                BottomNavItem(
                    tab = PayMeshTab.BALANCE,
                    selected = currentRoute == PayMeshTab.BALANCE.route,
                    onClick = { onNavigate(PayMeshTab.BALANCE.route) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = PayMeshTab.SETTINGS,
                    selected = currentRoute == PayMeshTab.SETTINGS.route,
                    onClick = { onNavigate(PayMeshTab.SETTINGS.route) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: PayMeshTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) AmberPeach else TextMuted,
        label = "navItemColor"
    )
    val iconSize by animateDpAsState(
        targetValue = if (selected) 23.dp else 21.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navIconSize"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 28.dp),
                onClick = onClick
            )
            .padding(vertical = 6.dp)
            .testTag("nav_${tab.route}_tab"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = tab.label,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = InterFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 11.sp,
                color = contentColor
            ),
            maxLines = 1
        )
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(BronzeBadgeBg)
                .border(1.dp, BronzeBadgeBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = AmberPeach,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted
        )
    }
}

@Composable
fun SectionDotLegend(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}

@Suppress("unused")
private val unusedDotEmpty = DotEmpty
