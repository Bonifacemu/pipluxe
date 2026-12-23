package com.example.data.remote

import com.example.data.offline.OfflineCacheStore
import com.example.domain.ChartTimeframe
import com.example.domain.MarketQuote
import com.example.domain.OhlcCandle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

data class MarketQuotesBatchResult(
    val quotes: Map<String, MarketQuote>,
    val failedCount: Int,
    val usedOfflineCache: Boolean = false
)

class MarketQuoteRepository(
    private val api: MarketQuoteApi = MarketQuoteApi.create(),
    private val offlineStore: OfflineCacheStore? = null
) {
    private val cache = ConcurrentHashMap<String, MarketQuote>()
    private val candleCache = ConcurrentHashMap<String, Pair<Long, List<OhlcCandle>>>()
    private val semaphore = Semaphore(permits = 5)

    init {
        offlineStore?.loadQuotes()?.let { diskQuotes ->
            cache.putAll(diskQuotes)
        }
    }

    fun getCachedQuotes(): Map<String, MarketQuote> = cache.toMap()

    suspend fun fetchQuotes(
        symbols: List<String>,
        forceRefresh: Boolean = false
    ): MarketQuotesBatchResult = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val uniqueSymbols = symbols.map { it.trim().uppercase() }.filter { it.isNotEmpty() }.distinct()
        var failures = 0
        var freshFetched = 0

        val results = uniqueSymbols.map { symbol ->
            async {
                val cached = cache[symbol]
                if (!forceRefresh && cached != null && (now - cached.fetchedAtMillis) < 60_000L) {
                    return@async symbol to cached
                }
                semaphore.withPermit {
                    val candidates = symbolCandidates(symbol)
                    var resolved: MarketQuote? = null
                    for (candidate in candidates) {
                        resolved = fetchSingleQuote(canonicalSymbol = symbol, querySymbol = candidate, now = now)
                        if (resolved != null) break
                    }
                    if (resolved != null) {
                        cache[symbol] = resolved
                        freshFetched++
                    }
                    symbol to resolved
                }
            }
        }.awaitAll()

        val freshMap = mutableMapOf<String, MarketQuote>()
        val output = mutableMapOf<String, MarketQuote>()
        for ((symbol, quote) in results) {
            if (quote != null) {
                output[symbol] = quote
                freshMap[symbol] = quote
            } else {
                failures++
                cache[symbol]?.let { stale ->
                    output[symbol] = stale
                }
            }
        }
        if (freshMap.isNotEmpty()) {
            offlineStore?.saveQuotes(freshMap)
        }
        MarketQuotesBatchResult(
            quotes = output,
            failedCount = failures,
            usedOfflineCache = freshFetched == 0 && output.isNotEmpty()
        )
    }

    suspend fun fetchCandles(
        symbol: String,
        timeframe: ChartTimeframe,
        forceRefresh: Boolean = false
    ): Result<List<OhlcCandle>> = withContext(Dispatchers.IO) {
        val canonical = symbol.trim().uppercase()
        val cacheKey = "$canonical|${timeframe.name}"
        val now = System.currentTimeMillis()
        val cached = candleCache[cacheKey] ?: offlineStore?.loadCandles(cacheKey)?.also {
            candleCache[cacheKey] = it
        }
        if (!forceRefresh && cached != null && (now - cached.first) < 60_000L) {
            return@withContext Result.success(cached.second)
        }

        val candidates = symbolCandidates(canonical)
        val rangeAttempts = listOf(
            timeframe.apiRange to timeframe.apiInterval,
            "3mo" to "1d",
            "1y" to "1wk"
        ).distinct()

        for (candidate in candidates) {
            for ((reqRange, reqInterval) in rangeAttempts) {
                try {
                    val encoded = URLEncoder.encode(candidate, "UTF-8").replace("+", "%20")
                    val env = api.getChart(
                        symbol = encoded,
                        range = reqRange,
                        interval = reqInterval
                    )
                    val first = env.chart?.result?.firstOrNull()
                    val timestamps = first?.timestamp.orEmpty()
                    val series = first?.indicators?.quote?.firstOrNull()
                    val opens = series?.open.orEmpty()
                    val highs = series?.high.orEmpty()
                    val lows = series?.low.orEmpty()
                    val closes = series?.close.orEmpty()
                    val volumes = series?.volume.orEmpty()

                    val candles = mutableListOf<OhlcCandle>()
                    for (i in timestamps.indices) {
                        val o = opens.getOrNull(i)
                        val h = highs.getOrNull(i)
                        val l = lows.getOrNull(i)
                        val c = closes.getOrNull(i)
                        if (o == null || h == null || l == null || c == null) continue
                        if (!o.isFinite() || !h.isFinite() || !l.isFinite() || !c.isFinite()) continue
                        candles.add(
                            OhlcCandle(
                                epochSec = timestamps[i],
                                open = o,
                                high = maxOf(h, o, c),
                                low = minOf(l, o, c),
                                close = c,
                                volume = volumes.getOrNull(i) ?: 0L
                            )
                        )
                    }
                    if (candles.isNotEmpty()) {
                        candleCache[cacheKey] = now to candles
                        offlineStore?.saveCandles(cacheKey, candles)
                        return@withContext Result.success(candles)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    // try next range / candidate
                }
            }
        }

        if (cached != null && cached.second.isNotEmpty()) {
            return@withContext Result.success(cached.second)
        }
        Result.failure(
            IllegalStateException(
                "Live OHLC candles aren't publicly streamed for $canonical right now. Open a live chart below or retry."
            )
        )
    }

    private fun symbolCandidates(symbol: String): List<String> =
        if (symbol.endsWith(".KE")) {
            val base = symbol.removeSuffix(".KE")
            listOf(symbol, "$base.NR", "$base.NBO")
        } else {
            listOf(symbol)
        }

    private suspend fun fetchSingleQuote(
        canonicalSymbol: String,
        querySymbol: String,
        now: Long
    ): MarketQuote? {
        return try {
            val encoded = URLEncoder.encode(querySymbol, "UTF-8").replace("+", "%20")
            val env = api.getChart(encoded)
            val first = env.chart?.result?.firstOrNull()
            val meta = first?.meta
            val price = meta?.regularMarketPrice
            if (price == null || !price.isFinite()) {
                null
            } else {
                val closes = first.indicators?.quote?.firstOrNull()?.close
                    ?.filterNotNull()
                    ?.filter { it.isFinite() }
                    .orEmpty()
                val prev = meta.previousClose
                    ?: meta.chartPreviousClose
                    ?: closes.dropLast(1).lastOrNull()
                    ?: price
                val spark = if (closes.size >= 2) closes else listOf(prev, price)
                MarketQuote(
                    symbol = canonicalSymbol,
                    price = price,
                    previousClose = prev,
                    currency = meta.currency ?: if (canonicalSymbol.endsWith(".KE")) "KES" else "USD",
                    sparkline = spark,
                    marketTimeEpochSec = meta.regularMarketTime ?: (now / 1000L),
                    fetchedAtMillis = now
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}
