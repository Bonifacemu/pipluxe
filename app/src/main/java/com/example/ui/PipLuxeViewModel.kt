package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiChatMessage
import com.example.ai.AiTradePlan
import com.example.ai.TradingAiRepository
import com.example.data.firebase.TradeJournalRepository
import com.example.data.firebase.WatchlistRepository
import com.example.data.model.JournalSummary
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.data.model.UiState
import com.example.data.model.WatchlistItem
import com.example.data.offline.LocalGuestStore
import com.example.data.offline.NetworkMonitor
import com.example.data.offline.OfflineCacheStore
import com.example.data.offline.SyncedSnapshot
import com.example.data.remote.ExchangeRateRepository
import com.example.data.remote.ExchangeRateSnapshot
import com.example.data.remote.MarketQuoteRepository
import com.example.data.settings.AppSettings
import com.example.data.settings.AppSettingsRepository
import com.example.data.settings.LearningProgressRepository
import com.example.data.settings.LearningProgressState
import com.example.data.settings.ThemeMode
import com.example.domain.ChartTimeframe
import com.example.domain.ForexCatalog
import com.example.domain.ForexPair
import com.example.domain.LotCalculationResult
import com.example.domain.MarketCatalog
import com.example.domain.MarketInstrument
import com.example.domain.MarketQuote
import com.example.domain.OhlcCandle
import com.example.domain.TechnicalIndicators
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CloudSyncStatus(
    val isOnline: Boolean = true,
    val hasPendingWrites: Boolean = false,
    val isSyncingNow: Boolean = false,
    val usingCachedRates: Boolean = false,
    val cacheSizeKb: Int = 0
)

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val isDraftingPlan: Boolean = false,
    val pendingTradePlan: AiTradePlan? = null,
    val errorMessage: String? = null
)

data class ChartTerminalUiState(
    val instrument: MarketInstrument? = null,
    val timeframe: ChartTimeframe = ChartTimeframe.M1,
    val candles: List<OhlcCandle> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class MarketsUiState(
    val quotes: Map<String, MarketQuote> = emptyMap(),
    val isLoading: Boolean = false,
    val failedCount: Int = 0,
    val errorMessage: String? = null
)

data class LotCalculatorState(
    val accountBalanceInput: String = "10000",
    val riskPercentInput: String = "1.0",
    val stopLossPipsInput: String = "20",
    val takeProfitPipsInput: String = "40",
    val leverage: Int = 100,
    val selectedPair: ForexPair = ForexCatalog.pairs.first(),
    val accountCurrency: String = "USD",
    val result: LotCalculationResult? = null
)

data class ExchangeConverterState(
    val fromCurrency: String = "EUR",
    val toCurrency: String = "USD",
    val amountInput: String = "1000",
    val unitRate: Double? = null,
    val convertedAmount: Double? = null,
    val rateSnapshot: ExchangeRateSnapshot? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class JournalDraftPrefill(
    val pair: String,
    val lotSize: String,
    val direction: TradeDirection = TradeDirection.BUY,
    val notes: String = ""
)

class PipLuxeViewModel(
    private val journalRepository: TradeJournalRepository,
    private val watchlistRepository: WatchlistRepository,
    private val settingsRepository: AppSettingsRepository? = null,
    private val learningProgressRepository: LearningProgressRepository? = null,
    private val networkMonitor: NetworkMonitor? = null,
    private val offlineCacheStore: OfflineCacheStore? = null,
    private val localGuestStore: LocalGuestStore? = null,
    private val isSignedIn: Boolean = true,
    private val rateRepository: ExchangeRateRepository = ExchangeRateRepository(offlineStore = offlineCacheStore),
    private val marketQuoteRepository: MarketQuoteRepository = MarketQuoteRepository(offlineStore = offlineCacheStore),
    private val aiRepository: TradingAiRepository = TradingAiRepository()
) : ViewModel() {

    private val fallbackSettings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = settingsRepository?.settings ?: fallbackSettings.asStateFlow()

    private val fallbackLearning = MutableStateFlow(LearningProgressState())
    val learningProgress: StateFlow<LearningProgressState> =
        learningProgressRepository?.progress ?: fallbackLearning.asStateFlow()

    private val fallbackOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = networkMonitor?.isOnline ?: fallbackOnline.asStateFlow()

    private val _isSyncingNow = MutableStateFlow(false)
    private val _cacheSizeKb = MutableStateFlow(((offlineCacheStore?.cacheSizeBytes() ?: 0L) / 1024L).toInt())

    private val _lotState = MutableStateFlow(
        settingsRepository?.settings?.value?.let { s ->
            LotCalculatorState(
                accountCurrency = s.defaultAccountCurrency,
                leverage = s.defaultLeverage,
                riskPercentInput = s.defaultRiskPercent
            )
        } ?: LotCalculatorState()
    )
    val lotState: StateFlow<LotCalculatorState> = _lotState.asStateFlow()

    private val _converterState = MutableStateFlow(ExchangeConverterState())
    val converterState: StateFlow<ExchangeConverterState> = _converterState.asStateFlow()

    private val _marketsState = MutableStateFlow(MarketsUiState())
    val marketsState: StateFlow<MarketsUiState> = _marketsState.asStateFlow()

    private val _chartState = MutableStateFlow(ChartTerminalUiState())
    val chartState: StateFlow<ChartTerminalUiState> = _chartState.asStateFlow()

    private val _aiState = MutableStateFlow(AiAssistantUiState())
    val aiState: StateFlow<AiAssistantUiState> = _aiState.asStateFlow()

    private val _journalMessage = MutableStateFlow<String?>(null)
    val journalMessage: StateFlow<String?> = _journalMessage.asStateFlow()

    private val _journalSaving = MutableStateFlow(false)
    val journalSaving: StateFlow<Boolean> = _journalSaving.asStateFlow()

    private val _prefillForJournal = MutableStateFlow<JournalDraftPrefill?>(null)
    val prefillForJournal: StateFlow<JournalDraftPrefill?> = _prefillForJournal.asStateFlow()

    private val watchlistSnapshotFlow: StateFlow<SyncedSnapshot<WatchlistItem>> = if (isSignedIn) {
        watchlistRepository.observeWatchlistWithSync()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(SyncedSnapshot(items = emptyList()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = SyncedSnapshot(items = emptyList())
            )
    } else {
        (localGuestStore?.watchlist ?: MutableStateFlow(emptyList()))
            .map { items -> SyncedSnapshot(items = items, hasPendingWrites = false, isFromCache = true) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = SyncedSnapshot(items = localGuestStore?.watchlist?.value ?: emptyList())
            )
    }

    val watchlistItems: StateFlow<List<WatchlistItem>> = watchlistSnapshotFlow
        .map { it.items }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _tradesPendingWrites = MutableStateFlow(false)

    val tradesState: StateFlow<UiState<List<TradeEntry>>> = if (isSignedIn) {
        journalRepository.observeTradesWithSync()
            .map<SyncedSnapshot<TradeEntry>, UiState<List<TradeEntry>>> { snap ->
                _tradesPendingWrites.value = snap.hasPendingWrites
                UiState.Success(snap.items)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                emit(UiState.Error(rootError.message ?: "Unable to sync your Trading Journal right now."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )
    } else {
        (localGuestStore?.trades ?: MutableStateFlow(emptyList()))
            .map<List<TradeEntry>, UiState<List<TradeEntry>>> { list ->
                _tradesPendingWrites.value = false
                UiState.Success(list)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(localGuestStore?.trades?.value ?: emptyList())
            )
    }

    val syncStatus: StateFlow<CloudSyncStatus> = combine(
        isOnline,
        _tradesPendingWrites,
        watchlistSnapshotFlow,
        _isSyncingNow,
        _converterState
    ) { online, tradesPending, watchSnap, syncing, conv ->
        val cachedRates = conv.rateSnapshot?.sourceLabel?.contains("Offline", ignoreCase = true) == true ||
            conv.rateSnapshot?.sourceLabel?.contains("Cached", ignoreCase = true) == true
        CloudSyncStatus(
            isOnline = online,
            hasPendingWrites = tradesPending || watchSnap.hasPendingWrites,
            isSyncingNow = syncing,
            usingCachedRates = cachedRates,
            cacheSizeKb = _cacheSizeKb.value
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CloudSyncStatus(isOnline = isOnline.value, cacheSizeKb = _cacheSizeKb.value)
    )

    val journalSummary: StateFlow<JournalSummary> = tradesState
        .map { state ->
            if (state is UiState.Success) JournalSummary.fromTrades(state.data)
            else JournalSummary()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = JournalSummary()
        )

    init {
        // Hydrate cached rates & market quotes immediately for instant semi-offline launch
        rateRepository.loadCachedSnapshot("USD")?.let { cached ->
            _converterState.update { state ->
                val rate = ForexCatalog.resolveCrossRate(state.fromCurrency, state.toCurrency, cached.base, cached.rates)
                val amount = state.amountInput.toDoubleOrNull()
                state.copy(
                    rateSnapshot = cached.copy(
                        sourceLabel = if (isOnline.value) cached.sourceLabel else "Cached (Offline)"
                    ),
                    unitRate = rate,
                    convertedAmount = if (amount != null && rate != null) amount * rate else null
                )
            }
        }
        val cachedQuotes = marketQuoteRepository.getCachedQuotes()
        if (cachedQuotes.isNotEmpty()) {
            _marketsState.update { it.copy(quotes = cachedQuotes) }
        }
        recomputeLotSize()
        refreshRates(baseCurrency = "USD", forceRefresh = false)
        refreshMarketQuotes(forceRefresh = false)

        if (isSignedIn && localGuestStore != null) {
            migrateGuestDataIfPresent()
        }

        // Automatically flush pending cloud writes & refresh feeds when connectivity returns
        viewModelScope.launch {
            isOnline
                .drop(1)
                .collect { online ->
                    if (online) {
                        syncNow(showFeedback = true)
                    }
                }
        }
        // Live periodic auto-sync for worldwide FX rates every 3 minutes
        viewModelScope.launch {
            while (true) {
                delay(180_000L)
                if (isOnline.value) {
                    refreshRates(
                        baseCurrency = _converterState.value.rateSnapshot?.base ?: "USD",
                        forceRefresh = true
                    )
                }
            }
        }
        viewModelScope.launch {
            val catalogSymbols = MarketCatalog.allInstruments.map { it.symbol.uppercase() }.toSet()
            watchlistItems.collect { items ->
                val missingCustom = items
                    .map { it.symbol.trim().uppercase() }
                    .filter { it.isNotEmpty() && it !in catalogSymbols && it !in _marketsState.value.quotes }
                    .distinct()
                if (missingCustom.isNotEmpty()) {
                    refreshMarketQuotes(extraSymbols = missingCustom, forceRefresh = false)
                }
            }
        }
    }

    private fun migrateGuestDataIfPresent() {
        val guest = localGuestStore ?: return
        val pendingTrades = guest.peekTradesForMigration()
        val pendingWatchlist = guest.peekWatchlistForMigration()
        if (pendingTrades.isEmpty() && pendingWatchlist.isEmpty()) return

        viewModelScope.launch {
            var migratedCount = 0
            var allTradesOk = true
            for (t in pendingTrades) {
                val res = journalRepository.addTrade(
                    pair = t.pair,
                    direction = t.parsedDirection,
                    entryTime = t.entryTime,
                    exitTime = t.exitTime,
                    lotSize = t.lotSize,
                    profitLoss = t.profitLoss,
                    notes = t.notes,
                    screenshotUri = t.screenshotUri
                )
                if (res.isSuccess) migratedCount++ else allTradesOk = false
            }
            if (allTradesOk && pendingTrades.isNotEmpty()) {
                guest.clearMigratedTrades()
            }

            var allWatchOk = true
            for (w in pendingWatchlist) {
                val res = watchlistRepository.addFavorite(w.toInstrument())
                if (res.isSuccess) migratedCount++ else allWatchOk = false
            }
            if (allWatchOk && pendingWatchlist.isNotEmpty()) {
                guest.clearMigratedWatchlist()
            }

            if (migratedCount > 0) {
                _journalMessage.value = "Backed up $migratedCount local item${if (migratedCount == 1) "" else "s"} to your Google account."
            }
        }
    }

    fun syncNow(showFeedback: Boolean = true) {
        if (_isSyncingNow.value) return
        viewModelScope.launch {
            _isSyncingNow.value = true
            val hadPending = isSignedIn && (_tradesPendingWrites.value || watchlistSnapshotFlow.value.hasPendingWrites)
            val flushed = if (isSignedIn) journalRepository.flushPendingWrites(timeoutMs = 8_000L) else true
            refreshRates(baseCurrency = _converterState.value.rateSnapshot?.base ?: "USD", forceRefresh = true)
            refreshMarketQuotes(forceRefresh = true)
            _cacheSizeKb.value = ((offlineCacheStore?.cacheSizeBytes() ?: 0L) / 1024L).toInt()
            _isSyncingNow.value = false
            if (showFeedback) {
                _journalMessage.value = when {
                    !isOnline.value -> "Still offline · Your changes stay safe on this device."
                    !isSignedIn -> "Live FX & market rates refreshed (Guest Mode)."
                    hadPending && flushed -> "Back online · All pending changes uploaded to cloud."
                    flushed -> "Cloud sync complete."
                    else -> "Sync queued · Will retry automatically when signal improves."
                }
            }
        }
    }

    fun clearOfflineCache() {
        offlineCacheStore?.clearMarketCache()
        _cacheSizeKb.value = 0
        _journalMessage.value = "Cached market & FX data cleared."
    }

    fun markLessonComplete(lessonId: String) {
        learningProgressRepository?.markLessonCompleted(lessonId)
    }

    fun recordQuizScore(lessonId: String, scorePercent: Int, passed: Boolean) {
        learningProgressRepository?.recordQuizScore(lessonId, scorePercent, passed)
    }

    // --- AI Trading Assistant (Firebase AI Logic) ---

    fun sendAiMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _aiState.value.isGenerating) return

        val priorHistory = _aiState.value.messages
        val userMsg = AiChatMessage(
            id = "u_${UUID.randomUUID()}",
            isUser = true,
            text = prompt
        )
        val assistantMsgId = "a_${UUID.randomUUID()}"
        val placeholderMsg = AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _aiState.update {
            it.copy(
                messages = it.messages + userMsg + placeholderMsg,
                isGenerating = true,
                errorMessage = null
            )
        }

        val workspaceContext = buildWorkspaceContext()

        viewModelScope.launch {
            try {
                val reply = aiRepository.streamReply(
                    history = priorHistory,
                    userPrompt = prompt,
                    workspaceContext = workspaceContext,
                    onPartialText = { partial ->
                        _aiState.update { state ->
                            state.copy(
                                messages = state.messages.map { msg ->
                                    if (msg.id == assistantMsgId) {
                                        msg.copy(text = partial, isStreaming = true)
                                    } else msg
                                }
                            )
                        }
                    }
                )
                if (reply.isBlank()) {
                    _aiState.update { state ->
                        state.copy(
                            messages = state.messages.filterNot { it.id == assistantMsgId },
                            isGenerating = false,
                            errorMessage = "The assistant returned an empty response. Please try again."
                        )
                    }
                } else {
                    _aiState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == assistantMsgId) {
                                    msg.copy(text = reply, isStreaming = false)
                                } else msg
                            },
                            isGenerating = false
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("PipLuxeAI", "AI assistant request timed out", e)
                _aiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it },
                        isGenerating = false,
                        errorMessage = "Request timed out. Please check your connection and try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PipLuxeAI", "AI assistant generation failed", e)
                _aiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == assistantMsgId && it.text.isBlank() }
                            .map { if (it.id == assistantMsgId) it.copy(isStreaming = false) else it },
                        isGenerating = false,
                        errorMessage = e.localizedMessage ?: "Unable to reach the AI assistant right now."
                    )
                }
            }
        }
    }

    fun clearAiConversation() {
        if (_aiState.value.isGenerating || _aiState.value.isDraftingPlan) return
        _aiState.value = AiAssistantUiState()
    }

    fun dismissPendingTradePlan() {
        _aiState.update { it.copy(pendingTradePlan = null) }
    }

    fun requestAiTradePlan(
        symbolHint: String? = null,
        marketContextOverride: String? = null
    ) {
        if (_aiState.value.isDraftingPlan || _aiState.value.isGenerating) return
        val chart = _chartState.value
        val resolvedSymbol = symbolHint?.takeIf { it.isNotBlank() }
            ?: chart.instrument?.displayCode
            ?: _lotState.value.selectedPair.label
        val marketCtx = marketContextOverride ?: if (chart.instrument != null && chart.candles.isNotEmpty()) {
            TechnicalIndicators.buildMarketSummaryForAi(chart.instrument, chart.timeframe, chart.candles)
        } else {
            ""
        }
        val accountCtx = buildWorkspaceContext()

        _aiState.update { it.copy(isDraftingPlan = true, errorMessage = null, pendingTradePlan = null) }
        viewModelScope.launch {
            try {
                val plan = aiRepository.generateTradePlan(
                    symbol = resolvedSymbol,
                    marketContext = marketCtx,
                    accountContext = accountCtx
                )
                _aiState.update { it.copy(isDraftingPlan = false, pendingTradePlan = plan) }
            } catch (e: TimeoutCancellationException) {
                Log.e("PipLuxeAI", "Trade plan draft timed out", e)
                _aiState.update {
                    it.copy(
                        isDraftingPlan = false,
                        errorMessage = "Trade plan draft timed out. Please try again."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PipLuxeAI", "Trade plan draft failed", e)
                _aiState.update {
                    it.copy(
                        isDraftingPlan = false,
                        errorMessage = e.localizedMessage ?: "Couldn't generate a trade plan right now."
                    )
                }
            }
        }
    }

    fun analyzeInstrumentWithAi(
        instrument: MarketInstrument,
        timeframe: ChartTimeframe,
        candles: List<OhlcCandle>
    ) {
        if (candles.isNotEmpty()) {
            val summary = TechnicalIndicators.buildMarketSummaryForAi(instrument, timeframe, candles)
            sendAiMessage(
                "Analyze ${instrument.displayCode} (${instrument.name}) on the ${timeframe.label} chart using these real indicators:\n$summary\nGive trend bias, key levels, and one risk management takeaway."
            )
        } else {
            sendAiMessage(
                "Give a concise fundamental, sector, and risk-management overview for ${instrument.name} (${instrument.displayCode} / ${instrument.symbol}). Do not fabricate current share prices."
            )
        }
    }

    fun stageTradePlanForJournal(plan: AiTradePlan) {
        val cleanLots = plan.lotSize.filter { it.isDigit() || it == '.' }.ifBlank { "0.10" }
        val dir = if (plan.direction.equals("SELL", ignoreCase = true)) TradeDirection.SELL else TradeDirection.BUY
        _prefillForJournal.value = JournalDraftPrefill(
            pair = plan.symbol,
            lotSize = cleanLots,
            direction = dir,
            notes = plan.toShareableText()
        )
        _aiState.update { it.copy(pendingTradePlan = null) }
        _journalMessage.value = "Draft staged for review — confirm and save to your journal."
    }

    fun stageTicketForJournal(
        pair: String,
        direction: TradeDirection,
        lots: String,
        notes: String
    ) {
        _prefillForJournal.value = JournalDraftPrefill(
            pair = pair,
            lotSize = lots.filter { it.isDigit() || it == '.' }.ifBlank { "0.10" },
            direction = direction,
            notes = notes
        )
        _journalMessage.value = "Trade ticket staged in your journal."
    }

    // --- Chart Terminal ---

    fun openChart(instrument: MarketInstrument, timeframe: ChartTimeframe = ChartTimeframe.M1) {
        _chartState.value = ChartTerminalUiState(
            instrument = instrument,
            timeframe = timeframe,
            candles = emptyList(),
            isLoading = true,
            errorMessage = null
        )
        loadChartCandles(instrument = instrument, timeframe = timeframe, forceRefresh = false)
    }

    fun selectChartTimeframe(timeframe: ChartTimeframe) {
        val inst = _chartState.value.instrument ?: return
        _chartState.update { it.copy(timeframe = timeframe, isLoading = true, errorMessage = null) }
        loadChartCandles(instrument = inst, timeframe = timeframe, forceRefresh = false)
    }

    fun refreshChartCandles() {
        val inst = _chartState.value.instrument ?: return
        val tf = _chartState.value.timeframe
        _chartState.update { it.copy(isLoading = true, errorMessage = null) }
        loadChartCandles(instrument = inst, timeframe = tf, forceRefresh = true)
    }

    private fun loadChartCandles(
        instrument: MarketInstrument,
        timeframe: ChartTimeframe,
        forceRefresh: Boolean
    ) {
        viewModelScope.launch {
            val result = marketQuoteRepository.fetchCandles(
                symbol = instrument.symbol,
                timeframe = timeframe,
                forceRefresh = forceRefresh
            )
            // Ignore stale responses if user already switched symbol/timeframe
            if (_chartState.value.instrument?.symbol != instrument.symbol ||
                _chartState.value.timeframe != timeframe
            ) return@launch

            result.onSuccess { candles ->
                _chartState.update { it.copy(candles = candles, isLoading = false, errorMessage = null) }
            }.onFailure { err ->
                _chartState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Live candle data unavailable for ${instrument.displayCode}."
                    )
                }
            }
        }
    }

    // --- App Settings ---

    fun setThemeMode(mode: ThemeMode) {
        settingsRepository?.setThemeMode(mode) ?: fallbackSettings.update { it.copy(themeMode = mode) }
    }

    fun setAppLockEnabled(enabled: Boolean) {
        settingsRepository?.setAppLockEnabled(enabled)
    }

    fun savePinAndEnable(pin: String) {
        settingsRepository?.savePinAndEnable(pin)
    }

    fun verifyPin(pin: String): Boolean =
        settingsRepository?.verifyPin(pin) ?: false

    fun setBiometricEnabled(enabled: Boolean) {
        settingsRepository?.setBiometricEnabled(enabled)
    }

    fun saveSecurityQuestion(question: String, answer: String) {
        settingsRepository?.saveSecurityQuestion(question, answer)
    }

    fun verifySecurityAnswer(answer: String): Boolean =
        settingsRepository?.verifySecurityAnswer(answer) ?: false

    fun clearSecurityQuestion() {
        settingsRepository?.clearSecurityQuestion()
    }

    fun clearPin() {
        settingsRepository?.clearPin()
    }

    fun clearAllLocks() {
        settingsRepository?.clearAllLocks()
    }

    fun setLockOnResume(enabled: Boolean) {
        settingsRepository?.setLockOnResume(enabled)
    }

    fun setDefaultAccountCurrency(code: String) {
        settingsRepository?.setDefaultAccountCurrency(code)
        onAccountCurrencySelected(code)
    }

    fun setDefaultLeverage(leverage: Int) {
        settingsRepository?.setDefaultLeverage(leverage)
        onLeverageSelected(leverage)
    }

    fun setDefaultRiskPercent(risk: String) {
        settingsRepository?.setDefaultRiskPercent(risk)
        onRiskPercentChange(risk)
    }

    private fun buildWorkspaceContext(): String {
        val lot = _lotState.value
        val conv = _converterState.value
        val sum = journalSummary.value
        val snap = conv.rateSnapshot
        val kesRate = snap?.let { ForexCatalog.resolveCrossRate("USD", "KES", it.base, it.rates) }
        val watchCodes = watchlistItems.value.take(12).joinToString(", ") { "${it.displayCode} (${it.category})" }

        return buildString {
            appendLine("Account Currency: ${lot.accountCurrency}, Balance: ${lot.accountBalanceInput}, Risk %: ${lot.riskPercentInput}")
            appendLine("Selected Pair: ${lot.selectedPair.label}, SL pips: ${lot.stopLossPipsInput}, TP pips: ${lot.takeProfitPipsInput}, Leverage: 1:${lot.leverage}")
            lot.result?.let {
                appendLine("Calculated Lot Size: ${String.format(java.util.Locale.US, "%.2f", it.recommendedLots)} std lots, Risk Amt: ${ForexCatalog.formatMoney(it.amountAtRisk, lot.accountCurrency)}")
            }
            conv.unitRate?.let {
                appendLine("Converter: ${conv.amountInput} ${conv.fromCurrency} -> ${conv.toCurrency} at live rate ${String.format(java.util.Locale.US, "%.4f", it)}")
            }
            kesRate?.let {
                appendLine("Live USD/KES rate: ${String.format(java.util.Locale.US, "%.2f", it)} (updated ${snap.date})")
            }
            if (watchCodes.isNotBlank()) {
                appendLine("User Watchlist: $watchCodes")
            }
            appendLine("Journal Summary: ${sum.totalWins} wins, ${sum.totalLosses} losses, Net P&L: ${String.format(java.util.Locale.US, "%.2f", sum.netProfit)}")
        }.trim()
    }

    // --- Markets & Watchlist ---

    fun refreshMarketQuotes(
        extraSymbols: List<String> = emptyList(),
        forceRefresh: Boolean = true
    ) {
        viewModelScope.launch {
            _marketsState.update { it.copy(isLoading = true, errorMessage = null) }
            val symbols = (MarketCatalog.allInstruments.map { it.symbol } +
                watchlistItems.value.map { it.symbol } +
                extraSymbols).distinct()
            val batch = marketQuoteRepository.fetchQuotes(symbols, forceRefresh = forceRefresh)
            _marketsState.update { prev ->
                prev.copy(
                    quotes = prev.quotes + batch.quotes,
                    isLoading = false,
                    failedCount = batch.failedCount,
                    errorMessage = if (batch.quotes.isEmpty() && batch.failedCount > 0) {
                        "Unable to reach live commodity & index quotes right now. Check your connection and retry."
                    } else null
                )
            }
        }
    }

    fun toggleWatchlistFavorite(instrument: MarketInstrument) {
        val isSaved = watchlistItems.value.any {
            it.symbol.equals(instrument.symbol, ignoreCase = true)
        }
        if (!isSignedIn) {
            val guest = localGuestStore ?: return
            if (isSaved) {
                guest.removeFavorite(instrument.symbol)
                _journalMessage.value = "Removed ${instrument.displayCode} from watchlist (saved on device)."
            } else {
                guest.addFavorite(instrument)
                _journalMessage.value = "Added ${instrument.displayCode} to watchlist (saved on device)."
            }
            return
        }
        viewModelScope.launch {
            val result = if (isSaved) {
                watchlistRepository.removeFavorite(instrument.symbol)
            } else {
                watchlistRepository.addFavorite(instrument)
            }
            result.onSuccess { outcome ->
                val suffix = if (outcome.syncedToCloud) "" else " (saved offline · syncs when online)"
                _journalMessage.value = if (isSaved) {
                    "Removed ${instrument.displayCode} from watchlist$suffix."
                } else {
                    "Added ${instrument.displayCode} to watchlist$suffix."
                }
            }.onFailure { err ->
                _journalMessage.value = err.localizedMessage ?: "Couldn't update watchlist."
            }
        }
    }

    fun addCustomWatchlistInstrument(instrument: MarketInstrument) {
        if (!isSignedIn) {
            localGuestStore?.addFavorite(instrument)
            _journalMessage.value = "Added ${instrument.displayCode} to watchlist (saved on device)."
            refreshMarketQuotes(extraSymbols = listOf(instrument.symbol), forceRefresh = true)
            return
        }
        viewModelScope.launch {
            val result = watchlistRepository.addFavorite(instrument)
            result.onSuccess { outcome ->
                _journalMessage.value = if (outcome.syncedToCloud) {
                    "Added ${instrument.displayCode} to watchlist."
                } else {
                    "Added ${instrument.displayCode} offline · Syncs when online."
                }
                refreshMarketQuotes(extraSymbols = listOf(instrument.symbol), forceRefresh = true)
            }.onFailure { err ->
                _journalMessage.value = err.localizedMessage ?: "Couldn't add symbol."
            }
        }
    }

    // --- Live Exchange Rates ---

    fun refreshRates(baseCurrency: String = _converterState.value.fromCurrency, forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _converterState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = rateRepository.fetchLatestRates(baseCurrency = baseCurrency, forceRefresh = forceRefresh)
            result.onSuccess { snapshot ->
                _converterState.update { state ->
                    val rate = ForexCatalog.resolveCrossRate(
                        from = state.fromCurrency,
                        to = state.toCurrency,
                        rateBase = snapshot.base,
                        rates = snapshot.rates
                    )
                    val amount = state.amountInput.toDoubleOrNull()
                    state.copy(
                        rateSnapshot = snapshot,
                        unitRate = rate,
                        convertedAmount = if (amount != null && rate != null) amount * rate else null,
                        isLoading = false,
                        errorMessage = null
                    )
                }
                recomputeLotSize()
                _cacheSizeKb.value = ((offlineCacheStore?.cacheSizeBytes() ?: 0L) / 1024L).toInt()
            }.onFailure { err ->
                _converterState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = err.localizedMessage ?: "Couldn't reach live FX rates. Check your connection."
                    )
                }
                recomputeLotSize()
            }
        }
    }

    // --- Lot Size Calculator ---

    fun onBalanceChange(raw: String) {
        val cleaned = sanitizeDecimalInput(raw)
        _lotState.update { it.copy(accountBalanceInput = cleaned) }
        recomputeLotSize()
    }

    fun onRiskPercentChange(raw: String) {
        val cleaned = sanitizeDecimalInput(raw)
        _lotState.update { it.copy(riskPercentInput = cleaned) }
        recomputeLotSize()
    }

    fun onStopLossChange(raw: String) {
        val cleaned = sanitizeDecimalInput(raw)
        _lotState.update { it.copy(stopLossPipsInput = cleaned) }
        recomputeLotSize()
    }

    fun onTakeProfitChange(raw: String) {
        val cleaned = sanitizeDecimalInput(raw)
        _lotState.update { it.copy(takeProfitPipsInput = cleaned) }
        recomputeLotSize()
    }

    fun applyRiskRewardPreset(ratio: Double) {
        val sl = _lotState.value.stopLossPipsInput.toDoubleOrNull() ?: return
        if (sl <= 0.0) return
        val tp = sl * ratio
        val formatted = if (tp % 1.0 == 0.0) tp.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", tp)
        _lotState.update { it.copy(takeProfitPipsInput = formatted) }
        recomputeLotSize()
    }

    fun onLeverageSelected(leverage: Int) {
        _lotState.update { it.copy(leverage = leverage) }
        recomputeLotSize()
    }

    fun onPairSelected(pair: ForexPair) {
        _lotState.update { it.copy(selectedPair = pair) }
        recomputeLotSize()
    }

    fun onAccountCurrencySelected(currency: String) {
        _lotState.update { it.copy(accountCurrency = currency) }
        recomputeLotSize()
    }

    private fun recomputeLotSize() {
        val state = _lotState.value
        val balance = state.accountBalanceInput.toDoubleOrNull() ?: 0.0
        val risk = state.riskPercentInput.toDoubleOrNull() ?: 0.0
        val stopLoss = state.stopLossPipsInput.toDoubleOrNull() ?: 0.0
        val takeProfit = state.takeProfitPipsInput.toDoubleOrNull()
        val snapshot = _converterState.value.rateSnapshot

        val computed = if (snapshot != null) {
            ForexCatalog.calculateLotSize(
                accountBalance = balance,
                riskPercent = risk,
                stopLossPips = stopLoss,
                pair = state.selectedPair,
                accountCurrency = state.accountCurrency,
                rateBase = snapshot.base,
                rates = snapshot.rates,
                takeProfitPips = takeProfit,
                leverage = state.leverage
            )
        } else if (state.selectedPair.quote.equals(state.accountCurrency, ignoreCase = true)) {
            ForexCatalog.calculateLotSize(
                accountBalance = balance,
                riskPercent = risk,
                stopLossPips = stopLoss,
                pair = state.selectedPair,
                accountCurrency = state.accountCurrency,
                rateBase = state.accountCurrency,
                rates = mapOf(state.accountCurrency to 1.0),
                takeProfitPips = takeProfit,
                leverage = state.leverage
            )
        } else {
            null
        }
        _lotState.update { it.copy(result = computed) }
    }

    fun stageCurrentLotForJournal() {
        val state = _lotState.value
        val lot = state.result?.recommendedLots ?: return
        _prefillForJournal.value = JournalDraftPrefill(
            pair = state.selectedPair.label,
            lotSize = String.format(java.util.Locale.US, "%.2f", lot.coerceAtLeast(0.01))
        )
    }

    fun consumeJournalPrefill(): JournalDraftPrefill? {
        val value = _prefillForJournal.value
        _prefillForJournal.value = null
        return value
    }

    // --- Exchange Rate Converter ---

    fun onConvertAmountChange(raw: String) {
        val cleaned = sanitizeDecimalInput(raw)
        _converterState.update { state ->
            val amount = cleaned.toDoubleOrNull()
            state.copy(
                amountInput = cleaned,
                convertedAmount = if (amount != null && state.unitRate != null) amount * state.unitRate else null
            )
        }
    }

    fun onFromCurrencySelected(code: String) {
        _converterState.update { state ->
            val snapshot = state.rateSnapshot
            val rate = snapshot?.let {
                ForexCatalog.resolveCrossRate(code, state.toCurrency, it.base, it.rates)
            }
            val amount = state.amountInput.toDoubleOrNull()
            state.copy(
                fromCurrency = code,
                unitRate = rate,
                convertedAmount = if (amount != null && rate != null) amount * rate else null
            )
        }
        if (_converterState.value.unitRate == null) {
            refreshRates(baseCurrency = code, forceRefresh = false)
        }
    }

    fun onToCurrencySelected(code: String) {
        _converterState.update { state ->
            val snapshot = state.rateSnapshot
            val rate = snapshot?.let {
                ForexCatalog.resolveCrossRate(state.fromCurrency, code, it.base, it.rates)
            }
            val amount = state.amountInput.toDoubleOrNull()
            state.copy(
                toCurrency = code,
                unitRate = rate,
                convertedAmount = if (amount != null && rate != null) amount * rate else null
            )
        }
    }

    fun setConverterPair(from: String, to: String) {
        _converterState.update { state ->
            val snapshot = state.rateSnapshot
            val rate = snapshot?.let {
                ForexCatalog.resolveCrossRate(from, to, it.base, it.rates)
            }
            val amount = state.amountInput.toDoubleOrNull()
            state.copy(
                fromCurrency = from,
                toCurrency = to,
                unitRate = rate,
                convertedAmount = if (amount != null && rate != null) amount * rate else null
            )
        }
    }

    fun swapCurrencies() {
        _converterState.update { state ->
            val newFrom = state.toCurrency
            val newTo = state.fromCurrency
            val rate = state.rateSnapshot?.let {
                ForexCatalog.resolveCrossRate(newFrom, newTo, it.base, it.rates)
            }
            val amount = state.amountInput.toDoubleOrNull()
            state.copy(
                fromCurrency = newFrom,
                toCurrency = newTo,
                unitRate = rate,
                convertedAmount = if (amount != null && rate != null) amount * rate else null
            )
        }
    }

    // --- Trading Journal CRUD ---

    fun addTrade(
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String,
        onComplete: () -> Unit
    ) {
        if (!isSignedIn) {
            localGuestStore?.addTrade(
                pair = pair,
                direction = direction,
                entryTime = entryTime,
                exitTime = exitTime,
                lotSize = lotSize,
                profitLoss = profitLoss,
                notes = notes,
                screenshotUri = screenshotUri
            )
            _journalMessage.value = "Trade saved locally on device (Guest Mode)."
            onComplete()
            return
        }
        viewModelScope.launch {
            _journalSaving.value = true
            val res = journalRepository.addTrade(
                pair = pair,
                direction = direction,
                entryTime = entryTime,
                exitTime = exitTime,
                lotSize = lotSize,
                profitLoss = profitLoss,
                notes = notes,
                screenshotUri = screenshotUri
            )
            _journalSaving.value = false
            res.onSuccess { outcome ->
                _journalMessage.value = if (outcome.syncedToCloud) {
                    "Trade logged to your journal."
                } else {
                    "Trade saved offline · Will upload to cloud when online."
                }
                onComplete()
            }.onFailure { err ->
                _journalMessage.value = err.localizedMessage ?: "Failed to save trade."
            }
        }
    }

    fun updateTrade(
        tradeId: String,
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String,
        onComplete: () -> Unit
    ) {
        if (!isSignedIn) {
            localGuestStore?.updateTrade(
                tradeId = tradeId,
                pair = pair,
                direction = direction,
                entryTime = entryTime,
                exitTime = exitTime,
                lotSize = lotSize,
                profitLoss = profitLoss,
                notes = notes,
                screenshotUri = screenshotUri
            )
            _journalMessage.value = "Trade updated on device."
            onComplete()
            return
        }
        viewModelScope.launch {
            _journalSaving.value = true
            val res = journalRepository.updateTrade(
                tradeId = tradeId,
                pair = pair,
                direction = direction,
                entryTime = entryTime,
                exitTime = exitTime,
                lotSize = lotSize,
                profitLoss = profitLoss,
                notes = notes,
                screenshotUri = screenshotUri
            )
            _journalSaving.value = false
            res.onSuccess { outcome ->
                _journalMessage.value = if (outcome.syncedToCloud) {
                    "Trade updated."
                } else {
                    "Update saved offline · Will sync when online."
                }
                onComplete()
            }.onFailure { err ->
                _journalMessage.value = err.localizedMessage ?: "Failed to update trade."
            }
        }
    }

    fun deleteTrade(tradeId: String) {
        if (!isSignedIn) {
            localGuestStore?.deleteTrade(tradeId)
            _journalMessage.value = "Trade deleted from device."
            return
        }
        viewModelScope.launch {
            val res = journalRepository.deleteTrade(tradeId)
            res.onSuccess { outcome ->
                _journalMessage.value = if (outcome.syncedToCloud) {
                    "Trade deleted."
                } else {
                    "Delete queued offline · Will sync when online."
                }
            }.onFailure { err ->
                _journalMessage.value = err.localizedMessage ?: "Failed to delete trade."
            }
        }
    }

    suspend fun persistScreenshot(uri: Uri): Result<String> =
        journalRepository.persistPickedScreenshot(uri)

    fun clearJournalMessage() {
        _journalMessage.value = null
    }

    private fun sanitizeDecimalInput(input: String): String {
        val filtered = input.filter { it.isDigit() || it == '.' }
        val firstDot = filtered.indexOf('.')
        if (firstDot == -1) return filtered.take(12)
        val before = filtered.substring(0, firstDot + 1)
        val after = filtered.substring(firstDot + 1).replace(".", "").take(6)
        return (before + after).take(14)
    }
}
