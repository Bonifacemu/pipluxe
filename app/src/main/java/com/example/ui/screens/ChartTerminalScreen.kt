package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CandlestickChart
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.BollingerBandsResult
import com.example.domain.ChartTimeframe
import com.example.domain.MarketCatalog
import com.example.domain.MarketCategory
import com.example.domain.MarketInstrument
import com.example.domain.OhlcCandle
import com.example.domain.TechnicalIndicators
import com.example.ui.ChartTerminalUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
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

private enum class ChartStyleMode { CANDLES, LINE }

@Composable
fun ChartTerminalScreen(
    state: ChartTerminalUiState,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onRefresh: () -> Unit,
    onToggleFavorite: (MarketInstrument) -> Unit,
    onAnalyzeWithAi: (MarketInstrument, ChartTimeframe, List<OhlcCandle>) -> Unit,
    onDraftTradePlan: (MarketInstrument, ChartTimeframe, List<OhlcCandle>) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val instrument = state.instrument
    var styleMode by remember { mutableStateOf(ChartStyleMode.CANDLES) }
    var showSma20 by remember { mutableStateOf(true) }
    var showEma50 by remember { mutableStateOf(false) }
    var showBollinger by remember { mutableStateOf(false) }
    var showRsi by remember { mutableStateOf(true) }
    var selectedIndex by remember(state.candles) { mutableStateOf<Int?>(null) }

    val candles = state.candles
    val closes = remember(candles) { candles.map { it.close } }
    val sma20 = remember(closes) { TechnicalIndicators.computeSma(closes, 20) }
    val ema50 = remember(closes) { TechnicalIndicators.computeEma(closes, 50) }
    val bollinger = remember(closes) { TechnicalIndicators.computeBollingerBands(closes, 20, 2.0) }
    val rsi14 = remember(closes) { TechnicalIndicators.computeRsi(closes, 14) }

    val lastCandle = candles.lastOrNull()
    val firstCandle = candles.firstOrNull()
    val inspected = selectedIndex?.let { candles.getOrNull(it) } ?: lastCandle
    val periodChangePct = if (firstCandle != null && lastCandle != null && firstCandle.close > 0.0) {
        ((lastCandle.close - firstCandle.close) / firstCandle.close) * 100.0
    } else null
    val isBullishPeriod = (periodChangePct ?: 0.0) >= 0.0
    val periodAccent = if (isBullishPeriod) NeonEmerald else NeonRose

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (instrument == null) {
                item {
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Select any symbol from Markets to open its interactive chart.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                return@LazyColumn
            }

            // Header bar
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chart_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back to Markets",
                                tint = TextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = instrument.displayCode,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${instrument.name} · ${instrument.symbol}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleFavorite(instrument) },
                            modifier = Modifier.testTag("chart_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                                contentDescription = if (isFavorite) "Remove from watchlist" else "Add to watchlist",
                                tint = if (isFavorite) NeonAmber else TextSecondary
                            )
                        }
                        IconButton(
                            onClick = onRefresh,
                            enabled = !state.isLoading,
                            modifier = Modifier.testTag("chart_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh chart",
                                tint = NeonElectricBlue
                            )
                        }
                        IconButton(
                            onClick = {
                                val summary = TechnicalIndicators.buildMarketSummaryForAi(
                                    instrument = instrument,
                                    timeframe = state.timeframe,
                                    candles = candles
                                )
                                try {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "${instrument.displayCode} Chart Insight")
                                        putExtra(Intent.EXTRA_TEXT, "$summary\n\nShared from PipLuxe")
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share chart insight"))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Unable to open share sheet.", Toast.LENGTH_SHORT).show()
                                }
                            },
                            enabled = candles.isNotEmpty(),
                            modifier = Modifier.testTag("chart_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Share chart summary",
                                tint = TextSecondary
                            )
                        }
                    }
                }
            }

            // Live Price & OHLC readout
            item(key = "price_strip") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = periodAccent,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = inspected?.let {
                                    MarketCatalog.formatQuotePrice(it.close, instrument.decimals, instrument.currencyCode)
                                } ?: "—",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = if (selectedIndex != null && inspected != null) {
                                    "Bar: ${state.timeframe.formatTime(inspected.epochSec)}"
                                } else {
                                    "${state.timeframe.label} Range · ${candles.size} bars"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        periodChangePct?.let { pct ->
                            NeonStatusPill(
                                label = String.format(Locale.US, "%+.2f%%", pct),
                                accentColor = periodAccent
                            )
                        }
                    }

                    if (inspected != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val fmt = { v: Double -> String.format(Locale.US, "%.${instrument.decimals}f", v) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OhlcReadout("O", fmt(inspected.open), TextPrimary)
                            OhlcReadout("H", fmt(inspected.high), NeonEmerald)
                            OhlcReadout("L", fmt(inspected.low), NeonRose)
                            OhlcReadout("C", fmt(inspected.close), TextPrimary)
                        }
                    }
                }
            }

            // Timeframe & chart type controls
            item(key = "timeframes") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartTimeframe.entries.forEach { tf ->
                        GlassPresetChip(
                            label = tf.label,
                            selected = state.timeframe == tf,
                            onClick = { onSelectTimeframe(tf) },
                            modifier = Modifier.testTag("chart_tf_${tf.name.lowercase()}")
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            styleMode = if (styleMode == ChartStyleMode.CANDLES) ChartStyleMode.LINE else ChartStyleMode.CANDLES
                        },
                        modifier = Modifier.testTag("chart_style_toggle")
                    ) {
                        Icon(
                            imageVector = if (styleMode == ChartStyleMode.CANDLES) Icons.AutoMirrored.Outlined.ShowChart else Icons.Outlined.CandlestickChart,
                            contentDescription = "Switch candle or line chart",
                            tint = NeonElectricBlue
                        )
                    }
                }
            }

            // Interactive Chart Canvas
            item(key = "canvas") {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    elevated = true,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    when {
                        state.isLoading && candles.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = NeonElectricBlue, strokeWidth = 2.4.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Loading ${instrument.displayCode} candles...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        candles.isEmpty() -> {
                            val isKenya = instrument.category == MarketCategory.KENYA_STOCK
                            val tvSymbol = if (isKenya) "NSEKE:${instrument.displayCode}" else instrument.symbol.replace("=X", "")
                            val openExternal: (String) -> Unit = { url ->
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Unable to open browser.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CandlestickChart,
                                    contentDescription = null,
                                    tint = NeonElectricBlue,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "External Live Chart Available",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = state.errorMessage
                                        ?: "Public OHLC candles aren't streamed by Yahoo Finance for ${instrument.symbol} right now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NeonPrimaryButton(
                                        text = if (isKenya) "Mystocks NSE" else "TradingView",
                                        onClick = {
                                            val url = if (isKenya) {
                                                "https://live.mystocks.co.ke/stock=${instrument.displayCode}"
                                            } else {
                                                "https://www.tradingview.com/chart/?symbol=$tvSymbol"
                                            }
                                            openExternal(url)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("chart_open_external_button")
                                    )
                                    GlassPresetChip(
                                        label = "Retry",
                                        selected = false,
                                        accentColor = NeonElectricBlue,
                                        onClick = onRefresh,
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("chart_retry_button")
                                    )
                                }
                                if (isKenya) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        GlassPresetChip(
                                            label = "NSE Kenya",
                                            selected = false,
                                            accentColor = NeonEmerald,
                                            onClick = { openExternal("https://www.nse.co.ke/") }
                                        )
                                        GlassPresetChip(
                                            label = "TradingView",
                                            selected = false,
                                            accentColor = NeonPurple,
                                            onClick = { openExternal("https://www.tradingview.com/chart/?symbol=$tvSymbol") }
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            val minPriceAxis = remember(candles, bollinger, showBollinger) {
                                var minP = candles.minOf { it.low }
                                if (showBollinger) bollinger.lower.filterNotNull().minOrNull()?.let { if (it < minP) minP = it }
                                minP
                            }
                            val maxPriceAxis = remember(candles, bollinger, showBollinger) {
                                var maxP = candles.maxOf { it.high }
                                if (showBollinger) bollinger.upper.filterNotNull().maxOrNull()?.let { if (it > maxP) maxP = it }
                                maxP
                            }
                            val fmtAxis = { v: Double -> String.format(Locale.US, "%.${instrument.decimals}f", v) }
                            val midPriceAxis = (minPriceAxis + maxPriceAxis) / 2.0

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InteractiveTradingChartCanvas(
                                    candles = candles,
                                    styleMode = styleMode,
                                    sma20 = if (showSma20) sma20 else null,
                                    ema50 = if (showEma50) ema50 else null,
                                    bollinger = if (showBollinger) bollinger else null,
                                    selectedIndex = selectedIndex,
                                    onSelectIndex = { selectedIndex = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(260.dp)
                                        .testTag("chart_canvas")
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(
                                    modifier = Modifier.height(260.dp).padding(bottom = 52.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = fmtAxis(maxPriceAxis),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextMuted
                                    )
                                    Text(
                                        text = fmtAxis(midPriceAxis),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextMuted
                                    )
                                    Text(
                                        text = fmtAxis(minPriceAxis),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 52.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = state.timeframe.formatTime(candles.first().epochSec),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextMuted
                                )
                                if (candles.size >= 3) {
                                    Text(
                                        text = state.timeframe.formatTime(candles[candles.size / 2].epochSec),
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = state.timeframe.formatTime(candles.last().epochSec),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (selectedIndex != null) "Inspecting selected bar" else "Drag or tap chart to inspect OHLC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (selectedIndex != null) {
                                    GlassPresetChip(
                                        label = "Live",
                                        selected = true,
                                        accentColor = NeonElectricBlue,
                                        onClick = { selectedIndex = null },
                                        modifier = Modifier.testTag("chart_reset_live_chip")
                                    )
                                }
                            }
                        }
                    }

                    // Indicator toggle strip
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPresetChip(
                            label = "SMA 20",
                            selected = showSma20,
                            accentColor = NeonAmber,
                            onClick = { showSma20 = !showSma20 }
                        )
                        GlassPresetChip(
                            label = "EMA 50",
                            selected = showEma50,
                            accentColor = NeonElectricBlue,
                            onClick = { showEma50 = !showEma50 }
                        )
                        GlassPresetChip(
                            label = "Bollinger",
                            selected = showBollinger,
                            accentColor = NeonPurple,
                            onClick = { showBollinger = !showBollinger }
                        )
                        GlassPresetChip(
                            label = "RSI 14",
                            selected = showRsi,
                            accentColor = NeonEmerald,
                            onClick = { showRsi = !showRsi }
                        )
                    }
                }
            }

            // Optional RSI(14) sub-pane
            if (showRsi && candles.size > 15) {
                item(key = "rsi_pane") {
                    val latestRsi = rsi14.lastOrNull()
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RSI (14)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            val rsiColor = when {
                                latestRsi == null -> TextMuted
                                latestRsi >= 70.0 -> NeonRose
                                latestRsi <= 30.0 -> NeonEmerald
                                else -> NeonElectricBlue
                            }
                            Text(
                                text = latestRsi?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = rsiColor
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        RsiSubChart(
                            values = rsi14,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                        )
                    }
                }
            }

            // Key indicator metrics card
            if (candles.isNotEmpty()) {
                item(key = "stats") {
                    val high = candles.maxOf { it.high }
                    val low = candles.minOf { it.low }
                    val lastSma = sma20.lastOrNull()
                    val lastEma = ema50.lastOrNull()
                    val fmt = { v: Double -> String.format(Locale.US, "%.${instrument.decimals}f", v) }
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Key Market Stats",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatBlock("Period High", fmt(high), NeonEmerald)
                            StatBlock("Period Low", fmt(low), NeonRose)
                            StatBlock("SMA 20", lastSma?.let(fmt) ?: "—", NeonAmber)
                            StatBlock("EMA 50", lastEma?.let(fmt) ?: "—", NeonElectricBlue)
                        }
                    }
                }
            }

            // Action Buttons: Analyze with AI + Draft Trade Plan
            item(key = "actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NeonPrimaryButton(
                        text = "AI Analysis",
                        leadingIcon = Icons.Outlined.AutoAwesome,
                        enabled = true,
                        onClick = { onAnalyzeWithAi(instrument, state.timeframe, candles) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chart_analyze_ai_button")
                    )
                    NeonPrimaryButton(
                        text = "Trade Plan",
                        accentStart = NeonEmerald,
                        accentEnd = NeonElectricBlue,
                        enabled = true,
                        onClick = { onDraftTradePlan(instrument, state.timeframe, candles) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chart_draft_plan_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun OhlcReadout(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = color
        )
    }
}

@Composable
private fun StatBlock(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = accent
        )
    }
}

@Composable
private fun InteractiveTradingChartCanvas(
    candles: List<OhlcCandle>,
    styleMode: ChartStyleMode,
    sma20: List<Double?>?,
    ema50: List<Double?>?,
    bollinger: BollingerBandsResult?,
    selectedIndex: Int?,
    onSelectIndex: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val bullColor = NeonEmerald
    val bearColor = NeonRose
    val gridColor = GlassBorderSubtle
    val smaColor = NeonAmber
    val emaColor = NeonElectricBlue
    val bbColor = NeonPurple
    val crosshairColor = TextPrimary.copy(alpha = 0.55f)

    Canvas(
        modifier = modifier
            .pointerInput(candles.size) {
                detectTapGestures { offset ->
                    if (candles.isNotEmpty()) {
                        val idx = ((offset.x / size.width.coerceAtLeast(1)) * (candles.size - 1))
                            .toInt()
                            .coerceIn(0, candles.lastIndex)
                        onSelectIndex(idx)
                    }
                }
            }
            .pointerInput(candles.size) {
                detectHorizontalDragGestures(
                    onDragEnd = { },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        if (candles.isNotEmpty()) {
                            val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (candles.size - 1))
                                .toInt()
                                .coerceIn(0, candles.lastIndex)
                            onSelectIndex(idx)
                        }
                    }
                )
            }
    ) {
        if (candles.isEmpty()) return@Canvas
        val w = size.width
        val h = size.height
        val priceH = h * 0.78f
        val volTop = h * 0.82f
        val volH = h - volTop

        var minP = candles.minOf { it.low }
        var maxP = candles.maxOf { it.high }
        bollinger?.let { bb ->
            bb.upper.filterNotNull().maxOrNull()?.let { if (it > maxP) maxP = it }
            bb.lower.filterNotNull().minOrNull()?.let { if (it < minP) minP = it }
        }
        val span = (maxP - minP).takeIf { it > 0.0 } ?: 1.0
        val pad = span * 0.06
        minP -= pad
        maxP += pad
        val fullSpan = maxP - minP

        val toY: (Double) -> Float = { price ->
            (priceH * (1.0 - (price - minP) / fullSpan)).toFloat().coerceIn(0f, priceH)
        }
        val stepX = if (candles.size > 1) w / (candles.size - 1).toFloat() else w
        val candleW = (w / candles.size.toFloat() * 0.62f).coerceIn(2f, 18f)

        // Subtle horizontal grid
        for (i in 0..3) {
            val y = priceH * (i / 3f)
            drawLine(
                color = gridColor.copy(alpha = 0.25f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
            )
        }

        // Volume bars
        val maxVol = candles.maxOf { it.volume }.coerceAtLeast(1L).toFloat()
        candles.forEachIndexed { idx, c ->
            val x = if (candles.size > 1) idx * stepX else w / 2f
            val barH = (c.volume.toFloat() / maxVol) * volH
            drawRect(
                color = (if (c.isBullish) bullColor else bearColor).copy(alpha = 0.30f),
                topLeft = Offset(x - candleW / 2f, h - barH),
                size = Size(candleW, barH)
            )
        }

        // Bollinger bands
        if (bollinger != null) {
            drawIndicatorLine(bollinger.upper, stepX, toY, bbColor.copy(alpha = 0.55f), 1.2.dp.toPx())
            drawIndicatorLine(bollinger.lower, stepX, toY, bbColor.copy(alpha = 0.55f), 1.2.dp.toPx())
        }

        // Candles or Area Line
        if (styleMode == ChartStyleMode.CANDLES) {
            candles.forEachIndexed { idx, c ->
                val x = if (candles.size > 1) idx * stepX else w / 2f
                val color = if (c.isBullish) bullColor else bearColor
                drawLine(
                    color = color,
                    start = Offset(x, toY(c.high)),
                    end = Offset(x, toY(c.low)),
                    strokeWidth = 1.4.dp.toPx()
                )
                val top = minOf(toY(c.open), toY(c.close))
                val bodyH = kotlin.math.abs(toY(c.open) - toY(c.close)).coerceAtLeast(1.8f)
                drawRect(
                    color = color,
                    topLeft = Offset(x - candleW / 2f, top),
                    size = Size(candleW, bodyH)
                )
            }
        } else {
            val linePath = Path()
            candles.forEachIndexed { idx, c ->
                val x = if (candles.size > 1) idx * stepX else w / 2f
                val y = toY(c.close)
                if (idx == 0) linePath.moveTo(x, y) else linePath.lineTo(x, y)
            }
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(w, priceH)
                lineTo(0f, priceH)
                close()
            }
            val trendColor = if (candles.last().close >= candles.first().close) bullColor else bearColor
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    listOf(trendColor.copy(alpha = 0.28f), Color.Transparent),
                    startY = 0f,
                    endY = priceH
                )
            )
            drawPath(
                path = linePath,
                color = trendColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Moving averages
        if (sma20 != null) drawIndicatorLine(sma20, stepX, toY, smaColor, 1.5.dp.toPx())
        if (ema50 != null) drawIndicatorLine(ema50, stepX, toY, emaColor, 1.5.dp.toPx())

        // Crosshair scrubber
        if (selectedIndex != null && selectedIndex in candles.indices) {
            val cx = if (candles.size > 1) selectedIndex * stepX else w / 2f
            val cy = toY(candles[selectedIndex].close)
            drawLine(
                color = crosshairColor,
                start = Offset(cx, 0f),
                end = Offset(cx, h),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )
            drawLine(
                color = crosshairColor.copy(alpha = 0.65f),
                start = Offset(0f, cy),
                end = Offset(w, cy),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
            )
            drawCircle(
                color = emaColor,
                radius = 4.5.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawIndicatorLine(
    series: List<Double?>,
    stepX: Float,
    toY: (Double) -> Float,
    color: Color,
    strokeWidth: Float
) {
    val path = Path()
    var started = false
    series.forEachIndexed { idx, v ->
        if (v == null || !v.isFinite()) return@forEachIndexed
        val x = idx * stepX
        val y = toY(v)
        if (!started) {
            path.moveTo(x, y)
            started = true
        } else {
            path.lineTo(x, y)
        }
    }
    if (started) {
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun RsiSubChart(
    values: List<Double?>,
    modifier: Modifier = Modifier
) {
    val lineColor = NeonEmerald
    val obColor = NeonRose.copy(alpha = 0.45f)
    val osColor = NeonEmerald.copy(alpha = 0.45f)
    val midColor = GlassBorderSubtle.copy(alpha = 0.3f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val y70 = h * 0.30f
        val y50 = h * 0.50f
        val y30 = h * 0.70f

        drawLine(obColor, Offset(0f, y70), Offset(w, y70), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
        drawLine(midColor, Offset(0f, y50), Offset(w, y50), 1f)
        drawLine(osColor, Offset(0f, y30), Offset(w, y30), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))

        val stepX = if (values.size > 1) w / (values.size - 1).toFloat() else w
        val path = Path()
        var started = false
        values.forEachIndexed { idx, v ->
            if (v == null) return@forEachIndexed
            val x = idx * stepX
            val y = (h * (1.0 - (v.coerceIn(0.0, 100.0) / 100.0))).toFloat()
            if (!started) {
                path.moveTo(x, y)
                started = true
            } else {
                path.lineTo(x, y)
            }
        }
        if (started) {
            drawPath(
                path = path,
                color = lineColor,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
