package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.settings.AppSettings
import com.example.data.settings.ThemeMode
import com.example.data.settings.defaultSecurityQuestions
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: AppSettings,
    userEmail: String?,
    biometricAvailable: Boolean,
    onBack: () -> Unit,
    onOpenAbout: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onRequestSetPin: () -> Unit,
    onRemovePin: () -> Unit,
    onSaveSecurityQuestion: (question: String, answer: String) -> Unit,
    onRemoveSecurityQuestion: () -> Unit,
    onToggleLockOnResume: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onDefaultCurrencyChange: (String) -> Unit,
    onDefaultLeverageChange: (Int) -> Unit,
    onDefaultRiskChange: (String) -> Unit,
    syncIsOnline: Boolean = true,
    syncHasPendingWrites: Boolean = false,
    syncCacheSizeKb: Int = 0,
    onSyncNow: () -> Unit = {},
    onClearOfflineCache: () -> Unit = {},
    isSignedIn: Boolean = true,
    onRequestSignIn: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val currencyPresets = listOf("USD", "KES", "EUR", "GBP", "UGX", "TZS", "ZAR")
    val leveragePresets = listOf(10, 30, 50, 100, 200, 500)
    val riskPresets = listOf("0.5", "1.0", "1.5", "2.0", "3.0")

    var showSecurityQuestionDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            // Appearance / True Black OLED Theme
            item(key = "appearance") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Appearance",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose True Black OLED Liquid Glass, Daylight Frosted Glass, or follow your device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            GlassPresetChip(
                                label = mode.label,
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // Security: App Lock, Biometrics/Device Lock & Recovery Question
            item(key = "security") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = if (settings.appLockEnabled) NeonEmerald else null
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = null,
                                tint = if (settings.appLockEnabled) NeonEmerald else NeonElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Security & Lock",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                        NeonStatusPill(
                            label = if (settings.appLockEnabled) "PROTECTED" else "OFF",
                            accentColor = if (settings.appLockEnabled) NeonEmerald else TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // PIN Lock Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Require App Lock",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Protect your journal, watchlists, and calculators.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = settings.appLockEnabled,
                            onCheckedChange = { checked ->
                                if (checked && !settings.hasPinSet && !settings.biometricEnabled) {
                                    onRequestSetPin()
                                } else {
                                    onToggleAppLock(checked)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonElectricBlue,
                                checkedTrackColor = NeonElectricBlue.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.testTag("settings_app_lock_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Onboard Biometrics & Device Screen Lock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Fingerprint,
                                contentDescription = null,
                                tint = if (biometricAvailable) NeonEmerald else TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Biometrics & Device Lock",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (biometricAvailable) {
                                        "Use fingerprint, face, or phone screen lock."
                                    } else {
                                        "Set up a screen lock or biometric in phone settings first."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Switch(
                            checked = settings.biometricEnabled && biometricAvailable,
                            enabled = biometricAvailable,
                            onCheckedChange = onToggleBiometric,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonEmerald,
                                checkedTrackColor = NeonEmerald.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.testTag("settings_biometric_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Security Question for PIN recovery
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showSecurityQuestionDialog = true }
                            .padding(vertical = 6.dp)
                            .testTag("settings_security_question_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = null,
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Security Question",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = if (settings.hasSecurityQuestion) {
                                        settings.securityQuestion
                                    } else {
                                        "Add a recovery question to reset a forgotten PIN."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        NeonStatusPill(
                            label = if (settings.hasSecurityQuestion) "SET" else "ADD",
                            accentColor = if (settings.hasSecurityQuestion) NeonEmerald else NeonElectricBlue,
                            showDot = false
                        )
                    }

                    if (settings.hasPinSet || settings.biometricEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lock when returning to app",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Re-locks automatically after minimizing PipLuxe.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = settings.lockOnResume,
                                onCheckedChange = onToggleLockOnResume,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NeonElectricBlue,
                                    checkedTrackColor = NeonElectricBlue.copy(alpha = 0.28f)
                                ),
                                modifier = Modifier.testTag("settings_lock_resume_switch")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    if (settings.hasPinSet) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassPresetChip(
                                label = "Change PIN",
                                selected = false,
                                onClick = onRequestSetPin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_change_pin_button")
                            )
                            GlassPresetChip(
                                label = "Remove PIN",
                                selected = false,
                                accentColor = NeonRose,
                                onClick = onRemovePin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_remove_pin_button")
                            )
                        }
                    } else {
                        NeonPrimaryButton(
                            text = "Set 4-Digit PIN",
                            leadingIcon = Icons.Outlined.Lock,
                            onClick = onRequestSetPin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_set_pin_button")
                        )
                    }

                    if (settings.appLockEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        NeonPrimaryButton(
                            text = "Lock App Now",
                            leadingIcon = Icons.Outlined.Lock,
                            accentStart = NeonEmerald,
                            accentEnd = NeonElectricBlue,
                            onClick = onLockNow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_lock_now_button")
                        )
                    }
                }
            }

            // Trading Defaults
            item(key = "defaults") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Trading Defaults",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Applies immediately to your Lot Size Calculator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Default Account Currency", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currencyPresets.forEach { code ->
                            GlassPresetChip(
                                label = code,
                                selected = settings.defaultAccountCurrency == code,
                                onClick = { onDefaultCurrencyChange(code) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Default Risk Per Trade (%)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        riskPresets.forEach { risk ->
                            GlassPresetChip(
                                label = "$risk%",
                                selected = settings.defaultRiskPercent == risk,
                                onClick = { onDefaultRiskChange(risk) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Default Leverage", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        leveragePresets.forEach { lev ->
                            GlassPresetChip(
                                label = "1:$lev",
                                selected = settings.defaultLeverage == lev,
                                onClick = { onDefaultLeverageChange(lev) }
                            )
                        }
                    }
                }
            }

            // About PipLuxe & Developer Contact
            item(key = "about") {
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenAbout)
                        .testTag("settings_about_card"),
                    accentGlow = NeonElectricBlue
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "About PipLuxe & Contact",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Developer details, WhatsApp, Instagram & email",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Outlined.ChevronRight,
                            contentDescription = "Open About screen",
                            tint = TextMuted
                        )
                    }
                }
            }

            // Account & Sync Info
            item(key = "account") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (syncIsOnline) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                contentDescription = null,
                                tint = if (syncIsOnline && !syncHasPendingWrites) NeonEmerald else NeonElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Account & Offline Sync",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                        NeonStatusPill(
                            label = when {
                                !syncIsOnline -> "OFFLINE"
                                !isSignedIn -> "GUEST"
                                syncHasPendingWrites -> "SYNCING"
                                else -> "SYNCED"
                            },
                            accentColor = when {
                                !isSignedIn && syncIsOnline -> NeonElectricBlue
                                syncIsOnline && !syncHasPendingWrites -> NeonEmerald
                                else -> NeonElectricBlue
                            },
                            showDot = false
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isSignedIn) (userEmail ?: "Signed in with Google") else "Guest Mode (No account needed)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (isSignedIn) {
                            "Journal, watchlists, lessons & cached FX/market quotes work offline and upload automatically when back online. Local cache: ${syncCacheSizeKb} KB."
                        } else {
                            "All tools, Learn Academy, watchlists & journal work right away on this device. Optional Google Sign-In backs up your data to the cloud. Local cache: ${syncCacheSizeKb} KB."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = onSyncNow,
                            modifier = Modifier.testTag("settings_sync_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Sync,
                                contentDescription = null,
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (isSignedIn) "Sync now" else "Refresh rates", color = NeonElectricBlue)
                        }
                        TextButton(
                            onClick = onClearOfflineCache,
                            modifier = Modifier.testTag("settings_clear_cache_button")
                        ) {
                            Text("Clear cache", color = TextSecondary)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    if (isSignedIn) {
                        TextButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("settings_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = null,
                                tint = NeonRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sign out of PipLuxe",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonRose
                            )
                        }
                    } else {
                        NeonPrimaryButton(
                            text = "Sign in with Google for Cloud Backup",
                            leadingIcon = Icons.AutoMirrored.Outlined.Login,
                            onClick = onRequestSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_sign_in_button")
                        )
                    }
                }
            }
        }
    }

    if (showSecurityQuestionDialog) {
        SecurityQuestionDialog(
            currentQuestion = settings.securityQuestion.ifBlank { defaultSecurityQuestions.first() },
            hasExisting = settings.hasSecurityQuestion,
            onDismiss = { showSecurityQuestionDialog = false },
            onSave = { q, a ->
                onSaveSecurityQuestion(q, a)
                showSecurityQuestionDialog = false
            },
            onRemove = {
                onRemoveSecurityQuestion()
                showSecurityQuestionDialog = false
            }
        )
    }
}

@Composable
private fun SecurityQuestionDialog(
    currentQuestion: String,
    hasExisting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    onRemove: () -> Unit
) {
    var question by remember { mutableStateOf(currentQuestion) }
    var answer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = GlassSurface,
        title = {
            Text(
                text = if (hasExisting) "Update Security Question" else "Set Security Question",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Used to reset your 4-digit PIN if you forget it. Answers are hashed on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    defaultSecurityQuestions.forEachIndexed { idx, preset ->
                        GlassPresetChip(
                            label = "Q${idx + 1}",
                            selected = question == preset,
                            onClick = { question = preset }
                        )
                    }
                }
                GlassTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = "Question",
                    singleLine = false,
                    maxLines = 2
                )
                GlassTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = "Answer",
                    placeholder = "Enter recovery answer",
                    modifier = Modifier.testTag("dialog_security_answer_input")
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = question.isNotBlank() && answer.trim().length >= 2,
                onClick = { onSave(question, answer) },
                modifier = Modifier.testTag("dialog_security_save_button")
            ) {
                Text("Save", color = NeonElectricBlue, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row {
                if (hasExisting) {
                    TextButton(onClick = onRemove) {
                        Text("Remove", color = NeonRose)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        }
    )
}
