package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ContentPasteGo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.HyperGlassCard
import com.example.ui.components.HyperGlowTitle
import com.example.ui.components.HyperGoldGlowButton
import com.example.ui.components.HyperGrayGlassButton
import com.example.ui.components.HyperWorldParticlesBackground
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.AuthUiState

/**
 * Экран 2 — Ожидание и ввод ключа привязки (HW1.<payload>),
 * скопированного из сообщения Telegram-бота @HyperWorldGame_Bot.
 */
@Composable
fun LinkAccountScreen(
    uiState: AuthUiState,
    onSubmitKey: (String) -> Unit,
    onReopenTelegram: () -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var keyText by rememberSaveable { mutableStateOf("") }

    BackHandler(onBack = onBack)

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
            // Верхняя панель с кнопкой возврата и заголовком
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("link_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = NeonCyan
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                HyperGlowTitle(
                    text = stringResource(R.string.link_screen_title),
                    style = MaterialTheme.typography.titleLarge,
                    glowColor = NeonGold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HyperGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Пошаговая инструкция привязки
                    Text(
                        text = stringResource(R.string.link_steps_text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Большое многострочное поле для вставки ключа привязки HW1.<payload>
                    OutlinedTextField(
                        value = keyText,
                        onValueChange = { updated ->
                            keyText = updated
                            if (uiState.errorMessage != null) {
                                onClearError()
                            }
                        },
                        label = { Text(stringResource(R.string.link_key_label)) },
                        placeholder = { Text(stringResource(R.string.link_key_placeholder)) },
                        minLines = 3,
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { onSubmitKey(keyText) }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonGold,
                            unfocusedBorderColor = GlassBorderCyan,
                            focusedLabelColor = NeonGold,
                            unfocusedLabelColor = TextSecondary,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = NeonGold,
                            focusedContainerColor = ObsidianBg.copy(alpha = 0.6f),
                            unfocusedContainerColor = ObsidianBg.copy(alpha = 0.45f)
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("link_key_input")
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Золотая кнопка чтения буфера ClipboardManager и входа
                    HyperGoldGlowButton(
                        text = stringResource(R.string.btn_paste_and_login),
                        onClick = {
                            val clipboardText = readClipboardText(context)
                            val candidate = if (!clipboardText.isNullOrBlank()) {
                                keyText = clipboardText.trim()
                                clipboardText
                            } else {
                                keyText
                            }
                            onSubmitKey(candidate)
                        },
                        icon = Icons.Rounded.ContentPasteGo,
                        pulsing = true,
                        testTag = "paste_and_login_button"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Серая кнопка повторного открытия Telegram-бота
                    HyperGrayGlassButton(
                        text = stringResource(R.string.btn_open_telegram_again),
                        onClick = onReopenTelegram,
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        testTag = "reopen_telegram_button"
                    )
                }
            }

            // Красная плашка ошибки неверного или устаревшего ключа
            AnimatedVisibility(visible = !uiState.errorMessage.isNullOrBlank()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ErrorNeon.copy(alpha = 0.16f),
                        border = BorderStroke(1.2.dp, ErrorNeon.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("link_error_banner")
                    ) {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorNeon,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Читает текстовое содержимое системного буфера обмена.
 */
private fun readClipboardText(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
