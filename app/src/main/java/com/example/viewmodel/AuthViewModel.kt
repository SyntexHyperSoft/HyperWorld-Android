package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.R
import com.example.data.AuthPreferencesRepository
import com.example.data.AuthStorage
import com.example.data.LinkKeyParser
import com.example.data.TelegramUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.SecureRandom

/**
 * Статус процесса привязки аккаунта.
 */
enum class LinkingStatus {
    IDLE,
    WAITING,
    LINKED
}

/**
 * Единое состояние авторизации и привязки аккаунта HYPER WORLD (паттерн MVVM).
 */
data class AuthUiState(
    val user: TelegramUser? = null,
    val showWelcomeAnimation: Boolean = false,
    val linkingStatus: LinkingStatus = LinkingStatus.IDLE,
    val linkingCode: String? = null,
    val linkingUrl: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel(
    application: Application,
    private val repository: AuthStorage
) : AndroidViewModel(application) {

    constructor(application: Application) : this(application, AuthPreferencesRepository(application))

    private val secureRandom = SecureRandom()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Автологин: если сессия сохранена, сразу показываем экран приветствия -> меню
        val savedUser = repository.getSavedUser()
        _uiState.value = AuthUiState(
            user = savedUser,
            showWelcomeAnimation = savedUser != null,
            linkingStatus = if (savedUser != null) LinkingStatus.LINKED else LinkingStatus.IDLE
        )
    }

    /**
     * Генерирует код формата link_<12 hex>, переводит состояние в WAITING
     * и возвращает URL для открытия Telegram-бота @HyperWorldGame_Bot.
     */
    fun startLinking(): String {
        val hexChars = "0123456789abcdef"
        val randomHex = buildString(12) {
            repeat(12) {
                append(hexChars[secureRandom.nextInt(hexChars.length)])
            }
        }
        val code = "link_$randomHex"
        val url = "$BOT_BASE_URL?start=$code"

        _uiState.update {
            it.copy(
                linkingStatus = LinkingStatus.WAITING,
                linkingCode = code,
                linkingUrl = url,
                errorMessage = null
            )
        }
        return url
    }

    /**
     * Разбирает ключ привязки формата HW1.<payload> и при успехе сохраняет сессию
     * в EncryptedSharedPreferences.
     */
    fun submitKey(text: String) {
        val parsedUser = LinkKeyParser.parse(text)
        if (parsedUser == null) {
            _uiState.update {
                it.copy(
                    errorMessage = getApplication<Application>()
                        .getString(R.string.error_invalid_or_expired_key)
                )
            }
            return
        }

        repository.saveUser(parsedUser)
        _uiState.update {
            it.copy(
                user = parsedUser,
                showWelcomeAnimation = true,
                linkingStatus = LinkingStatus.LINKED,
                errorMessage = null
            )
        }
    }

    fun onWelcomeFinished() {
        _uiState.update { it.copy(showWelcomeAnimation = false) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Выход из аккаунта: очищает EncryptedSharedPreferences и возвращает на Экран 1.
     */
    fun logout() {
        repository.clearUser()
        _uiState.value = AuthUiState()
    }

    companion object {
        const val BOT_BASE_URL = "https://t.me/HyperWorldGame_Bot"
    }
}
