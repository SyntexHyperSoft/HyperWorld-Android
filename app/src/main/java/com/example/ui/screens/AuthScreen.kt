package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.HyperGlassCard
import com.example.ui.components.HyperGlowTitle
import com.example.ui.components.HyperGoldGlowButton
import com.example.ui.components.HyperWorldParticlesBackground
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

/**
 * Экран 1 — Полноэкранная авторизация в стиле HYPER WORLD
 * с анимированными золотыми и циановыми частицами на Canvas.
 */
@Composable
fun AuthScreen(
    onTelegramLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(modifier = modifier.fillMaxSize()) {
        // Кастомный View с Canvas-частицами на фоне #05070F
        HyperWorldParticlesBackground()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Центральный блок: эмблема, логотип и кнопка входа через Telegram
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) +
                        scaleIn(initialScale = 0.92f) +
                        slideInVertically(initialOffsetY = { it / 12 })
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Неоновая эмблема с ключевым артом HYPER WORLD
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(26.dp),
                                    ambientColor = NeonGold,
                                    spotColor = NeonCyan
                                )
                                .clip(RoundedCornerShape(26.dp))
                                .border(
                                    width = 1.6.dp,
                                    brush = Brush.linearGradient(listOf(NeonGold, NeonCyan)),
                                    shape = RoundedCornerShape(26.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_hyperworld_badge),
                                contentDescription = stringResource(R.string.cd_hyperworld_emblem),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Крупный логотип HYPER WORLD с золотым градиентом и мягким свечением
                        HyperGlowTitle(
                            text = stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.displayLarge,
                            glowColor = NeonGold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Подзаголовок в циановом неоновом свечении
                        Text(
                            text = stringResource(R.string.brand_subtitle),
                            style = MaterialTheme.typography.labelLarge.copy(
                                letterSpacing = 2.6.sp,
                                shadow = Shadow(
                                    color = NeonCyan.copy(alpha = 0.65f),
                                    blurRadius = 14f
                                )
                            ),
                            color = NeonCyan,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(36.dp))

                        // Стеклянная карточка авторизации — без входа через Telegram в игру нельзя
                        HyperGlassCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                HyperGoldGlowButton(
                                    text = stringResource(R.string.btn_login_telegram),
                                    onClick = onTelegramLoginClick,
                                    icon = TelegramPlaneIcon,
                                    iconContentDescription = stringResource(R.string.cd_telegram_icon),
                                    pulsing = true,
                                    testTag = "telegram_login_button"
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = stringResource(R.string.auth_required_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Нижняя строка версии сборки
                Text(
                    text = stringResource(R.string.version_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 8.dp)
                        .testTag("version_footer_text")
                )
            }
        }
    }
}

/**
 * Векторная иконка Telegram (бумажный самолётик) для кнопки входа.
 */
val TelegramPlaneIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "TelegramPlane",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.NonZero
        ) {
            moveTo(21.4f, 3.6f)
            lineTo(2.9f, 10.7f)
            curveTo(1.6f, 11.2f, 1.6f, 12.0f, 2.7f, 12.3f)
            lineTo(7.4f, 13.8f)
            lineTo(18.4f, 6.9f)
            curveTo(18.9f, 6.6f, 19.4f, 6.8f, 19.0f, 7.1f)
            lineTo(10.1f, 15.1f)
            lineTo(9.8f, 19.7f)
            curveTo(10.3f, 19.7f, 10.5f, 19.5f, 10.8f, 19.2f)
            lineTo(13.1f, 17.0f)
            lineTo(17.9f, 20.5f)
            curveTo(18.8f, 21.0f, 19.4f, 20.7f, 19.6f, 19.7f)
            lineTo(22.7f, 5.1f)
            curveTo(23.0f, 3.8f, 22.3f, 3.2f, 21.4f, 3.6f)
            close()
        }
    }.build()
}
