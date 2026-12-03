package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CategoryResponse
import com.example.ui.components.CelebrationStarArtwork
import com.example.ui.components.GlassCircleIconButton
import com.example.ui.components.LuminousHeaderBackdrop
import com.example.ui.components.SarfMonogram
import com.example.ui.components.ScreenTopBar
import com.example.ui.state.Formatters
import com.example.ui.state.SarfUiState
import com.example.ui.state.TransferReceiptData
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CobaltVibrant
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.LavenderPurple
import com.example.ui.theme.LavenderSoftBg
import com.example.ui.theme.SurfacePill
import com.example.ui.theme.SurfacePure

@Composable
fun TransferMoneyScreen(
    state: SarfUiState,
    onClose: () -> Unit,
    onSubmit: (amount: Double, type: String, categoryId: Int?, categoryName: String, note: String) -> Unit,
) {
    BackHandler(onBack = onClose)

    val receipt = state.transferReceipt
    if (receipt != null) {
        TransferSuccessReceiptView(
            receipt = receipt,
            onDone = onClose,
        )
        return
    }

    var txType by remember(state.transferInitialType) { mutableStateOf(state.transferInitialType) }
    var amountInput by remember { mutableStateOf("0") }
    var selectedCategory by remember(txType, state.categories) {
        mutableStateOf(
            state.categories.firstOrNull { it.type.equals(txType, ignoreCase = true) },
        )
    }
    var noteText by remember { mutableStateOf("") }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val availableBalance = state.forecast?.currentBalance?.takeIf { it != 0.0 } ?: state.summary.balance
    val filteredCategories = remember(state.categories, txType) {
        state.categories.filter { it.type.equals(txType, ignoreCase = true) }
    }

    fun appendKey(key: String) {
        amountInput = when {
            key == "DEL" -> if (amountInput.length <= 1) "0" else amountInput.dropLast(1)
            key == "." -> if (amountInput.contains(".")) amountInput else "$amountInput."
            amountInput == "0" -> key
            amountInput.length >= 12 -> amountInput
            else -> amountInput + key
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 310.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar matching mockup 4 middle
            ScreenTopBar(
                title = stringResource(R.string.transfer_title),
                onBack = onClose,
                trailing = {
                    GlassCircleIconButton(
                        icon = Icons.Outlined.HelpOutline,
                        contentDescription = "Yordam",
                        onClick = { showHelpDialog = true },
                    )
                },
            )

            // Amount Display Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.transfer_enter_amount),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Color.White.copy(alpha = 0.88f),
                        ),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.30f)),
                    ) {
                        Text(
                            text = "UZS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatRawAmount(amountInput),
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = Color.White,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(34.dp)
                            .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(2.dp)),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${stringResource(R.string.transfer_available_balance)}: ${Formatters.formatAmount(availableBalance)}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.84f),
                    ),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Connected From -> To Cards with centered overlapping Blue Swap Circle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Left Card: Type (EXPENSE / INCOME)
                    Surface(
                        onClick = { txType = if (txType == "EXPENSE") "INCOME" else "EXPENSE" },
                        shape = RoundedCornerShape(20.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .weight(1f)
                            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = CobaltDeep.copy(alpha = 0.08f))
                            .testTag("transfer_type_card"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stringResource(R.string.transfer_from),
                                style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(CobaltSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    SarfMonogram(color = CobaltPrimary, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (txType == "INCOME") "Kirim" else "Chiqim",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = if (txType == "INCOME") EmeraldGreen else InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = txType,
                                        style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                                    )
                                }
                            }
                        }
                    }

                    // Right Card: Category Picker
                    Surface(
                        onClick = { showCategoryPicker = true },
                        shape = RoundedCornerShape(20.dp),
                        color = SurfacePure,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier
                            .weight(1f)
                            .shadow(6.dp, RoundedCornerShape(20.dp), ambientColor = CobaltDeep.copy(alpha = 0.08f))
                            .testTag("transfer_category_card"),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(
                                text = stringResource(R.string.transfer_to),
                                style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedCategory?.name ?: "Umumiy",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = InkPrimary,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Tanlash",
                                        style = MaterialTheme.typography.labelSmall.copy(color = CobaltPrimary),
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(CobaltSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Category,
                                        contentDescription = null,
                                        tint = CobaltPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Centered Overlapping Blue Swap Circle Button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(8.dp, CircleShape, ambientColor = CobaltPrimary.copy(alpha = 0.4f))
                        .clip(CircleShape)
                        .background(CobaltPrimary)
                        .border(3.dp, CanvasLight, CircleShape)
                        .clickable { txType = if (txType == "EXPENSE") "INCOME" else "EXPENSE" }
                        .testTag("transfer_swap_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = stringResource(R.string.cd_swap),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Transfer Time / Note Row Card (purple circular badge + "Instant" pill)
            Surface(
                onClick = { showNoteDialog = true },
                shape = RoundedCornerShape(20.dp),
                color = SurfacePure,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("transfer_note_card"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LavenderSoftBg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = LavenderPurple,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.transfer_time),
                            style = MaterialTheme.typography.titleSmall.copy(color = InkPrimary),
                        )
                        Text(
                            text = noteText.ifBlank { "Izoh qo'shish uchun bosing..." },
                            style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfacePill,
                    ) {
                        Text(
                            text = stringResource(R.string.transfer_instant),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = InkPrimary,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            if (state.transferError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.transferError,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = CoralRed,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Vibrant Blue Pill CTA ("Review Transfer" / "Saqlash")
            Button(
                onClick = {
                    val value = amountInput.toDoubleOrNull() ?: 0.0
                    onSubmit(
                        value,
                        txType,
                        selectedCategory?.id,
                        selectedCategory?.name ?: if (txType == "INCOME") "Kirim" else "Chiqim",
                        noteText,
                    )
                },
                enabled = !state.isSubmittingTransfer,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CobaltPrimary,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp)
                    .testTag("transfer_submit_button"),
            ) {
                if (state.isSubmittingTransfer) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = stringResource(R.string.transfer_review),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Clean White Tile Numeric Keypad (exact match to mockup 4 middle)
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf(".", "0", "DEL"),
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { key ->
                            Surface(
                                onClick = { appendKey(key) },
                                shape = RoundedCornerShape(16.dp),
                                color = SurfacePure,
                                border = BorderStroke(1.dp, BorderHairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("keypad_$key"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (key == "DEL") {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "O'chirish",
                                            tint = InkPrimary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                color = InkPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                            ),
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

    // Category Picker Dialog
    if (showCategoryPicker) {
        AlertDialog(
            onDismissRequest = { showCategoryPicker = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfacePure,
            title = { Text("Kategoriyani tanlang") },
            text = {
                if (filteredCategories.isEmpty()) {
                    Text(
                        text = "Ushbu tur uchun maxsus kategoriyalar topilmadi. Standart 'Umumiy' kategoriya bilan saqlanadi.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary),
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.height(260.dp),
                    ) {
                        items(filteredCategories, key = { it.id }) { cat: CategoryResponse ->
                            val isChosen = selectedCategory?.id == cat.id
                            Surface(
                                onClick = {
                                    selectedCategory = cat
                                    showCategoryPicker = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChosen) CobaltSoft else SurfacePill,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = if (isChosen) CobaltDeep else InkPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                    )
                                    if (isChosen) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = CobaltPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCategoryPicker = false }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    // Note Input Dialog
    if (showNoteDialog) {
        var tempNote by remember { mutableStateOf(noteText) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfacePure,
            title = { Text("Operatsiya izohi") },
            text = {
                OutlinedTextField(
                    value = tempNote,
                    onValueChange = { tempNote = it },
                    placeholder = { Text("Masalan: Tushlik, Ijara, Savdo daromadi...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        noteText = tempNote
                        showNoteDialog = false
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = SurfacePure,
            title = { Text("Tezkor kiritish") },
            text = {
                Text(
                    text = "Markazdagi almashtirish tugmasi orqali Kirim va Chiqim o'rtasida tez o'ting, o'ng kartadan kategoriya tanlang va 'Saqlash' tugmasini bosing.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text(stringResource(R.string.transfer_got_it))
                }
            },
        )
    }
}

/**
 * Exact match to the Transfer Success Receipt screen (mockup 4 right).
 */
@Composable
private fun TransferSuccessReceiptView(
    receipt: TransferReceiptData,
    onDone: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        LuminousHeaderBackdrop(height = 240.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            ScreenTopBar(
                title = stringResource(R.string.transfer_title),
                onBack = onDone,
            )

            Surface(
                shape = RoundedCornerShape(30.dp),
                color = SurfacePure,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .shadow(16.dp, RoundedCornerShape(30.dp), ambientColor = CobaltDeep.copy(alpha = 0.14f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CelebrationStarArtwork(modifier = Modifier.size(68.dp))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.transfer_success_title),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = InkSecondary,
                            fontWeight = FontWeight.Medium,
                        ),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = Formatters.formatAmount(receipt.transaction.amount),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = InkPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // From -> To Summary Pill Box
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfacePill,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.transfer_from),
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                                )
                                Text(
                                    text = if (receipt.transaction.isIncome) "Kirim" else "Chiqim",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(CobaltPrimary),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Text(
                                    text = stringResource(R.string.transfer_to),
                                    style = MaterialTheme.typography.labelSmall.copy(color = InkSecondary),
                                )
                                Text(
                                    text = receipt.categoryLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Key-Value Receipt Details Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfacePill,
                        border = BorderStroke(1.dp, BorderHairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            ReceiptLine("Operatsiya ID", "#${receipt.transaction.id}")
                            HorizontalDivider(color = BorderHairline)
                            ReceiptLine("Kategoriya", receipt.categoryLabel)
                            HorizontalDivider(color = BorderHairline)
                            ReceiptLine("Sana", Formatters.formatShortDate(receipt.transaction.transactionDate))
                            HorizontalDivider(color = BorderHairline)
                            ReceiptLine("Izoh", receipt.note)
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = onDone,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CobaltPrimary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("receipt_got_it_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.transfer_got_it),
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                color = InkPrimary,
                fontWeight = FontWeight.SemiBold,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatRawAmount(raw: String): String {
    if (raw.isEmpty()) return "0"
    val parts = raw.split(".")
    val intPart = parts[0].reversed().chunked(3).joinToString(" ").reversed()
    return if (parts.size > 1) "$intPart.${parts[1]}" else intPart
}
