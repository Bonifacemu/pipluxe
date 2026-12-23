package com.example.data.offline

import android.content.Context
import com.example.data.remote.ExchangeRateSnapshot
import com.example.domain.MarketQuote
import com.example.domain.OhlcCandle
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

/**
 * Lightweight on-device JSON cache in app-private storage so PipLuxe remains
 * functional offline for lot sizing, currency conversion, saved markets, and recent charts.
 */
class OfflineCacheStore(context: Context) {
    private val cacheDir = File(context.applicationContext.filesDir, "offline_cache").apply {
        mkdirs()
    }
    private val ratesFile = File(cacheDir, "fx_rates.json")
    private val quotesFile = File(cacheDir, "market_quotes.json")
    private val candlesDir = File(cacheDir, "candles").apply { mkdirs() }

    @Synchronized
    fun saveRates(snapshot: ExchangeRateSnapshot) {
        try {
            val root = loadRatesRoot()
            val entry = JSONObject().apply {
                put("base", snapshot.base)
                put("date", snapshot.date)
                put("lastUpdatedTimeLabel", snapshot.lastUpdatedTimeLabel)
                put("fetchedAtMillis", snapshot.fetchedAtMillis)
                put("sourceLabel", snapshot.sourceLabel)
                val ratesObj = JSONObject()
                snapshot.rates.forEach { (k, v) ->
                    if (v.isFinite() && v > 0.0) ratesObj.put(k, v)
                }
                put("rates", ratesObj)
            }
            root.put(snapshot.base.uppercase(Locale.US), entry)
            root.put("_latestBase", snapshot.base.uppercase(Locale.US))
            ratesFile.writeText(root.toString())
        } catch (_: Exception) {
            // Never crash on cache persistence issues
        }
    }

    @Synchronized
    fun loadRates(baseCurrency: String): ExchangeRateSnapshot? {
        return try {
            val root = loadRatesRoot()
            val key = baseCurrency.uppercase(Locale.US)
            val entry = root.optJSONObject(key) ?: return null
            parseRatesEntry(entry)
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun loadLatestRates(): ExchangeRateSnapshot? {
        return try {
            val root = loadRatesRoot()
            val latestBase = root.optString("_latestBase", "")
            val entry = (if (latestBase.isNotBlank()) root.optJSONObject(latestBase) else null)
                ?: root.keys().asSequence()
                    .filter { it != "_latestBase" }
                    .mapNotNull { root.optJSONObject(it) }
                    .firstOrNull()
                ?: return null
            parseRatesEntry(entry)
        } catch (_: Exception) {
            null
        }
    }

    private fun loadRatesRoot(): JSONObject {
        if (!ratesFile.exists()) return JSONObject()
        val raw = ratesFile.readText()
        if (raw.isBlank()) return JSONObject()
        return JSONObject(raw)
    }

    private fun parseRatesEntry(entry: JSONObject): ExchangeRateSnapshot? {
        val ratesObj = entry.optJSONObject("rates") ?: return null
        val map = mutableMapOf<String, Double>()
        ratesObj.keys().forEach { code ->
            val v = ratesObj.optDouble(code, Double.NaN)
            if (v.isFinite() && v > 0.0) map[code.uppercase(Locale.US)] = v
        }
        if (map.isEmpty()) return null
        return ExchangeRateSnapshot(
            base = entry.optString("base", "USD"),
            date = entry.optString("date", "Cached"),
            lastUpdatedTimeLabel = entry.optString("lastUpdatedTimeLabel", "Offline"),
            rates = map,
            fetchedAtMillis = entry.optLong("fetchedAtMillis", 0L),
            sourceLabel = entry.optString("sourceLabel", "Cached")
        )
    }

    @Synchronized
    fun saveQuotes(quotes: Map<String, MarketQuote>) {
        if (quotes.isEmpty()) return
        try {
            val merged = loadQuotes().toMutableMap()
            merged.putAll(quotes)
            val root = JSONObject()
            merged.forEach { (symbol, q) ->
                val obj = JSONObject().apply {
                    put("symbol", q.symbol)
                    put("price", q.price)
                    put("previousClose", q.previousClose)
                    put("currency", q.currency)
                    put("marketTimeEpochSec", q.marketTimeEpochSec)
                    put("fetchedAtMillis", q.fetchedAtMillis)
                    val spark = JSONArray()
                    q.sparkline.takeLast(40).forEach { value ->
                        if (value.isFinite()) spark.put(value)
                    }
                    put("sparkline", spark)
                }
                root.put(symbol.uppercase(Locale.US), obj)
            }
            quotesFile.writeText(root.toString())
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    @Synchronized
    fun loadQuotes(): Map<String, MarketQuote> {
        return try {
            if (!quotesFile.exists()) return emptyMap()
            val raw = quotesFile.readText()
            if (raw.isBlank()) return emptyMap()
            val root = JSONObject(raw)
            val out = mutableMapOf<String, MarketQuote>()
            root.keys().forEach { key ->
                val obj = root.optJSONObject(key) ?: return@forEach
                val price = obj.optDouble("price", Double.NaN)
                val prev = obj.optDouble("previousClose", price)
                if (!price.isFinite()) return@forEach
                val sparkArr = obj.optJSONArray("sparkline")
                val spark = mutableListOf<Double>()
                if (sparkArr != null) {
                    for (i in 0 until sparkArr.length()) {
                        val v = sparkArr.optDouble(i, Double.NaN)
                        if (v.isFinite()) spark.add(v)
                    }
                }
                val sym = obj.optString("symbol", key).uppercase(Locale.US)
                out[sym] = MarketQuote(
                    symbol = sym,
                    price = price,
                    previousClose = if (prev.isFinite()) prev else price,
                    currency = obj.optString("currency", "USD"),
                    sparkline = if (spark.size >= 2) spark else listOf(prev, price),
                    marketTimeEpochSec = obj.optLong("marketTimeEpochSec", 0L),
                    fetchedAtMillis = obj.optLong("fetchedAtMillis", 0L)
                )
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    @Synchronized
    fun saveCandles(cacheKey: String, candles: List<OhlcCandle>) {
        if (candles.isEmpty()) return
        try {
            val file = candleFile(cacheKey)
            val arr = JSONArray()
            candles.takeLast(180).forEach { c ->
                arr.put(
                    JSONObject().apply {
                        put("t", c.epochSec)
                        put("o", c.open)
                        put("h", c.high)
                        put("l", c.low)
                        put("c", c.close)
                        put("v", c.volume)
                    }
                )
            }
            file.writeText(arr.toString())
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    @Synchronized
    fun loadCandles(cacheKey: String): Pair<Long, List<OhlcCandle>>? {
        return try {
            val file = candleFile(cacheKey)
            if (!file.exists()) return null
            val raw = file.readText()
            if (raw.isBlank()) return null
            val arr = JSONArray(raw)
            val list = mutableListOf<OhlcCandle>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val o = obj.optDouble("o", Double.NaN)
                val h = obj.optDouble("h", Double.NaN)
                val l = obj.optDouble("l", Double.NaN)
                val c = obj.optDouble("c", Double.NaN)
                if (!o.isFinite() || !h.isFinite() || !l.isFinite() || !c.isFinite()) continue
                list.add(
                    OhlcCandle(
                        epochSec = obj.optLong("t", 0L),
                        open = o,
                        high = h,
                        low = l,
                        close = c,
                        volume = obj.optLong("v", 0L)
                    )
                )
            }
            if (list.isEmpty()) null else file.lastModified() to list
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun clearMarketCache() {
        try {
            ratesFile.delete()
            quotesFile.delete()
            candlesDir.listFiles()?.forEach { it.delete() }
        } catch (_: Exception) {
            // Safe no-op
        }
    }

    @Synchronized
    fun cacheSizeBytes(): Long {
        var total = 0L
        if (ratesFile.exists()) total += ratesFile.length()
        if (quotesFile.exists()) total += quotesFile.length()
        candlesDir.listFiles()?.forEach { total += it.length() }
        return total
    }

    private fun candleFile(cacheKey: String): File {
        val safeName = cacheKey.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        return File(candlesDir, "$safeName.json")
    }
}
