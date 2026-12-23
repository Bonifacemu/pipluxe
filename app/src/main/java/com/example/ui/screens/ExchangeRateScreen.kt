package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.CurrencyInfo
import com.example.domain.ForexCatalog
import com.example.ui.ExchangeConverterState
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonOutputPanel
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonBlueDeep
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OnNeonDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private enum class PickerTarget { FROM, TO }

@Composable
fun ExchangeRateScreen(
    state: ExchangeConverterState,
    onAmountChange: (String) -> Unit,
    onFromCurrencySelected: (String) -> Unit,
    onToCurrencySelected: (String) -> Unit,
    onSwap: () -> Unit,
    onSelectCrossPair: (String, String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pickerTarget by remember { mutableStateOf<PickerTarget?>(null) }
    var swapAngle by remember { mutableFloatStateOf(0f) }
    val animatedRotation by animateFloatAsState(
        targetValue = swapAngle,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "swap_rotation"
    )

    val fromInfo = ForexCatalog.currencyByCode(state.fromCurrency)
    val toInfo = ForexCatalog.currencyByCode(state.toCurrency)
    val enteredAmount = state.amountInput.toDoubleOrNull() ?: 0.0
    val availableCurrencies = remember(state.rateSnapshot?.rates?.keys) {
        ForexCatalog.availableCurrencies(state.rateSnapshot?.rates?.keys.orEmpty())
    }

    val quickPairs = remember {
        listOf(
            "USD" to "KES",
            "EUR" to "KES",
            "GBP" to "KES",
            "KES" to "UGX",
            "KES" to "TZS",
            "EUR" to "USD",
            "GBP" to "USD",
            "USD" to "JPY",
            "USD" to "ZAR",
            "USD" to "NGN"
        )
    }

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
            // Live Status & Auto-Sync Refresh Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val snap = state.rateSnapshot
                when {
                    snap != null -> NeonStatusPill(
                        label = "LIVE · ${snap.currencyCount} CURRENCIES · ${snap.lastUpdatedTimeLabel}",
                        accentColor = NeonEmerald
                    )
                    state.errorMessage != null -> NeonStatusPill(
                        label = "OFFLINE · TAP REFRESH",
                        accentColor = NeonRose
                    )
                    else -> NeonStatusPill(
                        label = "SYNCING GLOBAL RATES...",
                        accentColor = NeonElectricBlue
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    enabled = !state.isLoading,
                    modifier = Modifier.testTag("refresh_rates_button")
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
                            contentDescription = "Refresh live exchange rates",
                            tint = NeonElectricBlue,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Stacked From / Swap / To Liquid-Glass Converter
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "YOU CONVERT",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            CurrencyDropdownPill(
                                info = fromInfo,
                                accentColor = NeonElectricBlue,
                                onClick = { pickerTarget = PickerTarget.FROM },
                                modifier = Modifier.testTag("from_currency_selector")
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        GlassTextField(
                            value = state.amountInput,
                            onValueChange = onAmountChange,
                            label = "Amount (${fromInfo.code})",
                            prefixText = fromInfo.symbol,
                            isNumeric = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.testTag("convert_amount_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("100", "1000", "5000", "10000").forEach { preset ->
                                GlassPresetChip(
                                    label = if (preset.length >= 4) "${preset.toInt() / 1000}K" else preset,
                                    selected = state.amountInput == preset,
                                    onClick = { onAmountChange(preset) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Converted Result Glass Panel
                    NeonOutputPanel(
                        accentColor = NeonElectricBlue,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converted_result_card"),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CONVERTED VALUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            CurrencyDropdownPill(
                                info = toInfo,
                                accentColor = NeonPurple,
                                onClick = { pickerTarget = PickerTarget.TO },
                                modifier = Modifier.testTag("to_currency_selector")
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        val convertedText = state.convertedAmount?.let {
                            val decimals = if (toInfo.code.uppercase(Locale.US) in ForexCatalog.zeroDecimalCurrencies) 2 else 4
                            "${toInfo.symbol}${String.format(Locale.US, "%,.${decimals}f", it)}"
                        } ?: "—"

                        AnimatedContent(
                            targetState = convertedText,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "converted_value_anim"
                        ) { display ->
                            Text(
                                text = display,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("converted_amount_output")
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        if (state.unitRate != null) {
                            val inverse = if (state.unitRate > 0.0) 1.0 / state.unitRate else 0.0
                            Text(
                                text = "1 ${fromInfo.code} = ${String.format(Locale.US, "%.4f", state.unitRate)} ${toInfo.code}  ·  1 ${toInfo.code} = ${String.format(Locale.US, "%.5f", inverse)} ${fromInfo.code}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = JetBrainsMonoFontFamily
                                ),
                                color = TextSecondary
                            )
                        } else if (state.errorMessage != null) {
                            Text(
                                text = state.errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonRose
                            )
                        }
                    }
                }

                // Pure Glass Swap Button centered between cards
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 60.dp)
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(NeonElectricBlue, NeonBlueDeep)
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .clickable {
                            swapAngle += 180f
                            onSwap()
                        }
                        .testTag("swap_currencies_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapVert,
                        contentDescription = "Swap base and quote currencies",
                        tint = OnNeonDark,
                        modifier = Modifier
                            .size(25.dp)
                            .rotate(animatedRotation)
                    )
                }
            }

            // Multi-Currency Matrix Strip (includes KES, UGX, TZS, ZAR, NGN, USD, EUR, GBP...)
            if (state.rateSnapshot != null && enteredAmount > 0.0) {
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Text(
                        text = "${fromInfo.symbol}${String.format(Locale.US, "%,.0f", enteredAmount)} ${fromInfo.code} worldwide snapshot",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ForexCatalog.matrixCurrencies
                            .filterNot { it.equals(fromInfo.code, ignoreCase = true) }
                            .forEach { targetCode ->
                                val info = ForexCatalog.currencyByCode(targetCode)
                                val rate = ForexCatalog.resolveCrossRate(
                                    from = fromInfo.code,
                                    to = targetCode,
                                    rateBase = state.rateSnapshot.base,
                                    rates = state.rateSnapshot.rates
                                )
                                val valueText = rate?.let {
                                    ForexCatalog.formatMoney(enteredAmount * it, targetCode)
                                } ?: "—"
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                                        .clickable { onToCurrencySelected(targetCode) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "${info.flag} $targetCode",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = valueText,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = TextPrimary
                                    )
                                }
                            }
                    }
                }
            }

            // Local & Global Crosses Watchlist
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Text(
                    text = "Global & Local Crosses",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap any pair to load it into the converter",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    quickPairs.forEach { (base, quote) ->
                        val rate = state.rateSnapshot?.let {
                            ForexCatalog.resolveCrossRate(base, quote, it.base, it.rates)
                        }
                        val baseInfo = ForexCatalog.currencyByCode(base)
                        val quoteInfo = ForexCatalog.currencyByCode(quote)
                        val isActive = state.fromCurrency == base && state.toCurrency == quote

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isActive) Color.White.copy(alpha = 0.14f)
                                    else ObsidianVoid.copy(alpha = 0.34f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isActive) NeonElectricBlue.copy(alpha = 0.55f)
                                    else GlassBorderSubtle,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { onSelectCrossPair(base, quote) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${baseInfo.flag}${quoteInfo.flag}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "$base / $quote",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isActive) NeonElectricBlue else TextPrimary
                                    )
                                    Text(
                                        text = "${baseInfo.name} to ${quoteInfo.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = rate?.let {
                                    val decimals = if (quote in ForexCatalog.zeroDecimalCurrencies) 2 else if (quote == "KES" || quote == "ZAR" || quote == "NGN") 2 else 4
                                    String.format(Locale.US, "%,.${decimals}f", it)
                                } ?: "—",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (rate != null) NeonEmerald else TextMuted
                            )
                        }
                    }
                }
            }

            Text(
                text = "Auto-updates live · Rates by ExchangeRate-API (${state.rateSnapshot?.date ?: "connecting"})",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 124.dp)
            )
        }
    }

    pickerTarget?.let { target ->
        CurrencySelectorSheet(
            title = if (target == PickerTarget.FROM) "Select Base Currency" else "Select Quote Currency",
            currencies = availableCurrencies,
            selectedCode = if (target == PickerTarget.FROM) state.fromCurrency else state.toCurrency,
            onDismiss = { pickerTarget = null },
            onSelect = { code ->
                if (target == PickerTarget.FROM) onFromCurrencySelected(code)
                else onToCurrencySelected(code)
                pickerTarget = null
            }
        )
    }
}

@Composable
private fun CurrencyDropdownPill(
    info: CurrencyInfo,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, GlassBorderLight.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = info.flag, style = MaterialTheme.typography.titleMedium)
        Text(
            text = info.code,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = TextPrimary
        )
        Icon(
            imageVector = Icons.Outlined.KeyboardArrowDown,
            contentDescription = "Choose currency",
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySelectorSheet(
    title: String,
    currencies: List<CurrencyInfo>,
    selectedCode: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("All") }
    val regions = remember { listOf("All", "Africa", "Europe", "Americas", "Asia-Pacific", "Middle East") }

    val filtered = remember(search, selectedRegion, currencies) {
        val q = search.trim()
        currencies.filter { info ->
            val regionOk = selectedRegion == "All" || info.region.equals(selectedRegion, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                info.code.contains(q, ignoreCase = true) ||
                info.name.contains(q, ignoreCase = true) ||
                info.region.contains(q, ignoreCase = true)
            regionOk && queryOk
        }
    }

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
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close currency picker",
                        tint = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            GlassTextField(
                value = search,
                onValueChange = { search = it },
                label = "Search ${currencies.size} world currencies",
                placeholder = "KES, Kenyan Shilling, USD, Naira...",
                leadingIcon = Icons.Outlined.Search
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                regions.forEach { region ->
                    GlassPresetChip(
                        label = region,
                        selected = selectedRegion == region,
                        accentColor = NeonElectricBlue,
                        onClick = { selectedRegion = region }
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.code }) { currency ->
                    val isSelected = currency.code.equals(selectedCode, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) Color.White.copy(alpha = 0.16f)
                                else ObsidianVoid.copy(alpha = 0.36f)
                            )
                            .border(
                                1.dp,
                                if (isSelected) GlassBorderLight else GlassBorderSubtle,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelect(currency.code) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = currency.flag, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = currency.code,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isSelected) NeonElectricBlue else TextPrimary
                                )
                                Text(
                                    text = currency.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = currency.symbol.trim(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily
                            ),
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}
