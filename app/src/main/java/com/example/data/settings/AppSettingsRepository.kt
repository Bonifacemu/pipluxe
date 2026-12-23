package com.example.data.settings

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest
import java.security.SecureRandom

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("OLED");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: DARK
    }
}

val defaultSecurityQuestions: List<String> = listOf(
    "What was the name of your first school?",
    "What city were you born in?",
    "What is your favorite currency pair or stock?",
    "What was your childhood nickname?",
    "What is your mother's maiden name?"
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val appLockEnabled: Boolean = false,
    val hasPinSet: Boolean = false,
    val biometricEnabled: Boolean = false,
    val securityQuestion: String = "",
    val hasSecurityQuestion: Boolean = false,
    val lockOnResume: Boolean = true,
    val defaultAccountCurrency: String = "USD",
    val defaultLeverage: Int = 100,
    val defaultRiskPercent: String = "1.0"
)

object PinHasher {
    private const val SALT_BYTES = 16

    fun generateSaltHex(): String {
        val bytes = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hashPin(pin: String, saltHex: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$saltHex:$pin".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }

    fun normalizeAnswer(answer: String): String =
        answer.trim().lowercase().replace(Regex("\\s+"), " ")

    fun hashAnswer(answer: String, saltHex: String): String =
        hashPin(normalizeAnswer(answer), saltHex)

    fun verify(pin: String, saltHex: String, expectedHashHex: String): Boolean {
        if (pin.isBlank() || saltHex.isBlank() || expectedHashHex.isBlank()) return false
        val actual = hashPin(pin, saltHex)
        return MessageDigest.isEqual(
            actual.toByteArray(Charsets.UTF_8),
            expectedHashHex.toByteArray(Charsets.UTF_8)
        )
    }

    fun verifyAnswer(answer: String, saltHex: String, expectedHashHex: String): Boolean {
        val normalized = normalizeAnswer(answer)
        if (normalized.isEmpty()) return false
        return verify(normalized, saltHex, expectedHashHex)
    }
}

class AppSettingsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val hasPin = !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PIN_SALT, null).isNullOrBlank()
        val bioEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, false)
        val question = prefs.getString(KEY_SEC_QUESTION, "").orEmpty()
        val hasSecQ = question.isNotBlank() &&
            !prefs.getString(KEY_SEC_ANSWER_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_SEC_ANSWER_SALT, null).isNullOrBlank()
        return AppSettings(
            themeMode = ThemeMode.fromRaw(prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)),
            appLockEnabled = (hasPin || bioEnabled) && prefs.getBoolean(KEY_LOCK_ENABLED, false),
            hasPinSet = hasPin,
            biometricEnabled = bioEnabled,
            securityQuestion = question,
            hasSecurityQuestion = hasSecQ,
            lockOnResume = prefs.getBoolean(KEY_LOCK_ON_RESUME, true),
            defaultAccountCurrency = prefs.getString(KEY_DEFAULT_CURRENCY, "USD") ?: "USD",
            defaultLeverage = prefs.getInt(KEY_DEFAULT_LEVERAGE, 100),
            defaultRiskPercent = prefs.getString(KEY_DEFAULT_RISK, "1.0") ?: "1.0"
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.update { it.copy(themeMode = mode) }
    }

    fun savePinAndEnable(pin: String) {
        val salt = PinHasher.generateSaltHex()
        val hash = PinHasher.hashPin(pin, salt)
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .putBoolean(KEY_LOCK_ENABLED, true)
            .apply()
        _settings.update { it.copy(hasPinSet = true, appLockEnabled = true) }
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null).orEmpty()
        val hash = prefs.getString(KEY_PIN_HASH, null).orEmpty()
        return PinHasher.verify(pin, salt, hash)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        val shouldLock = if (enabled) true else _settings.value.hasPinSet && _settings.value.appLockEnabled
        prefs.edit()
            .putBoolean(KEY_BIOMETRIC_ENABLED, enabled)
            .putBoolean(KEY_LOCK_ENABLED, shouldLock)
            .apply()
        _settings.update { it.copy(biometricEnabled = enabled, appLockEnabled = shouldLock) }
    }

    fun saveSecurityQuestion(question: String, answer: String) {
        val cleanQ = question.trim()
        val normalizedA = PinHasher.normalizeAnswer(answer)
        if (cleanQ.isBlank() || normalizedA.isBlank()) return
        val salt = PinHasher.generateSaltHex()
        val hash = PinHasher.hashPin(normalizedA, salt)
        prefs.edit()
            .putString(KEY_SEC_QUESTION, cleanQ)
            .putString(KEY_SEC_ANSWER_SALT, salt)
            .putString(KEY_SEC_ANSWER_HASH, hash)
            .apply()
        _settings.update { it.copy(securityQuestion = cleanQ, hasSecurityQuestion = true) }
    }

    fun verifySecurityAnswer(answer: String): Boolean {
        val salt = prefs.getString(KEY_SEC_ANSWER_SALT, null).orEmpty()
        val hash = prefs.getString(KEY_SEC_ANSWER_HASH, null).orEmpty()
        return PinHasher.verifyAnswer(answer, salt, hash)
    }

    fun clearSecurityQuestion() {
        prefs.edit()
            .remove(KEY_SEC_QUESTION)
            .remove(KEY_SEC_ANSWER_SALT)
            .remove(KEY_SEC_ANSWER_HASH)
            .apply()
        _settings.update { it.copy(securityQuestion = "", hasSecurityQuestion = false) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        val canEnable = enabled && (_settings.value.hasPinSet || _settings.value.biometricEnabled)
        prefs.edit().putBoolean(KEY_LOCK_ENABLED, canEnable).apply()
        _settings.update { it.copy(appLockEnabled = canEnable) }
    }

    fun clearPin() {
        val keepLocked = _settings.value.biometricEnabled && _settings.value.appLockEnabled
        prefs.edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .putBoolean(KEY_LOCK_ENABLED, keepLocked)
            .apply()
        _settings.update { it.copy(hasPinSet = false, appLockEnabled = keepLocked) }
    }

    fun clearAllLocks() {
        prefs.edit()
            .remove(KEY_PIN_SALT)
            .remove(KEY_PIN_HASH)
            .putBoolean(KEY_BIOMETRIC_ENABLED, false)
            .putBoolean(KEY_LOCK_ENABLED, false)
            .apply()
        _settings.update {
            it.copy(hasPinSet = false, biometricEnabled = false, appLockEnabled = false)
        }
    }

    fun setLockOnResume(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_ON_RESUME, enabled).apply()
        _settings.update { it.copy(lockOnResume = enabled) }
    }

    fun setDefaultAccountCurrency(code: String) {
        val clean = code.trim().uppercase().ifBlank { "USD" }
        prefs.edit().putString(KEY_DEFAULT_CURRENCY, clean).apply()
        _settings.update { it.copy(defaultAccountCurrency = clean) }
    }

    fun setDefaultLeverage(leverage: Int) {
        val safe = leverage.coerceIn(1, 1000)
        prefs.edit().putInt(KEY_DEFAULT_LEVERAGE, safe).apply()
        _settings.update { it.copy(defaultLeverage = safe) }
    }

    fun setDefaultRiskPercent(risk: String) {
        val clean = risk.trim().ifBlank { "1.0" }
        prefs.edit().putString(KEY_DEFAULT_RISK, clean).apply()
        _settings.update { it.copy(defaultRiskPercent = clean) }
    }

    companion object {
        private const val PREFS_NAME = "pipluxe_settings"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_LOCK_ENABLED = "lock_enabled"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_BIOMETRIC_ENABLED = "biometric_enabled"
        private const val KEY_SEC_QUESTION = "security_question"
        private const val KEY_SEC_ANSWER_SALT = "security_answer_salt"
        private const val KEY_SEC_ANSWER_HASH = "security_answer_hash"
        private const val KEY_LOCK_ON_RESUME = "lock_on_resume"
        private const val KEY_DEFAULT_CURRENCY = "default_currency"
        private const val KEY_DEFAULT_LEVERAGE = "default_leverage"
        private const val KEY_DEFAULT_RISK = "default_risk"
    }
}
