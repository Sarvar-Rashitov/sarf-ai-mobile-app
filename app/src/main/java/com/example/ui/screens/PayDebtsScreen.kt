package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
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
import com.example.data.model.DebtResponse
import com.example.ui.components.BalanceAmountRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.LuminousHeaderBackdrop
import com.example.ui.components.PaperPlaneCoinArtwork
import com.example.ui.components.PastelCircleAction
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.ShimmerSkeletonCard
import com.example.ui.state.DebtFilter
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
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanSoftBg
import com.example.ui.theme.EmeraldApprove
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.GoldIcon
import com.example.ui.theme.GoldSoftBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.LavenderSoftBg
import com.example.ui.theme.SurfacePill
import com.example.ui.theme.SurfacePure

@Composable
fun PayDebtsScreen(
    state: SarfUiState,
    onBack: () -> Unit,
    onToggleBalanceHidden: () -> Unit,
    onSelectFilter: (DebtFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCreateDebt: (type: String, amount: Double, personName: String, phone: String, dueDays: Int?, note: String) -> Unit,
    onRecordPayment: (debtId: Int, amount: Double, note: String) -> Unit,
    onDeleteDebt: (debtId: Int) -> Unit,
    onRetry: () -> Unit,
) {
    var showSearchBar by remember { mutableStateOf(false) }
    var createDebtType by remember { mutableStateOf<String?>(null) }
    var prefillPerson by remember { mutableStateOf("") }
    var payingDebt by remember { mutableStateOf<DebtResponse?>(null) }
    var deletingDebt by remember { mutableStateOf<DebtResponse?>(null) }

    val filteredDebts = remember(state.debts, state.debtSearchQuery) {
        val q = state.debtSearchQuery.trim()
        if (q.isEmpty()) state.debts
        else state.debts.filter {
            it.personName.contains(q, ignoreCase = true) ||
                it.description.orEmpty().contains(q, ignoreCase = true)
        }
    }

    val activeDebts = remember(filteredDebts) { filteredDebts.filter { !it.isPaid } }
    val settledDebts = remember(filteredDebts) { filteredDebts.filter { it.isPaid } }
    val uniqueContacts = remember(state.debts) {
        state.debts.map { it.personName }.distinct().take(8)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 280.dp)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Header matching Pay Anyone mockup
            item {
                ScreenTopBar(
                    title = stringResource(R.string.pay_title),
                    onBack = onBack,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCircleIconButton(
                                icon = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                onClick = { showSearchBar = !showSearchBar },
                                modifier = Modifier.testTag("pay_search_button"),
                            )
                            GlassCircleIconButton(
                                icon = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add),
                                onClick = {
                                    prefillPerson = ""
                                    createDebtType = "lent"
                                },
                                modifier = Modifier.testTag("pay_add_debt_button"),
                            )
                        }
                    },
                )
            }

            item {
                AnimatedVisibility(visible = showSearchBar) {
                    OutlinedTextField(
                        value = state.debtSearchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Hamkor ismi bo'yicha qidirish...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .background(SurfacePure, RoundedCornerShape(16.dp)),
                    )
                }
            }

            // Floating White Hero Card with Paper Plane Coin Illustration + Pay / Request buttons
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfacePure,
                    border = BorderStroke(1.dp, BorderHairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = CobaltDeep.copy(alpha = 0.14f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sof qarz • ${state.debtSummary.totalDebts} ta yozuv",
                                    style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                BalanceAmountRow(
                                    amount = state.debtSummary.netDebt,
                                    isHidden = state.isBalanceHidden,
                                    onToggleHidden = onToggleBalanceHidden,
                                    primaryColor = InkPrimary,
                                    decimalColor = InkSecondary,
                                    fontSize = 26.sp,
                                )
                            }
                            PaperPlaneCoinArtwork(modifier = Modifier.size(66.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Mini summary strip: Lent vs Borrowed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Berilgan: ${Formatters.formatCompact(state.debtSummary.totalLent)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EmeraldGreen,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                            Text("•", color = InkSecondary)
                            Text(
                                text = "Olingan: ${Formatters.formatCompact(state.debtSummary.totalBorrowed)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CoralRed,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Two action pill buttons: Pay (Blue) and Request (Soft Gray)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(CobaltVibrant, CobaltPrimary),
                                        ),
                                    )
                                    .clickable {
                                        prefillPerson = ""
                                        createDebtType = "lent"
                                    }
                                    .testTag("pay_lent_button"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.pay_lent),
                                        style = MaterialTheme.typography.labelLarge.copy(color = Color.White),
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.NorthEast,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    prefillPerson = ""
                                    createDebtType = "borrowed"
                                },
                                shape = RoundedCornerShape(50),
                                color = SurfacePill,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pay_borrowed_button"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.pay_borrowed),
                                        style = MaterialTheme.typography.labelLarge.copy(color = InkPrimary),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.SouthWest,
                                        contentDescription = null,
                                        tint = InkPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Pastel Circular Filter Shortcuts matching Pay Anyone mockup
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Qarz turlari",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        PastelCircleAction(
                            icon = Icons.Rounded.WarningAmber,
                            label = stringResource(R.string.pay_overdue),
                            backgroundColor = GoldSoftBg,
                            iconTint = GoldIcon,
                            isSelected = state.debtFilter == DebtFilter.OVERDUE,
                            onClick = {
                                onSelectFilter(
                                    if (state.debtFilter == DebtFilter.OVERDUE) DebtFilter.ALL else DebtFilter.OVERDUE,
                                )
                            },
                            testTag = "debt_filter_overdue",
                            modifier = Modifier.weight(1f),
                        )
                        PastelCircleAction(
                            icon = Icons.Rounded.Schedule,
                            label = stringResource(R.string.pay_upcoming),
                            backgroundColor = LavenderSoftBg,
                            iconTint = LavenderPurple,
                            isSelected = state.debtFilter == DebtFilter.UPCOMING,
                            onClick = {
                                onSelectFilter(
                                    if (state.debtFilter == DebtFilter.UPCOMING) DebtFilter.ALL else DebtFilter.UPCOMING,
                                )
                            },
                            testTag = "debt_filter_upcoming",
                            modifier = Modifier.weight(1f),
                        )
                        PastelCircleAction(
                            icon = Icons.Rounded.NorthEast,
                            label = stringResource(R.string.pay_lent),
                            backgroundColor = CyanSoftBg,
                            iconTint = CyanAccent,
                            isSelected = state.debtFilter == DebtFilter.LENT,
                            onClick = {
                                onSelectFilter(
                                    if (state.debtFilter == DebtFilter.LENT) DebtFilter.ALL else DebtFilter.LENT,
                                )
                            },
                            testTag = "debt_filter_lent",
                            modifier = Modifier.weight(1f),
                        )
                        PastelCircleAction(
                            icon = Icons.Rounded.SouthWest,
                            label = stringResource(R.string.pay_borrowed),
                            backgroundColor = CoralOrangeSoft,
                            iconTint = CoralOrange,
                            isSelected = state.debtFilter == DebtFilter.BORROWED,
                            onClick = {
                                onSelectFilter(
                                    if (state.debtFilter == DebtFilter.BORROWED) DebtFilter.ALL else DebtFilter.BORROWED,
                                )
                            },
                            testTag = "debt_filter_borrowed",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Favorites / Contacts Row with circular avatars + Add button
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.pay_favorites),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = InkPrimary,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        if (state.debtFilter != DebtFilter.ALL) {
                            Text(
                                text = "Filtrni tozalash",
                                style = MaterialTheme.typography.labelMedium.copy(color = CobaltPrimary),
                                modifier = Modifier
                                    .clickable { onSelectFilter(DebtFilter.ALL) }
                                    .padding(4.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(uniqueContacts) { person ->
                            ContactAvatarTile(
                                name = person,
                                onClick = {
                                    prefillPerson = person
                                    createDebtType = "lent"
                                },
                            )
                        }
                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable {
                                        prefillPerson = ""
                                        createDebtType = "lent"
                                    }
                                    .testTag("pay_favorites_add"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(SurfacePure)
                                        .border(1.5.dp, BorderHairline, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.cd_add),
                                        tint = InkPrimary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Qo'shish",
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                                )
                            }
                        }
                    }
                }
            }

            if (state.debtsError != null) {
                item {
                    ErrorBannerCard(
                        message = state.debtsError,
                        onRetry = onRetry,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // Pending Requests (Active Debts) with blue count badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pay_pending_requests),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(CobaltPrimary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = activeDebts.size.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }

            if (state.isDebtsLoading && state.debts.isEmpty()) {
                items(3) {
                    ShimmerSkeletonCard(
                        height = 82.dp,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else if (activeDebts.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Faol qarzlar yo'q",
                        subtitle = "Yangi berilgan yoki olingan qarzni qo'shib muddatlarini kuzatib boring.",
                        actionLabel = "Qarz qo'shish",
                        onAction = {
                            prefillPerson = ""
                            createDebtType = "lent"
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(activeDebts, key = { it.id }) { debt ->
                    PendingDebtCard(
                        debt = debt,
                        isBalanceHidden = state.isBalanceHidden,
                        onApprovePayment = { payingDebt = debt },
                        onDismissDelete = { deletingDebt = debt },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            // Recent Activity (Settled / Paid Debts)
            if (settledDebts.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.pay_recent_activity),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                items(settledDebts, key = { "settled_${it.id}" }) { debt ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InitialsAvatar(name = debt.personName, size = 42.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = debt.personName,
                                    style = MaterialTheme.typography.titleSmall.copy(color = InkPrimary),
                                )
                                Text(
                                    text = "To'liq yopilgan • ${Formatters.formatShortDate(debt.paidDate ?: debt.updatedAt)}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = EmeraldGreen),
                                )
                            }
                            Text(
                                text = Formatters.formatAmount(debt.amount),
                                style = MaterialTheme.typography.labelLarge.copy(color = InkSecondary),
                            )
                        }
                    }
                }
            }
        }
    }

    // Create Debt Modal
    createDebtType?.let { type ->
        CreateDebtDialog(
            initialType = type,
            initialPerson = prefillPerson,
            onDismiss = { createDebtType = null },
            onSubmit = { chosenType, amount, person, phone, dueDays, desc ->
                onCreateDebt(chosenType, amount, person, phone, dueDays, desc)
                createDebtType = null
            },
        )
    }

    // Record Payment Modal (triggered by green ✓ button)
    payingDebt?.let { debt ->
        DebtPaymentDialog(
            debt = debt,
            onDismiss = { payingDebt = null },
            onConfirm = { amount, note ->
                onRecordPayment(debt.id, amount, note)
                payingDebt = null
            },
        )
    }

    // Confirm Delete Modal (triggered by soft red ✕ button)
    deletingDebt?.let { debt ->
        AlertDialog(
            onDismissRequest = { deletingDebt = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfacePure,
            title = { Text("Qarzni o'chirish") },
            text = { Text("${debt.personName} bilan bog'liq qarz yozuvini o'chirishni tasdiqlaysizmi?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDebt(debt.id)
                        deletingDebt = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDebt = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun ContactAvatarTile(
    name: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(62.dp)
            .clickable(onClick = onClick),
    ) {
        Box {
            InitialsAvatar(name = name, size = 54.dp)
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = CobaltPrimary,
                modifier = Modifier
                    .size(18.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name.substringBefore(" "),
            style = MaterialTheme.typography.labelSmall.copy(color = InkPrimary),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InitialsAvatar(
    name: String,
    size: androidx.compose.ui.unit.Dp,
) {
    val palette = listOf(
        CobaltSoft to CobaltPrimary,
        EmeraldSoftBg to EmeraldGreen,
        LavenderSoftBg to LavenderPurple,
        GoldSoftBg to GoldIcon,
        CoralOrangeSoft to CoralOrange,
    )
    val (bg, fg) = palette[kotlin.math.abs(name.hashCode()) % palette.size]
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall.copy(
                color = fg,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun PendingDebtCard(
    debt: DebtResponse,
    isBalanceHidden: Boolean,
    onApprovePayment: () -> Unit,
    onDismissDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = SurfacePure,
        border = BorderStroke(1.dp, BorderHairline),
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp), ambientColor = CobaltDeep.copy(alpha = 0.06f))
            .testTag("debt_card_${debt.id}"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialsAvatar(name = debt.personName, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = debt.personName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = InkPrimary,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                val amountStr = if (isBalanceHidden) "•••" else Formatters.formatAmount(debt.remainingAmount)
                val kind = if (debt.isLent) "Berilgan" else "Olingan"
                Text(
                    text = "$amountStr • $kind",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (debt.isLent) CobaltPrimary else CoralRed,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!debt.dueDate.isNullOrBlank()) {
                    Text(
                        text = "Muddat: ${Formatters.formatShortDate(debt.dueDate)}",
                        style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))

            // Signature red ✕ and green ✓ circular action buttons from Pay Anyone mockup
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(CoralSoftBg)
                    .clickable(onClick = onDismissDelete)
                    .testTag("debt_delete_${debt.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.delete),
                    tint = CoralRed,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(EmeraldApprove)
                    .clickable(onClick = onApprovePayment)
                    .testTag("debt_pay_${debt.id}"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "To'lov qo'shish",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CreateDebtDialog(
    initialType: String,
    initialPerson: String,
    onDismiss: () -> Unit,
    onSubmit: (type: String, amount: Double, person: String, phone: String, dueDays: Int?, desc: String) -> Unit,
) {
    var selectedType by remember { mutableStateOf(initialType) }
    var personName by remember { mutableStateOf(initialPerson) }
    var amountText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var dueDaysText by remember { mutableStateOf("14") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = SurfacePure,
        title = { Text("Yangi qarz qo'shish", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { selectedType = "lent" },
                        shape = RoundedCornerShape(50),
                        color = if (selectedType == "lent") CobaltPrimary else SurfacePill,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Berilgan",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selectedType == "lent") Color.White else InkPrimary,
                            ),
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                    Surface(
                        onClick = { selectedType = "borrowed" },
                        shape = RoundedCornerShape(50),
                        color = if (selectedType == "borrowed") CoralRed else SurfacePill,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "Olingan",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (selectedType == "borrowed") Color.White else InkPrimary,
                            ),
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Hamkor ismi") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Summa (UZS)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telefon (ixtiyoriy)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dueDaysText,
                    onValueChange = { dueDaysText = it.filter { c -> c.isDigit() } },
                    label = { Text("Qaytarish muddati (kun)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Izoh (ixtiyoriy)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
                    val days = dueDaysText.toIntOrNull()?.takeIf { it > 0 }
                    onSubmit(selectedType, parsedAmount, personName, phone, days, description)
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

@Composable
private fun DebtPaymentDialog(
    debt: DebtResponse,
    onDismiss: () -> Unit,
    onConfirm: (amount: Double, note: String) -> Unit,
) {
    var amountText by remember(debt.id) { mutableStateOf(debt.remainingAmount.toLong().toString()) }
    var note by remember(debt.id) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = SurfacePure,
        title = { Text("To'lov qayd etish") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${debt.personName} • Qoldiq: ${Formatters.formatAmount(debt.remainingAmount)}",
                    style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("To'lov summasi (UZS)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Izoh (ixtiyoriy)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    onConfirm(amt, note)
                },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldApprove),
            ) {
                Text("Tasdiqlash")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}
