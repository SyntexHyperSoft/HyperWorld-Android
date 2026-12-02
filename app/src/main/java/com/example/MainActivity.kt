package com.example

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GameMenuScreen
import com.example.ui.screens.LinkAccountScreen
import com.example.ui.screens.MiniAppScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.HyperWorldTheme
import com.example.viewmodel.AuthViewModel

/**
 * Маршруты навигации приложения HYPER WORLD.
 */
object HyperWorldRoutes {
    const val AUTH = "auth"
    const val LINK_ACCOUNT = "link_account"
    const val WELCOME = "welcome"
    const val MENU = "menu"
    const val MINI_APP = "mini_app"
}

/**
 * Единственная Activity приложения с edge-to-edge (Android 15+)
 * и графом Navigation Compose для схемы привязки аккаунта через Telegram.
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

        setContent {
            HyperWorldTheme {
                HyperWorldNavApp(authViewModel = authViewModel)
            }
        }
    }
}

@Composable
private fun HyperWorldNavApp(
    authViewModel: AuthViewModel,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Автологин при запуске: если сессия сохранена — сразу экран приветствия, затем меню
    val startDestination = if (uiState.user != null) {
        HyperWorldRoutes.WELCOME
    } else {
        HyperWorldRoutes.AUTH
    }

    // После успешной привязки ключа переходим на экран приветствия «С возвращением, {name}!»
    LaunchedEffect(uiState.user, uiState.showWelcomeAnimation) {
        val currentRoute = navController.currentDestination?.route
        if (uiState.user != null && uiState.showWelcomeAnimation &&
            currentRoute != HyperWorldRoutes.WELCOME &&
            currentRoute != HyperWorldRoutes.MENU &&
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
        // Экран 1 — Авторизация с единственной кнопкой «ПРИВЯЗАТЬ АККАУНТ»
        composable(HyperWorldRoutes.AUTH) {
            AuthScreen(
                onLinkAccountClick = {
                    val linkUrl = authViewModel.startLinking()
                    navController.navigate(HyperWorldRoutes.LINK_ACCOUNT)
                    openExternalUrl(context, linkUrl) {
                        authViewModel.showError(context.getString(R.string.error_telegram_not_found))
                    }
                }
            )
        }

        // Экран 2 — Ожидание и вставка ключа привязки HW1.<payload>
        composable(HyperWorldRoutes.LINK_ACCOUNT) {
            LinkAccountScreen(
                uiState = uiState,
                onSubmitKey = authViewModel::submitKey,
                onReopenTelegram = {
                    val url = uiState.linkingUrl ?: authViewModel.startLinking()
                    openExternalUrl(context, url) {
                        authViewModel.showError(context.getString(R.string.error_telegram_not_found))
                    }
                },
                onClearError = authViewModel::clearError,
                onBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        // Приветствие «С возвращением, {name}!» с частицами -> переход в меню
        composable(HyperWorldRoutes.WELCOME) {
            val currentUser = uiState.user
            if (currentUser != null) {
                WelcomeScreen(
                    user = currentUser,
                    onContinueToMenu = {
                        authViewModel.onWelcomeFinished()
                        navController.navigate(HyperWorldRoutes.MENU) {
                            popUpTo(HyperWorldRoutes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Экран меню (после привязки, перед игрой)
        composable(HyperWorldRoutes.MENU) {
            val currentUser = uiState.user
            if (currentUser != null) {
                GameMenuScreen(
                    user = currentUser,
                    onPlayLocalMiniApp = {
                        navController.navigate(HyperWorldRoutes.MINI_APP)
                    },
                    onPlayCloudTelegram = {
                        openExternalUrl(context, AuthViewModel.BOT_BASE_URL) {}
                    },
                    onChangeAccount = {
                        authViewModel.logout()
                        navController.navigate(HyperWorldRoutes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        // Экран 3 — Полноэкранный Mini App HYPER WORLD в WebView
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

private fun openExternalUrl(
    context: Context,
    url: String,
    onNotFound: () -> Unit
) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        onNotFound()
    }
}
