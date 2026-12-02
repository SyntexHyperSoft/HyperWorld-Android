# Правила R8 / ProGuard для HYPER WORLD

# Исключаем предупреждения R8 для Tink / EncryptedSharedPreferences
-dontwarn com.google.crypto.tink.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
