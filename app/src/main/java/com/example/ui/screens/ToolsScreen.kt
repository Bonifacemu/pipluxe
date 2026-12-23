package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.TradeDirection
import com.example.domain.TechnicalIndicators
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private data class ExternalToolLink(
    val title: String,
    val subtitle: String,
    val url: String,
    val badge: String
)

private val curatedExternalTools = listOf(
    ExternalToolLink(
        title = "TradingView",
        subtitle = "Advanced web charts, Pine scripts & community ideas",
        url = "https://www.tradingview.com/chart/",
        badge = "CHARTS"
    ),
    ExternalToolLink(
        title = "Forex Factory Calendar",
        subtitle = "High-impact USD, EUR, GBP & central bank news",
        url = "https://www.forexfactory.com/calendar",
        badge = "NEWS"
    ),
    ExternalToolLink(
        title = "Investing.com Calendar",
        subtitle = "Global economic events & bond yield updates",
        url = "https://www.investing.com/economic-calendar/",
        badge = "MACRO"
    ),
    ExternalToolLink(
        title = "Myfxbook Analytics",
        subtitle = "Correlation matrices, volatility & calculators",
        url = "https://www.myfxbook.com/forex-market/correlation",
        badge = "DATA"
    ),
    ExternalToolLink(
        title = "Nairobi Securities Exchange",
        subtitle = "Official Kenyan equities market portal & disclosures",
        url = "https://www.nse.co.ke/",
        badge = "NSE KE"
    )
)

private val brokerPlatforms = listOf(
    ExternalToolLink(
        title = "MetaTrader 5 Mobile",
        subtitle = "Connect live/demo Forex brokers directly in MT5",
        url = "https://www.metatrader5.com/en/mobile-trading",
        badge = "MT5"
    ),
    ExternalToolLink(
        title = "cTrader Platform",
        subtitle = "ECN order execution & Level II pricing terminal",
        url = "https://ctrader.com/",
        badge = "ECN"
    ),
    ExternalToolLink(
        title = "MetaTrader 4 Mobile",
        subtitle = "Classic FX & CFD broker terminal worldwide",
        url = "https://www.metatrader4.com/en/trading-platform/mobile-trading",
        badge = "MT4"
    )
)

@Composable
fun ToolsScreen(
    defaultPair: String,
    defaultLots: String,
    completedLessonsCount: Int = 0,
    totalLessonsCount: Int = 7,
    onOpenLearn: () -> Unit,
    onOpenJournal: () -> Unit,
    onStageTicketToJournal: (pair: String, direction: TradeDirection, lots: String, notes: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessions = remember { TechnicalIndicators.currentMarketSessions() }

    // Non-custodial Trade Plan Ticket state
    var ticketSymbol by remember(defaultPair) { mutableStateOf(defaultPair) }
    var ticketDirection by remember { mutableStateOf(TradeDirection.BUY) }
    var ticketEntry by remember { mutableStateOf("") }
    var ticketSl by remember { mutableStateOf("") }
    var ticketTp by remember { mutableStateOf("") }
    var ticketLots by remember(defaultLots) { mutableStateOf(defaultLots) }

    // Pivot calculator state
    var useFibPivots by remember { mutableStateOf(false) }
    var pivotHigh by remember { mutableStateOf("1.1050") }
    var pivotLow by remember { mutableStateOf("1.0920") }
    var pivotClose by remember { mutableStateOf("1.0990") }

    // Drawdown recovery state
    var drawdownInput by remember { mutableStateOf("20") }

    val openUrl: (String) -> Unit = { url ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No browser app found to open link.", Toast.LENGTH_SHORT).show()
        }
    }

    val openCount = sessions.count { it.isOpen }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Featured Learn to Trade Academy card (Offline + AI Tutor)
            item(key = "learn_shortcut") {
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenLearn)
                        .testTag("tools_open_learn_card"),
                    accentGlow = NeonEmerald,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.School,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Learn to Trade Academy",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Beginner guides, quizzes & AI tutor · $completedLessonsCount/$totalLessonsCount done · Works offline",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        NeonStatusPill(
                            label = "LEARN",
                            accentColor = NeonEmerald,
                            showDot = false
                        )
                    }
                }
            }

            // Quick Journal shortcut card
            item(key = "journal_shortcut") {
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenJournal)
                        .testTag("tools_open_journal_card"),
                    accentGlow = NeonElectricBlue,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Trading Journal",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Log trades, screenshots, win rate & equity curve",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = "Open Journal",
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Live Market Session Clock (EAT)
            item(key = "sessions") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Market Sessions (EAT)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                        NeonStatusPill(
                            label = if (openCount > 0) "$openCount OPEN" else "WEEKEND",
                            accentColor = if (openCount > 0) NeonEmerald else TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    sessions.forEachIndexed { idx, s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${s.name} · ${s.city}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = TextPrimary
                                )
                                Text(
                                    text = s.hoursLabelEat,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextSecondary
                                )
                            }
                            NeonStatusPill(
                                label = if (s.isOpen) "OPEN" else "CLOSED",
                                accentColor = if (s.isOpen) NeonEmerald else TextMuted
                            )
                        }
                        if (idx < sessions.lastIndex) {
                            HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))
                        }
                    }
                }
            }

            // Non-Custodial Trade Plan Ticket
            item(key = "ticket") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = NeonEmerald
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = NeonEmerald,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Trade Plan Ticket",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Plan and verify your order before entering it in your broker terminal (MT4/MT5/cTrader/NSE).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPresetChip(
                            label = "BUY",
                            selected = ticketDirection == TradeDirection.BUY,
                            accentColor = NeonEmerald,
                            onClick = { ticketDirection = TradeDirection.BUY },
                            modifier = Modifier.weight(1f)
                        )
                        GlassPresetChip(
                            label = "SELL",
                            selected = ticketDirection == TradeDirection.SELL,
                            accentColor = NeonRose,
                            onClick = { ticketDirection = TradeDirection.SELL },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassTextField(
                            value = ticketSymbol,
                            onValueChange = { ticketSymbol = it.uppercase().take(18) },
                            label = "Symbol",
                            modifier = Modifier.weight(1.2f)
                        )
                        GlassTextField(
                            value = ticketLots,
                            onValueChange = { ticketLots = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                            label = "Lots",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTextField(
                            value = ticketEntry,
                            onValueChange = { ticketEntry = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                            label = "Entry",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GlassTextField(
                            value = ticketSl,
                            onValueChange = { ticketSl = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                            label = "Stop Loss",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GlassTextField(
                            value = ticketTp,
                            onValueChange = { ticketTp = it.filter { c -> c.isDigit() || c == '.' }.take(12) },
                            label = "Take Profit",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val e = ticketEntry.toDoubleOrNull()
                    val sl = ticketSl.toDoubleOrNull()
                    val tp = ticketTp.toDoubleOrNull()
                    val rr = if (e != null && sl != null && tp != null) {
                        val riskDist = kotlin.math.abs(e - sl)
                        val rewardDist = kotlin.math.abs(tp - e)
                        if (riskDist > 0.0) rewardDist / riskDist else null
                    } else null

                    if (rr != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        NeonStatusPill(
                            label = "Planned R:R  1:${String.format(Locale.US, "%.2f", rr)}",
                            accentColor = if (rr >= 1.5) NeonEmerald else NeonAmber
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val planText = buildString {
                        appendLine("PipLuxe Trade Plan")
                        appendLine("${ticketDirection.name} $ticketSymbol · Lots: $ticketLots")
                        if (ticketEntry.isNotBlank()) appendLine("Entry: $ticketEntry")
                        if (ticketSl.isNotBlank()) appendLine("SL: $ticketSl")
                        if (ticketTp.isNotBlank()) appendLine("TP: $ticketTp")
                        rr?.let { appendLine("Risk/Reward: 1:${String.format(Locale.US, "%.2f", it)}") }
                    }.trim()

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonPrimaryButton(
                            text = "Log to Journal",
                            onClick = {
                                onStageTicketToJournal(
                                    ticketSymbol.ifBlank { "EUR/USD" },
                                    ticketDirection,
                                    ticketLots.ifBlank { "0.10" },
                                    planText
                                )
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("ticket_log_journal_button")
                        )
                        GlassPresetChip(
                            label = "Share",
                            selected = false,
                            accentColor = NeonElectricBlue,
                            onClick = {
                                try {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, planText)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share trade plan"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Unable to share trade plan.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .height(52.dp)
                                .weight(0.6f)
                                .testTag("ticket_share_button")
                        )
                    }
                }
            }

            // Pivot Point Calculator
            item(key = "pivots") {
                val h = pivotHigh.toDoubleOrNull()
                val l = pivotLow.toDoubleOrNull()
                val c = pivotClose.toDoubleOrNull()
                val levels = if (h != null && l != null && c != null && h >= l) {
                    if (useFibPivots) TechnicalIndicators.computeFibonacciPivots(h, l, c)
                    else TechnicalIndicators.computeClassicPivots(h, l, c)
                } else null

                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pivot Points",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassPresetChip(
                                label = "Classic",
                                selected = !useFibPivots,
                                accentColor = NeonAmber,
                                onClick = { useFibPivots = false }
                            )
                            GlassPresetChip(
                                label = "Fib",
                                selected = useFibPivots,
                                accentColor = NeonAmber,
                                onClick = { useFibPivots = true }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassTextField(
                            value = pivotHigh,
                            onValueChange = { pivotHigh = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                            label = "High",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GlassTextField(
                            value = pivotLow,
                            onValueChange = { pivotLow = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                            label = "Low",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GlassTextField(
                            value = pivotClose,
                            onValueChange = { pivotClose = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                            label = "Close",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (levels != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val fmt = { v: Double -> String.format(Locale.US, "%.4f", v) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LevelPill("R3", fmt(levels.r3), NeonRose)
                            LevelPill("R2", fmt(levels.r2), NeonRose)
                            LevelPill("R1", fmt(levels.r1), NeonRose)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            NeonStatusPill(label = "PP  ${fmt(levels.pivot)}", accentColor = NeonAmber, showDot = false)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LevelPill("S1", fmt(levels.s1), NeonEmerald)
                            LevelPill("S2", fmt(levels.s2), NeonEmerald)
                            LevelPill("S3", fmt(levels.s3), NeonEmerald)
                        }
                    }
                }
            }

            // Drawdown Recovery Calculator
            item(key = "drawdown") {
                val dd = drawdownInput.toDoubleOrNull()
                val rec = dd?.let { TechnicalIndicators.computeRecoveryPercent(it) }
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = NeonRose,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Drawdown Recovery",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassTextField(
                            value = drawdownInput,
                            onValueChange = { drawdownInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                            label = "Account Loss (%)",
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Gain Needed",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = rec?.let { "+${String.format(Locale.US, "%.1f", it)}%" } ?: "—",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = NeonAmber
                            )
                        }
                    }
                }
            }

            // Broker & Execution Terminal Directory (Honest non-custodial hub)
            item(key = "brokers") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Hub,
                            contentDescription = null,
                            tint = NeonPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Broker Terminals Hub",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier
                                .size(14.dp)
                                .padding(top = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "For your security, PipLuxe never asks for broker passwords or executes real-money trades automatically. Use your verified terminal below to execute approved plans.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    brokerPlatforms.forEachIndexed { idx, link ->
                        ExternalLinkRow(link = link, onClick = { openUrl(link.url) })
                        if (idx < brokerPlatforms.lastIndex) {
                            HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))
                        }
                    }
                }
            }

            // Curated Third-Party Trader Tools
            item(key = "external_tools") {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = null,
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Essential Trader Tools",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    curatedExternalTools.forEachIndexed { idx, link ->
                        ExternalLinkRow(link = link, onClick = { openUrl(link.url) })
                        if (idx < curatedExternalTools.lastIndex) {
                            HorizontalDivider(color = GlassBorderSubtle.copy(alpha = 0.45f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LevelPill(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = color
        )
    }
}

@Composable
private fun ExternalLinkRow(
    link: ExternalToolLink,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = TextPrimary
                )
                NeonStatusPill(label = link.badge, accentColor = NeonElectricBlue, showDot = false)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = link.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
            contentDescription = "Open ${link.title}",
            tint = TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
