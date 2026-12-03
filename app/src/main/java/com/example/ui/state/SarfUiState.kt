package com.example.ui.state

import com.example.data.model.AnalyticsSummaryModel
import com.example.data.model.BudgetRuleModel
import com.example.data.model.CategoryBreakdownItem
import com.example.data.model.CategoryResponse
import com.example.data.model.DebtResponse
import com.example.data.model.DebtSummary
import com.example.data.model.ForecastResponse
import com.example.data.model.SimulationResultModel
import com.example.data.model.SpendingInsightsResponse
import com.example.data.model.SubscriptionStatusResponse
import com.example.data.model.TransactionResponse
import com.example.data.model.UserResponse
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class MainTab {
    HOME,
    MOVE,
    PAY,
    DEALS,
}

enum class PeriodFilter(val label: String, val days: Int) {
    WEEK("7 kun", 7),
    MONTH("So'nggi 30 kun", 30),
    QUARTER("90 kun", 90),
}

enum class DebtFilter(val label: String) {
    ALL("Barchasi"),
    OVERDUE("Muddati o'tgan"),
    UPCOMING("Yaqin 7 kun"),
    LENT("Berilgan"),
    BORROWED("Olingan"),
}

sealed interface AuthUiState {
    data object Checking : AuthUiState
    data class Unauthenticated(
        val telegramInput: String = "",
        val otpCode: String = "",
        val otpRequested: Boolean = false,
        val otpInfoMessage: String? = null,
        val isSubmitting: Boolean = false,
        val error: String? = null,
    ) : AuthUiState

    data class Authenticated(val user: UserResponse) : AuthUiState
}

data class TransferReceiptData(
    val transaction: TransactionResponse,
    val categoryLabel: String,
    val note: String,
)

data class SarfUiState(
    val authState: AuthUiState = AuthUiState.Checking,
    val activeTab: MainTab = MainTab.HOME,
    val isBalanceHidden: Boolean = false,
    val selectedPeriod: PeriodFilter = PeriodFilter.MONTH,

    // Home / Dashboard
    val isDashboardLoading: Boolean = false,
    val dashboardError: String? = null,
    val summary: AnalyticsSummaryModel = AnalyticsSummaryModel(),
    val categoryBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val subscriptionStatus: SubscriptionStatusResponse? = null,

    // Move / Transactions
    val isTransactionsLoading: Boolean = false,
    val transactionsError: String? = null,
    val transactions: List<TransactionResponse> = emptyList(),
    val transactionTypeFilter: String? = null, // null = All, "INCOME", "EXPENSE"
    val categories: List<CategoryResponse> = emptyList(),

    // Pay / Debts
    val isDebtsLoading: Boolean = false,
    val debtsError: String? = null,
    val debtSummary: DebtSummary = DebtSummary(),
    val debts: List<DebtResponse> = emptyList(),
    val debtFilter: DebtFilter = DebtFilter.ALL,
    val debtSearchQuery: String = "",
    val isMutatingDebt: Boolean = false,

    // Deals / AI Forecast & Insights
    val isForecastLoading: Boolean = false,
    val forecastError: String? = null,
    val forecast: ForecastResponse? = null,
    val insights: SpendingInsightsResponse? = null,
    val budgetRule: BudgetRuleModel? = null,
    val simulationResult: SimulationResultModel? = null,
    val isSimulating: Boolean = false,

    // Transfer Flow
    val showTransferScreen: Boolean = false,
    val transferInitialType: String = "EXPENSE", // "INCOME" or "EXPENSE"
    val isSubmittingTransfer: Boolean = false,
    val transferError: String? = null,
    val transferReceipt: TransferReceiptData? = null,

    // Profile & Modals
    val showProfileSheet: Boolean = false,
    val showCategoriesSheet: Boolean = false,
    val isOpeningPayment: Boolean = false,
    val pendingPaymentUrl: String? = null,
    val snackbarMessage: String? = null,
)

object Formatters {
    private val spaceSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ' '
        decimalSeparator = '.'
    }

    fun formatAmount(value: Double, currency: String = "UZS", signed: Boolean = false): String {
        val absVal = kotlin.math.abs(value)
        val df = DecimalFormat("#,##0", spaceSymbols)
        val prefix = when {
            value < 0 -> "-"
            signed && value > 0 -> "+"
            else -> ""
        }
        return "$prefix${df.format(absVal)} $currency"
    }

    fun splitWholeAndDecimal(value: Double): Pair<String, String> {
        val sign = if (value < 0) "-" else ""
        val absVal = kotlin.math.abs(value)
        val whole = absVal.toLong()
        val cents = ((absVal - whole) * 100).toInt().coerceIn(0, 99)
        val df = DecimalFormat("#,##0", spaceSymbols)
        return "$sign${df.format(whole)}" to ".${cents.toString().padStart(2, '0')}"
    }

    fun formatCompact(value: Double): String {
        val absVal = kotlin.math.abs(value)
        val sign = if (value < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000 -> String.format(Locale.US, "%s%.1fB", sign, absVal / 1_000_000_000)
            absVal >= 1_000_000 -> String.format(Locale.US, "%s%.1fM", sign, absVal / 1_000_000)
            absVal >= 1_000 -> String.format(Locale.US, "%s%.1fK", sign, absVal / 1_000)
            else -> String.format(Locale.US, "%s%.0f", sign, absVal)
        }
    }

    fun isoNowUtc(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun isoDaysAgoUtc(days: Int): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.add(Calendar.DAY_OF_YEAR, -days)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(cal.time)
    }

    fun isoDaysFromNowUtc(days: Int): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.add(Calendar.DAY_OF_YEAR, days)
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(cal.time)
    }

    fun formatShortDate(iso: String?): String {
        if (iso.isNullOrBlank()) return "—"
        val clean = iso.substringBefore("T")
        val parts = clean.split("-")
        return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else clean
    }
}
