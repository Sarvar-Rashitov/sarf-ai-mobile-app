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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.TransactionResponse
import com.example.ui.components.BalanceAmountRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LuminousHeaderBackdrop
import com.example.ui.components.PastelCircleAction
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.state.Formatters
import com.example.ui.state.MainTab
import com.example.ui.state.SarfUiState
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltVibrant
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CoralOrangeSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.GoldIcon
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.LavenderSoftBg
import com.example.ui.theme.SurfacePure

@Composable
fun MoveScreen(
    state: SarfUiState,
    onBack: () -> Unit,
    onToggleBalanceHidden: () -> Unit,
    onReceiveClick: () -> Unit,
    onSendClick: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onFilterType: (String?) -> Unit,
    onUpdateTransaction: (Int, Double, String) -> Unit,
    onDeleteTransaction: (Int) -> Unit,
    onRetry: () -> Unit,
) {
    var editingTransaction by remember { mutableStateOf<TransactionResponse?>(null) }

    val balance = state.forecast?.currentBalance?.takeIf { it != 0.0 } ?: state.summary.balance

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 290.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ScreenTopBar(
                    title = stringResource(R.string.move_title),
                    onBack = onBack,
                )
            }

            // Blue header balance block matching Move Money mockup
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.home_balance)} • ${state.transactions.size} ta yozuv",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White.copy(alpha = 0.88f),
                        ),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    BalanceAmountRow(
                        amount = balance,
                        isHidden = state.isBalanceHidden,
                        onToggleHidden = onToggleBalanceHidden,
                        fontSize = 32.sp,
                    )
                }
            }

            // Signature Split Action Pill: Receive | Center Blue Quick Circle | Send
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(12.dp, RoundedCornerShape(50), ambientColor = CobaltDeep.copy(alpha = 0.14f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable(onClick = onReceiveClick)
                                    .testTag("move_receive_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.move_receive),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.SouthWest,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp),
                                )
                            }

                            Spacer(modifier = Modifier.width(62.dp))

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clickable(onClick = onSendClick)
                                    .testTag("move_send_button"),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.move_send),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.NorthEast,
                                    contentDescription = null,
                                    tint = CobaltPrimary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    // Centered overlapping vibrant blue circle button
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .shadow(12.dp, CircleShape, ambientColor = CobaltPrimary.copy(alpha = 0.4f))
                            .clip(CircleShape)
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(CobaltVibrant, CobaltPrimary),
                                ),
                            )
                            .border(3.dp, SurfacePure, CircleShape)
                            .clickable(onClick = onSendClick)
                            .testTag("move_center_quick_add"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }

            // 4 Pastel Circular Quick Actions Row (exact mockup colors: Gold, Lavender, Cyan, Neutral)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    PastelCircleAction(
                        icon = Icons.Rounded.SwapHoriz,
                        label = stringResource(R.string.move_quick_transfer),
                        backgroundColor = GoldSoftBg,
                        iconTint = GoldIcon,
                        onClick = onSendClick,
                        testTag = "move_quick_transfer",
                        modifier = Modifier.weight(1f),
                    )
                    PastelCircleAction(
                        icon = Icons.Rounded.Category,
                        label = stringResource(R.string.move_quick_categories),
                        backgroundColor = LavenderSoftBg,
                        iconTint = LavenderPurple,
                        onClick = onOpenCategories,
                        testTag = "move_quick_categories",
                        modifier = Modifier.weight(1f),
                    )
                    PastelCircleAction(
                        icon = Icons.Rounded.AutoGraph,
                        label = stringResource(R.string.move_quick_analytics),
                        backgroundColor = CyanSoftBg,
                        iconTint = CyanAccent,
                        onClick = onOpenAnalytics,
                        testTag = "move_quick_analytics",
                        modifier = Modifier.weight(1f),
                    )
                    PastelCircleAction(
                        icon = Icons.Rounded.FilterList,
                        label = when (state.transactionTypeFilter) {
                            "INCOME" -> "Kirimlar"
                            "EXPENSE" -> "Chiqimlar"
                            else -> stringResource(R.string.move_quick_all)
                        },
                        backgroundColor = Color(0xFFEDF2F7),
                        iconTint = InkPrimary,
                        isSelected = state.transactionTypeFilter != null,
                        onClick = {
                            val next = when (state.transactionTypeFilter) {
                                null -> "EXPENSE"
                                "EXPENSE" -> "INCOME"
                                else -> null
                            }
                            onFilterType(next)
                        },
                        testTag = "move_quick_filter",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Section Header + Filter Pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.move_section_transactions),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChipPill(
                            label = "Barchasi",
                            selected = state.transactionTypeFilter == null,
                            onClick = { onFilterType(null) },
                        )
                        FilterChipPill(
                            label = "Kirim",
                            selected = state.transactionTypeFilter == "INCOME",
                            onClick = { onFilterType("INCOME") },
                        )
                        FilterChipPill(
                            label = "Chiqim",
                            selected = state.transactionTypeFilter == "EXPENSE",
                            onClick = { onFilterType("EXPENSE") },
                        )
                    }
                }
            }

            if (state.transactionsError != null) {
                item {
                    ErrorBannerCard(
                        message = state.transactionsError,
                        onRetry = onRetry,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            if (state.isTransactionsLoading && state.transactions.isEmpty()) {
                items(4) {
                    ShimmerSkeletonCard(
                        height = 76.dp,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else if (state.transactions.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Tranzaksiyalar topilmadi",
                        subtitle = "Birinchi kirim yoki chiqim operatsiyasini qo'shing.",
                        actionLabel = stringResource(R.string.home_send_money),
                        onAction = onSendClick,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(state.transactions, key = { it.id }) { tx ->
                    TransactionRowCard(
                        tx = tx,
                        isBalanceHidden = state.isBalanceHidden,
                        onClick = { editingTransaction = tx },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }

    editingTransaction?.let { tx ->
        EditTransactionDialog(
            tx = tx,
            onDismiss = { editingTransaction = null },
            onSave = { amount, desc ->
                onUpdateTransaction(tx.id, amount, desc)
                editingTransaction = null
            },
            onDelete = {
                onDeleteTransaction(tx.id)
                editingTransaction = null
            },
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) CobaltPrimary else SurfacePure,
        border = BorderStroke(1.dp, if (selected) CobaltPrimary else BorderHairline),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) Color.White else InkSecondary,
                fontWeight = FontWeight.SemiBold,
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun TransactionRowCard(
    tx: TransactionResponse,
    isBalanceHidden: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bgColor, tintColor, icon) = if (tx.isIncome) {
        Triple(EmeraldSoftBg, EmeraldGreen, Icons.Rounded.AccountBalanceWallet)
    } else {
        when (tx.id % 3) {
            0 -> Triple(CyanSoftBg, CyanAccent, Icons.Rounded.ReceiptLong)
            1 -> Triple(CoralOrangeSoft, CoralOrange, Icons.Rounded.NorthEast)
            else -> Triple(GoldSoftBg, GoldIcon, Icons.Rounded.SwapHoriz)
        }
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = SurfacePure,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp), ambientColor = CobaltDeep.copy(alpha = 0.05f))
            .testTag("transaction_item_${tx.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.categoryName?.takeIf { it.isNotBlank() }
                        ?: if (tx.isIncome) "Kirim" else "Chiqim",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkPrimary,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        if (!tx.description.isNullOrBlank()) {
                            append(tx.description)
                            append(" • ")
                        }
                        append(Formatters.formatShortDate(tx.transactionDate))
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isBalanceHidden) {
                        "•••"
                    } else {
                        val signedAmount = if (tx.isIncome) tx.amount else -tx.amount
                        Formatters.formatAmount(signedAmount, signed = true)
                    },
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = if (tx.isIncome) EmeraldGreen else InkPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = InkSecondary.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun EditTransactionDialog(
    tx: TransactionResponse,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit,
    onDelete: () -> Unit,
) {
    var amountText by remember(tx.id) { mutableStateOf(tx.amount.toLong().toString()) }
    var descriptionText by remember(tx.id) { mutableStateOf(tx.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = SurfacePure,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tranzaksiyani tahrirlash",
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = CoralRed),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.delete),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.delete))
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() || it == '.' }
                    },
                    label = { Text("Summa (UZS)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = descriptionText,
                    onValueChange = { descriptionText = it },
                    label = { Text("Izoh") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = amountText.toDoubleOrNull() ?: 0.0
                    onSave(parsed, descriptionText)
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
