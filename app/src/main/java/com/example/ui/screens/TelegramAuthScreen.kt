package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Message
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.components.HyperCyanGlassButton
import com.example.ui.components.HyperGlassCard
import com.example.ui.components.HyperGlowTitle
import com.example.ui.components.HyperGoldGlowButton
import com.example.ui.components.HyperWorldParticlesBackground
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AuthUiState

private const val MINI_APP_DOMAIN_BASE_URL = "https://app9262843643.tgcloud.ai/"

/**
 * Экран 2 — Регистрация и вход через Telegram:
 * Вариант А: Telegram Login Widget в WebView для домена https://app9262843643.tgcloud.ai/
 * Вариант Б: Deep-link https://t.me/<bot_username>?start=auth_<random> с подтверждением по возврате.
 */
@Composable
fun TelegramAuthScreen(
    uiState: AuthUiState,
    onBotUsernameChanged: (String) -> Unit,
    onWidgetAuthSuccess: (String) -> Unit,
    onBuildDeepLink: (String) -> String?,
    onConfirmManualReturn: (tgId: String, name: String, avatar: String) -> Unit,
    onCancelWaiting: () -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Виджет WebView, 1 = Deep-Link
    var showWidgetDialog by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Поля для ручного подтверждения возврата из Telegram-бота (если не сработал auto-callback hyperworld://auth)
    var manualTgId by remember { mutableStateOf("") }
    var manualName by remember { mutableStateOf("") }
    var manualAvatar by remember { mutableStateOf("") }

    BackHandler {
        if (showWidgetDialog) {
            showWidgetDialog = false
        } else {
            onBack()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        HyperWorldParticlesBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Верхняя панель навигации
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("telegram_auth_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                HyperGlowTitle(
                    text = stringResource(R.string.tg_auth_title),
                    style = MaterialTheme.typography.titleLarge,
                    glowColor = NeonGold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.tg_auth_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Переключатель Вариант А / Вариант Б
            HyperGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianBg.copy(alpha = 0.7f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AuthModeTab(
                            title = stringResource(R.string.tg_mode_widget),
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                localError = null
                                onClearError()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_widget_auth")
                        )
                        AuthModeTab(
                            title = stringResource(R.string.tg_mode_deeplink),
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                localError = null
                                onClearError()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_deeplink_auth")
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Ввод username бота Telegram
                    OutlinedTextField(
                        value = uiState.botUsername,
                        onValueChange = {
                            localError = null
                            onBotUsernameChanged(it)
                        },
                        label = { Text(stringResource(R.string.tg_bot_username_label)) },
                        placeholder = { Text(stringResource(R.string.tg_bot_username_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AlternateEmail,
                                contentDescription = null,
                                tint = NeonCyan
                            )
                        },
                        singleLine = true,
                        colors = hyperTextFieldColors(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bot_username_input")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (selectedTab == 0) {
                        // Вариант А — Telegram Login Widget в WebView
                        Text(
                            text = "Домен привязки: $MINI_APP_DOMAIN_BASE_URL",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HyperGoldGlowButton(
                            text = stringResource(R.string.tg_open_widget),
                            onClick = {
                                if (uiState.botUsername.isBlank()) {
                                    localError = "Укажите username Telegram-бота для виджета."
                                } else {
                                    localError = null
                                    showWidgetDialog = true
                                }
                            },
                            icon = Icons.Rounded.Language,
                            testTag = "open_telegram_widget_button"
                        )
                    } else {
                        // Вариант Б — Deep-link в Telegram приложение
                        Text(
                            text = "Ссылка: https://t.me/${uiState.botUsername.ifBlank { "<bot>" }}?start=auth_<token>",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        HyperGoldGlowButton(
                            text = stringResource(R.string.tg_open_app),
                            onClick = {
                                localError = null
                                val deepLinkUrl = onBuildDeepLink(uiState.botUsername)
                                if (deepLinkUrl != null) {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUrl))
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        localError = "Приложение Telegram или браузер не найдены."
                                    }
                                }
                            },
                            icon = Icons.Rounded.OpenInNew,
                            testTag = "open_telegram_deeplink_button"
                        )
                    }
                }
            }

            // Панель ожидания подтверждения после возврата из Telegram (Вариант Б)
            AnimatedVisibility(visible = uiState.awaitingTelegramReturn && selectedTab == 1) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HyperGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = NeonGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.tg_waiting_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonGold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(R.string.tg_waiting_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            if (!uiState.pendingDeepLinkToken.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Токен сессии: ${uiState.pendingDeepLinkToken}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = manualTgId,
                                onValueChange = { manualTgId = it },
                                label = { Text("Telegram ID (tg_id)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = hyperTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_tg_id_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = manualName,
                                onValueChange = { manualName = it },
                                label = { Text("Имя игрока") },
                                singleLine = true,
                                colors = hyperTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_tg_name_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = manualAvatar,
                                onValueChange = { manualAvatar = it },
                                label = { Text("URL аватарки (необязательно)") },
                                singleLine = true,
                                colors = hyperTextFieldColors(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_tg_avatar_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            HyperGoldGlowButton(
                                text = stringResource(R.string.tg_confirm_button),
                                onClick = {
                                    onConfirmManualReturn(manualTgId, manualName, manualAvatar)
                                },
                                pulsing = false,
                                testTag = "confirm_manual_tg_auth_button"
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            HyperCyanGlassButton(
                                text = "ОТМЕНА",
                                onClick = onCancelWaiting,
                                testTag = "cancel_deeplink_wait_button"
                            )
                        }
                    }
                }
            }

            // Баннер ошибок
            val displayError = localError ?: uiState.errorMessage
            if (!displayError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ErrorNeon.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ErrorNeon.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = displayError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorNeon,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Модальное окно с WebView для официального Telegram Login Widget (Вариант А)
    if (showWidgetDialog) {
        TelegramWidgetDialog(
            botUsername = uiState.botUsername.trim().removePrefix("@"),
            onAuthJsonReceived = { json ->
                showWidgetDialog = false
                onWidgetAuthSuccess(json)
            },
            onDismiss = { showWidgetDialog = false }
        )
    }
}

@Composable
private fun AuthModeTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (selected) NeonCyan.copy(alpha = 0.18f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)) else null,
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) NeonCyan else TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun hyperTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = NeonGold,
    unfocusedBorderColor = GlassBorderCyan,
    focusedLabelColor = NeonGold,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = NeonGold,
    focusedContainerColor = ObsidianBg.copy(alpha = 0.55f),
    unfocusedContainerColor = ObsidianBg.copy(alpha = 0.4f)
)

/**
 * Диалог с WebView, загружающий официальный Telegram Login Widget
 * для домена https://app9262843643.tgcloud.ai/ и передающий результат в Kotlin.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TelegramWidgetDialog(
    botUsername: String,
    onAuthJsonReceived: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var isPageLoading by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(min = 420.dp, max = 600.dp),
            shape = RoundedCornerShape(20.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.6f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassCardBg)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Telegram Login Widget",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonGold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = NeonCyan
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(ObsidianBg)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                setLayerType(android.view.View.LAYER_TYPE_NONE, null)
                                setBackgroundColor(0xFF05070F.toInt())
                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    allowFileAccess = false
                                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    javaScriptCanOpenWindowsAutomatically = true
                                    setSupportMultipleWindows(true)
                                    cacheMode = WebSettings.LOAD_DEFAULT
                                }

                                // JS-мост для получения объекта user из callback onTelegramAuth(user)
                                addJavascriptInterface(
                                    object {
                                        @JavascriptInterface
                                        fun onAuthResult(userJson: String) {
                                            post { onAuthJsonReceived(userJson) }
                                        }
                                    },
                                    "AndroidTelegramBridge"
                                )

                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        isPageLoading = false
                                    }

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        request: WebResourceRequest?
                                    ): Boolean {
                                        val uri = request?.url ?: return false
                                        val scheme = uri.scheme ?: ""
                                        if (scheme == "tg" || scheme == "intent") {
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                            } catch (_: Exception) {
                                            }
                                            return true
                                        }
                                        return false
                                    }
                                }

                                // Поддержка OAuth popup-окна внутри того же WebView
                                webChromeClient = object : WebChromeClient() {
                                    override fun onCreateWindow(
                                        view: WebView?,
                                        isDialog: Boolean,
                                        isUserGesture: Boolean,
                                        resultMsg: Message?
                                    ): Boolean {
                                        val transport = resultMsg?.obj as? WebView.WebViewTransport
                                        transport?.webView = this@apply
                                        resultMsg?.sendToTarget()
                                        return true
                                    }
                                }

                                val widgetHtml = buildTelegramWidgetHtml(botUsername)
                                loadDataWithBaseURL(
                                    MINI_APP_DOMAIN_BASE_URL,
                                    widgetHtml,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        }
                    )

                    if (isPageLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBg.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonGold)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Формирует HTML-страницу со встроенным Telegram Login Widget для домена tgcloud.ai.
 */
private fun buildTelegramWidgetHtml(botUsername: String): String {
    val safeBot = botUsername.replace(Regex("[^A-Za-z0-9_]"), "")
    return """
        <!DOCTYPE html>
        <html lang="ru">
        <head>
            <meta charset="UTF-8" />
            <meta name="viewport" content="width=device-width, initial-scale=1.0" />
            <style>
                body {
                    margin: 0;
                    padding: 24px;
                    min-height: 100vh;
                    display: flex;
                    flex-direction: column;
                    align-items: center;
                    justify-content: center;
                    background-color: #05070f;
                    color: #f5f8ff;
                    font-family: sans-serif;
                    text-align: center;
                    box-sizing: border-box;
                }
                .title {
                    color: #ffd76a;
                    font-size: 18px;
                    font-weight: 700;
                    margin-bottom: 10px;
                }
                .hint {
                    color: #a7b5d1;
                    font-size: 13px;
                    margin-bottom: 24px;
                    max-width: 300px;
                }
            </style>
        </head>
        <body>
            <div class="title">HYPER WORLD · TELEGRAM</div>
            <div class="hint">Нажмите кнопку ниже для авторизации через виджет бота @$safeBot</div>
            <script async src="https://telegram.org/js/telegram-widget.js?22"
                data-telegram-login="$safeBot"
                data-size="large"
                data-radius="16"
                data-onauth="onTelegramAuth(user)"
                data-request-access="write"></script>
            <script type="text/javascript">
                function onTelegramAuth(user) {
                    if (window.AndroidTelegramBridge && user) {
                        window.AndroidTelegramBridge.onAuthResult(JSON.stringify(user));
                    }
                }
            </script>
        </body>
        </html>
    """.trimIndent()
}
