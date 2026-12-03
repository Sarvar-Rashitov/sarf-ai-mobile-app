package com.example.data.remote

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
import com.example.data.model.SpendingInsightsResponse
import com.example.data.model.SubscriptionStatusResponse
import com.example.data.model.TelegramMiniAppAuthRequest
import com.example.data.model.TokenResponse
import com.example.data.model.TransactionBatchCreate
import com.example.data.model.TransactionBatchResponse
import com.example.data.model.TransactionCreate
import com.example.data.model.TransactionResponse
import com.example.data.model.TransactionUpdate
import com.example.data.model.UserResponse
import com.example.data.model.VerifyOTPRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API service strictly mapped to https://api.sarf.finance OpenAPI 3.1 specification.
 */
interface SarfApiService {

    // ==================== Auth ====================

    @POST("api/v1/auth/request-otp")
    suspend fun requestOtp(
        @Body body: RequestOTPRequest,
    ): Response<RequestOTPResponse>

    @POST("api/v1/auth/verify-otp")
    suspend fun verifyOtp(
        @Body body: VerifyOTPRequest,
    ): Response<TokenResponse>

    @GET("api/v1/auth/me")
    suspend fun getAuthMe(): Response<UserResponse>

    @POST("api/v1/auth/telegram-mini-app")
    suspend fun telegramMiniAppLogin(
        @Body body: TelegramMiniAppAuthRequest,
    ): Response<TokenResponse>

    // ==================== Users ====================

    @GET("api/v1/users/me")
    suspend fun getUserMe(): Response<UserResponse>

    @GET("api/v1/users/{telegram_id}")
    suspend fun getUserByTelegramId(
        @Path("telegram_id") telegramId: Long,
    ): Response<UserResponse>

    // ==================== Transactions ====================

    @GET("api/v1/transactions/")
    suspend fun getTransactions(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("type") type: String? = null,
        @Query("category_name") categoryName: String? = null,
        @Query("limit") limit: Int = 100,
    ): Response<List<TransactionResponse>>

    @POST("api/v1/transactions/")
    suspend fun createTransaction(
        @Body body: TransactionCreate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<TransactionResponse>

    @POST("api/v1/transactions/batch")
    suspend fun createTransactionsBatch(
        @Body body: TransactionBatchCreate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<TransactionBatchResponse>

    @GET("api/v1/transactions/{transaction_id}")
    suspend fun getTransaction(
        @Path("transaction_id") transactionId: Int,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<TransactionResponse>

    @PUT("api/v1/transactions/{transaction_id}")
    suspend fun updateTransaction(
        @Path("transaction_id") transactionId: Int,
        @Body body: TransactionUpdate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<TransactionResponse>

    @DELETE("api/v1/transactions/{transaction_id}")
    suspend fun deleteTransaction(
        @Path("transaction_id") transactionId: Int,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<Map<String, Any?>>

    // ==================== Categories ====================

    @GET("api/v1/categories/")
    suspend fun getCategories(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("type") type: String? = null,
    ): Response<List<CategoryResponse>>

    @POST("api/v1/categories/")
    suspend fun createCategory(
        @Body body: CategoryCreate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<CategoryResponse>

    @DELETE("api/v1/categories/{category_id}")
    suspend fun deleteCategory(
        @Path("category_id") categoryId: Int,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<Map<String, Any?>>

    // ==================== Analytics ====================

    @GET("api/v1/analytics/summary")
    suspend fun getAnalyticsSummary(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
    ): Response<Map<String, Any?>>

    @GET("api/v1/analytics/by-category")
    suspend fun getAnalyticsByCategory(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("type") type: String? = null,
    ): Response<Any>

    @GET("api/v1/analytics/trends")
    suspend fun getAnalyticsTrends(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 30,
    ): Response<Any>

    @GET("api/v1/analytics/forecast")
    suspend fun getQuickAnalyticsForecast(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 30,
    ): Response<Map<String, Any?>>

    // ==================== Debts ====================

    @GET("api/v1/debts/")
    suspend fun getDebts(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("type") type: String? = null,
        @Query("status") status: String? = null,
    ): Response<List<DebtResponse>>

    @POST("api/v1/debts/")
    suspend fun createDebt(
        @Body body: DebtCreate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<DebtResponse>

    @GET("api/v1/debts/summary")
    suspend fun getDebtSummary(
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<DebtSummary>

    @GET("api/v1/debts/overdue")
    suspend fun getOverdueDebts(
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<List<DebtResponse>>

    @GET("api/v1/debts/upcoming")
    suspend fun getUpcomingDebts(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 7,
    ): Response<List<DebtResponse>>

    @GET("api/v1/debts/{debt_id}")
    suspend fun getDebt(
        @Path("debt_id") debtId: Int,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<DebtResponse>

    @PUT("api/v1/debts/{debt_id}")
    suspend fun updateDebt(
        @Path("debt_id") debtId: Int,
        @Body body: DebtUpdate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<DebtResponse>

    @DELETE("api/v1/debts/{debt_id}")
    suspend fun deleteDebt(
        @Path("debt_id") debtId: Int,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<Map<String, Any?>>

    @POST("api/v1/debts/{debt_id}/payments")
    suspend fun addDebtPayment(
        @Path("debt_id") debtId: Int,
        @Body body: DebtPaymentCreate,
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<DebtResponse>

    // ==================== AI Forecast ====================

    @GET("api/v1/forecast/")
    suspend fun getForecast(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("forecast_days") forecastDays: Int = 30,
        @Query("historical_days") historicalDays: Int = 90,
    ): Response<ForecastResponse>

    @GET("api/v1/forecast/insights")
    suspend fun getSpendingInsights(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 30,
    ): Response<SpendingInsightsResponse>

    @GET("api/v1/forecast/patterns")
    suspend fun getSpendingPatterns(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 90,
    ): Response<Map<String, Any?>>

    @GET("api/v1/forecast/warnings")
    suspend fun getFinancialWarnings(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("forecast_days") forecastDays: Int = 30,
    ): Response<Any>

    @GET("api/v1/forecast/seasonal-patterns")
    suspend fun getSeasonalPatterns(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("months") months: Int = 6,
    ): Response<Map<String, Any?>>

    @GET("api/v1/forecast/category-forecast")
    suspend fun getCategoryForecast(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 30,
    ): Response<Map<String, Any?>>

    @POST("api/v1/forecast/simulate")
    suspend fun simulateScenario(
        @Body scenario: Map<String, @JvmSuppressWildcards Any>,
        @Query("telegram_id") telegramId: Long? = null,
        @Query("forecast_days") forecastDays: Int = 30,
    ): Response<Map<String, Any?>>

    @GET("api/v1/forecast/anomalies")
    suspend fun detectAnomalies(
        @Query("telegram_id") telegramId: Long? = null,
        @Query("days") days: Int = 30,
    ): Response<Any>

    @GET("api/v1/forecast/budget-recommendations")
    suspend fun getBudgetRecommendations(
        @Query("telegram_id") telegramId: Long? = null,
    ): Response<Map<String, Any?>>

    // ==================== Payments / Subscription ====================

    @GET("api/v1/payments/subscription-status/{telegram_id}")
    suspend fun getSubscriptionStatus(
        @Path("telegram_id") telegramId: Long,
    ): Response<SubscriptionStatusResponse>

    @GET("api/v1/payments/subscription-link/{telegram_id}")
    suspend fun getPaymentLink(
        @Path("telegram_id") telegramId: Long,
        @Query("return_url") returnUrl: String? = null,
    ): Response<PaymentLinkResponse>

    // ==================== Health ====================

    @GET("health")
    suspend fun healthCheck(): Response<Map<String, Any?>>
}
