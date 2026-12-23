package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.GlassPanel
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private const val PHONE_LOCAL = "0796389405"
private const val WHATSAPP_URL = "https://wa.me/254796389405"
private const val EMAIL_PRIMARY = "blacknightravana@gmail.com"
private const val EMAIL_SECONDARY = "bonfacemutisyanthenge@gmail.com"
private const val INSTAGRAM_HANDLE = "@_nitch.kid254"
private const val INSTAGRAM_URL = "https://www.instagram.com/_nitch.kid254/"

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val openIntent: (Intent, String) -> Unit = { intent, fallback ->
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, fallback, Toast.LENGTH_SHORT).show()
        }
    }

    val copyValue: (String, String) -> Unit = { label, value ->
        try {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText(label, value))
            Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to copy.", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("about_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "About PipLuxe",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }

            // Hero app identity card
            item(key = "hero") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    elevated = true,
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pipluxe_fg_1798026060279),
                            contentDescription = "PipLuxe Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, NeonElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "PipLuxe Trading Suite",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        NeonStatusPill(
                            label = "VERSION ${BuildConfig.VERSION_NAME}",
                            accentColor = NeonElectricBlue,
                            showDot = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Forex position sizing, live worldwide & East African exchange rates, markets & NSE Kenya watchlists, interactive charts, trader tools, cloud journal, and AI analysis.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Quick WhatsApp + Instagram CTA
            item(key = "quick_social") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonPrimaryButton(
                        text = "WhatsApp",
                        leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                        accentStart = NeonEmerald,
                        accentEnd = Color(0xFF1FA866),
                        onClick = {
                            openIntent(
                                Intent(Intent.ACTION_VIEW, Uri.parse(WHATSAPP_URL)),
                                "WhatsApp couldn't be opened."
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("about_whatsapp_button")
                    )
                    NeonPrimaryButton(
                        text = "Instagram",
                        leadingIcon = Icons.Outlined.CameraAlt,
                        accentStart = NeonElectricBlue,
                        accentEnd = NeonPurple,
                        onClick = {
                            openIntent(
                                Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL)),
                                "Instagram couldn't be opened."
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("about_instagram_button")
                    )
                }
            }

            // Direct Contact Information
            item(key = "contact") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Developer & Contact",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    ContactActionRow(
                        icon = Icons.Outlined.Phone,
                        accent = NeonEmerald,
                        label = "Phone / WhatsApp",
                        value = PHONE_LOCAL,
                        onPrimaryClick = {
                            openIntent(
                                Intent(Intent.ACTION_DIAL, Uri.parse("tel:$PHONE_LOCAL")),
                                "No dialer app available."
                            )
                        },
                        onCopy = { copyValue("phone number", PHONE_LOCAL) },
                        testTag = "about_phone_row"
                    )
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))

                    ContactActionRow(
                        icon = Icons.Outlined.Email,
                        accent = NeonElectricBlue,
                        label = "Primary Email",
                        value = EMAIL_PRIMARY,
                        onPrimaryClick = {
                            openIntent(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$EMAIL_PRIMARY")),
                                "No email app found."
                            )
                        },
                        onCopy = { copyValue("email", EMAIL_PRIMARY) },
                        testTag = "about_email_primary_row"
                    )
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))

                    ContactActionRow(
                        icon = Icons.Outlined.Email,
                        accent = NeonElectricBlue,
                        label = "Secondary Email",
                        value = EMAIL_SECONDARY,
                        onPrimaryClick = {
                            openIntent(
                                Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$EMAIL_SECONDARY")),
                                "No email app found."
                            )
                        },
                        onCopy = { copyValue("email", EMAIL_SECONDARY) },
                        testTag = "about_email_secondary_row"
                    )
                    HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))

                    ContactActionRow(
                        icon = Icons.Outlined.CameraAlt,
                        accent = NeonPurple,
                        label = "Instagram",
                        value = INSTAGRAM_HANDLE,
                        onPrimaryClick = {
                            openIntent(
                                Intent(Intent.ACTION_VIEW, Uri.parse(INSTAGRAM_URL)),
                                "Instagram couldn't be opened."
                            )
                        },
                        onCopy = { copyValue("Instagram handle", INSTAGRAM_HANDLE) },
                        testTag = "about_instagram_row"
                    )
                }
            }

            // Educational disclaimer
            item(key = "disclaimer") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = "Disclaimer",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "PipLuxe provides educational market calculations, analysis, and journaling tools only. Trading Forex, equities, and commodities carries risk; always verify levels with your regulated broker.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ContactActionRow(
    icon: ImageVector,
    accent: Color,
    label: String,
    value: String,
    onPrimaryClick: () -> Unit,
    onCopy: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPrimaryClick)
            .padding(vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TextPrimary
                )
            }
        }
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = Icons.Outlined.ContentCopy,
                contentDescription = "Copy $label",
                tint = TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = "Open $label",
            tint = accent,
            modifier = Modifier.size(16.dp)
        )
    }
}
