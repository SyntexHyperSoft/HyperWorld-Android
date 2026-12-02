package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.data.AuthPreferencesRepository
import com.example.data.TelegramUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONObject
import java.util.UUID

/**
 * Единое состояние авторизации и сессии игрока HYPER WORLD (паттерн MVVM).
 */
data class AuthUiState(
    val user: TelegramUser? = null,
    val isAutoLogin: Boolean = false,
    val showWelcomeAnimation: Boolean = false,
    val botUsername: String = AuthPreferencesRepository.DEFAULT_BOT_USERNAME,
    val pendingDeepLinkToken: String? = null,
    val awaitingTelegramReturn: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthPreferencesRepository(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Проверяем сохранённую сессию при запуске: если пользователь уже входил,
        // пропускаем Экран 1 (авторизация) и показываем приветствие -> Mini App
        val savedUser = repository.getSavedUser()
        val savedBot = repository.getBotUsername()
        _uiState.value = AuthUiState(
            user = savedUser,
            isAutoLogin = savedUser != null,
            showWelcomeAnimation = savedUser != null,
            botUsername = savedBot
        )
    }

    /**
     * Обновляет username Telegram-бота (без символа @).
     */
    fun updateBotUsername(rawInput: String) {
        val clean = rawInput.trim().removePrefix("@")
        repository.saveBotUsername(clean)
        _uiState.update { it.copy(botUsername = clean, errorMessage = null) }
    }

    /**
     * Обрабатывает JSON-ответ официального Telegram Login Widget (Вариант А).
     */
    fun onTelegramWidgetSuccess(userJson: String) {
        try {
            val json = JSONObject(userJson)
            val tgId = json.opt("id")?.toString()?.trim().orEmpty()
            val firstName = json.optString("first_name").trim()
            val lastName = json.optString("last_name").trim()
            val username = json.optString("username").trim()
            val photoUrl = json.optString("photo_url").trim()

            val displayName = listOf(firstName, lastName)
                .filter { it.isNotEmpty() }
                .joinToString(" ")
                .ifEmpty { username.ifEmpty { "Игрок #$tgId" } }

            if (tgId.isEmpty()) {
                _uiState.update {
                    it.copy(errorMessage = "Не удалось получить Telegram ID из виджета.")
                }
                return
            }

            completeLogin(
                TelegramUser(
                    tgId = tgId,
                    name = displayName,
                    username = username,
                    avatarUrl = photoUrl
                )
            )
        } catch (e: Exception) {
            _uiState.update {
                it.copy(errorMessage = "Ошибка разбора ответа Telegram: ${e.localizedMessage}")
            }
        }
    }

    /**
     * Формирует deep-link для авторизации через приложение Telegram (Вариант Б):
     * https://t.me/<bot_username>?start=auth_<random>
     */
    fun buildDeepLinkUrl(botUsernameInput: String): String? {
        val cleanBot = botUsernameInput.trim().removePrefix("@")
        if (cleanBot.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Укажите username Telegram-бота для входа.")
            }
            return null
        }

        repository.saveBotUsername(cleanBot)
        val token = "auth_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        _uiState.update {
            it.copy(
                botUsername = cleanBot,
                pendingDeepLinkToken = token,
                awaitingTelegramReturn = true,
                errorMessage = null
            )
        }
        return "https://t.me/$cleanBot?start=$token"
    }

    /**
     * Обрабатывает возврат в приложение по схеме hyperworld://auth?tg_id=...&name=...&avatar=...
     */
    fun handleDeepLinkCallback(uri: Uri?) {
        if (uri == null || uri.scheme != "hyperworld" || uri.host != "auth") return

        val tgId = uri.getQueryParameter("tg_id")?.trim().orEmpty()
        val name = uri.getQueryParameter("name")?.trim().orEmpty()
        val username = uri.getQueryParameter("username")?.trim().orEmpty()
        val avatar = uri.getQueryParameter("avatar")?.trim().orEmpty()

        if (tgId.isNotEmpty()) {
            completeLogin(
                TelegramUser(
                    tgId = tgId,
                    name = name.ifEmpty { username.ifEmpty { "Игрок #$tgId" } },
                    username = username,
                    avatarUrl = avatar
                )
            )
        } else {
            _uiState.update {
                it.copy(errorMessage = "Callback от бота не содержит tg_id.")
            }
        }
    }

    /**
     * Завершает подтверждение входа после возврата из Telegram (если бот выдал ID и имя вручную).
     */
    fun confirmManualBotReturn(tgIdInput: String, nameInput: String, avatarInput: String) {
        val tgId = tgIdInput.trim()
        val name = nameInput.trim()
        if (tgId.isEmpty() || !tgId.all { it.isDigit() }) {
            _uiState.update {
                it.copy(errorMessage = "Введите корректный числовой Telegram ID.")
            }
            return
        }
        completeLogin(
            TelegramUser(
                tgId = tgId,
                name = name.ifEmpty { "Игрок #$tgId" },
                username = "",
                avatarUrl = avatarInput.trim()
            )
        )
    }

    private fun completeLogin(user: TelegramUser) {
        repository.saveUser(user)
        _uiState.update {
            it.copy(
                user = user,
                showWelcomeAnimation = true,
                pendingDeepLinkToken = null,
                awaitingTelegramReturn = false,
                errorMessage = null
            )
        }
    }

    fun onWelcomeFinished() {
        _uiState.update { it.copy(showWelcomeAnimation = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun cancelDeepLinkWaiting() {
        _uiState.update { it.copy(awaitingTelegramReturn = false) }
    }

    fun logout() {
        repository.clearUser()
        _uiState.update {
            AuthUiState(
                user = null,
                isAutoLogin = false,
                showWelcomeAnimation = false,
                botUsername = repository.getBotUsername()
            )
        }
    }
}
