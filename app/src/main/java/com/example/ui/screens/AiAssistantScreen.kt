package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ai.AiTradePlan
import com.example.ui.AiAssistantUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.IsDarkGlassTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonBlueDeep
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnNeonDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiAssistantScreen(
    state: AiAssistantUiState,
    onSendMessage: (String) -> Unit,
    onRequestTradePlan: (String?) -> Unit,
    onApproveTradePlan: (AiTradePlan) -> Unit,
    onDismissTradePlan: () -> Unit,
    onClearConversation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "Review my current lot risk",
            "What drives USD/KES?",
            "Safaricom & NSE overview",
            "Analyze my journal stats",
            "Explain 1:2 risk-to-reward"
        )
    }

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text?.length, state.pendingTradePlan) {
        val total = state.messages.size + (if (state.pendingTradePlan != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem((total - 1).coerceAtLeast(0))
        }
    }

    val copyText: (String, String) -> Unit = { label, text ->
        try {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cb?.setPrimaryClip(ClipData.newPlainText(label, text))
            Toast.makeText(context, "Copied to clipboard.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, "Unable to copy text.", Toast.LENGTH_SHORT).show()
        }
    }

    val shareText: (String) -> Unit = { text ->
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, "$text\n\n— PipLuxe AI Assistant")
            }
            context.startActivity(Intent.createChooser(send, "Share AI insight"))
        } catch (_: Exception) {
            Toast.makeText(context, "No app found to share.", Toast.LENGTH_SHORT).show()
        }
    }

    val submit: () -> Unit = {
        val text = draft.trim()
        if (text.isNotEmpty() && !state.isGenerating && !state.isDraftingPlan) {
            draft = ""
            onSendMessage(text)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Top assistant bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                NeonStatusPill(
                    label = when {
                        state.isDraftingPlan -> "DRAFTING TRADE PLAN..."
                        state.isGenerating -> "ANALYZING..."
                        else -> "AI MARKET ASSISTANT"
                    },
                    accentColor = if (state.isGenerating || state.isDraftingPlan) NeonElectricBlue else NeonEmerald
                )
                if (state.messages.isNotEmpty() || state.pendingTradePlan != null) {
                    IconButton(
                        onClick = onClearConversation,
                        enabled = !state.isGenerating && !state.isDraftingPlan,
                        modifier = Modifier.testTag("ai_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear conversation",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Messages or Welcome state
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.messages.isEmpty() && state.pendingTradePlan == null) {
                    item(key = "welcome") {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            elevated = true,
                            contentPadding = PaddingValues(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(NeonElectricBlue.copy(alpha = 0.14f))
                                        .border(1.dp, NeonElectricBlue.copy(alpha = 0.34f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = NeonElectricBlue,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Market & Risk Analyst",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Chart-aware · Drafts plans · Shares to external tools",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Ask about Forex lot sizing, USD/KES drivers, commodities, global or NSE Kenya stocks. Tap Draft Trade Plan to generate a structured setup you can review, copy, share, or approve to log into your journal.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(state.messages, key = { it.id }) { message ->
                        AiMessageBubble(
                            message = message,
                            onCopy = { copyText("PipLuxe AI Insight", message.text) },
                            onShare = { shareText(message.text) }
                        )
                    }
                }

                if (state.pendingTradePlan != null) {
                    item(key = "trade_plan_card") {
                        AiTradePlanCard(
                            plan = state.pendingTradePlan,
                            onCopy = { copyText("PipLuxe Trade Plan", state.pendingTradePlan.toShareableText()) },
                            onShare = { shareText(state.pendingTradePlan.toShareableText()) },
                            onApprove = { onApproveTradePlan(state.pendingTradePlan) },
                            onDismiss = onDismissTradePlan
                        )
                    }
                }

                if (state.isDraftingPlan) {
                    item(key = "drafting_indicator") {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            accentGlow = NeonElectricBlue,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = NeonElectricBlue,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Building structured risk-controlled trade plan draft...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                if (state.errorMessage != null) {
                    item(key = "error") {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            accentGlow = NeonRose,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonRose
                            )
                        }
                    }
                }
            }

            // Quick Prompt Glass Chips including Draft Trade Plan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassPresetChip(
                    label = "✦ Draft Trade Plan",
                    selected = false,
                    accentColor = NeonEmerald,
                    onClick = {
                        if (!state.isGenerating && !state.isDraftingPlan) {
                            onRequestTradePlan(draft.trim().ifBlank { null })
                        }
                    },
                    modifier = Modifier.testTag("ai_draft_plan_chip")
                )
                quickPrompts.forEach { prompt ->
                    GlassPresetChip(
                        label = prompt,
                        selected = false,
                        accentColor = NeonElectricBlue,
                        onClick = {
                            if (!state.isGenerating && !state.isDraftingPlan) onSendMessage(prompt)
                        }
                    )
                }
            }

            // Frosted Composer
            val isDark = IsDarkGlassTheme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text(
                            text = "Ask about FX, charts, KES, NSE...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    },
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submit() }),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.85f),
                        unfocusedContainerColor = if (isDark) ObsidianVoid.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.60f),
                        focusedBorderColor = NeonElectricBlue.copy(alpha = 0.65f),
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = NeonElectricBlue
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )

                val canSend = draft.isNotBlank() && !state.isGenerating && !state.isDraftingPlan
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) {
                                Brush.linearGradient(listOf(NeonElectricBlue, NeonBlueDeep))
                            } else {
                                Brush.linearGradient(
                                    listOf(GlassSurfaceElevated.copy(alpha = 0.5f), GlassSurfaceElevated.copy(alpha = 0.5f))
                                )
                            }
                        )
                        .border(1.dp, Color.White.copy(alpha = if (canSend) 0.45f else 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = submit,
                        enabled = canSend,
                        modifier = Modifier.testTag("ai_send_button")
                    ) {
                        if (state.isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = TextPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send question to AI assistant",
                                tint = if (canSend) OnNeonDark else TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Educational & human-approval disclaimer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Educational drafts only · You approve every action; no live auto-trades",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AiMessageBubble(
    message: AiChatMessage,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val isDark = IsDarkGlassTheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 20.dp,
            topEnd = 20.dp,
            bottomStart = if (message.isUser) 20.dp else 6.dp,
            bottomEnd = if (message.isUser) 6.dp else 20.dp
        )
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(bubbleShape)
                .background(
                    when {
                        message.isUser && isDark -> Brush.linearGradient(
                            listOf(NeonElectricBlue.copy(alpha = 0.24f), Color.White.copy(alpha = 0.14f))
                        )
                        message.isUser && !isDark -> Brush.linearGradient(
                            listOf(NeonElectricBlue.copy(alpha = 0.18f), Color.White.copy(alpha = 0.85f))
                        )
                        isDark -> Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.12f), ObsidianVoid.copy(alpha = 0.56f))
                        )
                        else -> Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.90f), GlassSurfaceElevated.copy(alpha = 0.78f))
                        )
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (message.isUser) {
                        NeonElectricBlue.copy(alpha = 0.36f)
                    } else {
                        GlassBorderSubtle
                    },
                    shape = bubbleShape
                )
                .padding(horizontal = 14.dp, vertical = 11.dp)
        ) {
            Column {
                if (!message.isUser) {
                    Text(
                        text = "PipLuxe AI",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = NeonElectricBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                if (message.isStreaming && message.text.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = NeonElectricBlue,
                            strokeWidth = 1.8.dp
                        )
                        Text(
                            text = "Thinking...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    if (!message.isUser && !message.isStreaming && message.text.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = onCopy,
                                modifier = Modifier.testTag("ai_copy_reply_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = "Copy AI reply",
                                    tint = TextMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            IconButton(
                                onClick = onShare,
                                modifier = Modifier.testTag("ai_share_reply_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = "Share AI reply to external tool",
                                    tint = TextMuted,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiTradePlanCard(
    plan: AiTradePlan,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onApprove: () -> Unit,
    onDismiss: () -> Unit
) {
    val dirAccent = if (plan.direction == "BUY") NeonEmerald else NeonRose
    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_trade_plan_card"),
        accentGlow = dirAccent,
        elevated = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = dirAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Trade Plan Draft",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeonStatusPill(label = "${plan.direction} ${plan.symbol}", accentColor = dirAccent)
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Dismiss trade plan draft",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PlanStat("Entry", plan.entryPrice, TextPrimary)
            PlanStat("Stop Loss", plan.stopLoss, NeonRose)
            PlanStat("Take Profit", plan.takeProfit, NeonEmerald)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PlanStat("Lots", plan.lotSize, NeonElectricBlue)
            PlanStat("R:R", plan.riskReward, NeonEmerald)
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = plan.rationale,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NeonPrimaryButton(
                text = "Approve & Log",
                accentStart = dirAccent,
                accentEnd = NeonElectricBlue,
                onClick = onApprove,
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_plan_approve_button")
            )
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("ai_plan_copy_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Copy trade plan",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.testTag("ai_plan_share_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share trade plan",
                    tint = NeonElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PlanStat(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = color
        )
    }
}
