package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.IsDarkGlassTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.NeonBlueDeep
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnNeonDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-bleed adaptive Liquid Glass backdrop supporting both serene Smoked Dark Glass
 * and airy Daylight Frosted Glass.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = IsDarkGlassTheme
    val shimmer = rememberInfiniteTransition(label = "glass_caustic")
    val drift by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caustic_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_liquid_glass_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (isDark) 0.16f else 0.72f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF000000).copy(alpha = 0.88f),
                                Color(0xFF000000).copy(alpha = 0.78f),
                                Color(0xFF000000).copy(alpha = 0.96f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF6F9FC).copy(alpha = 0.70f),
                                Color(0xFFE7EFF7).copy(alpha = 0.48f),
                                Color(0xFFF4F8FC).copy(alpha = 0.78f)
                            )
                        )
                    }
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonElectricBlue.copy(alpha = (if (isDark) 0.11f else 0.18f) + 0.02f * drift),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.18f + 0.08f * drift), h * 0.10f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * (0.18f + 0.08f * drift), h * 0.10f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        com.example.ui.theme.NeonPurple.copy(alpha = (if (isDark) 0.09f else 0.12f) + 0.02f * (1f - drift)),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * (0.42f + 0.05f * drift)),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.85f, h * (0.42f + 0.05f * drift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        com.example.ui.theme.NeonEmerald.copy(alpha = (if (isDark) 0.06f else 0.10f)),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.25f, h * (0.86f - 0.04f * drift)),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.25f, h * (0.86f - 0.04f * drift))
            )
        }
        content()
    }
}

/**
 * Adaptive frosted liquid-glass surface with layered optical sheen and crisp specular rim.
 */
@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentGlow: Color? = null,
    elevated: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = IsDarkGlassTheme
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceGradient = Brush.linearGradient(
        colors = if (isDark) {
            if (elevated) {
                listOf(
                    Color.White.copy(alpha = 0.14f),
                    GlassSurfaceElevated.copy(alpha = 0.72f),
                    Color(0xFF0A0B0E).copy(alpha = 0.78f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.09f),
                    GlassSurface.copy(alpha = 0.66f),
                    Color(0xFF060709).copy(alpha = 0.72f)
                )
            }
        } else {
            if (elevated) {
                listOf(
                    Color.White.copy(alpha = 0.90f),
                    GlassSurfaceElevated.copy(alpha = 0.80f),
                    GlassSurface.copy(alpha = 0.72f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.80f),
                    GlassSurfaceElevated.copy(alpha = 0.64f),
                    Color(0xFFEDF3F9).copy(alpha = 0.58f)
                )
            }
        }
    )

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = if (isDark) 0.42f else 0.98f),
            (accentGlow ?: GlassBorderLight).copy(alpha = if (accentGlow != null) 0.36f else 0.22f),
            GlassBorderSubtle.copy(alpha = if (isDark) 0.12f else 0.18f),
            Color.White.copy(alpha = if (isDark) 0.22f else 0.65f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(brush = surfaceGradient)
            .border(width = 0.9.dp, brush = borderBrush, shape = shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(horizontal = 20.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.55f else 0.95f),
                            Color.White.copy(alpha = if (isDark) 0.20f else 0.50f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun rememberNeonPulse(): Float {
    val transition = rememberInfiniteTransition(label = "glass_sheen")
    val pulse by transition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glass_sheen_value"
    )
    return pulse
}

@Composable
fun NeonOutputPanel(
    accentColor: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = IsDarkGlassTheme
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(
                            Color.White.copy(alpha = 0.18f),
                            accentColor.copy(alpha = 0.12f),
                            GlassSurfaceElevated.copy(alpha = 0.62f),
                            ObsidianVoid.copy(alpha = 0.56f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.92f),
                            accentColor.copy(alpha = 0.08f),
                            GlassSurfaceElevated.copy(alpha = 0.78f),
                            Color(0xFFE9F1F8).copy(alpha = 0.72f)
                        )
                    }
                )
            )
            .border(
                width = 1.1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isDark) 0.48f else 0.96f),
                        accentColor.copy(alpha = 0.34f),
                        GlassBorderSubtle.copy(alpha = if (isDark) 0.14f else 0.22f),
                        GlassBorderPurple.copy(alpha = 0.30f)
                    )
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .padding(horizontal = 24.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (isDark) 0.62f else 1f),
                            accentColor.copy(alpha = 0.30f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun NeonPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    accentStart: Color = NeonElectricBlue,
    accentEnd: Color = NeonBlueDeep
) {
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = if (enabled) {
        Brush.linearGradient(
            colors = listOf(
                accentStart.copy(alpha = 0.94f),
                accentEnd.copy(alpha = 0.96f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                GlassSurfaceElevated.copy(alpha = 0.48f),
                GlassSurface.copy(alpha = 0.48f)
            )
        )
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(bgBrush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (enabled) {
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.16f))
                    } else {
                        listOf(GlassBorderSubtle, GlassBorderSubtle)
                    }
                ),
                shape = shape
            )
            .clickable(
                enabled = enabled && !isLoading,
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White.copy(alpha = 0.32f)),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = OnNeonDark,
                strokeWidth = 2.2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 18.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (enabled) OnNeonDark else TextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (enabled) OnNeonDark else TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    prefixText: String? = null,
    suffixText: String? = null,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    isNumeric: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    supportingText: String? = null,
    shape: Shape = RoundedCornerShape(16.dp)
) {
    val isDark = IsDarkGlassTheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall
            )
        },
        placeholder = placeholder?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }
        },
        prefix = prefixText?.let {
            {
                Text(
                    text = it,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = MaterialTheme.typography.bodyLarge.fontSize
                    ),
                    color = NeonElectricBlue
                )
            }
        },
        suffix = suffixText?.let {
            {
                Text(
                    text = it,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize
                    ),
                    color = TextSecondary
                )
            }
        },
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        textStyle = if (isNumeric) {
            TextStyle(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = MaterialTheme.typography.titleMedium.fontSize,
                fontFeatureSettings = "tnum",
                color = TextPrimary
            )
        } else {
            MaterialTheme.typography.bodyLarge.copy(color = TextPrimary)
        },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        isError = isError,
        supportingText = supportingText?.let {
            { Text(text = it, style = MaterialTheme.typography.bodySmall) }
        },
        keyboardOptions = keyboardOptions,
        shape = shape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (isDark) Color.White.copy(alpha = 0.11f) else Color.White.copy(alpha = 0.85f),
            unfocusedContainerColor = if (isDark) ObsidianVoid.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.56f),
            focusedBorderColor = NeonElectricBlue.copy(alpha = 0.72f),
            unfocusedBorderColor = GlassBorderSubtle.copy(alpha = if (isDark) 0.28f else 0.35f),
            focusedLabelColor = TextPrimary,
            unfocusedLabelColor = TextSecondary,
            focusedLeadingIconColor = NeonElectricBlue,
            unfocusedLeadingIconColor = TextMuted,
            cursorColor = NeonElectricBlue,
            errorBorderColor = MaterialTheme.colorScheme.error,
            errorLabelColor = MaterialTheme.colorScheme.error
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun NeonStatusPill(
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = true
) {
    val isDark = IsDarkGlassTheme
    val shape = CircleShape
    Row(
        modifier = modifier
            .clip(shape)
            .background(if (isDark) Color.White.copy(alpha = 0.08f) else accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.36f), shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1
        )
    }
}

@Composable
fun GlassPresetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = NeonElectricBlue
) {
    val isDark = IsDarkGlassTheme
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                when {
                    selected && isDark -> Color.White.copy(alpha = 0.18f)
                    selected && !isDark -> accentColor.copy(alpha = 0.16f)
                    isDark -> ObsidianVoid.copy(alpha = 0.30f)
                    else -> Color.White.copy(alpha = 0.56f)
                }
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor.copy(alpha = 0.65f) else GlassBorderSubtle,
                shape = shape
            )
            .clickable(
                role = Role.Button,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = accentColor.copy(alpha = 0.22f)),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) TextPrimary else TextSecondary,
            maxLines = 1
        )
    }
}
