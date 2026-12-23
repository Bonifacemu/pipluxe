package com.example.data.remote

import com.example.data.offline.OfflineCacheStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class ExchangeRateSnapshot(
    val base: String,
    val date: String,
    val lastUpdatedTimeLabel: String,
    val rates: Map<String, Double>,
    val fetchedAtMillis: Long,
    val sourceLabel: String = "ExchangeRate-API"
) {
    val currencyCount: Int get() = rates.size
}

class ExchangeRateRepository(
    private val api: ExchangeRateApi = ExchangeRateApi.create(),
    private val offlineStore: OfflineCacheStore? = null
) {
    private val cache = ConcurrentHashMap<String, ExchangeRateSnapshot>()

    fun loadCachedSnapshot(baseCurrency: String = "USD"): ExchangeRateSnapshot? {
        val normalized = baseCurrency.uppercase(Locale.US)
        cache[normalized]?.let { return it }
        val disk = offlineStore?.loadRates(normalized) ?: offlineStore?.loadLatestRates()
        if (disk != null) {
            cache[disk.base.uppercase(Locale.US)] = disk
        }
        return disk
    }

    suspend fun fetchLatestRates(
        baseCurrency: String = "USD",
        forceRefresh: Boolean = false
    ): Result<ExchangeRateSnapshot> = withContext(Dispatchers.IO) {
        val normalizedBase = baseCurrency.uppercase(Locale.US)
        val cached = cache[normalizedBase] ?: offlineStore?.loadRates(normalizedBase)?.also {
            cache[normalizedBase] = it
        }
        val now = System.currentTimeMillis()
        // Serve cached snapshot for 3 minutes during auto-refresh loops to stay polite to open rate limits
        if (!forceRefresh && cached != null && (now - cached.fetchedAtMillis) < 180_000L) {
            return@withContext Result.success(cached)
        }
        try {
            val response = api.getLatestRates(normalizedBase)
            if (response.result.isNotBlank() && !response.result.equals("success", ignoreCase = true)) {
                return@withContext fallbackOrFailure(
                    normalizedBase,
                    cached,
                    IllegalStateException("Live rate feed returned status: ${response.result}")
                )
            }
            val normalizedRates = response.rates
                .filter { (_, value) -> value.isFinite() && value > 0.0 }
                .mapKeys { it.key.uppercase(Locale.US) }
                .toMutableMap()
            normalizedRates[normalizedBase] = 1.0

            val dateText = if (response.timeLastUpdateUnix > 0L) {
                SimpleDateFormat("MMM d, yyyy", Locale.US)
                    .format(Date(response.timeLastUpdateUnix * 1000L))
            } else {
                response.timeLastUpdateUtc.take(16).ifBlank { "Today" }
            }
            val syncTime = SimpleDateFormat("HH:mm", Locale.US).format(Date(now))

            val snapshot = ExchangeRateSnapshot(
                base = response.baseCode.uppercase(Locale.US),
                date = dateText,
                lastUpdatedTimeLabel = syncTime,
                rates = normalizedRates,
                fetchedAtMillis = now,
                sourceLabel = "ExchangeRate-API"
            )
            cache[normalizedBase] = snapshot
            offlineStore?.saveRates(snapshot)
            Result.success(snapshot)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            fallbackOrFailure(normalizedBase, cached, e)
        }
    }

    private fun fallbackOrFailure(
        normalizedBase: String,
        cached: ExchangeRateSnapshot?,
        error: Exception
    ): Result<ExchangeRateSnapshot> {
        val fallback = cached ?: offlineStore?.loadRates(normalizedBase) ?: offlineStore?.loadLatestRates()
        return if (fallback != null) {
            Result.success(fallback.copy(sourceLabel = "Cached (Offline)"))
        } else {
            Result.failure(error)
        }
    }
}
