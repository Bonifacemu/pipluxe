package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.WatchlistItem
import com.example.domain.MarketCatalog
import com.example.domain.MarketCategory
import com.example.domain.MarketInstrument
import com.example.domain.MarketQuote
import com.example.ui.MarketsUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassSurface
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

private enum class MarketTab(val label: String) {
    STOCK_WATCHLIST("Stock Watch"),
    KENYA_NSE("Kenya NSE"),
    GLOBAL_STOCKS("Stocks"),
    WATCHLIST("Saved All"),
    COMMODITIES("Commodities"),
    INDICES("Indices")
}

@Composable
fun MarketsScreen(
    state: MarketsUiState,
    watchlist: List<WatchlistItem>,
    onToggleFavorite: (MarketInstrument) -> Unit,
    onAddCustomSymbol: (MarketInstrument) -> Unit,
    onRefreshQuotes: () -> Unit,
    onOpenChart: (MarketInstrument) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(MarketTab.WATCHLIST) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddSheet by remember { mutableStateOf(false) }

    val favoriteSymbols = remember(watchlist) {
        watchlist.map { it.symbol.uppercase() }.toSet()
    }
    val stockWatchlist = remember(watchlist) {
        watchlist.filter { it.parsedCategory.isStockCategory }.map { it.toInstrument() }
    }

    val baseList = remember(selectedTab, watchlist, stockWatchlist) {
        when (selectedTab) {
            MarketTab.WATCHLIST -> watchlist.map { it.toInstrument() }
            MarketTab.STOCK_WATCHLIST -> stockWatchlist
            MarketTab.KENYA_NSE -> MarketCatalog.kenyanStocks
            MarketTab.GLOBAL_STOCKS -> MarketCatalog.globalStocks
            MarketTab.COMMODITIES -> MarketCatalog.commodities
            MarketTab.INDICES -> MarketCatalog.indices
        }
    }

    val filteredList = remember(baseList, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) baseList
        else baseList.filter {
            it.displayCode.contains(q, ignoreCase = true) ||
                it.name.contains(q, ignoreCase = true) ||
                it.symbol.contains(q, ignoreCase = true)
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 128.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live status strip
            item(key = "status") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val statusLabel: String
                    val statusColor: Color
                    when {
                        state.isLoading && state.quotes.isEmpty() -> {
                            statusLabel = "UPDATING LIVE QUOTES..."
                            statusColor = NeonElectricBlue
                        }
                        state.quotes.isEmpty() && state.failedCount > 0 -> {
                            statusLabel = "OFFLINE · TAP REFRESH"
                            statusColor = NeonRose
                        }
                        state.quotes.isNotEmpty() -> {
                            statusLabel = "LIVE · ${state.quotes.size} QUOTES"
                            statusColor = NeonEmerald
                        }
                        else -> {
                            statusLabel = "MARKETS & WATCHLISTS"
                            statusColor = NeonPurple
                        }
                    }
                    NeonStatusPill(
                        label = statusLabel,
                        accentColor = statusColor
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showAddSheet = true },
                            modifier = Modifier.testTag("add_custom_symbol_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Add custom ticker symbol",
                                tint = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = onRefreshQuotes,
                            enabled = !state.isLoading,
                            modifier = Modifier.testTag("refresh_markets_button")
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = NeonElectricBlue,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh market quotes",
                                    tint = NeonElectricBlue
                                )
                            }
                        }
                    }
                }
            }

            // Scrollable frosted-glass market tabs
            item(key = "tabs") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MarketTab.entries.forEach { tab ->
                        val label = when (tab) {
                            MarketTab.WATCHLIST -> "Saved (${watchlist.size})"
                            MarketTab.STOCK_WATCHLIST -> "Stock List (${stockWatchlist.size})"
                            else -> tab.label
                        }
                        val accent = when (tab) {
                            MarketTab.WATCHLIST, MarketTab.COMMODITIES -> NeonAmber
                            MarketTab.KENYA_NSE -> NeonEmerald
                            MarketTab.STOCK_WATCHLIST, MarketTab.GLOBAL_STOCKS, MarketTab.INDICES -> NeonElectricBlue
                        }
                        GlassPresetChip(
                            label = label,
                            selected = selectedTab == tab,
                            accentColor = accent,
                            onClick = { selectedTab = tab },
                            modifier = Modifier.testTag("market_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            if (selectedTab == MarketTab.KENYA_NSE) {
                item(key = "nse_banner") {
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        accentGlow = NeonEmerald,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Text(
                            text = "🇰🇪 Nairobi Securities Exchange (NSE)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Star your favorite Kenyan equities (Safaricom, Equity, KCB, Co-op, EABL & more) to save them in your Stock Watchlist. Quotes sync when publicly streamed by Yahoo Finance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Search bar
            item(key = "search") {
                GlassTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search stocks, NSE, commodities or indices",
                    placeholder = "Safaricom, AAPL, Gold, S&P 500...",
                    leadingIcon = Icons.Outlined.Search,
                    modifier = Modifier.testTag("markets_search_input")
                )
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

            if (filteredList.isEmpty()) {
                item(key = "empty") {
                    when {
                        selectedTab == MarketTab.STOCK_WATCHLIST && searchQuery.isBlank() -> {
                            EmptyStockWatchlistCard(
                                onBrowseKenya = { selectedTab = MarketTab.KENYA_NSE },
                                onBrowseGlobal = { selectedTab = MarketTab.GLOBAL_STOCKS }
                            )
                        }
                        selectedTab == MarketTab.WATCHLIST && searchQuery.isBlank() -> {
                            EmptyWatchlistCard(
                                onBrowseKenya = { selectedTab = MarketTab.KENYA_NSE },
                                onBrowseCommodities = { selectedTab = MarketTab.COMMODITIES },
                                onBrowseIndices = { selectedTab = MarketTab.INDICES }
                            )
                        }
                        else -> {
                            GlassPanel(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Text(
                                    text = "No matching instruments found.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap + above to add any custom stock, Kenyan NSE, commodity, or index ticker.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredList, key = { it.docId }) { instrument ->
                    val isFav = favoriteSymbols.contains(instrument.symbol.uppercase())
                    val quote = state.quotes[instrument.symbol.uppercase()]
                    MarketInstrumentCard(
                        instrument = instrument,
                        quote = quote,
                        isLoading = state.isLoading,
                        isFavorite = isFav,
                        onToggleFavorite = { onToggleFavorite(instrument) },
                        onClick = { onOpenChart(instrument) }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddCustomInstrumentSheet(
            defaultCategory = when (selectedTab) {
                MarketTab.KENYA_NSE -> MarketCategory.KENYA_STOCK
                MarketTab.GLOBAL_STOCKS, MarketTab.STOCK_WATCHLIST -> MarketCategory.STOCK
                MarketTab.INDICES -> MarketCategory.INDEX
                else -> MarketCategory.COMMODITY
            },
            onDismiss = { showAddSheet = false },
            onAdd = { instrument ->
                onAddCustomSymbol(instrument)
                showAddSheet = false
                selectedTab = if (instrument.category.isStockCategory) MarketTab.STOCK_WATCHLIST else MarketTab.WATCHLIST
            }
        )
    }
}

@Composable
private fun MarketInstrumentCard(
    instrument: MarketInstrument,
    quote: MarketQuote?,
    isLoading: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val catAccent = when (instrument.category) {
        MarketCategory.COMMODITY -> NeonAmber
        MarketCategory.INDEX -> NeonPurple
        MarketCategory.STOCK -> NeonElectricBlue
        MarketCategory.KENYA_STOCK -> NeonEmerald
    }
    val changeAccent = when {
        quote == null -> TextMuted
        quote.isPositive -> NeonEmerald
        else -> NeonRose
    }

    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("market_card_${instrument.docId}"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1.25f)) {
                Text(
                    text = instrument.displayCode,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = instrument.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NeonStatusPill(
                        label = instrument.category.badge,
                        accentColor = catAccent,
                        showDot = false
                    )
                    Text(
                        text = "${instrument.symbol} · Chart",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (quote != null && quote.sparkline.size >= 2) {
                SparklineMiniChart(
                    points = quote.sparkline,
                    accentColor = changeAccent,
                    modifier = Modifier
                        .width(56.dp)
                        .height(30.dp)
                        .padding(horizontal = 4.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(0.95f)
            ) {
                Text(
                    text = quote?.let {
                        MarketCatalog.formatQuotePrice(it.price, instrument.decimals, it.currency)
                    } ?: if (instrument.category == MarketCategory.KENYA_STOCK) "NSE" else "—",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (quote != null) TextPrimary else TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val subText = when {
                    quote != null -> {
                        val sign = if (quote.isPositive) "+" else ""
                        "$sign${String.format(Locale.US, "%.2f", quote.changePercent)}%"
                    }
                    isLoading -> "Loading"
                    instrument.category == MarketCategory.KENYA_STOCK -> "KES · Watch"
                    else -> "No feed"
                }
                Text(
                    text = subText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = changeAccent,
                    maxLines = 1
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("star_${instrument.docId}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Remove ${instrument.name} from watchlist"
                    else "Add ${instrument.name} to watchlist",
                    tint = if (isFavorite) NeonAmber else TextMuted,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun SparklineMiniChart(
    points: List<Double>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val minVal = points.minOrNull() ?: 0.0
        val maxVal = points.maxOrNull() ?: 0.0
        val span = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0
        val stepX = size.width / (points.size - 1).coerceAtLeast(1)
        val pad = 2.dp.toPx()
        val usableH = (size.height - pad * 2).coerceAtLeast(1f)

        val coords = points.mapIndexed { idx, v ->
            val x = idx * stepX
            val norm = ((v - minVal) / span).toFloat()
            val y = pad + (1f - norm) * usableH
            Offset(x, y)
        }

        val path = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                lineTo(coords[i].x, coords[i].y)
            }
        }
        val fill = Path().apply {
            addPath(path)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(
                listOf(accentColor.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(
            path = path,
            color = accentColor,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun EmptyStockWatchlistCard(
    onBrowseKenya: () -> Unit,
    onBrowseGlobal: () -> Unit
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = NeonEmerald,
        contentPadding = PaddingValues(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Your stock watchlist",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Save Kenyan NSE stocks (Safaricom, Equity, KCB, Co-op, EABL) and global leaders (AAPL, MSFT, NVDA, TSLA) to track them together.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonPrimaryButton(
                    text = "Kenya NSE",
                    accentStart = NeonEmerald,
                    accentEnd = NeonElectricBlue,
                    onClick = onBrowseKenya,
                    modifier = Modifier.weight(1f)
                )
                NeonPrimaryButton(
                    text = "Global",
                    accentStart = NeonElectricBlue,
                    accentEnd = NeonPurple,
                    onClick = onBrowseGlobal,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun EmptyWatchlistCard(
    onBrowseKenya: () -> Unit,
    onBrowseCommodities: () -> Unit,
    onBrowseIndices: () -> Unit
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        accentGlow = NeonAmber,
        contentPadding = PaddingValues(22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = NeonAmber,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Build your watchlist",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Star your favorite Kenyan NSE stocks, global equities, commodities, or indices to pin them here — synced across devices.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            NeonPrimaryButton(
                text = "Explore Kenyan NSE Stocks",
                accentStart = NeonEmerald,
                accentEnd = NeonElectricBlue,
                onClick = onBrowseKenya,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassPresetChip(
                    label = "Commodities",
                    selected = false,
                    accentColor = NeonAmber,
                    onClick = onBrowseCommodities,
                    modifier = Modifier.weight(1f)
                )
                GlassPresetChip(
                    label = "Indices",
                    selected = false,
                    accentColor = NeonElectricBlue,
                    onClick = onBrowseIndices,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCustomInstrumentSheet(
    defaultCategory: MarketCategory,
    onDismiss: () -> Unit,
    onAdd: (MarketInstrument) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var symbol by remember { mutableStateOf("") }
    var displayCode by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(defaultCategory) }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GlassSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Add to Watchlist",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close add symbol dialog",
                        tint = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MarketCategory.entries.forEach { cat ->
                    GlassPresetChip(
                        label = cat.label,
                        selected = category == cat,
                        accentColor = when (cat) {
                            MarketCategory.KENYA_STOCK -> NeonEmerald
                            MarketCategory.STOCK -> NeonElectricBlue
                            MarketCategory.COMMODITY -> NeonAmber
                            MarketCategory.INDEX -> NeonPurple
                        },
                        onClick = { category = cat }
                    )
                }
            }

            GlassTextField(
                value = symbol,
                onValueChange = { symbol = it.uppercase().take(24) },
                label = "Ticker Symbol",
                placeholder = when (category) {
                    MarketCategory.KENYA_STOCK -> "e.g. CIC.KE"
                    MarketCategory.STOCK -> "e.g. NFLX"
                    MarketCategory.COMMODITY -> "e.g. ZC=F"
                    MarketCategory.INDEX -> "e.g. ^HSI"
                },
                modifier = Modifier.testTag("custom_symbol_input")
            )
            GlassTextField(
                value = displayCode,
                onValueChange = { displayCode = it.uppercase().take(16) },
                label = "Short Label",
                placeholder = when (category) {
                    MarketCategory.KENYA_STOCK -> "e.g. CIC"
                    MarketCategory.STOCK -> "e.g. NFLX"
                    MarketCategory.COMMODITY -> "e.g. CORN"
                    MarketCategory.INDEX -> "e.g. HK50"
                },
                modifier = Modifier.testTag("custom_code_input")
            )
            GlassTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = "Display Name",
                placeholder = when (category) {
                    MarketCategory.KENYA_STOCK -> "e.g. CIC Insurance Group"
                    MarketCategory.STOCK -> "e.g. Netflix Inc."
                    MarketCategory.COMMODITY -> "e.g. Corn Futures"
                    MarketCategory.INDEX -> "e.g. Hang Seng Index"
                },
                modifier = Modifier.testTag("custom_name_input")
            )

            if (error != null) {
                Text(
                    text = error!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonRose
                )
            }

            NeonPrimaryButton(
                text = "Save to Watchlist",
                leadingIcon = Icons.Outlined.Add,
                onClick = {
                    val cleanSym = symbol.trim().uppercase()
                    val cleanCode = displayCode.trim().uppercase().ifBlank { cleanSym.take(16) }
                    val cleanName = name.trim().ifBlank { cleanCode }
                    if (cleanSym.isEmpty()) {
                        error = "Enter a valid ticker symbol."
                    } else {
                        error = null
                        onAdd(
                            MarketInstrument(
                                symbol = cleanSym,
                                displayCode = cleanCode,
                                name = cleanName,
                                category = category,
                                decimals = 2,
                                currencyCode = if (category == MarketCategory.KENYA_STOCK) "KES" else "USD"
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_custom_symbol_button")
            )
        }
    }
}
