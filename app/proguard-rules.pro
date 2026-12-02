# Правила R8 / ProGuard для HYPER WORLD

# Сохраняем методы JavaScript-моста WebView для Telegram Login Widget
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Сохраняем внутренние анонимные классы WebView-моста
-keepclassmembers class com.example.ui.screens.TelegramAuthScreenKt$** {
    @android.webkit.JavascriptInterface <methods>;
}

# Исключаем предупреждения R8 для Tink / EncryptedSharedPreferences
-dontwarn com.google.crypto.tink.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
