package com.example.data.local

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.sarfSecureDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sarf_ai_secure_session",
)

/**
 * Encrypts sensitive session values (JWT access token) using Android Keystore AES-256-GCM
 * before persisting them in Jetpack DataStore Preferences.
 */
class SecureTokenStorage(private val context: Context) {

    private val keyAlias = "sarf_ai_session_aes_key"
    private val keyToken = stringPreferencesKey("encrypted_access_token")
    private val keyTelegramId = stringPreferencesKey("saved_telegram_id")

    @Volatile
    private var cachedToken: String? = null

    fun getCachedToken(): String? = cachedToken

    suspend fun loadToken(): String? {
        val encrypted = context.sarfSecureDataStore.data.first()[keyToken] ?: return null
        val decrypted = runCatching { decrypt(encrypted) }.getOrNull()
        cachedToken = decrypted
        return decrypted
    }

    val tokenFlow: Flow<String?> = context.sarfSecureDataStore.data.map { prefs ->
        val encrypted = prefs[keyToken] ?: return@map null
        runCatching { decrypt(encrypted) }.getOrNull()
    }

    suspend fun saveToken(token: String, telegramId: String? = null) {
        cachedToken = token
        val encrypted = encrypt(token)
        context.sarfSecureDataStore.edit { prefs ->
            prefs[keyToken] = encrypted
            if (!telegramId.isNullOrBlank()) {
                prefs[keyTelegramId] = telegramId
            }
        }
    }

    suspend fun getSavedTelegramId(): String {
        return context.sarfSecureDataStore.data.first()[keyTelegramId].orEmpty()
    }

    suspend fun clearSession() {
        cachedToken = null
        context.sarfSecureDataStore.edit { prefs ->
            prefs.remove(keyToken)
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existing != null) return existing

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore",
        )
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        val encryptedBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val ivEncoded = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataEncoded = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        return "$ivEncoded:$dataEncoded"
    }

    private fun decrypt(payload: String): String {
        val parts = payload.split(":")
        require(parts.size == 2) { "Invalid encrypted payload" }
        val iv = Base64.decode(parts[0], Base64.NO_WRAP)
        val data = Base64.decode(parts[1], Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        val decrypted = cipher.doFinal(data)
        return String(decrypted, StandardCharsets.UTF_8)
    }
}
