package com.example.data

import org.json.JSONObject
import java.io.ByteArrayOutputStream

/**
 * Парсер и валидатор ключей привязки формата HW1.<payload>.
 * Формат payload: base64url (без padding, алфавит A-Za-z0-9-_) от UTF-8 JSON:
 * {"v":1,"tgId":"123456789","name":"Имя Фамилия","username":"user","ts":1700000000000}
 */
object LinkKeyParser {

    private const val KEY_PREFIX = "HW1."
    private const val MAX_KEY_AGE_MS = 15L * 60L * 1000L
    private const val MAX_FUTURE_SKEW_MS = 60_000L

    /**
     * Разбирает и проверяет ключ привязки. Возвращает TelegramUser или null при ошибке формата / срока действия.
     */
    fun parse(rawKey: String, nowMillis: Long = System.currentTimeMillis()): TelegramUser? {
        val trimmed = rawKey.trim()
        if (!trimmed.startsWith(KEY_PREFIX)) return null

        val payloadRaw = trimmed.removePrefix(KEY_PREFIX).trim()
        if (payloadRaw.isEmpty()) return null

        // Допускаем base64url без padding (или с '=' если они уже присутствуют),
        // добавляем padding '=' при необходимости
        val unpadded = payloadRaw.trimEnd('=')
        if (unpadded.isEmpty() || !unpadded.all { isBase64UrlChar(it) }) return null

        val decodedBytes = decodeBase64Url(unpadded) ?: return null
        val jsonText = decodedBytes.toString(Charsets.UTF_8)

        return try {
            val json = JSONObject(jsonText)

            // Проверка версии формата ключа: v == 1
            val versionObj = json.opt("v")
            if (versionObj !is Number || versionObj.toInt() != 1 || versionObj.toDouble() != 1.0) {
                return null
            }

            // Проверка tgId: непустая строка из цифр
            val rawTgId = json.opt("tgId")
            if (rawTgId !is String) return null
            val tgId = rawTgId.trim()
            if (tgId.isEmpty() || !tgId.all { it in '0'..'9' }) return null

            // Проверка свежести метки времени ts (не старше 15 минут)
            val tsObj = json.opt("ts")
            if (tsObj !is Number) return null
            val ts = tsObj.toLong()
            if (ts <= 0L) return null
            val ageMs = nowMillis - ts
            if (ageMs > MAX_KEY_AGE_MS || ageMs < -MAX_FUTURE_SKEW_MS) return null

            // Извлекаем имя и username (username сохраняем как есть, без добавления @)
            val username = json.optString("username", "").trim()
            val name = json.optString("name", "").trim()
                .ifEmpty { username.ifEmpty { "Игрок #$tgId" } }

            TelegramUser(
                tgId = tgId,
                name = name,
                username = username
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun isBase64UrlChar(c: Char): Boolean {
        return c in 'A'..'Z' || c in 'a'..'z' || c in '0'..'9' || c == '-' || c == '_'
    }

    /**
     * Чисто-Kotlin декодер base64url с автоматическим добавлением padding '='
     * для совместимости с API 24+ и JVM-тестами.
     */
    private fun decodeBase64Url(unpadded: String): ByteArray? {
        val mod = unpadded.length % 4
        if (mod == 1) return null
        val padded = when (mod) {
            2 -> "$unpadded=="
            3 -> "$unpadded="
            else -> unpadded
        }

        val out = ByteArrayOutputStream(padded.length * 3 / 4)
        var i = 0
        while (i < padded.length) {
            val c0 = decodeChar(padded[i])
            val c1 = decodeChar(padded[i + 1])
            val c2 = if (padded[i + 2] == '=') -2 else decodeChar(padded[i + 2])
            val c3 = if (padded[i + 3] == '=') -2 else decodeChar(padded[i + 3])

            if (c0 < 0 || c1 < 0 || c2 == -1 || c3 == -1) return null

            val b0 = (c0 shl 2) or (c1 ushr 4)
            out.write(b0)

            if (c2 >= 0) {
                val b1 = ((c1 and 0x0F) shl 4) or (c2 ushr 2)
                out.write(b1)
                if (c3 >= 0) {
                    val b2 = ((c2 and 0x03) shl 6) or c3
                    out.write(b2)
                }
            } else if (c3 != -2) {
                return null
            }
            i += 4
        }
        return out.toByteArray()
    }

    private fun decodeChar(c: Char): Int = when (c) {
        in 'A'..'Z' -> c - 'A'
        in 'a'..'z' -> c - 'a' + 26
        in '0'..'9' -> c - '0' + 52
        '-' -> 62
        '_' -> 63
        else -> -1
    }
}
