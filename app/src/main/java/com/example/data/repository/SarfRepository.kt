package com.example.data.repository

import com.example.data.local.SecureTokenStorage
import com.example.data.model.AnalyticsSummaryModel
import com.example.data.model.BudgetRuleModel
import com.example.data.model.CategoryBreakdownItem
import com.example.data.model.CategoryCreate
import com.example.data.model.CategoryResponse
import com.example.data.model.DebtCreate
import com.example.data.model.DebtPaymentCreate
import com.example.data.model.DebtResponse
import com.example.data.model.DebtSummary
import com.example.data.model.DebtUpdate
import com.example.data.model.ForecastResponse
import com.example.data.model.PaymentLinkResponse
import com.example.data.model.RequestOTPRequest
import com.example.data.model.RequestOTPResponse
import com.example.data.model.SimulationResultModel
import com.example.data.model.SpendingInsightsResponse
import com.example.data.model.SubscriptionStatusResponse
import com.example.data.model.TokenResponse
import com.example.data.model.TransactionCreate
import com.example.data.model.TransactionResponse
import com.example.data.model.TransactionUpdate
import com.example.data.model.UserResponse
import com.example.data.model.VerifyOTPRequest
import com.example.data.remote.ApiErrorParser
import com.example.data.remote.ApiResult
import com.example.data.remote.SarfApiClient
import kotlinx.coroutines.flow.SharedFlow

class SarfRepository(
    private val apiClient: SarfApiClient,
    private val tokenStorage: SecureTokenStorage,
) {
    private val api = apiClient.service

    val unauthorizedEvents: SharedFlow<Unit> = apiClient.unauthorizedEvents

    suspend fun loadSavedToken(): String? = tokenStorage.loadToken()

    suspend fun getSavedTelegramId(): String = tokenStorage.getSavedTelegramId()

    suspend fun clearSession() = tokenStorage.clearSession()

    // ==================== Auth ====================

    suspend fun requestOtp(telegramIdOrUsername: String): ApiResult<RequestOTPResponse> {
        val cleaned = telegramIdOrUsername.trim()
        return ApiErrorParser.safeCall {
            api.requestOtp(RequestOTPRequest(telegramId = cleaned))
        }
    }

    suspend fun verifyOtp(telegramId: String?, code: String): ApiResult<TokenResponse> {
        val result = ApiErrorParser.safeCall {
            api.verifyOtp(
                VerifyOTPRequest(
                    telegramId = telegramId?.trim()?.takeIf { it.isNotEmpty() },
                    code = code.trim(),
                ),
            )
        }
        if (result is ApiResult.Success) {
            tokenStorage.saveToken(result.data.accessToken, telegramId?.trim())
        }
        return result
    }

    suspend fun getCurrentUser(): ApiResult<UserResponse> =
        ApiErrorParser.safeCall { api.getAuthMe() }

    // ==================== Transactions ====================

    suspend fun getTransactions(
        startDate: String? = null,
        endDate: String? = null,
        type: String? = null,
        categoryName: String? = null,
        limit: Int = 100,
    ): ApiResult<List<TransactionResponse>> = ApiErrorParser.safeCall {
        api.getTransactions(
            startDate = startDate,
            endDate = endDate,
            type = type,
            categoryName = categoryName,
            limit = limit,
        )
    }

    suspend fun createTransaction(request: TransactionCreate): ApiResult<TransactionResponse> =
        ApiErrorParser.safeCall { api.createTransaction(request) }

    suspend fun updateTransaction(
        transactionId: Int,
        request: TransactionUpdate,
    ): ApiResult<TransactionResponse> =
        ApiErrorParser.safeCall { api.updateTransaction(transactionId, request) }

    suspend fun deleteTransaction(transactionId: Int): ApiResult<Unit> {
        return when (val res = ApiErrorParser.safeCall { api.deleteTransaction(transactionId) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> res
        }
    }

    // ==================== Categories ====================

    suspend fun getCategories(type: String? = null): ApiResult<List<CategoryResponse>> =
        ApiErrorParser.safeCall { api.getCategories(type = type) }

    suspend fun createCategory(request: CategoryCreate): ApiResult<CategoryResponse> =
        ApiErrorParser.safeCall { api.createCategory(request) }

    suspend fun deleteCategory(categoryId: Int): ApiResult<Unit> {
        return when (val res = ApiErrorParser.safeCall { api.deleteCategory(categoryId) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> res
        }
    }

    // ==================== Analytics ====================

    suspend fun getAnalyticsSummary(
        startDate: String? = null,
        endDate: String? = null,
    ): ApiResult<AnalyticsSummaryModel> {
        return when (
            val res = ApiErrorParser.safeCall {
                api.getAnalyticsSummary(startDate = startDate, endDate = endDate)
            }
        ) {
            is ApiResult.Success -> ApiResult.Success(parseSummary(res.data))
            is ApiResult.Error -> res
        }
    }

    suspend fun getAnalyticsByCategory(
        startDate: String? = null,
        endDate: String? = null,
        type: String? = "EXPENSE",
    ): ApiResult<List<CategoryBreakdownItem>> {
        return when (
            val res = ApiErrorParser.safeCall {
                api.getAnalyticsByCategory(startDate = startDate, endDate = endDate, type = type)
            }
        ) {
            is ApiResult.Success -> ApiResult.Success(parseCategoryBreakdown(res.data))
            is ApiResult.Error -> res
        }
    }

    // ==================== Debts ====================

    suspend fun getDebts(
        type: String? = null,
        status: String? = null,
    ): ApiResult<List<DebtResponse>> = ApiErrorParser.safeCall {
        api.getDebts(type = type, status = status)
    }

    suspend fun getDebtSummary(): ApiResult<DebtSummary> =
        ApiErrorParser.safeCall { api.getDebtSummary() }

    suspend fun getOverdueDebts(): ApiResult<List<DebtResponse>> =
        ApiErrorParser.safeCall { api.getOverdueDebts() }

    suspend fun getUpcomingDebts(days: Int = 7): ApiResult<List<DebtResponse>> =
        ApiErrorParser.safeCall { api.getUpcomingDebts(days = days) }

    suspend fun createDebt(request: DebtCreate): ApiResult<DebtResponse> =
        ApiErrorParser.safeCall { api.createDebt(request) }

    suspend fun updateDebt(debtId: Int, request: DebtUpdate): ApiResult<DebtResponse> =
        ApiErrorParser.safeCall { api.updateDebt(debtId, request) }

    suspend fun deleteDebt(debtId: Int): ApiResult<Unit> {
        return when (val res = ApiErrorParser.safeCall { api.deleteDebt(debtId) }) {
            is ApiResult.Success -> ApiResult.Success(Unit)
            is ApiResult.Error -> res
        }
    }

    suspend fun addDebtPayment(debtId: Int, request: DebtPaymentCreate): ApiResult<DebtResponse> =
        ApiErrorParser.safeCall { api.addDebtPayment(debtId, request) }

    // ==================== AI Forecast ====================

    suspend fun getForecast(
        forecastDays: Int = 30,
        historicalDays: Int = 90,
    ): ApiResult<ForecastResponse> = ApiErrorParser.safeCall {
        api.getForecast(forecastDays = forecastDays, historicalDays = historicalDays)
    }

    suspend fun getSpendingInsights(days: Int = 30): ApiResult<SpendingInsightsResponse> =
        ApiErrorParser.safeCall { api.getSpendingInsights(days = days) }

    suspend fun getBudgetRecommendations(): ApiResult<BudgetRuleModel> {
        return when (val res = ApiErrorParser.safeCall { api.getBudgetRecommendations() }) {
            is ApiResult.Success -> ApiResult.Success(parseBudgetRule(res.data))
            is ApiResult.Error -> res
        }
    }

    suspend fun simulateScenario(
        incomeChangePercent: Double,
        expenseChangePercent: Double,
        forecastDays: Int = 30,
    ): ApiResult<SimulationResultModel> {
        val body = mapOf<String, Any>(
            "income_change_percent" to incomeChangePercent,
            "expense_change_percent" to expenseChangePercent,
        )
        return when (
            val res = ApiErrorParser.safeCall {
                api.simulateScenario(scenario = body, forecastDays = forecastDays)
            }
        ) {
            is ApiResult.Success -> ApiResult.Success(parseSimulation(res.data))
            is ApiResult.Error -> res
        }
    }

    // ==================== Subscription & Payments ====================

    suspend fun getSubscriptionStatus(telegramId: Long): ApiResult<SubscriptionStatusResponse> =
        ApiErrorParser.safeCall { api.getSubscriptionStatus(telegramId) }

    suspend fun getPaymentLink(telegramId: Long): ApiResult<PaymentLinkResponse> =
        ApiErrorParser.safeCall { api.getPaymentLink(telegramId) }

    // ==================== Open-Schema Helpers ====================

    private fun parseSummary(map: Map<String, Any?>): AnalyticsSummaryModel {
        val current = (map["current"] as? Map<*, *>) ?: map
        val income = readDouble(current, "total_income", "income")
        val expense = readDouble(current, "total_expense", "expense", "total_expenses")
        val balance = readDouble(current, "balance", "net", "net_balance")
            .let { if (it == 0.0 && (income != 0.0 || expense != 0.0)) income - expense else it }
        val count = readInt(current, "transaction_count", "count", "total_transactions")
        val comparison = map["comparison"] as? Map<*, *>
        val changePct = comparison?.let {
            readNullableDouble(it, "balance_change_percent", "income_change_percent", "net_change_percent")
        } ?: readNullableDouble(map, "change_percent", "profit_margin")
        return AnalyticsSummaryModel(
            totalIncome = income,
            totalExpense = expense,
            balance = balance,
            netChangePercent = changePct,
            transactionCount = count,
        )
    }

    private fun parseCategoryBreakdown(raw: Any): List<CategoryBreakdownItem> {
        val list: List<*> = when (raw) {
            is List<*> -> raw
            is Map<*, *> -> (raw["categories"] as? List<*>)
                ?: (raw["items"] as? List<*>)
                ?: (raw["data"] as? List<*>)
                ?: emptyList<Any>()
            else -> emptyList<Any>()
        }
        return list.mapNotNull { entry ->
            val map = entry as? Map<*, *> ?: return@mapNotNull null
            val name = (map["category"] ?: map["category_name"] ?: map["name"])?.toString()
                ?: return@mapNotNull null
            val amount = readDouble(map, "amount", "total", "total_amount")
            val percentage = readDouble(map, "percentage", "share", "percent")
            val count = readInt(map, "count", "transaction_count")
            CategoryBreakdownItem(name = name, amount = amount, percentage = percentage, count = count)
        }.sortedByDescending { it.amount }
    }

    private fun parseBudgetRule(map: Map<String, Any?>): BudgetRuleModel {
        val recommended = (map["recommended"] as? Map<*, *>) ?: (map["budget"] as? Map<*, *>) ?: map
        val actual = (map["actual"] as? Map<*, *>) ?: (map["current"] as? Map<*, *>) ?: emptyMap<Any, Any>()
        val tipsRaw = (map["recommendations"] as? List<*>)
            ?: (map["tips"] as? List<*>)
            ?: (map["advice"] as? List<*>)
            ?: emptyList<Any>()
        return BudgetRuleModel(
            needsTarget = readDouble(recommended, "needs", "needs_50"),
            wantsTarget = readDouble(recommended, "wants", "wants_30"),
            savingsTarget = readDouble(recommended, "savings", "savings_20"),
            needsActual = readDouble(actual, "needs", "needs_actual"),
            wantsActual = readDouble(actual, "wants", "wants_actual"),
            savingsActual = readDouble(actual, "savings", "savings_actual"),
            advice = tipsRaw.mapNotNull { it?.toString() }.filter { it.isNotBlank() },
        )
    }

    private fun parseSimulation(map: Map<String, Any?>): SimulationResultModel {
        val simSummary = (map["simulated_summary"] as? Map<*, *>)
            ?: (map["summary"] as? Map<*, *>)
            ?: map
        val baseSummary = (map["baseline_summary"] as? Map<*, *>) ?: emptyMap<Any, Any>()
        val projected = readDouble(simSummary, "ending_balance", "projected_balance", "final_balance")
        val baseline = readDouble(baseSummary, "ending_balance", "baseline_balance")
        val diff = readDouble(map, "balance_difference", "difference")
            .let { if (it == 0.0 && baseline != 0.0) projected - baseline else it }
        val message = (map["message"] ?: map["summary_text"] ?: "").toString()
        return SimulationResultModel(
            projectedEndingBalance = projected,
            baselineEndingBalance = baseline,
            difference = diff,
            summaryText = message,
        )
    }

    private fun readDouble(map: Map<*, *>, vararg keys: String): Double {
        for (k in keys) {
            val v = map[k]
            if (v is Number) return v.toDouble()
            if (v is String) v.toDoubleOrNull()?.let { return it }
        }
        return 0.0
    }

    private fun readNullableDouble(map: Map<*, *>, vararg keys: String): Double? {
        for (k in keys) {
            val v = map[k]
            if (v is Number) return v.toDouble()
            if (v is String) v.toDoubleOrNull()?.let { return it }
        }
        return null
    }

    private fun readInt(map: Map<*, *>, vararg keys: String): Int {
        for (k in keys) {
            val v = map[k]
            if (v is Number) return v.toInt()
            if (v is String) v.toIntOrNull()?.let { return it }
        }
        return 0
    }
}
