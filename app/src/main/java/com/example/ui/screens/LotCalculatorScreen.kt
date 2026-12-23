package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.ForexCatalog
import com.example.domain.ForexPair
import com.example.ui.ExchangeConverterState
import com.example.ui.LotCalculatorState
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

@Composable
fun LotCalculatorScreen(
    state: LotCalculatorState,
    rateState: ExchangeConverterState,
    onBalanceChange: (String) -> Unit,
    onRiskChange: (String) -> Unit,
    onStopLossChange: (String) -> Unit,
    onTakeProfitChange: (String) -> Unit,
    onApplyRiskRewardPreset: (Double) -> Unit,
    onLeverageSelected: (Int) -> Unit,
    onPairSelected: (ForexPair) -> Unit,
    onAccountCurrencySelected: (String) -> Unit,
    onRefreshRates: () -> Unit,
    onLogToJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPairSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Lot Output Hero Panel
            val result = state.result
            val lotsDisplay = if (result != null) {
                String.format(Locale.US, "%.2f", result.recommendedLots)
            } else {
                "—"
            }

            NeonOutputPanel(
                accentColor = NeonElectricBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lot_result_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RECOMMENDED LOT SIZE",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonElectricBlue
                    )
                    NeonStatusPill(
                        label = state.selectedPair.label,
                        accentColor = NeonPurple,
                        showDot = false
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedContent(
                        targetState = lotsDisplay,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "lot_size_anim"
                    ) { text ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = NeonElectricBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("lot_size_output")
                        )
                    }
                    Text(
                        text = "standard lots",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = GlassBorderSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                // Sub-sizes: Mini / Micro / Units
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LotMetricItem(
                        label = "MINI (0.1)",
                        value = result?.let { String.format(Locale.US, "%.2f", it.miniLots) } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    LotMetricItem(
                        label = "MICRO (0.01)",
                        value = result?.let { String.format(Locale.US, "%.1f", it.microLots) } ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                    LotMetricItem(
                        label = "UNITS",
                        value = result?.let { String.format(Locale.US, "%,d", it.units) } ?: "—",
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Risk, Pip Value & Estimated Margin strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianVoid.copy(alpha = 0.45f))
                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "RISK",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result?.let {
                                ForexCatalog.formatMoney(it.amountAtRisk, state.accountCurrency)
                            } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonRose
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PIP / LOT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result?.let {
                                ForexCatalog.formatMoney(it.pipValuePerStandardLot, state.accountCurrency)
                            } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonEmerald
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "MARGIN (1:${state.leverage})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result?.estimatedMargin?.let {
                                ForexCatalog.formatMoney(it, state.accountCurrency)
                            } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonPurple
                        )
                    }
                }

                if (result == null && rateState.errorMessage != null &&
                    !state.selectedPair.quote.equals(state.accountCurrency, true)
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Live FX rate needed for ${state.selectedPair.quote} → ${state.accountCurrency}. Tap to retry.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonRose,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onRefreshRates)
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }
            }

            // Inputs Glass Panel
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "Position Parameters",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                // Currency Pair Selector Trigger
                Text(
                    text = "Currency Pair",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianVoid.copy(alpha = 0.48f))
                        .border(1.dp, NeonPurple.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                        .clickable { showPairSheet = true }
                        .padding(horizontal = 16.dp)
                        .testTag("pair_selector_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val baseInfo = ForexCatalog.currencyByCode(state.selectedPair.base)
                        val quoteInfo = ForexCatalog.currencyByCode(state.selectedPair.quote)
                        Text(
                            text = "${baseInfo.flag}${quoteInfo.flag}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = state.selectedPair.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.selectedPair.category} · Pip = ${state.selectedPair.pipSize}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Choose currency pair",
                        tint = NeonElectricBlue
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Account Currency Row
                Text(
                    text = "Account Currency",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForexCatalog.accountCurrencies.forEach { code ->
                        GlassPresetChip(
                            label = code,
                            selected = code == state.accountCurrency,
                            accentColor = NeonPurple,
                            onClick = { onAccountCurrencySelected(code) },
                            modifier = Modifier.testTag("acct_currency_$code")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Account Balance Input
                GlassTextField(
                    value = state.accountBalanceInput,
                    onValueChange = onBalanceChange,
                    label = "Account Balance",
                    prefixText = ForexCatalog.symbolFor(state.accountCurrency),
                    leadingIcon = Icons.Outlined.AccountBalanceWallet,
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("account_balance_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Risk % Input + Presets
                GlassTextField(
                    value = state.riskPercentInput,
                    onValueChange = onRiskChange,
                    label = "Risk Percentage",
                    suffixText = "%",
                    leadingIcon = Icons.Outlined.Percent,
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("risk_percent_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("0.5", "1.0", "2.0", "3.0").forEach { preset ->
                        GlassPresetChip(
                            label = "$preset%",
                            selected = state.riskPercentInput == preset,
                            onClick = { onRiskChange(preset) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stop Loss (Pips) Input + Presets
                GlassTextField(
                    value = state.stopLossPipsInput,
                    onValueChange = onStopLossChange,
                    label = "Stop Loss",
                    suffixText = "pips",
                    leadingIcon = Icons.AutoMirrored.Outlined.TrendingDown,
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("stop_loss_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("10", "20", "30", "50").forEach { preset ->
                        GlassPresetChip(
                            label = "${preset}p",
                            selected = state.stopLossPipsInput == preset,
                            accentColor = NeonRose,
                            onClick = { onStopLossChange(preset) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Account Leverage Chips
                Text(
                    text = "Account Leverage",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ForexCatalog.leverageOptions.forEach { lev ->
                        GlassPresetChip(
                            label = "1:$lev",
                            selected = state.leverage == lev,
                            accentColor = NeonElectricBlue,
                            onClick = { onLeverageSelected(lev) }
                        )
                    }
                }
            }

            // Risk-to-Reward & Take Profit Planner Panel
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                accentGlow = NeonEmerald,
                contentPadding = PaddingValues(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Risk / Reward Planner",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    val rrText = result?.riskRewardRatio?.let {
                        "1 : ${String.format(Locale.US, "%.2f", it)}"
                    } ?: "—"
                    NeonStatusPill(
                        label = rrText,
                        accentColor = NeonEmerald,
                        showDot = false
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                GlassTextField(
                    value = state.takeProfitPipsInput,
                    onValueChange = onTakeProfitChange,
                    label = "Take Profit Target",
                    suffixText = "pips",
                    leadingIcon = Icons.AutoMirrored.Outlined.TrendingUp,
                    isNumeric = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.testTag("take_profit_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1.0 to "1:1", 2.0 to "1:2", 3.0 to "1:3", 5.0 to "1:5").forEach { (ratio, label) ->
                        val isMatch = result?.riskRewardRatio?.let {
                            kotlin.math.abs(it - ratio) < 0.05
                        } == true
                        GlassPresetChip(
                            label = label,
                            selected = isMatch,
                            accentColor = NeonEmerald,
                            onClick = { onApplyRiskRewardPreset(ratio) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Visual Risk vs Reward balance bar
                val rewardFraction = result?.riskRewardRatio?.let {
                    (it / (1.0 + it)).toFloat().coerceIn(0.15f, 0.85f)
                } ?: 0.5f
                val riskFraction = (1f - rewardFraction).coerceAtLeast(0.15f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(ObsidianVoid)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(riskFraction)
                            .fillMaxHeight()
                            .background(NeonRose.copy(alpha = 0.85f))
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .weight(rewardFraction)
                            .fillMaxHeight()
                            .background(NeonEmerald.copy(alpha = 0.9f))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "TARGET PROFIT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result?.potentialProfit?.let {
                                ForexCatalog.formatMoney(it, state.accountCurrency, showPlus = true)
                            } ?: "—",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonEmerald
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "BREAKEVEN WIN RATE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result?.breakevenWinRatePercent?.let {
                                "${String.format(Locale.US, "%.1f", it)}%"
                            } ?: "—",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = NeonElectricBlue
                        )
                    }
                }
            }

            // Handoff action straight into Trading Journal
            NeonPrimaryButton(
                text = "Log This Position in Journal",
                leadingIcon = Icons.AutoMirrored.Outlined.MenuBook,
                enabled = result != null && result.recommendedLots > 0.0,
                onClick = onLogToJournal,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("log_position_button")
            )

            Spacer(modifier = Modifier.height(124.dp))
        }
    }

    if (showPairSheet) {
        CurrencyPairPickerSheet(
            selected = state.selectedPair,
            onDismiss = { showPairSheet = false },
            onSelect = { pair ->
                onPairSelected(pair)
                showPairSheet = false
            }
        )
    }
}

@Composable
private fun LotMetricItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyPairPickerSheet(
    selected: ForexPair,
    onDismiss: () -> Unit,
    onSelect: (ForexPair) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Select Currency Pair",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close pair picker",
                        tint = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ForexCatalog.pairs, key = { it.label }) { pair ->
                    val isSelected = pair.label == selected.label
                    val baseInfo = ForexCatalog.currencyByCode(pair.base)
                    val quoteInfo = ForexCatalog.currencyByCode(pair.quote)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) NeonElectricBlue.copy(alpha = 0.16f)
                                else ObsidianVoid.copy(alpha = 0.45f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) NeonElectricBlue.copy(alpha = 0.65f)
                                else GlassBorderSubtle,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelect(pair) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${baseInfo.flag}${quoteInfo.flag}",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = pair.label,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSelected) NeonElectricBlue else TextPrimary
                                )
                                Text(
                                    text = "${baseInfo.name} / ${quoteInfo.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "Selected",
                                tint = NeonElectricBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            NeonStatusPill(
                                label = pair.category.uppercase(),
                                accentColor = if (pair.category == "Major") NeonEmerald else NeonPurple,
                                showDot = false
                            )
                        }
                    }
                }
            }
        }
    }
}
