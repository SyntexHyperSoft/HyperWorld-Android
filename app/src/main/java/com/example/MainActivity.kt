package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameMenuScreen
import com.example.ui.screens.MiniAppScreen
import com.example.ui.screens.TelegramAuthScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.HyperWorldTheme
import com.example.viewmodel.AuthViewModel

/**
 * Маршруты навигации приложения HYPER WORLD.
 */
object HyperWorldRoutes {
    const val AUTH = "auth"
    const val TELEGRAM_AUTH = "telegram_auth"
    const val WELCOME = "welcome"
    const val MENU = "menu"
    const val MINI_APP = "mini_app"
}

/**
 * Единственная Activity приложения с edge-to-edge (Android 15+),
 * обработкой deep-link возвратов из Telegram и графом Navigation Compose.
 */
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Включаем edge-to-edge с тёмными прозрачными системными панелями
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        authViewModel.handleDeepLinkCallback(intent?.data)

        setContent {
            HyperWorldTheme {
                HyperWorldNavApp(authViewModel = authViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        authViewModel.handleDeepLinkCallback(intent.data)
    }
}

@Composable
private fun HyperWorldNavApp(
    authViewModel: AuthViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Автологин при повторном запуске пропускает Экран 1 и сразу открывает приветствие
    val startDestination = if (uiState.user != null) {
        HyperWorldRoutes.WELCOME
    } else {
        HyperWorldRoutes.AUTH
    }

    // Реагируем на завершение авторизации на Экране 2 -> переход на экран приветствия
    LaunchedEffect(uiState.user, uiState.showWelcomeAnimation) {
        val currentRoute = navController.currentDestination?.route
        if (uiState.user != null && uiState.showWelcomeAnimation &&
            currentRoute != HyperWorldRoutes.WELCOME &&
            currentRoute != HyperWorldRoutes.MINI_APP
        ) {
            navController.navigate(HyperWorldRoutes.WELCOME) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Экран 1 — Авторизация (показывается только при отсутствии сохранённой сессии)
        composable(HyperWorldRoutes.AUTH) {
            AuthScreen(
                onTelegramLoginClick = {
                    navController.navigate(HyperWorldRoutes.TELEGRAM_AUTH)
                }
            )
        }

        // Экран 2 — Регистрация и вход через Telegram (Widget WebView или Deep-link)
        composable(HyperWorldRoutes.TELEGRAM_AUTH) {
            TelegramAuthScreen(
                uiState = uiState,
                onBotUsernameChanged = authViewModel::updateBotUsername,
                onWidgetAuthSuccess = authViewModel::onTelegramWidgetSuccess,
                onBuildDeepLink = authViewModel::buildDeepLinkUrl,
                onConfirmManualReturn = authViewModel::confirmManualBotReturn,
                onCancelWaiting = authViewModel::cancelDeepLinkWaiting,
                onClearError = authViewModel::clearError,
                onBack = { navController.popBackStack() }
            )
        }

        // Приветствие "С возвращением, {имя}!" перед входом в Mini App
        composable(HyperWorldRoutes.WELCOME) {
            val currentUser = uiState.user
            if (currentUser != null) {
                WelcomeScreen(
                    user = currentUser,
                    onContinueToGame = {
                        authViewModel.onWelcomeFinished()
                        navController.navigate(HyperWorldRoutes.MINI_APP) {
                            popUpTo(HyperWorldRoutes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Игровое меню (возврат по кнопке «Назад» с первого экрана Mini App)
        composable(HyperWorldRoutes.MENU) {
            val currentUser = uiState.user
            if (currentUser != null) {
                GameMenuScreen(
                    user = currentUser,
                    onLaunchMiniApp = {
                        navController.navigate(HyperWorldRoutes.MINI_APP)
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(HyperWorldRoutes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Экран 3 — Полноэкранный Mini App HYPER WORLD
        composable(HyperWorldRoutes.MINI_APP) {
            MiniAppScreen(
                onNavigateToMenu = {
                    navController.navigate(HyperWorldRoutes.MENU) {
                        popUpTo(HyperWorldRoutes.MINI_APP) { inclusive = true }
                    }
                }
            )
        }
    }
}
