package com.example.ui.components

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.state.Formatters
import com.example.ui.state.MainTab
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CobaltVibrant
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.DividerLineGray
import com.example.ui.theme.GoldBarFill
import com.example.ui.theme.HatchTickGray
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.SkyMid
import com.example.ui.theme.SkyTop
import com.example.ui.theme.SurfacePure
import com.example.ui.theme.WhiteMuted
import com.example.ui.theme.WhiteSubtle

/**
 * Luminous sky-to-cobalt header background melting seamlessly into the #F4F7FC light canvas.
 */
@Composable
fun LuminousHeaderBackdrop(
    height: Dp = 320.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to SkyTop,
                        0.28f to SkyMid,
                        0.68f to CobaltVibrant,
                        0.92f to CobaltPrimary.copy(alpha = 0.25f),
                        1.0f to CanvasLight,
                    ),
                ),
            ),
    )
}

@Composable
fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.24f),
    tint: Color = Color.White,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(containerColor)
            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            GlassCircleIconButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                onClick = onBack,
                modifier = Modifier.testTag("top_bar_back"),
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            trailing()
        }
    }
}

/**
 * Displays balance in the exact two-tone style of the mockups ($24,25.00 where decimals are softer)
 * paired with an eye visibility toggle button.
 */
@Composable
fun BalanceAmountRow(
    amount: Double,
    isHidden: Boolean,
    onToggleHidden: () -> Unit,
    currencySuffix: String = " UZS",
    primaryColor: Color = Color.White,
    decimalColor: Color = Color.White.copy(alpha = 0.68f),
    fontSize: TextUnit = 34.sp,
    modifier: Modifier = Modifier,
) {
    val (whole, decimal) = Formatters.splitWholeAndDecimal(amount)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isHidden) {
            Text(
                text = "••• ••• •••",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = fontSize,
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
        } else {
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = primaryColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSize,
                        ),
                    ) {
                        append(whole)
                    }
                    withStyle(
                        SpanStyle(
                            color = decimalColor,
                            fontWeight = FontWeight.Medium,
                            fontSize = (fontSize.value * 0.72f).sp,
                        ),
                    ) {
                        append(decimal)
                    }
                    if (currencySuffix.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                color = decimalColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = (fontSize.value * 0.44f).sp,
                            ),
                        ) {
                            append(currencySuffix)
                        }
                    }
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        IconButton(
            onClick = onToggleHidden,
            modifier = Modifier
                .size(48.dp)
                .testTag("toggle_balance_visibility"),
        ) {
            Icon(
                imageVector = if (isHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = stringResource(R.string.cd_toggle_balance),
                tint = decimalColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Geometric Sarf AI monogram icon matching the sleek card brand badge in the mockups.
 */
@Composable
fun SarfMonogram(
    color: Color = CobaltPrimary,
    modifier: Modifier = Modifier.size(24.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.14f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.18f, h * 0.78f), Offset(w * 0.82f, h * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.34f, h * 0.22f), Offset(w * 0.82f, h * 0.22f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.82f, h * 0.22f), Offset(w * 0.82f, h * 0.64f), strokeWidth = stroke.width, cap = StrokeCap.Round)
        drawCircle(color = color.copy(alpha = 0.28f), radius = w * 0.12f, center = Offset(w * 0.24f, h * 0.30f))
    }
}

/**
 * Signature golden-amber progress bar with floating percentage tag, crisp vertical divider,
 * and vertical hatched tick lines on the right — faithful to the Saving card in the design images.
 */
@Composable
fun SignatureGoldHatchedBar(
    progress: Float,
    badgeText: String,
    modifier: Modifier = Modifier,
) {
    val clamped = progress.coerceIn(0.08f, 0.96f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFAFBFD))
            .border(1.dp, BorderHairline, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val splitX = w * clamped
            val barTop = h * 0.50f
            val barHeight = h * 0.44f

            // Left vertical accent stem
            drawLine(
                color = GoldBarFill,
                start = Offset(1.dp.toPx(), 4.dp.toPx()),
                end = Offset(1.dp.toPx(), barTop + barHeight),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Golden amber filled bar
            drawRoundRect(
                color = GoldBarFill,
                topLeft = Offset(0f, barTop),
                size = Size(width = splitX - 3.dp.toPx(), height = barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )

            // Vertical divider at progress boundary
            drawLine(
                color = DividerLineGray,
                start = Offset(splitX, 2.dp.toPx()),
                end = Offset(splitX, barTop + barHeight),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )

            // Vertical hatched ticks on remaining right portion
            val tickSpacing = 5.5.dp.toPx()
            var x = splitX + 5.dp.toPx()
            while (x < w - 2.dp.toPx()) {
                drawLine(
                    color = HatchTickGray,
                    start = Offset(x, barTop + 2.dp.toPx()),
                    end = Offset(x, barTop + barHeight - 1.dp.toPx()),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                x += tickSpacing
            }
        }

        // Floating pill badge (e.g., "55% Save")
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 2.dp),
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold,
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

/**
 * Pastel circular shortcut tile matching the 4-icon row in Move Money & Pay Anyone.
 */
@Composable
fun PastelCircleAction(
    icon: ImageVector,
    label: String,
    backgroundColor: Color,
    iconTint: Color,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(
                    elevation = if (isSelected) 6.dp else 2.dp,
                    shape = CircleShape,
                    ambientColor = iconTint.copy(alpha = 0.25f),
                    spotColor = iconTint.copy(alpha = 0.25f),
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            backgroundColor,
                            SurfacePure,
                        ),
                    ),
                )
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) iconTint else Color.White,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) CobaltPrimary else InkSecondary,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Floating pill Bottom Navigation Bar + detached circular Profile FAB on the right,
 * faithful to all 4 attached design mockups, with full WindowInsets.navigationBars support.
 */
@Composable
fun FloatingBottomNavDock(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navItems = listOf(
        Triple(MainTab.HOME, stringResource(R.string.nav_home), Icons.Rounded.Home to Icons.Outlined.Home),
        Triple(MainTab.MOVE, stringResource(R.string.nav_move), Icons.Rounded.OpenWith to Icons.Outlined.OpenWith),
        Triple(MainTab.PAY, stringResource(R.string.nav_pay), Icons.Rounded.Payments to Icons.Outlined.Payments),
        Triple(MainTab.DEALS, stringResource(R.string.nav_deals), Icons.Rounded.LocalOffer to Icons.Outlined.LocalOffer),
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = CobaltDeep.copy(alpha = 0.14f),
                    spotColor = CobaltDeep.copy(alpha = 0.16f),
                ),
            shape = RoundedCornerShape(32.dp),
            color = SurfacePure,
            border = BorderStroke(1.dp, BorderHairline),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                navItems.forEach { (tab, label, icons) ->
                    val selected = tab == activeTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 8.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) icons.first else icons.second,
                            contentDescription = label,
                            tint = if (selected) CobaltPrimary else InkPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (selected) CobaltPrimary else InkSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Detached circular floating Profile button on the right
        Surface(
            modifier = Modifier
                .size(60.dp)
                .shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = CobaltDeep.copy(alpha = 0.14f),
                    spotColor = CobaltDeep.copy(alpha = 0.16f),
                )
                .testTag("nav_profile_button"),
            shape = CircleShape,
            color = SurfacePure,
            border = BorderStroke(1.dp, BorderHairline),
            onClick = onOpenProfile,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = stringResource(R.string.cd_profile),
                    tint = InkPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

/**
 * Vector Canvas art for the blue paper plane + gold coin in the Pay Anyone summary card.
 */
@Composable
fun PaperPlaneCoinArtwork(modifier: Modifier = Modifier.size(68.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Motion trail dashes
        drawLine(
            color = CobaltPrimary.copy(alpha = 0.45f),
            start = Offset(w * 0.08f, h * 0.85f),
            end = Offset(w * 0.24f, h * 0.69f),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = CobaltPrimary.copy(alpha = 0.30f),
            start = Offset(w * 0.18f, h * 0.92f),
            end = Offset(w * 0.32f, h * 0.78f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Blue origami paper plane body
        val outerPath = Path().apply {
            moveTo(w * 0.92f, h * 0.14f)
            lineTo(w * 0.18f, h * 0.46f)
            lineTo(w * 0.48f, h * 0.60f)
            lineTo(w * 0.68f, h * 0.86f)
            close()
        }
        drawPath(path = outerPath, color = CobaltVibrant)

        // Inner wing fold shadow
        val foldPath = Path().apply {
            moveTo(w * 0.92f, h * 0.14f)
            lineTo(w * 0.48f, h * 0.60f)
            lineTo(w * 0.56f, h * 0.78f)
            close()
        }
        drawPath(path = foldPath, color = CobaltDeep)

        // Golden coin floating above the wing
        drawCircle(
            color = GoldBarFill,
            radius = w * 0.17f,
            center = Offset(w * 0.46f, h * 0.24f),
        )
        drawCircle(
            color = Color(0xFFFFD86B),
            radius = w * 0.11f,
            center = Offset(w * 0.46f, h * 0.24f),
        )
    }
}

/**
 * Vector Canvas art for the celebratory icon on the Transfer Success Receipt screen.
 */
@Composable
fun CelebrationStarArtwork(modifier: Modifier = Modifier.size(64.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Blue celebratory arms U-shape
        val armsPath = Path().apply {
            moveTo(w * 0.22f, h * 0.36f)
            quadraticTo(w * 0.20f, h * 0.72f, w * 0.50f, h * 0.74f)
            quadraticTo(w * 0.80f, h * 0.72f, w * 0.78f, h * 0.36f)
        }
        drawPath(
            path = armsPath,
            color = CobaltPrimary,
            style = Stroke(width = w * 0.14f, cap = StrokeCap.Round),
        )

        // Center torso base
        drawRoundRect(
            color = CobaltDeep,
            topLeft = Offset(w * 0.35f, h * 0.66f),
            size = Size(w * 0.30f, h * 0.24f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        )

        // Center head circle
        drawCircle(
            color = CobaltVibrant,
            radius = w * 0.11f,
            center = Offset(w * 0.50f, h * 0.48f),
        )

        // Golden star above
        val starPath = Path().apply {
            val cx = w * 0.50f
            val cy = h * 0.20f
            val outerR = w * 0.15f
            val innerR = w * 0.065f
            for (i in 0 until 10) {
                val angle = Math.toRadians((i * 36.0) - 90.0)
                val r = if (i % 2 == 0) outerR else innerR
                val px = cx + (r * kotlin.math.cos(angle)).toFloat()
                val py = cy + (r * kotlin.math.sin(angle)).toFloat()
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path = starPath, color = GoldBarFill)
    }
}

@Composable
fun ShimmerSkeletonCard(
    height: Dp = 84.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "shimmer_alpha",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFE3ECF8).copy(alpha = alpha)),
    )
}

@Composable
fun ErrorBannerCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = CoralSoftBg,
        border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = CoralRed,
                modifier = Modifier.size(24.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoralRed,
                    contentColor = Color.White,
                ),
                modifier = Modifier.testTag("error_retry_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.retry), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = SurfacePure,
        border = BorderStroke(1.dp, BorderHairline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CobaltSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Inbox,
                    contentDescription = null,
                    tint = CobaltPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(color = InkPrimary),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                    modifier = Modifier.testTag("empty_state_action"),
                ) {
                    Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
