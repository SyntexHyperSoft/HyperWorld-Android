package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.view.Display
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.ui.components.HyperCyanGlassButton
import com.example.ui.components.HyperGlassCard
import com.example.ui.components.HyperGlowTitle
import com.example.ui.components.HyperGoldGlowButton
import com.example.ui.components.HyperWorldParticlesBackground
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary

const val HYPERWORLD_MINI_APP_URL = "https://app9262843643.tgcloud.ai/"

/**
 * Конфигуратор WebView для полноэкранного запуска Mini App HYPER WORLD:
 * - LAYER_TYPE_NONE (окно уже аппаратно ускорено; исключает лишний offscreen-буфер и копирование кадров);
 * - приоритет процесса рендеринга RENDERER_PRIORITY_IMPORTANT;
 * - строгий HTTPS (MIXED_CONTENT_NEVER_ALLOW) и отключённый доступ к файлам (allowFileAccess = false);
 * - кеширование статики и поддержка медиа без жестов.
 */
object HyperWorldWebViewConfig {

    @SuppressLint("SetJavaScriptEnabled")
    fun applySettings(webView: WebView, offlineFallback: Boolean = false) {
        // LAYER_TYPE_NONE: при hardwareAccelerated="true" у Activity WebView уже рендерится на GPU
        // без создания лишнего offscreen-слоя и потерь FPS
        webView.setLayerType(View.LAYER_TYPE_NONE, null)
        webView.setBackgroundColor(0xFF05070F.toInt())

        // Запрещаем системе снижать приоритет / выгружать процесс рендеринга WebView
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
        }

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            databaseEnabled = true
            allowFileAccess = false
            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW

            // При сетевой ошибке используем кешированную статику (LOAD_CACHE_ELSE_NETWORK)
            cacheMode = if (offlineFallback) {
                WebSettings.LOAD_CACHE_ELSE_NETWORK
            } else {
                WebSettings.LOAD_DEFAULT
            }
        }
    }

    /**
     * Запрашивает максимальную частоту обновления дисплея (120 Гц / 144 Гц и т.д.)
     * для разблокировки FPS выше 60 Гц в WebView на Xiaomi/Samsung/Realme и Android 15+.
     */
    fun applyMaxDisplayRefreshRate(activity: Activity, targetView: View? = null): Float {
        val window = activity.window ?: return 60f
        val display: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.display
        } else {
            @Suppress("DEPRECATION")
            activity.windowManager.defaultDisplay
        }

        val currentMode = display?.mode
        val supportedModes = display?.supportedModes
        val bestMode = if (currentMode != null && supportedModes != null) {
            supportedModes
                .filter {
                    it.physicalWidth == currentMode.physicalWidth &&
                        it.physicalHeight == currentMode.physicalHeight
                }
                .maxByOrNull { it.refreshRate }
                ?: supportedModes.maxByOrNull { it.refreshRate }
        } else {
            null
        }

        val maxHz = bestMode?.refreshRate ?: 120f
        window.attributes = window.attributes.apply {
            if (bestMode != null) {
                preferredDisplayModeId = bestMode.modeId
            }
            preferredRefreshRate = maxHz
        }

        // На Android 15+ дополнительно запрашиваем повышенную частоту кадров на уровне View
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && targetView != null) {
            targetView.requestedFrameRate = maxHz
        }
        return maxHz
    }

    /**
     * Сбрасывает принудительный режим частоты кадров при выходе из Mini App.
     */
    fun restoreDefaultRefreshRate(activity: Activity, targetView: View? = null) {
        val window = activity.window ?: return
        window.attributes = window.attributes.apply {
            preferredDisplayModeId = 0
            preferredRefreshRate = 0f
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM && targetView != null) {
            targetView.requestedFrameRate = View.REQUESTED_FRAME_RATE_CATEGORY_DEFAULT
        }
    }
}

/**
 * Экран 3 — Полноэкранный Mini App https://app9262843643.tgcloud.ai/
 * с immersive sticky режимом, максимальной частотой дисплея (120 Гц+), кешированием и экранами загрузки/офлайна.
 */
@Composable
fun MiniAppScreen(
    onNavigateToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var isOfflineError by remember { mutableStateOf(false) }
    var triedCacheFallback by remember { mutableStateOf(false) }

    // Включаем immersive sticky режим и максимальную частоту обновления экрана (120Hz+) на время игры
    DisposableEffect(view) {
        val activity = context.findActivity()
        val window = activity?.window
        val controller = window?.let { WindowInsetsControllerCompat(it, view) }
        controller?.apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        if (activity != null) {
            HyperWorldWebViewConfig.applyMaxDisplayRefreshRate(activity, view)
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            if (activity != null) {
                HyperWorldWebViewConfig.restoreDefaultRefreshRate(activity, webViewRef ?: view)
            }
        }
    }

    // Системная кнопка «Назад»: history back внутри WebView, либо выход в меню на 1-м экране
    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack() && !isOfflineError) {
            wv.goBack()
        } else {
            onNavigateToMenu()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .testTag("miniapp_webview"),
            factory = { ctx ->
                WebView(ctx).apply {
                    webViewRef = this
                    HyperWorldWebViewConfig.applySettings(this, offlineFallback = false)
                    context.findActivity()?.let { activity ->
                        HyperWorldWebViewConfig.applyMaxDisplayRefreshRate(activity, this)
                    }

                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            if (newProgress >= 92) {
                                isLoading = false
                            }
                        }
                    }

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(
                            view: WebView?,
                            url: String?,
                            favicon: Bitmap?
                        ) {
                            isOfflineError = false
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            // Обрабатываем ошибки только для главного документа
                            if (request?.isForMainFrame == true) {
                                if (!triedCacheFallback && view != null) {
                                    triedCacheFallback = true
                                    // Пробуем загрузить закешированную статику при ошибке сети
                                    view.settings.cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                                    view.reload()
                                } else {
                                    isLoading = false
                                    isOfflineError = true
                                }
                            }
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return false
                            val scheme = uri.scheme.orEmpty()
                            if (scheme == "tg" || scheme == "intent" ||
                                (uri.host?.contains("t.me") == true)
                            ) {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                } catch (_: Exception) {
                                }
                                return true
                            }
                            return false
                        }
                    }

                    loadUrl(HYPERWORLD_MINI_APP_URL)
                }
            },
            onRelease = { wv ->
                wv.stopLoading()
                wv.destroy()
            }
        )

        // Экран загрузки в стиле HYPER WORLD с частицами и надписью "ЗАГРУЗКА HYPERWORLD…"
        AnimatedVisibility(
            visible = isLoading && !isOfflineError,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HyperWorldParticlesBackground()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    HyperGlowTitle(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.headlineMedium,
                        glowColor = NeonGold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.loading_hyperworld),
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("loading_hyperworld_label")
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    LinearProgressIndicator(
                        progress = { (loadProgress / 100f).coerceIn(0.08f, 1f) },
                        color = NeonGold,
                        trackColor = ObsidianSurface,
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .widthIn(max = 320.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Офлайн-экран в стиле игры: "НЕТ ИНТЕРНЕТА · ПРОВЕРЬ СОЕДИНЕНИЕ"
        AnimatedVisibility(
            visible = isOfflineError,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HyperWorldParticlesBackground()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    HyperGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = stringResource(R.string.cd_offline_icon),
                                tint = ErrorNeon,
                                modifier = Modifier.size(56.dp)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            HyperGlowTitle(
                                text = stringResource(R.string.offline_message),
                                style = MaterialTheme.typography.titleLarge,
                                glowColor = NeonGold,
                                modifier = Modifier.testTag("offline_message_text")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Сервер tgcloud.ai сейчас недоступен. Проверьте Wi-Fi или мобильную сеть.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            HyperGoldGlowButton(
                                text = stringResource(R.string.btn_retry),
                                onClick = {
                                    triedCacheFallback = false
                                    isOfflineError = false
                                    isLoading = true
                                    webViewRef?.apply {
                                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                                        loadUrl(HYPERWORLD_MINI_APP_URL)
                                    }
                                },
                                icon = Icons.Rounded.Refresh,
                                testTag = "offline_retry_button"
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            HyperCyanGlassButton(
                                text = stringResource(R.string.btn_back_menu),
                                onClick = onNavigateToMenu,
                                testTag = "offline_menu_button"
                            )
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
