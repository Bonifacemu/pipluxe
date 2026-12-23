package com.example.data.offline

import android.content.Context
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.data.model.WatchlistItem
import com.example.domain.MarketCatalog
import com.example.domain.MarketInstrument
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Durable on-device JSON store for Guest (no-login) mode.
 * Allows traders to log journal entries and save watchlists immediately with zero account;
 * entries can be automatically uploaded to Firestore if the user later signs in with Google.
 */
class LocalGuestStore(context: Context) {
    private val dir = File(context.applicationContext.filesDir, "local_guest").apply { mkdirs() }
    private val tradesFile = File(dir, "guest_trades.json")
    private val watchlistFile = File(dir, "guest_watchlist.json")

    private val _trades = MutableStateFlow(loadTradesFromDisk())
    val trades: StateFlow<List<TradeEntry>> = _trades.asStateFlow()

    private val _watchlist = MutableStateFlow(loadWatchlistFromDisk())
    val watchlist: StateFlow<List<WatchlistItem>> = _watchlist.asStateFlow()

    @Synchronized
    fun addTrade(
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ): TradeEntry {
        val now = Timestamp.now()
        val entry = TradeEntry(
            id = "local_${UUID.randomUUID().toString().replace("-", "").take(16)}",
            userId = "guest",
            pair = pair.trim().uppercase(),
            direction = direction.name,
            entryTime = entryTime.trim(),
            exitTime = exitTime.trim(),
            lotSize = lotSize,
            profitLoss = profitLoss,
            notes = notes.trim(),
            screenshotUri = screenshotUri.trim(),
            createdAt = now,
            updatedAt = now
        )
        val next = listOf(entry) + _trades.value
        _trades.value = next
        saveTradesToDisk(next)
        return entry
    }

    @Synchronized
    fun updateTrade(
        tradeId: String,
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ) {
        val now = Timestamp.now()
        val next = _trades.value.map { existing ->
            if (existing.id == tradeId) {
                existing.copy(
                    pair = pair.trim().uppercase(),
                    direction = direction.name,
                    entryTime = entryTime.trim(),
                    exitTime = exitTime.trim(),
                    lotSize = lotSize,
                    profitLoss = profitLoss,
                    notes = notes.trim(),
                    screenshotUri = screenshotUri.trim(),
                    updatedAt = now
                )
            } else existing
        }
        _trades.value = next
        saveTradesToDisk(next)
    }

    @Synchronized
    fun deleteTrade(tradeId: String) {
        val next = _trades.value.filterNot { it.id == tradeId }
        _trades.value = next
        saveTradesToDisk(next)
    }

    @Synchronized
    fun addFavorite(instrument: MarketInstrument) {
        val cleanSymbol = instrument.symbol.trim().uppercase()
        if (_watchlist.value.any { it.symbol.equals(cleanSymbol, ignoreCase = true) }) return
        val item = WatchlistItem(
            id = MarketCatalog.toSafeDocId(cleanSymbol),
            userId = "guest",
            symbol = cleanSymbol,
            displayCode = instrument.displayCode.trim().uppercase(),
            name = instrument.name.trim(),
            category = instrument.category.name,
            createdAt = Timestamp.now()
        )
        val next = listOf(item) + _watchlist.value
        _watchlist.value = next
        saveWatchlistToDisk(next)
    }

    @Synchronized
    fun removeFavorite(symbol: String) {
        val clean = symbol.trim().uppercase()
        val next = _watchlist.value.filterNot { it.symbol.equals(clean, ignoreCase = true) }
        _watchlist.value = next
        saveWatchlistToDisk(next)
    }

    @Synchronized
    fun peekTradesForMigration(): List<TradeEntry> = _trades.value

    @Synchronized
    fun peekWatchlistForMigration(): List<WatchlistItem> = _watchlist.value

    @Synchronized
    fun clearMigratedTrades() {
        _trades.value = emptyList()
        tradesFile.delete()
    }

    @Synchronized
    fun clearMigratedWatchlist() {
        _watchlist.value = emptyList()
        watchlistFile.delete()
    }

    private fun saveTradesToDisk(list: List<TradeEntry>) {
        try {
            val arr = JSONArray()
            list.forEach { t ->
                arr.put(
                    JSONObject().apply {
                        put("id", t.id)
                        put("pair", t.pair)
                        put("direction", t.direction)
                        put("entryTime", t.entryTime)
                        put("exitTime", t.exitTime)
                        put("lotSize", t.lotSize)
                        put("profitLoss", t.profitLoss)
                        put("notes", t.notes)
                        put("screenshotUri", t.screenshotUri)
                        put("createdAtSec", t.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L))
                    }
                )
            }
            tradesFile.writeText(arr.toString())
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    private fun loadTradesFromDisk(): List<TradeEntry> {
        return try {
            if (!tradesFile.exists()) return emptyList()
            val raw = tradesFile.readText()
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val sec = o.optLong("createdAtSec", System.currentTimeMillis() / 1000L)
                    val ts = Timestamp(sec, 0)
                    add(
                        TradeEntry(
                            id = o.optString("id", "local_$i"),
                            userId = "guest",
                            pair = o.optString("pair", "EUR/USD"),
                            direction = o.optString("direction", TradeDirection.BUY.name),
                            entryTime = o.optString("entryTime", ""),
                            exitTime = o.optString("exitTime", ""),
                            lotSize = o.optDouble("lotSize", 0.01),
                            profitLoss = o.optDouble("profitLoss", 0.0),
                            notes = o.optString("notes", ""),
                            screenshotUri = o.optString("screenshotUri", ""),
                            createdAt = ts,
                            updatedAt = ts
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveWatchlistToDisk(list: List<WatchlistItem>) {
        try {
            val arr = JSONArray()
            list.forEach { w ->
                arr.put(
                    JSONObject().apply {
                        put("id", w.id)
                        put("symbol", w.symbol)
                        put("displayCode", w.displayCode)
                        put("name", w.name)
                        put("category", w.category)
                        put("createdAtSec", w.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L))
                    }
                )
            }
            watchlistFile.writeText(arr.toString())
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    private fun loadWatchlistFromDisk(): List<WatchlistItem> {
        return try {
            if (!watchlistFile.exists()) return emptyList()
            val raw = watchlistFile.readText()
            if (raw.isBlank()) return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val sec = o.optLong("createdAtSec", System.currentTimeMillis() / 1000L)
                    add(
                        WatchlistItem(
                            id = o.optString("id", ""),
                            userId = "guest",
                            symbol = o.optString("symbol", ""),
                            displayCode = o.optString("displayCode", ""),
                            name = o.optString("name", ""),
                            category = o.optString("category", "COMMODITY"),
                            createdAt = Timestamp(sec, 0)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
