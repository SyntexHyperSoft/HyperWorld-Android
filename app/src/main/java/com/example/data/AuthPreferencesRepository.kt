package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Модель авторизованного пользователя Telegram.
 */
data class TelegramUser(
    val tgId: String,
    val name: String,
    val username: String = "",
    val avatarUrl: String = ""
)

/**
 * Репозиторий защищённого хранения данных сессии Telegram
 * с использованием EncryptedSharedPreferences (AES256-GCM / AES256-SIV).
 */
class AuthPreferencesRepository(context: Context) {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences by lazy {
        createEncryptedPrefs(appContext)
    }

    private fun createEncryptedPrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            // При повреждении Android Keystore очищаем старый файл и пересоздаём хранилище
            context.deleteSharedPreferences(PREFS_FILE_NAME)
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_FILE_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
    }

    /**
     * Сохраняет профиль Telegram-пользователя в зашифрованное хранилище.
     */
    fun saveUser(user: TelegramUser) {
        prefs.edit()
            .putString(KEY_TG_ID, user.tgId)
            .putString(KEY_TG_NAME, user.name)
            .putString(KEY_TG_USERNAME, user.username)
            .putString(KEY_TG_AVATAR, user.avatarUrl)
            .putLong(KEY_AUTH_TIME, System.currentTimeMillis())
            .apply()
    }

    /**
     * Загружает сохранённый профиль пользователя для автологина при следующем запуске.
     */
    fun getSavedUser(): TelegramUser? {
        val tgId = prefs.getString(KEY_TG_ID, null)?.trim()
        val name = prefs.getString(KEY_TG_NAME, null)?.trim()
        if (tgId.isNullOrEmpty() || name.isNullOrEmpty()) return null

        return TelegramUser(
            tgId = tgId,
            name = name,
            username = prefs.getString(KEY_TG_USERNAME, "") ?: "",
            avatarUrl = prefs.getString(KEY_TG_AVATAR, "") ?: ""
        )
    }

    /**
     * Сохраняет последний использованный username бота для удобства повторного входа.
     */
    fun saveBotUsername(botUsername: String) {
        prefs.edit().putString(KEY_BOT_USERNAME, botUsername.trim().removePrefix("@")).apply()
    }

    fun getBotUsername(): String {
        return prefs.getString(KEY_BOT_USERNAME, DEFAULT_BOT_USERNAME) ?: DEFAULT_BOT_USERNAME
    }

    /**
     * Очищает сохранённую сессию при выходе из аккаунта.
     */
    fun clearUser() {
        prefs.edit()
            .remove(KEY_TG_ID)
            .remove(KEY_TG_NAME)
            .remove(KEY_TG_USERNAME)
            .remove(KEY_TG_AVATAR)
            .remove(KEY_AUTH_TIME)
            .apply()
    }

    companion object {
        private const val PREFS_FILE_NAME = "hyperworld_secure_auth"
        private const val KEY_TG_ID = "tg_id"
        private const val KEY_TG_NAME = "tg_name"
        private const val KEY_TG_USERNAME = "tg_username"
        private const val KEY_TG_AVATAR = "tg_avatar"
        private const val KEY_AUTH_TIME = "tg_auth_time"
        private const val KEY_BOT_USERNAME = "tg_bot_username"
        const val DEFAULT_BOT_USERNAME = "HyperWorldCardsBot"
    }
}
