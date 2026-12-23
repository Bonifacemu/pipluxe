package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.domain.ForexCatalog
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonPrimaryButton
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeFormSheet(
    existingTrade: TradeEntry?,
    initialPair: String,
    initialLotSize: String,
    initialDirection: TradeDirection = TradeDirection.BUY,
    initialNotes: String = "",
    isSaving: Boolean,
    onPersistScreenshot: suspend (Uri) -> Result<String>,
    onDismiss: () -> Unit,
    onSubmit: (
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val nowLabel = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
    }

    var pair by remember { mutableStateOf(existingTrade?.pair ?: initialPair.ifBlank { "EUR/USD" }) }
    var direction by remember { mutableStateOf(existingTrade?.parsedDirection ?: initialDirection) }
    var entryTime by remember { mutableStateOf(existingTrade?.entryTime?.ifBlank { nowLabel } ?: nowLabel) }
    var exitTime by remember { mutableStateOf(existingTrade?.exitTime?.ifBlank { nowLabel } ?: nowLabel) }
    var lotSize by remember {
        mutableStateOf(
            existingTrade?.let { String.format(Locale.US, "%.2f", it.lotSize) }
                ?: initialLotSize.ifBlank { "0.10" }
        )
    }
    var isLossEntry by remember { mutableStateOf((existingTrade?.profitLoss ?: 0.0) < 0.0) }
    var profitLossAbs by remember {
        mutableStateOf(
            existingTrade?.let { String.format(Locale.US, "%.2f", abs(it.profitLoss)) } ?: ""
        )
    }
    var notes by remember { mutableStateOf(existingTrade?.notes ?: initialNotes) }
    var screenshotUri by remember { mutableStateOf(existingTrade?.screenshotUri ?: "") }
    var formError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = onPersistScreenshot(uri)
                res.onSuccess { savedUri ->
                    screenshotUri = savedUri
                    formError = null
                }.onFailure { err ->
                    formError = err.localizedMessage ?: "Couldn't attach chart screenshot."
                }
            }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existingTrade == null) "Log Trade Entry" else "Edit Trade Entry",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close trade form",
                        tint = TextSecondary
                    )
                }
            }

            // Quick currency pair chips + editable field
            GlassTextField(
                value = pair,
                onValueChange = { pair = it.uppercase().take(15) },
                label = "Currency Pair",
                placeholder = "EUR/USD",
                isNumeric = true,
                modifier = Modifier.testTag("journal_pair_input")
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ForexCatalog.pairs.take(7).forEach { p ->
                    GlassPresetChip(
                        label = p.label,
                        selected = pair.equals(p.label, ignoreCase = true),
                        accentColor = NeonPurple,
                        onClick = { pair = p.label }
                    )
                }
            }

            // BUY / SELL direction toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DirectionToggleButton(
                    label = "BUY / LONG",
                    selected = direction == TradeDirection.BUY,
                    accent = NeonEmerald,
                    onClick = { direction = TradeDirection.BUY },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("direction_buy_button")
                )
                DirectionToggleButton(
                    label = "SELL / SHORT",
                    selected = direction == TradeDirection.SELL,
                    accent = NeonRose,
                    onClick = { direction = TradeDirection.SELL },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("direction_sell_button")
                )
            }

            // Entry & Exit Times
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassTextField(
                    value = entryTime,
                    onValueChange = { entryTime = it.take(40) },
                    label = "Entry Time",
                    leadingIcon = Icons.Outlined.Schedule,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("entry_time_input")
                )
                GlassTextField(
                    value = exitTime,
                    onValueChange = { exitTime = it.take(40) },
                    label = "Exit Time",
                    leadingIcon = Icons.Outlined.Schedule,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exit_time_input")
                )
            }

            // Lot Size & Profit/Loss sign toggle
            GlassTextField(
                value = lotSize,
                onValueChange = { raw ->
                    lotSize = raw.filter { it.isDigit() || it == '.' }.take(10)
                },
                label = "Lot Size (Standard)",
                suffixText = "lots",
                isNumeric = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.testTag("journal_lot_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DirectionToggleButton(
                    label = "WIN +",
                    selected = !isLossEntry,
                    accent = NeonEmerald,
                    onClick = { isLossEntry = false },
                    modifier = Modifier
                        .weight(0.55f)
                        .testTag("pnl_win_toggle")
                )
                DirectionToggleButton(
                    label = "LOSS -",
                    selected = isLossEntry,
                    accent = NeonRose,
                    onClick = { isLossEntry = true },
                    modifier = Modifier
                        .weight(0.55f)
                        .testTag("pnl_loss_toggle")
                )
            }

            GlassTextField(
                value = profitLossAbs,
                onValueChange = { raw ->
                    profitLossAbs = raw.filter { it.isDigit() || it == '.' }.take(12)
                },
                label = if (isLossEntry) "Loss Amount" else "Profit Amount",
                prefixText = if (isLossEntry) "-$" else "+$",
                isNumeric = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.testTag("journal_pnl_input")
            )

            // Zero-permission Chart Screenshot Upload Field
            Text(
                text = "Chart Screenshot (Optional)",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (screenshotUri.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, NeonElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = screenshotUri,
                        contentDescription = "Attached chart screenshot preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianVoid.copy(alpha = 0.8f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = "Replace screenshot",
                                tint = NeonElectricBlue
                            )
                        }
                        IconButton(
                            onClick = { screenshotUri = "" },
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianVoid.copy(alpha = 0.8f))
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove screenshot",
                                tint = NeonRose
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianVoid.copy(alpha = 0.45f))
                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .padding(horizontal = 16.dp)
                        .testTag("attach_screenshot_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = NeonElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Attach Chart Screenshot",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonElectricBlue
                    )
                }
            }

            // Personal Notes
            GlassTextField(
                value = notes,
                onValueChange = { notes = it.take(2000) },
                label = "Personal Notes",
                placeholder = "Setup, emotions, session context, lessons learned...",
                leadingIcon = Icons.Outlined.EditNote,
                singleLine = false,
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.testTag("journal_notes_input")
            )

            if (formError != null) {
                Text(
                    text = formError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonRose
                )
            }

            NeonPrimaryButton(
                text = if (existingTrade == null) "Save Trade Entry" else "Update Trade Entry",
                leadingIcon = Icons.Outlined.Save,
                isLoading = isSaving,
                enabled = !isSaving,
                onClick = {
                    val cleanPair = pair.trim().uppercase()
                    val parsedLots = lotSize.toDoubleOrNull()
                    val parsedPnlAbs = profitLossAbs.toDoubleOrNull()

                    when {
                        cleanPair.length < 3 -> formError = "Enter a valid currency pair (e.g. EUR/USD)."
                        entryTime.isBlank() || exitTime.isBlank() -> formError = "Entry and exit times are required."
                        parsedLots == null || parsedLots <= 0.0 || parsedLots > 10_000.0 ->
                            formError = "Enter a valid lot size between 0.01 and 10,000."
                        parsedPnlAbs == null -> formError = "Enter a valid profit or loss amount."
                        else -> {
                            val signedPnl = if (isLossEntry) -abs(parsedPnlAbs) else abs(parsedPnlAbs)
                            formError = null
                            onSubmit(
                                cleanPair,
                                direction,
                                entryTime.trim(),
                                exitTime.trim(),
                                parsedLots,
                                signedPnl,
                                notes.trim(),
                                screenshotUri.trim()
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_trade_button")
            )
        }
    }
}

@Composable
private fun DirectionToggleButton(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) accent.copy(alpha = 0.22f)
                else ObsidianVoid.copy(alpha = 0.48f)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) accent.copy(alpha = 0.8f) else GlassBorderSubtle,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) accent else TextMuted
        )
    }
}
