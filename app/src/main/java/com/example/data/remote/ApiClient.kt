package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.SecureTokenStorage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(
        val message: String,
        val code: Int? = null,
        val isUnauthorized: Boolean = false,
    ) : ApiResult<Nothing>()
}

class SarfApiClient(
    private val tokenStorage: SecureTokenStorage,
) {
    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val token = tokenStorage.getCachedToken()
        val requestBuilder = original.newBuilder()
            .header("Accept", "application/json")
        if (!token.isNullOrBlank() && !original.url.encodedPath.contains("/auth/request-otp") &&
            !original.url.encodedPath.contains("/auth/verify-otp")
        ) {
            requestBuilder.header("Authorization", "Bearer $token")
        }
        val response = chain.proceed(requestBuilder.build())
        if (response.code == 401 && !original.url.encodedPath.contains("/auth/verify-otp")) {
            _unauthorizedEvents.tryEmit(Unit)
        }
        response
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        redactHeader("Authorization")
        redactHeader("Cookie")
        redactHeader("X-Internal-Key")
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: SarfApiService = retrofit.create(SarfApiService::class.java)
}

object ApiErrorParser {

    suspend fun <T> safeCall(block: suspend () -> Response<T>): ApiResult<T> {
        return try {
            val response = block()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("Serverdan bo'sh javob qaytdi", response.code())
                }
            } else {
                val parsed = parseErrorBody(response.errorBody()?.string(), response.code())
                ApiResult.Error(
                    message = parsed,
                    code = response.code(),
                    isUnauthorized = response.code() == 401,
                )
            }
        } catch (e: UnknownHostException) {
            ApiResult.Error("Internet aloqasi mavjud emas. Tarmoqni tekshiring.")
        } catch (e: SocketTimeoutException) {
            ApiResult.Error("Server javob berish vaqti tugadi. Qayta urinib ko'ring.")
        } catch (e: IOException) {
            ApiResult.Error("Tarmoq xatoligi yuz berdi. Qayta urinib ko'ring.")
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Kutilmagan xatolik yuz berdi")
        }
    }

    private fun parseErrorBody(rawBody: String?, code: Int): String {
        if (!rawBody.isNullOrBlank()) {
            try {
                val json = JSONObject(rawBody)
                val detail = json.opt("detail")
                when (detail) {
                    is String -> if (detail.isNotBlank()) return detail
                    is JSONArray -> {
                        val messages = mutableListOf<String>()
                        for (i in 0 until detail.length()) {
                            val item = detail.optJSONObject(i)
                            val msg = item?.optString("msg")
                            if (!msg.isNullOrBlank()) messages.add(msg)
                        }
                        if (messages.isNotEmpty()) return messages.joinToString("; ")
                    }
                }
                val msg = json.optString("message")
                if (msg.isNotBlank()) return msg
            } catch (_: Exception) {
                // Fallback to status message below
            }
        }
        return when (code) {
            400 -> "So'rov ma'lumotlari noto'g'ri"
            401 -> "Sessiya muddati tugagan. Qayta kiring."
            403 -> "Ushbu amalga ruxsat yo'q"
            404 -> "Ma'lumot topilmadi"
            422 -> "Kiritilgan ma'lumotlarni tekshiring"
            in 500..599 -> "Serverda vaqtinchalik nosozlik. Birozdan so'ng urinib ko'ring."
            else -> "Xatolik yuz berdi (kod: $code)"
        }
    }
}
