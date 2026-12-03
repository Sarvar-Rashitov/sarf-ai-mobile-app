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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserResponse
import com.example.ui.components.BalanceAmountRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.LuminousHeaderBackdrop
import com.example.ui.components.SarfMonogram
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.components.SignatureGoldHatchedBar
import com.example.ui.state.Formatters
import com.example.ui.state.MainTab
import com.example.ui.state.PeriodFilter
import com.example.ui.state.SarfUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CobaltVibrant
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SurfacePill
import com.example.ui.theme.SurfacePure

@Composable
fun HomeScreen(
    state: SarfUiState,
    user: UserResponse,
    onToggleBalanceHidden: () -> Unit,
    onSelectPeriod: (PeriodFilter) -> Unit,
    onAddMoney: () -> Unit,
    onSendMoney: () -> Unit,
    onOpenForecast: () -> Unit,
    onOpenProfile: () -> Unit,
    onRetry: () -> Unit,
    onNavigateTab: (MainTab) -> Unit,
) {
    var showPeriodMenu by remember { mutableStateOf(false) }

    val maskedAccount = remember(user.telegramId) {
        val lastFour = user.telegramId.toString().takeLast(4).padStart(4, '0')
        "•••• •••• •••• $lastFour"
    }

    val currentBalance = state.forecast?.currentBalance?.takeIf { it != 0.0 }
        ?: state.summary.balance

    val projectedEnding = state.forecast?.summary?.endingBalance
        ?: state.summary.totalIncome

    val profitRatioPercent = remember(state.forecast, state.summary) {
        val apiRatio = state.forecast?.summary?.profitRatio
        when {
            apiRatio != null && apiRatio > 0.0 -> (if (apiRatio <= 1.0) apiRatio * 100.0 else apiRatio).toInt()
            state.summary.totalIncome > 0.0 -> {
                (((state.summary.totalIncome - state.summary.totalExpense) / state.summary.totalIncome) * 100.0)
                    .toInt()
                    .coerceIn(0, 100)
            }
            else -> 0
        }
    }

    val badgePillText = remember(state.subscriptionStatus, user) {
        val days = state.subscriptionStatus?.daysRemaining ?: user.daysRemaining ?: 0
        val type = state.subscriptionStatus?.accessType ?: user.currentAccessType ?: "TRIAL"
        if (days > 0) "$type • ${days}k" else stringResourceLabel(type)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 330.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar: Left bell button + Right Pro/Trial pill (exact match to mockups 1-4)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassCircleIconButton(
                        icon = Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.cd_notifications),
                        onClick = onOpenForecast,
                        modifier = Modifier.testTag("home_notifications_button"),
                    )

                    Surface(
                        onClick = onOpenProfile,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                        modifier = Modifier.testTag("home_subscription_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = badgePillText,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }
                }
            }

            // Layered 3-Tier Stacked Hero Card (exact match to mockup 2 closeup)
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    // Backmost subtle translucent sheet
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .background(Color.White.copy(alpha = 0.32f)),
                    )

                    // Second layer white card with masked account number & Sarf monogram
                    Surface(
                        modifier = Modifier
                            .padding(top = 10.dp)
                            .fillMaxWidth(0.95f)
                            .height(64.dp),
                        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                        color = SurfacePure.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, Color.White),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = maskedAccount,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkPrimary,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            SarfMonogram(color = CobaltPrimary, modifier = Modifier.size(22.dp))
                        }
                    }

                    // Foreground Main Composite Card (Blue Gradient Top + White Spending Insights Bottom)
                    Surface(
                        modifier = Modifier
                            .padding(top = 52.dp)
                            .fillMaxWidth()
                            .shadow(
                                elevation = 18.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = CobaltDeep.copy(alpha = 0.16f),
                                spotColor = CobaltDeep.copy(alpha = 0.16f),
                            ),
                        shape = RoundedCornerShape(28.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.5.dp, Color.White),
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                        ) {
                            // Blue gradient inner balance card
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                SkyMid,
                                                CobaltVibrant,
                                                CobaltPrimary,
                                            ),
                                        ),
                                    )
                                    .padding(18.dp),
                            ) {
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_balance),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = Color.White.copy(alpha = 0.90f),
                                            ),
                                        )
                                        Text(
                                            text = "•",
                                            color = Color.White.copy(alpha = 0.75f),
                                        )
                                        val netPct = state.summary.netChangePercent
                                        Text(
                                            text = if (netPct != null) {
                                                "Net ${if (netPct >= 0) "+" else ""}${"%.1f".format(netPct)}%"
                                            } else {
                                                "${state.summary.transactionCount} ta operatsiya"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = Color.White.copy(alpha = 0.88f),
                                            ),
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    BalanceAmountRow(
                                        amount = currentBalance,
                                        isHidden = state.isBalanceHidden,
                                        onToggleHidden = onToggleBalanceHidden,
                                        fontSize = 30.sp,
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Glassmorphic "Unlock SpotMe" -> "AI tahlilni ochish" pill strip
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.16f))
                                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                                            .clickable(onClick = onOpenForecast)
                                            .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                                            .testTag("home_unlock_insights_bar"),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.LockOpen,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = stringResource(R.string.home_unlock_insights),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Medium,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.22f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            // Lower white Spending Insights section
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (state.isBalanceHidden) {
                                            "••• •••"
                                        } else {
                                            Formatters.formatAmount(state.summary.totalExpense)
                                        },
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(R.string.home_spending_insights),
                                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                    )
                                }

                                Box {
                                    Surface(
                                        onClick = { showPeriodMenu = true },
                                        shape = RoundedCornerShape(50),
                                        color = SurfacePill,
                                        border = BorderStroke(1.dp, BorderHairline),
                                        modifier = Modifier.testTag("home_period_selector"),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarMonth,
                                                contentDescription = null,
                                                tint = InkPrimary,
                                                modifier = Modifier.size(15.dp),
                                            )
                                            Text(
                                                text = state.selectedPeriod.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    color = InkPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                ),
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showPeriodMenu,
                                        onDismissRequest = { showPeriodMenu = false },
                                    ) {
                                        PeriodFilter.entries.forEach { period ->
                                            DropdownMenuItem(
                                                text = { Text(period.label) },
                                                onClick = {
                                                    showPeriodMenu = false
                                                    onSelectPeriod(period)
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Two Side-by-Side Primary Action Pills: "Add Money" (Blue) & "Send Money" (White)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .shadow(10.dp, RoundedCornerShape(50), ambientColor = CobaltPrimary.copy(alpha = 0.35f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(CobaltVibrant, CobaltPrimary),
                                ),
                            )
                            .clickable(onClick = onAddMoney)
                            .testTag("home_add_money_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.home_add_money),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }

                    Surface(
                        onClick = onSendMoney,
                        shape = RoundedCornerShape(50),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .shadow(4.dp, RoundedCornerShape(50), ambientColor = CobaltDeep.copy(alpha = 0.08f))
                            .testTag("home_send_money_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = InkPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.home_send_money),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = InkPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            if (state.dashboardError != null) {
                item {
                    ErrorBannerCard(
                        message = state.dashboardError,
                        onRetry = onRetry,
                    )
                }
            }

            // Saving / AI Cashflow Forecast Card with Signature Gold + Hatched Bar
            item {
                if (state.isDashboardLoading && state.forecast == null) {
                    ShimmerSkeletonCard(height = 190.dp)
                } else {
                    Surface(
                        onClick = onOpenForecast,
                        shape = RoundedCornerShape(26.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(26.dp), ambientColor = CobaltDeep.copy(alpha = 0.07f))
                            .testTag("home_forecast_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = stringResource(R.string.home_saving_forecast),
                                            style = MaterialTheme.typography.labelLarge.copy(color = InkSecondary),
                                        )
                                        Text("•", color = InkSecondary)
                                        Text(
                                            text = "30 kun",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = EmeraldGreen,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val (w, d) = Formatters.splitWholeAndDecimal(projectedEnding)
                                    Text(
                                        text = if (state.isBalanceHidden) "••• •••" else "$w$d UZS",
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SurfacePill,
                                    modifier = Modifier.size(40.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.NorthEast,
                                            contentDescription = null,
                                            tint = InkPrimary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            SignatureGoldHatchedBar(
                                progress = (profitRatioPercent / 100f).coerceIn(0.12f, 0.92f),
                                badgeText = "${profitRatioPercent}% Foyda",
                            )
                        }
                    }
                }
            }

            // Category Breakdown Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Kategoriyalar kesimi",
                        style = MaterialTheme.typography.titleMedium.copy(color = InkPrimary),
                    )
                    Text(
                        text = stringResource(R.string.move_view_all),
                        style = MaterialTheme.typography.labelLarge.copy(color = CobaltPrimary),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onNavigateTab(MainTab.MOVE) }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }
            }

            if (state.isDashboardLoading && state.categoryBreakdown.isEmpty()) {
                item { ShimmerSkeletonCard(height = 76.dp) }
            } else if (state.categoryBreakdown.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Xarajatlar hali yo'q",
                        subtitle = "Yangi kirim yoki chiqim qo'shing, shunda real vaqtda tahlil ko'rinadi.",
                        actionLabel = stringResource(R.string.home_send_money),
                        onAction = onSendMoney,
                    )
                }
            } else {
                items(state.categoryBreakdown.take(5)) { item ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CobaltSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = item.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = CobaltPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = InkPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${"%.1f".format(item.percentage)}% ulush",
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                )
                            }
                            Text(
                                text = if (state.isBalanceHidden) "•••" else Formatters.formatAmount(item.amount),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun stringResourceLabel(accessType: String): String = when (accessType.uppercase()) {
    "PAID", "PRO", "ACTIVE" -> "Sarf Pro"
    else -> "Sinov davri"
}
