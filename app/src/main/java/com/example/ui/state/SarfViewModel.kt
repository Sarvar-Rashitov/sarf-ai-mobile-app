package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SecureTokenStorage
import com.example.data.model.CategoryCreate
import com.example.data.model.DebtCreate
import com.example.data.model.DebtPaymentCreate
import com.example.data.model.TransactionCreate
import com.example.data.model.TransactionUpdate
import com.example.data.remote.ApiResult
import com.example.data.remote.SarfApiClient
import com.example.data.repository.SarfRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SarfViewModel(application: Application) : AndroidViewModel(application) {

    private val tokenStorage = SecureTokenStorage(application.applicationContext)
    private val apiClient = SarfApiClient(tokenStorage)
    private val repository = SarfRepository(apiClient, tokenStorage)

    private val _uiState = MutableStateFlow(SarfUiState())
    val uiState: StateFlow<SarfUiState> = _uiState.asStateFlow()

    init {
        observeUnauthorizedEvents()
        restoreSession()
    }

    private fun observeUnauthorizedEvents() {
        viewModelScope.launch {
            repository.unauthorizedEvents.collect {
                repository.clearSession()
                val savedTg = repository.getSavedTelegramId()
                _uiState.update {
                    SarfUiState(
                        authState = AuthUiState.Unauthenticated(
                            telegramInput = savedTg,
                            error = "Sessiya muddati tugadi. Qayta kiring.",
                        ),
                    )
                }
            }
        }
    }

    private fun restoreSession() {
        viewModelScope.launch {
            val savedTg = repository.getSavedTelegramId()
            val token = repository.loadSavedToken()
            if (token.isNullOrBlank()) {
                _uiState.update {
                    it.copy(authState = AuthUiState.Unauthenticated(telegramInput = savedTg))
                }
                return@launch
            }
            when (val me = repository.getCurrentUser()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(authState = AuthUiState.Authenticated(me.data)) }
                    loadAllData(me.data.telegramId)
                }
                is ApiResult.Error -> {
                    if (me.isUnauthorized) {
                        repository.clearSession()
                    }
                    _uiState.update {
                        it.copy(
                            authState = AuthUiState.Unauthenticated(
                                telegramInput = savedTg,
                                error = if (me.isUnauthorized) null else me.message,
                            ),
                        )
                    }
                }
            }
        }
    }

    // ==================== Auth Actions ====================

    fun updateTelegramInput(value: String) {
        _uiState.update { state ->
            val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
            state.copy(authState = auth.copy(telegramInput = value, error = null))
        }
    }

    fun updateOtpInput(value: String) {
        val cleaned = value.filter { it.isLetterOrDigit() }.take(32)
        _uiState.update { state ->
            val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
            state.copy(authState = auth.copy(otpCode = cleaned, error = null))
        }
    }

    fun requestOtp() {
        val current = _uiState.value.authState as? AuthUiState.Unauthenticated ?: return
        val input = current.telegramInput.trim()
        if (input.isEmpty()) {
            _uiState.update {
                it.copy(authState = current.copy(error = "Telegram ID yoki @username kiriting"))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(authState = current.copy(isSubmitting = true, error = null))
            }
            when (val res = repository.requestOtp(input)) {
                is ApiResult.Success -> {
                    _uiState.update { state ->
                        val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
                        state.copy(
                            authState = auth.copy(
                                isSubmitting = false,
                                otpRequested = true,
                                otpInfoMessage = res.data.message.ifBlank {
                                    "Tasdiqlash kodi Telegram botingizga yuborildi (${res.data.expiresInMinutes ?: 5} daqiqa amal qiladi)."
                                },
                                error = null,
                            ),
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
                        state.copy(
                            authState = auth.copy(isSubmitting = false, error = res.message),
                        )
                    }
                }
            }
        }
    }

    fun verifyOtp() {
        val current = _uiState.value.authState as? AuthUiState.Unauthenticated ?: return
        val code = current.otpCode.trim()
        if (code.length < 4) {
            _uiState.update {
                it.copy(authState = current.copy(error = "Kamida 4 belgili kodni kiriting"))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(authState = current.copy(isSubmitting = true, error = null))
            }
            when (val verify = repository.verifyOtp(current.telegramInput, code)) {
                is ApiResult.Success -> {
                    when (val me = repository.getCurrentUser()) {
                        is ApiResult.Success -> {
                            _uiState.update {
                                it.copy(
                                    authState = AuthUiState.Authenticated(me.data),
                                    snackbarMessage = "Xush kelibsiz, ${me.data.displayName}!",
                                )
                            }
                            loadAllData(me.data.telegramId)
                        }
                        is ApiResult.Error -> {
                            _uiState.update { state ->
                                val auth = state.authState as? AuthUiState.Unauthenticated
                                    ?: return@update state
                                state.copy(
                                    authState = auth.copy(
                                        isSubmitting = false,
                                        error = me.message,
                                    ),
                                )
                            }
                        }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update { state ->
                        val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
                        state.copy(
                            authState = auth.copy(isSubmitting = false, error = verify.message),
                        )
                    }
                }
            }
        }
    }

    fun resetOtpStep() {
        _uiState.update { state ->
            val auth = state.authState as? AuthUiState.Unauthenticated ?: return@update state
            state.copy(
                authState = auth.copy(
                    otpRequested = false,
                    otpCode = "",
                    otpInfoMessage = null,
                    error = null,
                ),
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            val savedTg = repository.getSavedTelegramId()
            repository.clearSession()
            _uiState.value = SarfUiState(
                authState = AuthUiState.Unauthenticated(telegramInput = savedTg),
                snackbarMessage = "Hisobdan muvaffaqiyatli chiqdingiz",
            )
        }
    }

    // ==================== Navigation & UI State ====================

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab) }
        when (tab) {
            MainTab.HOME -> refreshDashboard()
            MainTab.MOVE -> loadTransactions()
            MainTab.PAY -> loadDebts()
            MainTab.DEALS -> loadForecastAndInsights()
        }
    }

    fun toggleBalanceVisibility() {
        _uiState.update { it.copy(isBalanceHidden = !it.isBalanceHidden) }
    }

    fun setPeriodFilter(period: PeriodFilter) {
        _uiState.update { it.copy(selectedPeriod = period) }
        refreshDashboard()
    }

    fun openTransferScreen(initialType: String) {
        _uiState.update {
            it.copy(
                showTransferScreen = true,
                transferInitialType = initialType,
                transferError = null,
                transferReceipt = null,
            )
        }
        if (_uiState.value.categories.isEmpty()) {
            loadCategories()
        }
    }

    fun closeTransferScreen() {
        _uiState.update {
            it.copy(
                showTransferScreen = false,
                transferError = null,
                transferReceipt = null,
            )
        }
    }

    fun setProfileSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showProfileSheet = visible) }
        if (visible) {
            val tgId = (_uiState.value.authState as? AuthUiState.Authenticated)?.user?.telegramId
            if (tgId != null) loadSubscriptionStatus(tgId)
        }
    }

    fun setCategoriesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showCategoriesSheet = visible) }
        if (visible) loadCategories()
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun consumePendingPaymentUrl() {
        _uiState.update { it.copy(pendingPaymentUrl = null) }
    }

    // ==================== Data Loading ====================

    fun loadAllData(telegramId: Long? = null) {
        val tgId = telegramId
            ?: (_uiState.value.authState as? AuthUiState.Authenticated)?.user?.telegramId
        refreshDashboard()
        loadTransactions()
        loadCategories()
        loadDebts()
        loadForecastAndInsights()
        if (tgId != null) {
            loadSubscriptionStatus(tgId)
        }
    }

    fun refreshDashboard() {
        val period = _uiState.value.selectedPeriod
        val start = Formatters.isoDaysAgoUtc(period.days)
        val end = Formatters.isoNowUtc()
        viewModelScope.launch {
            _uiState.update { it.copy(isDashboardLoading = true, dashboardError = null) }
            val summaryDef = async { repository.getAnalyticsSummary(startDate = start, endDate = end) }
            val categoriesDef = async {
                repository.getAnalyticsByCategory(startDate = start, endDate = end, type = "EXPENSE")
            }
            val forecastDef = async { repository.getForecast(forecastDays = 30, historicalDays = 90) }

            val summaryRes = summaryDef.await()
            val catRes = categoriesDef.await()
            val forecastRes = forecastDef.await()

            _uiState.update { state ->
                state.copy(
                    isDashboardLoading = false,
                    dashboardError = (summaryRes as? ApiResult.Error)?.message,
                    summary = (summaryRes as? ApiResult.Success)?.data ?: state.summary,
                    categoryBreakdown = (catRes as? ApiResult.Success)?.data ?: state.categoryBreakdown,
                    forecast = (forecastRes as? ApiResult.Success)?.data ?: state.forecast,
                )
            }
        }
    }

    fun setTransactionTypeFilter(type: String?) {
        _uiState.update { it.copy(transactionTypeFilter = type) }
        loadTransactions()
    }

    fun loadTransactions() {
        val typeFilter = _uiState.value.transactionTypeFilter
        viewModelScope.launch {
            _uiState.update { it.copy(isTransactionsLoading = true, transactionsError = null) }
            when (val res = repository.getTransactions(type = typeFilter, limit = 100)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isTransactionsLoading = false,
                            transactions = res.data,
                            transactionsError = null,
                        )
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isTransactionsLoading = false, transactionsError = res.message)
                    }
                }
            }
        }
    }

    fun loadCategories() {
        viewModelScope.launch {
            when (val res = repository.getCategories()) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(categories = res.data) }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun submitTransaction(
        amount: Double,
        type: String,
        categoryId: Int?,
        categoryName: String,
        description: String,
    ) {
        if (amount <= 0.0) {
            _uiState.update { it.copy(transferError = "Summa 0 dan katta bo'lishi kerak") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingTransfer = true, transferError = null) }
            val req = TransactionCreate(
                amount = amount,
                type = type,
                categoryId = categoryId,
                description = description.trim().ifBlank { null },
                transactionDate = Formatters.isoNowUtc(),
            )
            when (val res = repository.createTransaction(req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingTransfer = false,
                            transferError = null,
                            transferReceipt = TransferReceiptData(
                                transaction = res.data,
                                categoryLabel = res.data.categoryName ?: categoryName,
                                note = res.data.description ?: description.ifBlank { "Izohsiz" },
                            ),
                        )
                    }
                    refreshDashboard()
                    loadTransactions()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isSubmittingTransfer = false, transferError = res.message)
                    }
                }
            }
        }
    }

    fun updateTransaction(
        transactionId: Int,
        amount: Double,
        description: String,
    ) {
        if (amount <= 0.0) {
            _uiState.update { it.copy(snackbarMessage = "Summa 0 dan katta bo'lishi kerak") }
            return
        }
        viewModelScope.launch {
            val req = TransactionUpdate(
                amount = amount,
                description = description.trim().ifBlank { null },
            )
            when (val res = repository.updateTransaction(transactionId, req)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(snackbarMessage = "Tranzaksiya yangilandi") }
                    loadTransactions()
                    refreshDashboard()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(snackbarMessage = res.message) }
                }
            }
        }
    }

    fun deleteTransaction(transactionId: Int) {
        viewModelScope.launch {
            when (val res = repository.deleteTransaction(transactionId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(snackbarMessage = "Tranzaksiya o'chirildi") }
                    loadTransactions()
                    refreshDashboard()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(snackbarMessage = res.message) }
                }
            }
        }
    }

    fun createCategory(name: String, type: String) {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) {
            _uiState.update { it.copy(snackbarMessage = "Kategoriya nomini kiriting") }
            return
        }
        viewModelScope.launch {
            when (val res = repository.createCategory(CategoryCreate(name = cleaned, type = type))) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(snackbarMessage = "Kategoriya qo'shildi") }
                    loadCategories()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(snackbarMessage = res.message) }
                }
            }
        }
    }

    fun deleteCategory(categoryId: Int) {
        viewModelScope.launch {
            when (val res = repository.deleteCategory(categoryId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(snackbarMessage = "Kategoriya o'chirildi") }
                    loadCategories()
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(snackbarMessage = res.message) }
                }
            }
        }
    }

    // ==================== Debts ====================

    fun setDebtFilter(filter: DebtFilter) {
        _uiState.update { it.copy(debtFilter = filter) }
        loadDebts()
    }

    fun setDebtSearchQuery(query: String) {
        _uiState.update { it.copy(debtSearchQuery = query) }
    }

    fun loadDebts() {
        val filter = _uiState.value.debtFilter
        viewModelScope.launch {
            _uiState.update { it.copy(isDebtsLoading = true, debtsError = null) }
            val summaryDef = async { repository.getDebtSummary() }
            val listDef = async {
                when (filter) {
                    DebtFilter.ALL -> repository.getDebts()
                    DebtFilter.OVERDUE -> repository.getOverdueDebts()
                    DebtFilter.UPCOMING -> repository.getUpcomingDebts(days = 7)
                    DebtFilter.LENT -> repository.getDebts(type = "lent")
                    DebtFilter.BORROWED -> repository.getDebts(type = "borrowed")
                }
            }
            val summaryRes = summaryDef.await()
            val listRes = listDef.await()
            _uiState.update { state ->
                state.copy(
                    isDebtsLoading = false,
                    debtsError = (listRes as? ApiResult.Error)?.message,
                    debtSummary = (summaryRes as? ApiResult.Success)?.data ?: state.debtSummary,
                    debts = (listRes as? ApiResult.Success)?.data ?: state.debts,
                )
            }
        }
    }

    fun createDebt(
        type: String,
        amount: Double,
        personName: String,
        personPhone: String,
        dueDays: Int?,
        description: String,
    ) {
        val cleanedName = personName.trim()
        if (cleanedName.isEmpty() || amount <= 0.0) {
            _uiState.update { it.copy(snackbarMessage = "Ism va musbat summani kiriting") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingDebt = true) }
            val req = DebtCreate(
                type = type,
                amount = amount,
                personName = cleanedName,
                personPhone = personPhone.trim().ifBlank { null },
                debtDate = Formatters.isoNowUtc(),
                dueDate = dueDays?.let { Formatters.isoDaysFromNowUtc(it) },
                description = description.trim().ifBlank { null },
            )
            when (val res = repository.createDebt(req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = "Qarz yozuvi saqlandi")
                    }
                    loadDebts()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = res.message)
                    }
                }
            }
        }
    }

    fun recordDebtPayment(debtId: Int, amount: Double, note: String = "") {
        if (amount <= 0.0) {
            _uiState.update { it.copy(snackbarMessage = "To'lov summasi 0 dan katta bo'lishi kerak") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingDebt = true) }
            val req = DebtPaymentCreate(
                amount = amount,
                paymentDate = Formatters.isoNowUtc(),
                description = note.trim().ifBlank { null },
            )
            when (val res = repository.addDebtPayment(debtId, req)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = "To'lov qayd etildi")
                    }
                    loadDebts()
                    refreshDashboard()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = res.message)
                    }
                }
            }
        }
    }

    fun deleteDebt(debtId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isMutatingDebt = true) }
            when (val res = repository.deleteDebt(debtId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = "Qarz o'chirildi")
                    }
                    loadDebts()
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isMutatingDebt = false, snackbarMessage = res.message)
                    }
                }
            }
        }
    }

    // ==================== AI Forecast & Insights ====================

    fun loadForecastAndInsights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isForecastLoading = true, forecastError = null) }
            val forecastDef = async { repository.getForecast(forecastDays = 30, historicalDays = 90) }
            val insightsDef = async { repository.getSpendingInsights(days = 30) }
            val budgetDef = async { repository.getBudgetRecommendations() }

            val fRes = forecastDef.await()
            val iRes = insightsDef.await()
            val bRes = budgetDef.await()

            _uiState.update { state ->
                state.copy(
                    isForecastLoading = false,
                    forecastError = (fRes as? ApiResult.Error)?.message,
                    forecast = (fRes as? ApiResult.Success)?.data ?: state.forecast,
                    insights = (iRes as? ApiResult.Success)?.data ?: state.insights,
                    budgetRule = (bRes as? ApiResult.Success)?.data ?: state.budgetRule,
                )
            }
        }
    }

    fun runScenarioSimulation(incomeDeltaPercent: Double, expenseDeltaPercent: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSimulating = true) }
            when (
                val res = repository.simulateScenario(
                    incomeChangePercent = incomeDeltaPercent,
                    expenseChangePercent = expenseDeltaPercent,
                    forecastDays = 30,
                )
            ) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isSimulating = false, simulationResult = res.data) }
                }
                is ApiResult.Error -> {
                    _uiState.update { it.copy(isSimulating = false, snackbarMessage = res.message) }
                }
            }
        }
    }

    // ==================== Subscription & Click Checkout ====================

    private fun loadSubscriptionStatus(telegramId: Long) {
        viewModelScope.launch {
            when (val res = repository.getSubscriptionStatus(telegramId)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(subscriptionStatus = res.data) }
                }
                is ApiResult.Error -> Unit
            }
        }
    }

    fun openClickSubscriptionCheckout() {
        val user = (_uiState.value.authState as? AuthUiState.Authenticated)?.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isOpeningPayment = true) }
            when (val res = repository.getPaymentLink(user.telegramId)) {
                is ApiResult.Success -> {
                    val parsed = runCatching { Uri.parse(res.data.paymentUrl) }.getOrNull()
                    if (parsed != null && parsed.scheme.equals("https", ignoreCase = true) && !parsed.host.isNullOrBlank()) {
                        _uiState.update {
                            it.copy(isOpeningPayment = false, pendingPaymentUrl = res.data.paymentUrl)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isOpeningPayment = false,
                                snackbarMessage = "To'lov havolasi xavfsizlik tekshiruvidan o'tmadi",
                            )
                        }
                    }
                }
                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(isOpeningPayment = false, snackbarMessage = res.message)
                    }
                }
            }
        }
    }
}
