package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecast
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.LuminousHeaderBackdrop
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.components.SignatureGoldHatchedBar
import com.example.ui.state.Formatters
import com.example.ui.state.SarfUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CobaltVibrant
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CoralOrangeSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.GoldIcon
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfacePill
import com.example.ui.theme.SurfacePure

@Composable
fun DealsForecastScreen(
    state: SarfUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onSimulate: (incomeDelta: Double, expenseDelta: Double) -> Unit,
) {
    var incomeDelta by remember { mutableFloatStateOf(10f) }
    var expenseDelta by remember { mutableFloatStateOf(-10f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 270.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ScreenTopBar(
                    title = "AI Prognoz va Tahlil",
                    onBack = onBack,
                    trailing = {
                        GlassCircleIconButton(
                            icon = Icons.Rounded.Refresh,
                            contentDescription = "Yangilash",
                            onClick = onRefresh,
                            modifier = Modifier.testTag("forecast_refresh_button"),
                        )
                    },
                )
            }

            if (state.forecastError != null) {
                item {
                    ErrorBannerCard(
                        message = state.forecastError,
                        onRetry = onRefresh,
                    )
                }
            }

            // Hero Forecast Chart Card
            item {
                if (state.isForecastLoading && state.forecast == null) {
                    ShimmerSkeletonCard(height = 240.dp)
                } else {
                    val forecast = state.forecast
                    val summary = forecast?.summary
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(26.dp), ambientColor = CobaltDeep.copy(alpha = 0.12f)),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "30 kunlik kassa prognozi",
                                        style = MaterialTheme.typography.labelLarge.copy(color = InkSecondary),
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = Formatters.formatAmount(
                                            summary?.endingBalance ?: forecast?.currentBalance ?: 0.0,
                                        ),
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 24.sp,
                                        ),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if ((summary?.balanceChange ?: 0.0) >= 0) EmeraldSoftBg else CoralSoftBg,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        val isPositive = (summary?.balanceChange ?: 0.0) >= 0
                                        Icon(
                                            imageVector = if (isPositive) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                            contentDescription = null,
                                            tint = if (isPositive) EmeraldGreen else CoralRed,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = Formatters.formatCompact(summary?.balanceChange ?: 0.0),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = if (isPositive) EmeraldGreen else CoralRed,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (forecast != null && forecast.forecast.isNotEmpty()) {
                                ForecastAreaChart(
                                    points = forecast.forecast,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SurfacePill),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Prognoz grafigi uchun yetarli tranzaksiyalar kutilmoqda",
                                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                    )
                                }
                            }

                            if (summary != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    MiniMetricPill(
                                        label = "Prognoz kirim",
                                        value = Formatters.formatCompact(summary.totalPredictedIncome),
                                        accent = EmeraldGreen,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniMetricPill(
                                        label = "Prognoz chiqim",
                                        value = Formatters.formatCompact(summary.totalPredictedExpense),
                                        accent = CoralRed,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MiniMetricPill(
                                        label = "Aniqlik",
                                        value = "${(summary.avgConfidence * 100).toInt().coerceIn(0, 100)}%",
                                        accent = CobaltPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Financial Warnings
            val warnings = state.forecast?.warnings.orEmpty()
            if (warnings.isNotEmpty()) {
                item {
                    Text(
                        text = "Kassa ogohlantirishlari",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                items(warnings) { warning ->
                    val isHigh = warning.severity.equals("high", ignoreCase = true) ||
                        warning.severity.equals("critical", ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isHigh) CoralSoftBg else GoldSoftBg,
                        border = BorderStroke(
                            1.dp,
                            if (isHigh) CoralRed.copy(alpha = 0.25f) else GoldIcon.copy(alpha = 0.25f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (isHigh) CoralRed else GoldIcon,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = warning.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = warning.message,
                                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                )
                            }
                        }
                    }
                }
            }

            // 50/30/20 Budget Rule Card with signature golden-hatched bar
            state.budgetRule?.let { budget ->
                item {
                    val totalTarget = (budget.needsTarget + budget.wantsTarget + budget.savingsTarget).coerceAtLeast(1.0)
                    val savingsShare = ((budget.savingsActual / totalTarget).toFloat()).coerceIn(0.15f, 0.90f)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "50 / 30 / 20 Byudjet tavsiyasi",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = InkPrimary,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            SignatureGoldHatchedBar(
                                progress = savingsShare,
                                badgeText = "20% Jamg'arma maqsadi",
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MiniMetricPill("Zarur (50%)", Formatters.formatCompact(budget.needsTarget), CobaltPrimary, Modifier.weight(1f))
                                MiniMetricPill("Istak (30%)", Formatters.formatCompact(budget.wantsTarget), CoralOrange, Modifier.weight(1f))
                                MiniMetricPill("Tejam (20%)", Formatters.formatCompact(budget.savingsTarget), EmeraldGreen, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // AI Insights & Recommendations
            val insightsList = state.insights?.insights.orEmpty()
            val recsList = state.insights?.recommendations.orEmpty()
            if (insightsList.isNotEmpty() || recsList.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(CobaltSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "AI Tavsiyalari",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }

                            insightsList.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                                )
                            }
                            recsList.forEach { rec ->
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = GoldIcon,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = rec,
                                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (!state.isForecastLoading && state.forecastError == null) {
                item {
                    EmptyStateCard(
                        title = "AI tahlillari shakllanmoqda",
                        subtitle = "Ko'proq tranzaksiyalar kiritilgach, AI tavsiyalar va takrorlanuvchi xarajatlar shu yerda chiqadi.",
                    )
                }
            }

            // Interactive What-If Simulator Card (POST /api/v1/forecast/simulate)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SurfacePure,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "What-If Stsenariy Simulyatori",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Daromad va xarajat o'zgarishining 30 kunlik kassaga ta'sirini sinab ko'ring.",
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Daromad o'zgarishi", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${if (incomeDelta >= 0) "+" else ""}${incomeDelta.toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(color = EmeraldGreen),
                            )
                        }
                        Slider(
                            value = incomeDelta,
                            onValueChange = { incomeDelta = it },
                            valueRange = -50f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = EmeraldGreen,
                                activeTrackColor = EmeraldGreen,
                            ),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Xarajat o'zgarishi", style = MaterialTheme.typography.labelMedium)
                            Text(
                                text = "${if (expenseDelta >= 0) "+" else ""}${expenseDelta.toInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(color = CoralOrange),
                            )
                        }
                        Slider(
                            value = expenseDelta,
                            onValueChange = { expenseDelta = it },
                            valueRange = -50f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = CobaltPrimary,
                                activeTrackColor = CobaltPrimary,
                            ),
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = { onSimulate(incomeDelta.toDouble(), expenseDelta.toDouble()) },
                            enabled = !state.isSimulating,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("forecast_simulate_button"),
                        ) {
                            if (state.isSimulating) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else {
                                Text("Simulyatsiyani hisoblash")
                            }
                        }

                        state.simulationResult?.let { sim ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CobaltSoft,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Simulyatsiya natijasi: ${Formatters.formatAmount(sim.projectedEndingBalance)}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = CobaltDeep,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                    if (sim.summaryText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = sim.summaryText,
                                            style = MaterialTheme.typography.bodySmall.copy(color = InkPrimary),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastAreaChart(
    points: List<DailyForecast>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val values = points.map { it.predictedBalance }
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0

        val w = size.width
        val h = size.height
        val padY = 12.dp.toPx()
        val usableH = h - padY * 2

        val coords = points.mapIndexed { idx, pt ->
            val x = (idx.toFloat() / (points.size - 1)) * w
            val norm = ((pt.predictedBalance - minVal) / range).toFloat()
            val y = h - padY - (norm * usableH)
            Offset(x, y)
        }

        // Subtle horizontal guide lines
        for (i in 0..2) {
            val gy = padY + (usableH * i / 2f)
            drawLine(
                color = BorderHairline,
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1.dp.toPx(),
            )
        }

        // Area fill gradient
        val fillPath = Path().apply {
            moveTo(coords.first().x, h)
            coords.forEach { lineTo(it.x, it.y) }
            lineTo(coords.last().x, h)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    CobaltPrimary.copy(alpha = 0.28f),
                    CobaltPrimary.copy(alpha = 0.02f),
                ),
            ),
        )

        // Smooth line stroke
        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                val prev = coords[i - 1]
                val curr = coords[i]
                val midX = (prev.x + curr.x) / 2f
                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
            }
        }
        drawPath(
            path = linePath,
            color = CobaltPrimary,
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Endpoint glowing dot
        val last = coords.last()
        drawCircle(color = CobaltPrimary.copy(alpha = 0.25f), radius = 8.dp.toPx(), center = last)
        drawCircle(color = CobaltPrimary, radius = 4.dp.toPx(), center = last)
    }
}

@Composable
private fun MiniMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfacePill,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        }
    }
}
