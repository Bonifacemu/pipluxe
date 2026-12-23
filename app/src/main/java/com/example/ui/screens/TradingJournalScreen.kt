package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.JournalSummary
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.data.model.UiState
import com.example.domain.ForexCatalog
import com.example.ui.JournalDraftPrefill
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonOutputPanel
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private enum class JournalFilter(val label: String) {
    ALL("All"),
    WINS("Wins"),
    LOSSES("Losses")
}

@Composable
fun TradingJournalScreen(
    tradesState: UiState<List<TradeEntry>>,
    summary: JournalSummary,
    isSaving: Boolean,
    pendingPrefill: JournalDraftPrefill?,
    onPrefillConsumed: () -> Unit,
    onPersistScreenshot: suspend (Uri) -> Result<String>,
    onAddTrade: (
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String,
        onDone: () -> Unit
    ) -> Unit,
    onUpdateTrade: (
        tradeId: String,
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteTrade: (String) -> Unit,
    isSignedIn: Boolean = true,
    onRequestSignIn: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(JournalFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(pendingPrefill != null) }
    var editingTrade by remember { mutableStateOf<TradeEntry?>(null) }
    var prefillPair by remember { mutableStateOf(pendingPrefill?.pair ?: "EUR/USD") }
    var prefillLots by remember { mutableStateOf(pendingPrefill?.lotSize ?: "0.10") }
    var prefillDirection by remember { mutableStateOf(pendingPrefill?.direction ?: TradeDirection.BUY) }
    var prefillNotes by remember { mutableStateOf(pendingPrefill?.notes ?: "") }
    var tradeToDelete by remember { mutableStateOf<TradeEntry?>(null) }
    var previewScreenshotUri by remember { mutableStateOf<String?>(null) }

    if (pendingPrefill != null && !showForm) {
        prefillPair = pendingPrefill.pair
        prefillLots = pendingPrefill.lotSize
        prefillDirection = pendingPrefill.direction
        prefillNotes = pendingPrefill.notes
        editingTrade = null
        showForm = true
        onPrefillConsumed()
    } else if (pendingPrefill != null && showForm) {
        onPrefillConsumed()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!isSignedIn) {
                item(key = "guest_backup_banner") {
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        accentGlow = NeonElectricBlue,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Smartphone,
                                contentDescription = null,
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Guest Mode · Saved on this device",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "No account needed. Sign in anytime to back up to the cloud.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            TextButton(
                                onClick = onRequestSignIn,
                                modifier = Modifier.testTag("journal_backup_google_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudUpload,
                                    contentDescription = null,
                                    tint = NeonElectricBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = " Back up",
                                    color = NeonElectricBlue,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // Overview Dashboard with Equity Curve
            item(key = "dashboard") {
                JournalOverviewCard(summary = summary)
            }

            // Filter Strip
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JournalFilter.entries.forEach { option ->
                                val accent = when (option) {
                                    JournalFilter.ALL -> NeonElectricBlue
                                    JournalFilter.WINS -> NeonEmerald
                                    JournalFilter.LOSSES -> NeonRose
                                }
                                GlassPresetChip(
                                    label = option.label,
                                    selected = filter == option,
                                    accentColor = accent,
                                    onClick = { filter = option },
                                    modifier = Modifier.testTag("filter_${option.name.lowercase()}")
                                )
                            }
                        }

                        NeonStatusPill(
                            label = "${summary.totalTrades} LOGGED",
                            accentColor = NeonPurple,
                            showDot = false
                        )
                    }

                    if (summary.totalTrades > 0) {
                        GlassTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = "Filter by pair or notes",
                            placeholder = "EUR/USD, breakout...",
                            leadingIcon = Icons.Outlined.Search
                        )
                    }
                }
            }

            when (tradesState) {
                is UiState.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonElectricBlue)
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "error") {
                        GlassPanel(
                            modifier = Modifier.fillMaxWidth(),
                            accentGlow = NeonRose
                        ) {
                            Text(
                                text = "Journal Sync Error",
                                style = MaterialTheme.typography.titleLarge,
                                color = NeonRose
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tradesState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val q = searchQuery.trim()
                    val visibleTrades = tradesState.data.filter { trade ->
                        val matchesOutcome = when (filter) {
                            JournalFilter.ALL -> true
                            JournalFilter.WINS -> trade.isWin
                            JournalFilter.LOSSES -> trade.isLoss
                        }
                        val matchesQuery = q.isEmpty() ||
                            trade.pair.contains(q, ignoreCase = true) ||
                            trade.notes.contains(q, ignoreCase = true)
                        matchesOutcome && matchesQuery
                    }

                    if (visibleTrades.isEmpty()) {
                        item(key = "empty") {
                            EmptyJournalState(
                                isFiltered = tradesState.data.isNotEmpty(),
                                onLogTrade = {
                                    editingTrade = null
                                    prefillPair = "EUR/USD"
                                    prefillLots = "0.10"
                                    showForm = true
                                }
                            )
                        }
                    } else {
                        items(visibleTrades, key = { it.id.ifBlank { it.hashCode().toString() } }) { trade ->
                            TradeEntryCard(
                                trade = trade,
                                onEdit = {
                                    editingTrade = trade
                                    showForm = true
                                },
                                onDelete = { tradeToDelete = trade },
                                onPreviewScreenshot = { uri -> previewScreenshotUri = uri }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        TradeFormSheet(
            existingTrade = editingTrade,
            initialPair = prefillPair,
            initialLotSize = prefillLots,
            initialDirection = prefillDirection,
            initialNotes = prefillNotes,
            isSaving = isSaving,
            onPersistScreenshot = onPersistScreenshot,
            onDismiss = {
                showForm = false
                editingTrade = null
            },
            onSubmit = { pair, dir, entryTime, exitTime, lots, pnl, notes, screenshot ->
                val current = editingTrade
                if (current == null) {
                    onAddTrade(pair, dir, entryTime, exitTime, lots, pnl, notes, screenshot) {
                        showForm = false
                    }
                } else {
                    onUpdateTrade(current.id, pair, dir, entryTime, exitTime, lots, pnl, notes, screenshot) {
                        showForm = false
                        editingTrade = null
                    }
                }
            }
        )
    }

    previewScreenshotUri?.let { uri ->
        Dialog(onDismissRequest = { previewScreenshotUri = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, NeonElectricBlue.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Full-size chart screenshot",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .padding(8.dp)
                )
                IconButton(
                    onClick = { previewScreenshotUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.8f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close screenshot preview",
                        tint = TextPrimary
                    )
                }
            }
        }
    }

    tradeToDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { tradeToDelete = null },
            containerColor = GlassSurface,
            title = {
                Text(
                    text = "Delete Trade Entry?",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Remove ${pending.pair} (${ForexCatalog.formatMoney(pending.profitLoss, showPlus = true)}) from your trading journal?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTrade(pending.id)
                        tradeToDelete = null
                    }
                ) {
                    Text("Delete", color = NeonRose, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { tradeToDelete = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun JournalOverviewCard(summary: JournalSummary) {
    val netAccent = when {
        summary.netProfit > 0.0 -> NeonEmerald
        summary.netProfit < 0.0 -> NeonRose
        else -> NeonElectricBlue
    }

    NeonOutputPanel(
        accentColor = netAccent,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("journal_overview_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NET PROFIT / LOSS",
                    style = MaterialTheme.typography.labelSmall,
                    color = netAccent
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ForexCatalog.formatMoney(summary.netProfit, "USD", showPlus = true),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontFeatureSettings = "tnum"
                    ),
                    color = netAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("journal_net_profit")
                )
            }

            // Win Rate gauge
            Box(
                modifier = Modifier.size(72.dp),
                contentAlignment = Alignment.Center
            ) {
                val fraction = (summary.winRatePercent / 100.0).toFloat().coerceIn(0f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = Color.White.copy(alpha = 0.09f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    if (summary.totalTrades > 0) {
                        drawArc(
                            color = if (fraction >= 0.5f) NeonEmerald else NeonPurple,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (summary.totalTrades == 0) "—"
                        else "${summary.winRatePercent.toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Text(
                        text = "WIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        // Cumulative Equity Curve Sparkline
        if (summary.equityCurvePoints.size >= 2) {
            Spacer(modifier = Modifier.height(14.dp))
            EquityCurveChart(
                points = summary.equityCurvePoints,
                accentColor = netAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = GlassBorderSubtle)
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatPill(label = "WINS", value = summary.totalWins.toString(), color = NeonEmerald)
            StatPill(label = "LOSSES", value = summary.totalLosses.toString(), color = NeonRose)
            val pfLabel = when {
                summary.profitFactor == null -> "—"
                summary.profitFactor.isInfinite() -> "∞"
                else -> String.format(Locale.US, "%.2f", summary.profitFactor)
            }
            StatPill(label = "PROFIT FACTOR", value = pfLabel, color = NeonElectricBlue)
            StatPill(
                label = "BEST",
                value = if (summary.totalTrades == 0) "—"
                else ForexCatalog.formatMoney(summary.bestTrade, "USD", showPlus = true),
                color = NeonPurple
            )
        }
    }
}

@Composable
private fun EquityCurveChart(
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
        val padY = 6.dp.toPx()
        val usableH = (size.height - padY * 2).coerceAtLeast(1f)

        val coords = points.mapIndexed { idx, v ->
            val x = idx * stepX
            val normalized = ((v - minVal) / span).toFloat()
            val y = padY + (1f - normalized) * usableH
            Offset(x, y)
        }

        // Baseline zero line
        if (minVal <= 0.0 && maxVal >= 0.0) {
            val zeroNorm = ((0.0 - minVal) / span).toFloat()
            val zeroY = padY + (1f - zeroNorm) * usableH
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(0f, zeroY),
                end = Offset(size.width, zeroY),
                strokeWidth = 1.dp.toPx()
            )
        }

        val linePath = Path().apply {
            moveTo(coords.first().x, coords.first().y)
            for (i in 1 until coords.size) {
                lineTo(coords[i].x, coords[i].y)
            }
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(coords.last().x, size.height)
            lineTo(coords.first().x, size.height)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    accentColor.copy(alpha = 0.28f),
                    Color.Transparent
                )
            )
        )
        drawPath(
            path = linePath,
            color = accentColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = accentColor,
            radius = 4.dp.toPx(),
            center = coords.last()
        )
    }
}

@Composable
private fun StatPill(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

@Composable
private fun TradeEntryCard(
    trade: TradeEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPreviewScreenshot: (String) -> Unit
) {
    val pnlAccent = when {
        trade.isWin -> NeonEmerald
        trade.isLoss -> NeonRose
        else -> NeonElectricBlue
    }
    val dirAccent = if (trade.parsedDirection == TradeDirection.BUY) NeonEmerald else NeonRose

    GlassPanel(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .testTag("trade_entry_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = trade.pair,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                NeonStatusPill(
                    label = trade.parsedDirection.label,
                    accentColor = dirAccent,
                    showDot = false
                )
            }

            Text(
                text = ForexCatalog.formatMoney(trade.profitLoss, "USD", showPlus = true),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = pnlAccent
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${trade.entryTime} → ${trade.exitTime}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = JetBrainsMonoFontFamily
                    ),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${String.format(Locale.US, "%.2f", trade.lotSize)} lots",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFontFamily
                ),
                color = NeonElectricBlue
            )
        }

        if (trade.screenshotUri.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            AsyncImage(
                model = trade.screenshotUri,
                contentDescription = "Chart screenshot for ${trade.pair}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                    .clickable { onPreviewScreenshot(trade.screenshotUri) }
            )
        }

        if (trade.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = trade.notes,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit trade",
                    tint = NeonElectricBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Delete trade",
                    tint = NeonRose,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyJournalState(
    isFiltered: Boolean,
    onLogTrade: () -> Unit
) {
    GlassPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
        accentGlow = NeonPurple
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_journal_1798026061025),
                contentDescription = "Trading journal empty state illustration",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isFiltered) "No matching trades" else "Start your trading journal",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFiltered) "Try clearing your search or switching the filter above."
                else "Log each setup with entry & exit times, lot size, profit/loss, chart screenshots, and personal reflections.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            if (!isFiltered) {
                Spacer(modifier = Modifier.height(18.dp))
                NeonPrimaryButton(
                    text = "Log First Trade",
                    leadingIcon = Icons.Outlined.Add,
                    onClick = onLogTrade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_log_trade_button")
                )
            }
        }
    }
}
