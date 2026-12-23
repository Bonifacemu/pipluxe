package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.IsDarkGlassTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class PinScreenMode {
    UNLOCK,
    SET_NEW_PIN
}

private enum class UnlockStage {
    KEYPAD,
    FORGOT_OPTIONS,
    SECURITY_QUESTION,
    RESET_NEW_PIN
}

@Composable
fun AppLockScreen(
    mode: PinScreenMode,
    hasPinSet: Boolean = true,
    biometricEnabled: Boolean = false,
    biometricAvailable: Boolean = false,
    securityQuestion: String = "",
    hasSecurityQuestion: Boolean = false,
    onVerifyPin: (String) -> Boolean = { false },
    onVerifySecurityAnswer: (String) -> Boolean = { false },
    onTriggerBiometric: (onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit = { _, _ -> },
    onUnlocked: () -> Unit = {},
    onPinCreated: (String) -> Unit = {},
    onCancel: (() -> Unit)? = null,
    onForgotPinSignOut: (() -> Unit)? = null
) {
    var stage by remember(mode) {
        mutableStateOf(
            when {
                mode == PinScreenMode.SET_NEW_PIN -> UnlockStage.RESET_NEW_PIN
                else -> UnlockStage.KEYPAD
            }
        )
    }

    val maxDigits = 4
    var entered by remember { mutableStateOf("") }
    var firstPin by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var securityAnswerInput by remember { mutableStateOf("") }
    var biometricAutoPrompted by remember { mutableStateOf(false) }

    // Back gesture exits PIN setup or returns from Forgot/Security Question to Keypad
    BackHandler(enabled = onCancel != null || stage != UnlockStage.KEYPAD) {
        when {
            stage == UnlockStage.FORGOT_OPTIONS || stage == UnlockStage.SECURITY_QUESTION -> {
                errorMessage = null
                stage = UnlockStage.KEYPAD
            }
            stage == UnlockStage.RESET_NEW_PIN && mode == PinScreenMode.UNLOCK -> {
                errorMessage = null
                firstPin = null
                entered = ""
                stage = UnlockStage.KEYPAD
            }
            onCancel != null -> onCancel()
        }
    }

    // Automatically trigger device biometrics / screen lock once on unlock screen if enabled
    LaunchedEffect(mode, biometricEnabled, biometricAvailable) {
        if (mode == PinScreenMode.UNLOCK && biometricEnabled && biometricAvailable && !biometricAutoPrompted) {
            biometricAutoPrompted = true
            onTriggerBiometric(
                { onUnlocked() },
                { msg -> errorMessage = msg }
            )
        }
    }

    val isSettingPin = stage == UnlockStage.RESET_NEW_PIN
    val title = when (stage) {
        UnlockStage.KEYPAD -> "PipLuxe Locked"
        UnlockStage.FORGOT_OPTIONS -> "Reset Your PIN"
        UnlockStage.SECURITY_QUESTION -> "Security Question"
        UnlockStage.RESET_NEW_PIN -> if (firstPin == null) "Set 4-Digit PIN" else "Confirm Your PIN"
    }
    val subtitle = when (stage) {
        UnlockStage.KEYPAD -> when {
            hasPinSet && biometricEnabled && biometricAvailable -> "Enter your PIN or use biometrics / screen lock."
            biometricEnabled && biometricAvailable -> "Verify with fingerprint, face, or device screen lock."
            else -> "Enter your PIN to access your workspace."
        }
        UnlockStage.FORGOT_OPTIONS -> "Choose a recovery method to create a new PIN."
        UnlockStage.SECURITY_QUESTION -> securityQuestion.ifBlank { "Answer your security question to reset PIN." }
        UnlockStage.RESET_NEW_PIN -> if (firstPin == null) {
            "This PIN stays securely hashed on this device."
        } else {
            "Re-enter the same 4 digits to confirm."
        }
    }

    val handleDigit: (String) -> Unit = { digit ->
        if (entered.length < maxDigits) {
            errorMessage = null
            val next = entered + digit
            entered = next
            if (next.length == maxDigits) {
                if (!isSettingPin) {
                    if (onVerifyPin(next)) {
                        entered = ""
                        onUnlocked()
                    } else {
                        errorMessage = "Incorrect PIN. Try again."
                        entered = ""
                    }
                } else {
                    val savedFirst = firstPin
                    if (savedFirst == null) {
                        firstPin = next
                        entered = ""
                    } else if (savedFirst == next) {
                        entered = ""
                        firstPin = null
                        onPinCreated(next)
                        if (mode == PinScreenMode.UNLOCK) {
                            onUnlocked()
                        }
                    } else {
                        errorMessage = "PINs didn't match. Start over."
                        firstPin = null
                        entered = ""
                    }
                }
            }
        }
    }

    LiquidGlassBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassPanel(
                modifier = Modifier
                    .widthIn(max = 390.dp)
                    .fillMaxWidth(),
                elevated = true,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 26.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(NeonElectricBlue.copy(alpha = 0.14f))
                            .border(1.dp, NeonElectricBlue.copy(alpha = 0.42f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (stage) {
                                UnlockStage.SECURITY_QUESTION -> Icons.AutoMirrored.Outlined.HelpOutline
                                UnlockStage.KEYPAD -> if (!hasPinSet && biometricEnabled) Icons.Outlined.Fingerprint else Icons.Outlined.Lock
                                else -> Icons.Outlined.Lock
                            },
                            contentDescription = "App security",
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    when (stage) {
                        UnlockStage.FORGOT_OPTIONS -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (hasSecurityQuestion) {
                                    NeonPrimaryButton(
                                        text = "Answer Security Question",
                                        leadingIcon = Icons.AutoMirrored.Outlined.HelpOutline,
                                        onClick = {
                                            errorMessage = null
                                            securityAnswerInput = ""
                                            stage = UnlockStage.SECURITY_QUESTION
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_use_question_button")
                                    )
                                }
                                if (biometricAvailable) {
                                    NeonPrimaryButton(
                                        text = "Verify with Device Lock",
                                        leadingIcon = Icons.Outlined.Fingerprint,
                                        accentStart = NeonEmerald,
                                        accentEnd = NeonElectricBlue,
                                        onClick = {
                                            errorMessage = null
                                            onTriggerBiometric(
                                                {
                                                    firstPin = null
                                                    entered = ""
                                                    stage = UnlockStage.RESET_NEW_PIN
                                                },
                                                { msg -> errorMessage = msg }
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("forgot_use_biometric_button")
                                    )
                                }
                                if (errorMessage != null) {
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonRose,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (onForgotPinSignOut != null) {
                                    TextButton(
                                        onClick = onForgotPinSignOut,
                                        modifier = Modifier
                                            .align(Alignment.CenterHorizontally)
                                            .testTag("pin_forgot_signout_button")
                                    ) {
                                        Text(
                                            text = "Sign out to clear & reset PIN",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonRose
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        errorMessage = null
                                        stage = UnlockStage.KEYPAD
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("Back to PIN", color = TextSecondary)
                                }
                            }
                        }

                        UnlockStage.SECURITY_QUESTION -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GlassTextField(
                                    value = securityAnswerInput,
                                    onValueChange = {
                                        securityAnswerInput = it
                                        errorMessage = null
                                    },
                                    label = "Your Answer",
                                    placeholder = "Case-insensitive",
                                    modifier = Modifier.testTag("security_answer_input")
                                )
                                if (errorMessage != null) {
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonRose,
                                        modifier = Modifier.testTag("security_answer_error")
                                    )
                                }
                                NeonPrimaryButton(
                                    text = "Verify & Reset PIN",
                                    enabled = securityAnswerInput.isNotBlank(),
                                    onClick = {
                                        if (onVerifySecurityAnswer(securityAnswerInput)) {
                                            errorMessage = null
                                            firstPin = null
                                            entered = ""
                                            stage = UnlockStage.RESET_NEW_PIN
                                        } else {
                                            errorMessage = "That answer didn't match. Please try again."
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("verify_security_answer_button")
                                )
                                TextButton(
                                    onClick = {
                                        errorMessage = null
                                        stage = UnlockStage.FORGOT_OPTIONS
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("Back", color = TextSecondary)
                                }
                            }
                        }

                        UnlockStage.KEYPAD, UnlockStage.RESET_NEW_PIN -> {
                            // If user turned on biometrics-only (no PIN set), show quick big unlock button
                            if (stage == UnlockStage.KEYPAD && !hasPinSet && biometricEnabled && biometricAvailable) {
                                if (errorMessage != null) {
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NeonRose,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                                NeonPrimaryButton(
                                    text = "Unlock with Biometrics",
                                    leadingIcon = Icons.Outlined.Fingerprint,
                                    onClick = {
                                        errorMessage = null
                                        onTriggerBiometric(
                                            { onUnlocked() },
                                            { msg -> errorMessage = msg }
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("pin_biometric_unlock_button")
                                )
                                if (onForgotPinSignOut != null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    TextButton(onClick = onForgotPinSignOut) {
                                        Text("Sign out instead", color = TextSecondary)
                                    }
                                }
                            } else {
                                // PIN indicator dots
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(maxDigits) { index ->
                                        val filled = index < entered.length
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        errorMessage != null -> NeonRose.copy(alpha = 0.45f)
                                                        filled -> NeonElectricBlue
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .border(
                                                    width = 1.5.dp,
                                                    color = when {
                                                        errorMessage != null -> NeonRose
                                                        filled -> NeonElectricBlue
                                                        else -> TextMuted.copy(alpha = 0.6f)
                                                    },
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Box(
                                    modifier = Modifier.height(22.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (errorMessage != null) {
                                        Text(
                                            text = errorMessage!!,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonRose,
                                            modifier = Modifier.testTag("pin_error_text")
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                val rows = listOf(
                                    listOf("1", "2", "3"),
                                    listOf("4", "5", "6"),
                                    listOf("7", "8", "9")
                                )
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    rows.forEach { row ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            row.forEach { digit ->
                                                PinKeyButton(
                                                    label = digit,
                                                    onClick = { handleDigit(digit) },
                                                    testTag = "pin_key_$digit"
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(66.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            when {
                                                stage == UnlockStage.KEYPAD && biometricEnabled && biometricAvailable -> {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(66.dp)
                                                            .clip(CircleShape)
                                                            .clickable(
                                                                role = Role.Button,
                                                                interactionSource = remember { MutableInteractionSource() },
                                                                indication = ripple(bounded = true, color = NeonElectricBlue.copy(alpha = 0.28f)),
                                                                onClick = {
                                                                    errorMessage = null
                                                                    onTriggerBiometric(
                                                                        { onUnlocked() },
                                                                        { msg -> errorMessage = msg }
                                                                    )
                                                                }
                                                            )
                                                            .testTag("pin_biometric_key"),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Fingerprint,
                                                            contentDescription = "Unlock with biometrics or device screen lock",
                                                            tint = NeonElectricBlue,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                }
                                                onCancel != null || (stage == UnlockStage.RESET_NEW_PIN && mode == PinScreenMode.UNLOCK) -> {
                                                    TextButton(
                                                        onClick = {
                                                            if (stage == UnlockStage.RESET_NEW_PIN && mode == PinScreenMode.UNLOCK) {
                                                                firstPin = null
                                                                entered = ""
                                                                errorMessage = null
                                                                stage = UnlockStage.KEYPAD
                                                            } else {
                                                                onCancel?.invoke()
                                                            }
                                                        },
                                                        modifier = Modifier.testTag("pin_cancel_button")
                                                    ) {
                                                        Text(
                                                            text = "Cancel",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = TextSecondary
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        PinKeyButton(
                                            label = "0",
                                            onClick = { handleDigit("0") },
                                            testTag = "pin_key_0"
                                        )

                                        Box(
                                            modifier = Modifier
                                                .size(66.dp)
                                                .clip(CircleShape)
                                                .clickable(
                                                    enabled = entered.isNotEmpty(),
                                                    role = Role.Button,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true, color = NeonElectricBlue.copy(alpha = 0.25f)),
                                                    onClick = {
                                                        if (entered.isNotEmpty()) {
                                                            entered = entered.dropLast(1)
                                                        }
                                                    }
                                                )
                                                .testTag("pin_backspace_button"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                                contentDescription = "Delete last digit",
                                                tint = if (entered.isNotEmpty()) TextPrimary else TextMuted,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                if (stage == UnlockStage.KEYPAD) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    TextButton(
                                        onClick = {
                                            errorMessage = null
                                            stage = UnlockStage.FORGOT_OPTIONS
                                        },
                                        modifier = Modifier.testTag("pin_forgot_button")
                                    ) {
                                        Text(
                                            text = "Forgot PIN? Reset it",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NeonElectricBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val isDark = IsDarkGlassTheme
    Box(
        modifier = Modifier
            .size(66.dp)
            .clip(CircleShape)
            .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.65f))
            .border(0.9.dp, GlassBorderSubtle, CircleShape)
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = NeonElectricBlue.copy(alpha = 0.28f)),
                onClick = onClick
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary
        )
    }
}
