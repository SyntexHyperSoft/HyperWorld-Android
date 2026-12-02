package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TelegramUser
import com.example.ui.components.HyperCyanGlassButton
import com.example.ui.components.HyperGlassCard
import com.example.ui.components.HyperGlowTitle
import com.example.ui.components.HyperGoldGlowButton
import com.example.ui.components.HyperGrayGlassButton
import com.example.ui.components.HyperWorldParticlesBackground
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

/**
 * Анимированный экран приветствия после привязки или автологина:
 * "С возвращением, {name}!" с частицами и переходом в меню.
 */
@Composable
fun WelcomeScreen(
    user: TelegramUser,
    onContinueToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(user.tgId) {
        visible = true
        delay(1450L)
        onContinueToMenu()
    }

    Box(modifier = modifier.fillMaxSize()) {
        HyperWorldParticlesBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                    scaleIn(initialScale = 0.88f, animationSpec = spring(dampingRatio = 0.72f))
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
                        EmblemAvatarBadge(sizeDp = 88)

                        Spacer(modifier = Modifier.height(18.dp))

                        HyperGlowTitle(
                            text = stringResource(R.string.welcome_back_format, user.name),
                            style = MaterialTheme.typography.headlineMedium,
                            glowColor = NeonGold,
                            modifier = Modifier.testTag("welcome_greeting_text")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = stringResource(R.string.welcome_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        LinearProgressIndicator(
                            color = NeonGold,
                            trackColor = ObsidianSurface,
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(4.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Экран меню (после привязки, перед игрой):
 * - "ИГРАТЬ" — локальный режим Mini App в WebView
 * - "ИГРАТЬ С ОБЛАЧНЫМ ПРОГРЕССОМ" — переход в Telegram-бота @HyperWorldGame_Bot
 * - "СМЕНИТЬ АККАУНТ" — очистка сессии и возврат на Экран 1.
 */
@Composable
fun GameMenuScreen(
    user: TelegramUser,
    onPlayLocalMiniApp: () -> Unit,
    onPlayCloudTelegram: () -> Unit,
    onChangeAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        HyperWorldParticlesBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HyperGlowTitle(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.headlineMedium,
                    glowColor = NeonGold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )

                Spacer(modifier = Modifier.height(24.dp))

                HyperGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        EmblemAvatarBadge(sizeDp = 78)

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonGold,
                            textAlign = TextAlign.Center
                        )

                        if (user.username.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = user.username,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Telegram ID: ${user.tgId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Кнопка 1: ИГРАТЬ (Mini App в WebView)
                        HyperGoldGlowButton(
                            text = stringResource(R.string.menu_play_local),
                            onClick = onPlayLocalMiniApp,
                            icon = Icons.Rounded.PlayArrow,
                            testTag = "menu_play_local_button"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Кнопка 2: ИГРАТЬ С ОБЛАЧНЫМ ПРОГРЕССОМ (открывает бота в Telegram)
                        HyperCyanGlassButton(
                            text = stringResource(R.string.menu_play_cloud),
                            onClick = onPlayCloudTelegram,
                            icon = TelegramPlaneIcon,
                            testTag = "menu_play_cloud_button"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Кнопка смены аккаунта
                        HyperGrayGlassButton(
                            text = stringResource(R.string.menu_change_account),
                            onClick = onChangeAccount,
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            testTag = "menu_change_account_button"
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.version_label),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EmblemAvatarBadge(sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(listOf(NeonGold, NeonCyan)),
                shape = CircleShape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_hyperworld_badge),
            contentDescription = stringResource(R.string.cd_user_avatar),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
