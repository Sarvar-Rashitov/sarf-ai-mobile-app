package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CategoryResponse
import com.example.data.model.SubscriptionStatusResponse
import com.example.data.model.UserResponse
import com.example.ui.state.Formatters
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CobaltDeep
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CobaltSoft
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralSoftBg
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldSoftBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SurfacePill
import com.example.ui.theme.SurfacePure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomSheet(
    user: UserResponse,
    subscription: SubscriptionStatusResponse?,
    isOpeningPayment: Boolean,
    onDismiss: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenClickPayment: () -> Unit,
    onLogout: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfacePure,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // User Profile Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(CobaltSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = CobaltPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = buildString {
                            if (!user.username.isNullOrBlank()) {
                                append("@${user.username} • ")
                            }
                            append("ID: ${user.telegramId}")
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = InkSecondary),
                    )
                }
            }

            // Subscription Status Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CobaltSoft,
                border = BorderStroke(1.dp, CobaltPrimary.copy(alpha = 0.20f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = CobaltPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Obuna holati",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = CobaltDeep,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if ((subscription?.hasAccess ?: user.hasAccess) == true) EmeraldSoftBg else CoralSoftBg,
                        ) {
                            Text(
                                text = subscription?.status ?: user.subscriptionStatus ?: "TRIAL",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if ((subscription?.hasAccess ?: user.hasAccess) == true) EmeraldGreen else CoralRed,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    val daysLeft = subscription?.daysRemaining ?: user.daysRemaining ?: 0
                    Text(
                        text = subscription?.message ?: "Qolgan muddat: $daysLeft kun",
                        style = MaterialTheme.typography.bodySmall.copy(color = InkPrimary),
                    )

                    if (subscription != null && subscription.subscriptionPriceUzs > 0) {
                        Text(
                            text = "Tarif: ${Formatters.formatAmount(subscription.subscriptionPriceUzs)} / oy",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = CobaltDeep,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }

                    Button(
                        onClick = onOpenClickPayment,
                        enabled = !isOpeningPayment,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_click_pay_button"),
                    ) {
                        if (isOpeningPayment) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Click orqali obunani uzaytirish")
                        }
                    }
                }
            }

            // Manage Categories Row
            Surface(
                onClick = {
                    onDismiss()
                    onOpenCategories()
                },
                shape = RoundedCornerShape(18.dp),
                color = SurfacePill,
                border = BorderStroke(1.dp, BorderHairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_categories_button"),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = CobaltPrimary,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Kategoriyalarni boshqarish",
                        style = MaterialTheme.typography.titleSmall.copy(color = InkPrimary),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            HorizontalDivider(color = BorderHairline)

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onLogout()
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_logout_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesBottomSheet(
    categories: List<CategoryResponse>,
    onDismiss: () -> Unit,
    onCreateCategory: (name: String, type: String) -> Unit,
    onDeleteCategory: (id: Int) -> Unit,
) {
    var nameInput by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("EXPENSE") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfacePure,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Kategoriyalar",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    onClick = { selectedType = "EXPENSE" },
                    shape = RoundedCornerShape(50),
                    color = if (selectedType == "EXPENSE") CobaltPrimary else SurfacePill,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Chiqim",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selectedType == "EXPENSE") Color.White else InkPrimary,
                        ),
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
                Surface(
                    onClick = { selectedType = "INCOME" },
                    shape = RoundedCornerShape(50),
                    color = if (selectedType == "INCOME") EmeraldGreen else SurfacePill,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Kirim",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selectedType == "INCOME") Color.White else InkPrimary,
                        ),
                        modifier = Modifier.padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = { Text("Yangi kategoriya nomi") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            onCreateCategory(nameInput, selectedType)
                            nameInput = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                    modifier = Modifier.height(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(categories, key = { it.id }) { cat ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfacePill,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = InkPrimary),
                                )
                                Text(
                                    text = if (cat.isIncome) "Kirim" else "Chiqim",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (cat.isIncome) EmeraldGreen else InkSecondary,
                                    ),
                                )
                            }
                            if (!cat.isDefault) {
                                IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.delete),
                                        tint = CoralRed,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
