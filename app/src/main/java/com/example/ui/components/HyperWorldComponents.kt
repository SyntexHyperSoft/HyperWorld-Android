package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassBorderGold
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonGoldDeep
import com.example.ui.theme.NeonGoldLight
import com.example.ui.theme.ObsidianBg

/**
 * Обёртка Jetpack Compose для кастомного Canvas-компонента ParticlesView.
 */
@Composable
fun HyperWorldParticlesBackground(
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context -> ParticlesView(context) },
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    )
}

/**
 * Полупрозрачная стеклянная карточка со скруглением 20dp и неоновой рамкой.
 */
@Composable
fun HyperGlassCard(
    modifier: Modifier = Modifier,
    borderBrush: Brush = Brush.linearGradient(
        colors = listOf(GlassBorderGold, GlassBorderCyan)
    ),
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(
                width = 1.2.dp,
                brush = borderBrush,
                shape = shape
            ),
        shape = shape,
        color = GlassCardBg,
        tonalElevation = 4.dp
    ) {
        Box(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

/**
 * Стильная золотая градиентная кнопка с пульсирующим неоновым свечением.
 */
@Composable
fun HyperGoldGlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconContentDescription: String? = null,
    enabled: Boolean = true,
    pulsing: Boolean = true,
    testTag: String = "gold_glow_button"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gold_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val glowStrength = if (enabled && pulsing) pulseAlpha else 0.15f
    val shape = RoundedCornerShape(20.dp)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .drawBehind {
                // Мягкое пульсирующее свечение вокруг кнопки
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            NeonGold.copy(alpha = glowStrength),
                            NeonCyan.copy(alpha = glowStrength * 0.6f),
                            NeonGold.copy(alpha = glowStrength)
                        )
                    ),
                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                )
            }
            .padding(2.dp)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = shape,
                ambientColor = NeonGold,
                spotColor = NeonGold
            )
            .clip(shape)
            .background(
                brush = if (enabled) {
                    Brush.horizontalGradient(
                        colors = listOf(NeonGoldLight, NeonGold, NeonGoldDeep)
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF424756), Color(0xFF333845))
                    )
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = ObsidianBg),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = iconContentDescription,
                    tint = ObsidianBg,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = ObsidianBg,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Заголовок с золотым градиентом и мягким свечением.
 */
@Composable
fun HyperGlowTitle(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonGold,
    gradientColors: List<Color> = listOf(NeonGoldLight, NeonGold, NeonGoldDeep)
) {
    Text(
        text = text,
        style = style.copy(
            brush = Brush.verticalGradient(colors = gradientColors),
            shadow = Shadow(
                color = glowColor.copy(alpha = 0.72f),
                blurRadius = 24f
            )
        ),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

/**
 * Контурная стеклянная кнопка с циановым акцентом для второстепенных действий.
 */
@Composable
fun HyperCyanGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "cyan_glass_button"
) {
    val shape = RoundedCornerShape(20.dp)
    Surface(
        onClick = onClick,
        shape = shape,
        color = GlassCardBg,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonCyan
                    )
                }
            }
        }
    }
}

/**
 * Сдержанная серая стеклянная кнопка для вспомогательных действий
 * (например, повторного открытия Telegram или смены аккаунта).
 */
@Composable
fun HyperGrayGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "gray_glass_button"
) {
    val shape = RoundedCornerShape(20.dp)
    val grayBg = Color(0xCC1B2133)
    val grayBorder = Color(0x668F9BB3)
    val grayText = Color(0xFFD6DEEF)

    Surface(
        onClick = onClick,
        shape = shape,
        color = grayBg,
        border = BorderStroke(1.dp, grayBorder),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = grayText,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = grayText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

