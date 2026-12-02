package com.example.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * Модель привязанного пользователя Telegram.
 * Поле username сохраняется как есть, без добавления символа @.
 */
data class TelegramUser(
    val tgId: String,
    val name: String,
    val username: String = ""
)

/**
 * Интерфейс хранилища сессии Telegram для удобного тестирования ViewModel.
 */
interface AuthStorage {
    fun saveUser(user: TelegramUser)
    fun getSavedUser(): TelegramUser?
    fun clearUser()
}

/**
 * Репозиторий защищённого хранения данных сессии Telegram
 * с использованием EncryptedSharedPreferences (AES256-GCM / AES256-SIV).
 */
class AuthPreferencesRepository(context: Context) : AuthStorage {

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
     * Сохраняет привязанный профиль Telegram-пользователя в зашифрованное хранилище.
     */
    override fun saveUser(user: TelegramUser) {
        prefs.edit()
            .putString(KEY_TG_ID, user.tgId)
            .putString(KEY_TG_NAME, user.name)
            .putString(KEY_TG_USERNAME, user.username)
            .putLong(KEY_AUTH_TIME, System.currentTimeMillis())
            .apply()
    }

    /**
     * Загружает сохранённый профиль пользователя для автологина при следующем запуске.
     */
    override fun getSavedUser(): TelegramUser? {
        val tgId = prefs.getString(KEY_TG_ID, null)?.trim()
        val name = prefs.getString(KEY_TG_NAME, null)?.trim()
        if (tgId.isNullOrEmpty() || name.isNullOrEmpty()) return null

        return TelegramUser(
            tgId = tgId,
            name = name,
            username = prefs.getString(KEY_TG_USERNAME, "") ?: ""
        )
    }

    /**
     * Очищает сохранённую сессию при смене аккаунта.
     */
    override fun clearUser() {
        prefs.edit()
            .remove(KEY_TG_ID)
            .remove(KEY_TG_NAME)
            .remove(KEY_TG_USERNAME)
            .remove(KEY_AUTH_TIME)
            .apply()
    }

    companion object {
        private const val PREFS_FILE_NAME = "hyperworld_secure_auth"
        private const val KEY_TG_ID = "tg_id"
        private const val KEY_TG_NAME = "tg_name"
        private const val KEY_TG_USERNAME = "tg_username"
        private const val KEY_AUTH_TIME = "tg_auth_time"
    }
}
