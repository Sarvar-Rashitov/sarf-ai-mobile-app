package com.example.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ==================== Auth & User Models ====================

@JsonClass(generateAdapter = true)
data class RequestOTPRequest(
    @Json(name = "telegram_id") val telegramId: String,
)

@JsonClass(generateAdapter = true)
data class RequestOTPResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "message") val message: String,
    @Json(name = "expires_in_minutes") val expiresInMinutes: Int? = 5,
)

@JsonClass(generateAdapter = true)
data class VerifyOTPRequest(
    @Json(name = "telegram_id") val telegramId: String? = null,
    @Json(name = "code") val code: String,
)

@JsonClass(generateAdapter = true)
data class TelegramMiniAppAuthRequest(
    @Json(name = "telegram_id") val telegramId: String,
    @Json(name = "first_name") val firstName: String? = null,
    @Json(name = "last_name") val lastName: String? = null,
    @Json(name = "username") val username: String? = null,
    @Json(name = "init_data") val initData: String? = null,
)

@JsonClass(generateAdapter = true)
data class TokenResponse(
    @Json(name = "success") val success: Boolean,
    @Json(name = "access_token") val accessToken: String,
    @Json(name = "token_type") val tokenType: String = "bearer",
    @Json(name = "expires_in") val expiresIn: Int,
    @Json(name = "user") val user: Map<String, Any?> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class UserResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "telegram_id") val telegramId: Long,
    @Json(name = "sub") val sub: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "preferred_username") val preferredUsername: String? = null,
    @Json(name = "email") val email: String? = null,
    @Json(name = "email_verified") val emailVerified: Boolean? = true,
    @Json(name = "username") val username: String? = null,
    @Json(name = "first_name") val firstName: String? = null,
    @Json(name = "last_name") val lastName: String? = null,
    @Json(name = "language") val language: String = "uz",
    @Json(name = "is_active") val isActive: Boolean = true,
    @Json(name = "subscription_status") val subscriptionStatus: String? = "TRIAL",
    @Json(name = "trial_ends_at") val trialEndsAt: String? = null,
    @Json(name = "subscription_ends_at") val subscriptionEndsAt: String? = null,
    @Json(name = "has_access") val hasAccess: Boolean? = true,
    @Json(name = "days_remaining") val daysRemaining: Int? = 0,
    @Json(name = "current_access_type") val currentAccessType: String? = "TRIAL",
    @Json(name = "created_at") val createdAt: String = "",
) {
    val displayName: String
        get() = listOfNotNull(firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ")
            .ifBlank { name ?: username ?: "Sarf Foydalanuvchi" }
}

// ==================== Transaction & Category Models ====================

enum class TransactionType(val apiValue: String) {
    @Json(name = "INCOME") INCOME("INCOME"),
    @Json(name = "EXPENSE") EXPENSE("EXPENSE"),
}

@JsonClass(generateAdapter = true)
data class TransactionCreate(
    @Json(name = "amount") val amount: Double,
    @Json(name = "type") val type: String, // "INCOME" or "EXPENSE"
    @Json(name = "category_id") val categoryId: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "transaction_date") val transactionDate: String,
)

@JsonClass(generateAdapter = true)
data class TransactionUpdate(
    @Json(name = "amount") val amount: Double? = null,
    @Json(name = "category_id") val categoryId: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "transaction_date") val transactionDate: String? = null,
)

@JsonClass(generateAdapter = true)
data class TransactionBatchCreate(
    @Json(name = "items") val items: List<TransactionCreate>,
)

@JsonClass(generateAdapter = true)
data class TransactionResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "amount") val amount: Double,
    @Json(name = "type") val type: String, // "INCOME" or "EXPENSE"
    @Json(name = "category_id") val categoryId: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "transaction_date") val transactionDate: String,
    @Json(name = "source") val source: String = "mobile",
    @Json(name = "created_at") val createdAt: String = "",
    @Json(name = "updated_at") val updatedAt: String = "",
    @Json(name = "category_name") val categoryName: String? = null,
    @Json(name = "category_icon") val categoryIcon: String? = null,
    @Json(name = "category_color") val categoryColor: String? = null,
) {
    val isIncome: Boolean get() = type.equals("INCOME", ignoreCase = true)
}

@JsonClass(generateAdapter = true)
data class TransactionBatchResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "count") val count: Int,
    @Json(name = "items") val items: List<TransactionResponse>,
)

@JsonClass(generateAdapter = true)
data class CategoryCreate(
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String, // "INCOME" or "EXPENSE"
    @Json(name = "icon") val icon: String? = null,
    @Json(name = "color") val color: String? = null,
)

@JsonClass(generateAdapter = true)
data class CategoryResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "name") val name: String,
    @Json(name = "type") val type: String,
    @Json(name = "icon") val icon: String? = null,
    @Json(name = "color") val color: String? = null,
    @Json(name = "is_default") val isDefault: Boolean = false,
    @Json(name = "created_at") val createdAt: String = "",
) {
    val isIncome: Boolean get() = type.equals("INCOME", ignoreCase = true)
}

// ==================== Debt Models ====================

@JsonClass(generateAdapter = true)
data class DebtCreate(
    @Json(name = "type") val type: String, // "borrowed" or "lent"
    @Json(name = "amount") val amount: Double,
    @Json(name = "person_name") val personName: String,
    @Json(name = "person_phone") val personPhone: String? = null,
    @Json(name = "debt_date") val debtDate: String? = null,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "description") val description: String? = null,
)

@JsonClass(generateAdapter = true)
data class DebtUpdate(
    @Json(name = "person_name") val personName: String? = null,
    @Json(name = "person_phone") val personPhone: String? = null,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "reminder_enabled") val reminderEnabled: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class DebtPaymentCreate(
    @Json(name = "amount") val amount: Double,
    @Json(name = "payment_date") val paymentDate: String? = null,
    @Json(name = "description") val description: String? = null,
)

@JsonClass(generateAdapter = true)
data class DebtPaymentResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "debt_id") val debtId: Int,
    @Json(name = "amount") val amount: Double,
    @Json(name = "payment_date") val paymentDate: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "created_at") val createdAt: String = "",
)

@JsonClass(generateAdapter = true)
data class DebtResponse(
    @Json(name = "id") val id: Int,
    @Json(name = "user_id") val userId: Int,
    @Json(name = "type") val type: String, // "borrowed" or "lent"
    @Json(name = "amount") val amount: Double,
    @Json(name = "person_name") val personName: String,
    @Json(name = "person_phone") val personPhone: String? = null,
    @Json(name = "debt_date") val debtDate: String? = null,
    @Json(name = "due_date") val dueDate: String? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "paid_amount") val paidAmount: Double = 0.0,
    @Json(name = "remaining_amount") val remainingAmount: Double = 0.0,
    @Json(name = "status") val status: String = "active", // "active", "paid", "partially_paid"
    @Json(name = "reminder_enabled") val reminderEnabled: Boolean = true,
    @Json(name = "last_reminder_date") val lastReminderDate: String? = null,
    @Json(name = "paid_date") val paidDate: String? = null,
    @Json(name = "created_at") val createdAt: String = "",
    @Json(name = "updated_at") val updatedAt: String = "",
    @Json(name = "payments") val payments: List<DebtPaymentResponse> = emptyList(),
) {
    val isLent: Boolean get() = type.equals("lent", ignoreCase = true)
    val isPaid: Boolean get() = status.equals("paid", ignoreCase = true)
}

@JsonClass(generateAdapter = true)
data class DebtSummary(
    @Json(name = "total_borrowed") val totalBorrowed: Double = 0.0,
    @Json(name = "active_borrowed_count") val activeBorrowedCount: Int = 0,
    @Json(name = "total_lent") val totalLent: Double = 0.0,
    @Json(name = "active_lent_count") val activeLentCount: Int = 0,
    @Json(name = "net_debt") val netDebt: Double = 0.0,
    @Json(name = "total_debts") val totalDebts: Int = 0,
)

// ==================== Forecast & AI Insights Models ====================

@JsonClass(generateAdapter = true)
data class DailyForecast(
    @Json(name = "date") val date: String,
    @Json(name = "date_display") val dateDisplay: String,
    @Json(name = "weekday") val weekday: String,
    @Json(name = "predicted_income") val predictedIncome: Double,
    @Json(name = "predicted_expense") val predictedExpense: Double,
    @Json(name = "predicted_net") val predictedNet: Double,
    @Json(name = "predicted_balance") val predictedBalance: Double,
    @Json(name = "confidence") val confidence: Double,
    @Json(name = "has_recurring") val hasRecurring: Boolean,
)

@JsonClass(generateAdapter = true)
data class CategoryPattern(
    @Json(name = "category") val category: String,
    @Json(name = "amount") val amount: Double,
    @Json(name = "percentage") val percentage: Double,
)

@JsonClass(generateAdapter = true)
data class Patterns(
    @Json(name = "avg_daily_income") val avgDailyIncome: Double = 0.0,
    @Json(name = "avg_daily_expense") val avgDailyExpense: Double = 0.0,
    @Json(name = "avg_weekly_income") val avgWeeklyIncome: Double = 0.0,
    @Json(name = "avg_weekly_expense") val avgWeeklyExpense: Double = 0.0,
    @Json(name = "avg_monthly_income") val avgMonthlyIncome: Double = 0.0,
    @Json(name = "avg_monthly_expense") val avgMonthlyExpense: Double = 0.0,
    @Json(name = "weekday_income_pattern") val weekdayIncomePattern: List<Double> = emptyList(),
    @Json(name = "weekday_expense_pattern") val weekdayExpensePattern: List<Double> = emptyList(),
    @Json(name = "top_income_categories") val topIncomeCategories: List<CategoryPattern> = emptyList(),
    @Json(name = "top_expense_categories") val topExpenseCategories: List<CategoryPattern> = emptyList(),
    @Json(name = "total_income") val totalIncome: Double = 0.0,
    @Json(name = "total_expense") val totalExpense: Double = 0.0,
    @Json(name = "net") val net: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class RecurringTransaction(
    @Json(name = "type") val type: String,
    @Json(name = "category") val category: String,
    @Json(name = "avg_amount") val avgAmount: Double,
    @Json(name = "pattern") val pattern: String,
    @Json(name = "frequency_days") val frequencyDays: Double,
    @Json(name = "occurrences") val occurrences: Int,
    @Json(name = "confidence") val confidence: Double,
)

@JsonClass(generateAdapter = true)
data class Trends(
    @Json(name = "income_trend") val incomeTrend: Double = 0.0,
    @Json(name = "expense_trend") val expenseTrend: Double = 0.0,
    @Json(name = "income_direction") val incomeDirection: String = "stable",
    @Json(name = "expense_direction") val expenseDirection: String = "stable",
    @Json(name = "spending_velocity") val spendingVelocity: Double = 0.0,
    @Json(name = "velocity_change") val velocityChange: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class ForecastWarning(
    @Json(name = "type") val type: String,
    @Json(name = "severity") val severity: String,
    @Json(name = "title") val title: String,
    @Json(name = "message") val message: String,
    @Json(name = "amount") val amount: Double? = null,
    @Json(name = "date") val date: String? = null,
    @Json(name = "threshold") val threshold: Double? = null,
    @Json(name = "trend") val trend: Double? = null,
    @Json(name = "velocity") val velocity: Double? = null,
    @Json(name = "balance") val balance: Double? = null,
)

@JsonClass(generateAdapter = true)
data class ForecastSummary(
    @Json(name = "total_predicted_income") val totalPredictedIncome: Double = 0.0,
    @Json(name = "total_predicted_expense") val totalPredictedExpense: Double = 0.0,
    @Json(name = "total_predicted_net") val totalPredictedNet: Double = 0.0,
    @Json(name = "avg_daily_income") val avgDailyIncome: Double = 0.0,
    @Json(name = "avg_daily_expense") val avgDailyExpense: Double = 0.0,
    @Json(name = "avg_confidence") val avgConfidence: Double = 0.0,
    @Json(name = "min_balance") val minBalance: Double = 0.0,
    @Json(name = "max_balance") val maxBalance: Double = 0.0,
    @Json(name = "balance_volatility") val balanceVolatility: Double = 0.0,
    @Json(name = "days_profitable") val daysProfitable: Int = 0,
    @Json(name = "days_loss") val daysLoss: Int = 0,
    @Json(name = "profit_ratio") val profitRatio: Double = 0.0,
    @Json(name = "starting_balance") val startingBalance: Double = 0.0,
    @Json(name = "ending_balance") val endingBalance: Double = 0.0,
    @Json(name = "balance_change") val balanceChange: Double = 0.0,
)

@JsonClass(generateAdapter = true)
data class ForecastPeriod(
    @Json(name = "start") val start: String? = null,
    @Json(name = "end") val end: String? = null,
    @Json(name = "days") val days: Int = 30,
)

@JsonClass(generateAdapter = true)
data class ForecastResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "message") val message: String? = null,
    @Json(name = "forecast") val forecast: List<DailyForecast> = emptyList(),
    @Json(name = "patterns") val patterns: Patterns? = null,
    @Json(name = "recurring_transactions") val recurringTransactions: List<RecurringTransaction> = emptyList(),
    @Json(name = "trends") val trends: Trends? = null,
    @Json(name = "warnings") val warnings: List<ForecastWarning> = emptyList(),
    @Json(name = "summary") val summary: ForecastSummary? = null,
    @Json(name = "current_balance") val currentBalance: Double = 0.0,
    @Json(name = "forecast_period") val forecastPeriod: ForecastPeriod = ForecastPeriod(),
)

@JsonClass(generateAdapter = true)
data class SpendingInsightsResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "message") val message: String? = null,
    @Json(name = "insights") val insights: List<String> = emptyList(),
    @Json(name = "recommendations") val recommendations: List<String> = emptyList(),
    @Json(name = "patterns") val patterns: Patterns? = null,
    @Json(name = "trends") val trends: Trends? = null,
)

// ==================== Subscription & Payments Models ====================

@JsonClass(generateAdapter = true)
data class SubscriptionStatusResponse(
    @Json(name = "telegram_id") val telegramId: Long,
    @Json(name = "has_access") val hasAccess: Boolean,
    @Json(name = "status") val status: String,
    @Json(name = "access_type") val accessType: String,
    @Json(name = "days_remaining") val daysRemaining: Int,
    @Json(name = "expires_at") val expiresAt: String? = null,
    @Json(name = "subscription_price_uzs") val subscriptionPriceUzs: Double,
    @Json(name = "trial_period_days") val trialPeriodDays: Int,
    @Json(name = "message") val message: String,
)

@JsonClass(generateAdapter = true)
data class PaymentLinkResponse(
    @Json(name = "telegram_id") val telegramId: Long,
    @Json(name = "payment_url") val paymentUrl: String,
    @Json(name = "amount_uzs") val amountUzs: Double,
    @Json(name = "service_id") val serviceId: String,
)

// ==================== Analytics Open-Schema Parsed Models ====================

data class AnalyticsSummaryModel(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val netChangePercent: Double? = null,
    val transactionCount: Int = 0,
)

data class CategoryBreakdownItem(
    val name: String,
    val amount: Double,
    val percentage: Double,
    val count: Int = 0,
)

data class BudgetRuleModel(
    val needsTarget: Double = 0.0,
    val wantsTarget: Double = 0.0,
    val savingsTarget: Double = 0.0,
    val needsActual: Double = 0.0,
    val wantsActual: Double = 0.0,
    val savingsActual: Double = 0.0,
    val advice: List<String> = emptyList(),
)

data class SimulationResultModel(
    val projectedEndingBalance: Double = 0.0,
    val baselineEndingBalance: Double = 0.0,
    val difference: Double = 0.0,
    val summaryText: String = "",
)

// ==================== Validation Error ====================

@JsonClass(generateAdapter = true)
data class ValidationErrorItem(
    @Json(name = "loc") val loc: List<Any>? = null,
    @Json(name = "msg") val msg: String? = null,
    @Json(name = "type") val type: String? = null,
)
