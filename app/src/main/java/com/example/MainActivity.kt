package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.FloatingBottomNavDock
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesBottomSheet
import com.example.ui.screens.DealsForecastScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoveScreen
import com.example.ui.screens.PayDebtsScreen
import com.example.ui.screens.ProfileBottomSheet
import com.example.ui.screens.TransferMoneyScreen
import com.example.ui.state.AuthUiState
import com.example.ui.state.MainTab
import com.example.ui.state.SarfViewModel
import com.example.ui.theme.CanvasLight
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.SarfAiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = android.graphics.Color.TRANSPARENT,
                darkScrim = android.graphics.Color.TRANSPARENT,
            ),
        )
        setContent {
            SarfAiTheme {
                SarfAiRootApp()
            }
        }
    }
}

@Composable
fun SarfAiRootApp(
    viewModel: SarfViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(state.pendingPaymentUrl) {
        val url = state.pendingPaymentUrl ?: return@LaunchedEffect
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
        viewModel.consumePendingPaymentUrl()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasLight),
    ) {
        when (val auth = state.authState) {
            is AuthUiState.Checking -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = CobaltPrimary)
                }
            }

            is AuthUiState.Unauthenticated -> {
                AuthScreen(
                    state = auth,
                    onTelegramInputChange = viewModel::updateTelegramInput,
                    onOtpInputChange = viewModel::updateOtpInput,
                    onRequestOtp = viewModel::requestOtp,
                    onVerifyOtp = viewModel::verifyOtp,
                    onChangeAccount = viewModel::resetOtpStep,
                )
            }

            is AuthUiState.Authenticated -> {
                // Hardware Back on secondary tabs returns to Home tab cleanly
                BackHandler(enabled = !state.showTransferScreen && state.activeTab != MainTab.HOME) {
                    viewModel.selectTab(MainTab.HOME)
                }

                if (state.showTransferScreen) {
                    TransferMoneyScreen(
                        state = state,
                        onClose = viewModel::closeTransferScreen,
                        onSubmit = viewModel::submitTransaction,
                    )
                } else {
                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "main_tab_content",
                    ) { tab ->
                        when (tab) {
                            MainTab.HOME -> HomeScreen(
                                state = state,
                                user = auth.user,
                                onToggleBalanceHidden = viewModel::toggleBalanceVisibility,
                                onSelectPeriod = viewModel::setPeriodFilter,
                                onAddMoney = { viewModel.openTransferScreen("INCOME") },
                                onSendMoney = { viewModel.openTransferScreen("EXPENSE") },
                                onOpenForecast = { viewModel.selectTab(MainTab.DEALS) },
                                onOpenProfile = { viewModel.setProfileSheetVisible(true) },
                                onRetry = viewModel::refreshDashboard,
                                onNavigateTab = viewModel::selectTab,
                            )

                            MainTab.MOVE -> MoveScreen(
                                state = state,
                                onBack = { viewModel.selectTab(MainTab.HOME) },
                                onToggleBalanceHidden = viewModel::toggleBalanceVisibility,
                                onReceiveClick = { viewModel.openTransferScreen("INCOME") },
                                onSendClick = { viewModel.openTransferScreen("EXPENSE") },
                                onOpenCategories = { viewModel.setCategoriesSheetVisible(true) },
                                onOpenAnalytics = { viewModel.selectTab(MainTab.DEALS) },
                                onFilterType = viewModel::setTransactionTypeFilter,
                                onUpdateTransaction = viewModel::updateTransaction,
                                onDeleteTransaction = viewModel::deleteTransaction,
                                onRetry = viewModel::loadTransactions,
                            )

                            MainTab.PAY -> PayDebtsScreen(
                                state = state,
                                onBack = { viewModel.selectTab(MainTab.HOME) },
                                onToggleBalanceHidden = viewModel::toggleBalanceVisibility,
                                onSelectFilter = viewModel::setDebtFilter,
                                onSearchQueryChange = viewModel::setDebtSearchQuery,
                                onCreateDebt = viewModel::createDebt,
                                onRecordPayment = viewModel::recordDebtPayment,
                                onDeleteDebt = viewModel::deleteDebt,
                                onRetry = viewModel::loadDebts,
                            )

                            MainTab.DEALS -> DealsForecastScreen(
                                state = state,
                                onBack = { viewModel.selectTab(MainTab.HOME) },
                                onRefresh = viewModel::loadForecastAndInsights,
                                onSimulate = viewModel::runScenarioSimulation,
                            )
                        }
                    }

                    // Floating pill bottom nav dock + detached circular Profile FAB
                    FloatingBottomNavDock(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                        onOpenProfile = { viewModel.setProfileSheetVisible(true) },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }

                if (state.showProfileSheet) {
                    ProfileBottomSheet(
                        user = auth.user,
                        subscription = state.subscriptionStatus,
                        isOpeningPayment = state.isOpeningPayment,
                        onDismiss = { viewModel.setProfileSheetVisible(false) },
                        onOpenCategories = { viewModel.setCategoriesSheetVisible(true) },
                        onOpenClickPayment = viewModel::openClickSubscriptionCheckout,
                        onLogout = viewModel::logout,
                    )
                }

                if (state.showCategoriesSheet) {
                    CategoriesBottomSheet(
                        categories = state.categories,
                        onDismiss = { viewModel.setCategoriesSheetVisible(false) },
                        onCreateCategory = viewModel::createCategory,
                        onDeleteCategory = viewModel::deleteCategory,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = InkPrimary,
                contentColor = Color.White,
            )
        }
    }
}
