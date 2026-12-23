package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

data class OhlcCandle(
    val epochSec: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Long
) {
    val isBullish: Boolean get() = close >= open
}

enum class ChartTimeframe(
    val label: String,
    val apiRange: String,
    val apiInterval: String,
    val datePattern: String
) {
    D1("1D", "1d", "15m", "HH:mm"),
    D5("5D", "5d", "1h", "MMM d HH:mm"),
    M1("1M", "1mo", "1d", "MMM d"),
    M3("3M", "3mo", "1d", "MMM d"),
    M6("6M", "6mo", "1wk", "MMM d"),
    Y1("1Y", "1y", "1wk", "MMM yy");

    fun formatTime(epochSec: Long): String =
        SimpleDateFormat(datePattern, Locale.US).format(Date(epochSec * 1000L))
}

data class BollingerBandsResult(
    val upper: List<Double?>,
    val middle: List<Double?>,
    val lower: List<Double?>
)

data class PivotLevels(
    val pivot: Double,
    val r1: Double,
    val r2: Double,
    val r3: Double,
    val s1: Double,
    val s2: Double,
    val s3: Double
)

data class MarketSessionStatus(
    val name: String,
    val city: String,
    val hoursLabelEat: String,
    val isOpen: Boolean
)

object TechnicalIndicators {

    fun computeSma(values: List<Double>, period: Int): List<Double?> {
        if (period <= 0 || values.isEmpty()) return emptyList()
        return values.indices.map { idx ->
            if (idx + 1 < period) null
            else values.subList(idx + 1 - period, idx + 1).average()
        }
    }

    fun computeEma(values: List<Double>, period: Int): List<Double?> {
        if (period <= 0 || values.isEmpty()) return emptyList()
        val k = 2.0 / (period + 1.0)
        val out = MutableList<Double?>(values.size) { null }
        if (values.size < period) return out
        var prev = values.subList(0, period).average()
        out[period - 1] = prev
        for (i in period until values.size) {
            prev = values[i] * k + prev * (1.0 - k)
            out[i] = prev
        }
        return out
    }

    fun computeBollingerBands(
        values: List<Double>,
        period: Int = 20,
        stdDevMultiplier: Double = 2.0
    ): BollingerBandsResult {
        val middle = computeSma(values, period)
        val upper = MutableList<Double?>(values.size) { null }
        val lower = MutableList<Double?>(values.size) { null }
        for (i in values.indices) {
            val mean = middle.getOrNull(i) ?: continue
            val window = values.subList(i + 1 - period, i + 1)
            val variance = window.sumOf { (it - mean).pow(2) } / period.toDouble()
            val sd = sqrt(variance)
            upper[i] = mean + stdDevMultiplier * sd
            lower[i] = mean - stdDevMultiplier * sd
        }
        return BollingerBandsResult(upper = upper, middle = middle, lower = lower)
    }

    fun computeRsi(values: List<Double>, period: Int = 14): List<Double?> {
        val out = MutableList<Double?>(values.size) { null }
        if (values.size <= period || period <= 0) return out

        var gainSum = 0.0
        var lossSum = 0.0
        for (i in 1..period) {
            val diff = values[i] - values[i - 1]
            if (diff >= 0) gainSum += diff else lossSum += abs(diff)
        }
        var avgGain = gainSum / period
        var avgLoss = lossSum / period
        out[period] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))

        for (i in (period + 1) until values.size) {
            val diff = values[i] - values[i - 1]
            val gain = if (diff > 0) diff else 0.0
            val loss = if (diff < 0) abs(diff) else 0.0
            avgGain = ((avgGain * (period - 1)) + gain) / period
            avgLoss = ((avgLoss * (period - 1)) + loss) / period
            out[i] = if (avgLoss == 0.0) 100.0 else 100.0 - (100.0 / (1.0 + avgGain / avgLoss))
        }
        return out
    }

    fun computeClassicPivots(high: Double, low: Double, close: Double): PivotLevels {
        val p = (high + low + close) / 3.0
        val range = high - low
        return PivotLevels(
            pivot = p,
            r1 = (2.0 * p) - low,
            r2 = p + range,
            r3 = high + 2.0 * (p - low),
            s1 = (2.0 * p) - high,
            s2 = p - range,
            s3 = low - 2.0 * (high - p)
        )
    }

    fun computeFibonacciPivots(high: Double, low: Double, close: Double): PivotLevels {
        val p = (high + low + close) / 3.0
        val range = high - low
        return PivotLevels(
            pivot = p,
            r1 = p + 0.382 * range,
            r2 = p + 0.618 * range,
            r3 = p + 1.000 * range,
            s1 = p - 0.382 * range,
            s2 = p - 0.618 * range,
            s3 = p - 1.000 * range
        )
    }

    /**
     * Required % gain to recover from a % account drawdown: d / (1 - d).
     */
    fun computeRecoveryPercent(drawdownPercent: Double): Double? {
        if (drawdownPercent <= 0.0 || drawdownPercent >= 100.0 || !drawdownPercent.isFinite()) return null
        return (drawdownPercent / (100.0 - drawdownPercent)) * 100.0
    }

    /**
     * Summarizes real OHLC candles + computed indicators so the Gemini AI analyst
     * never has to guess numbers.
     */
    fun buildMarketSummaryForAi(
        instrument: MarketInstrument,
        timeframe: ChartTimeframe,
        candles: List<OhlcCandle>
    ): String {
        if (candles.isEmpty()) return "${instrument.displayCode} (${instrument.symbol}): No live candles loaded."
        val closes = candles.map { it.close }
        val firstClose = closes.first()
        val lastClose = closes.last()
        val pctChange = if (firstClose > 0.0) ((lastClose - firstClose) / firstClose) * 100.0 else 0.0
        val periodHigh = candles.maxOf { it.high }
        val periodLow = candles.minOf { it.low }
        val sma20 = computeSma(closes, 20).lastOrNull()
        val ema50 = computeEma(closes, 50).lastOrNull()
        val rsi14 = computeRsi(closes, 14).lastOrNull()
        val trend = when {
            sma20 != null && lastClose > sma20 && (ema50 == null || sma20 >= ema50) -> "Bullish"
            sma20 != null && lastClose < sma20 && (ema50 == null || sma20 <= ema50) -> "Bearish"
            else -> "Neutral / Consolidating"
        }
        return buildString {
            appendLine("Instrument: ${instrument.name} (${instrument.displayCode} / ${instrument.symbol})")
            appendLine("Timeframe: ${timeframe.label} (${candles.size} bars)")
            appendLine("Latest Close: ${MarketCatalog.formatQuotePrice(lastClose, instrument.decimals, instrument.currencyCode)}")
            appendLine("Period Change: ${String.format(Locale.US, "%+.2f%%", pctChange)}")
            appendLine("Period High / Low: ${String.format(Locale.US, "%.${instrument.decimals}f", periodHigh)} / ${String.format(Locale.US, "%.${instrument.decimals}f", periodLow)}")
            sma20?.let { appendLine("SMA(20): ${String.format(Locale.US, "%.${instrument.decimals}f", it)}") }
            ema50?.let { appendLine("EMA(50): ${String.format(Locale.US, "%.${instrument.decimals}f", it)}") }
            rsi14?.let { appendLine("RSI(14): ${String.format(Locale.US, "%.1f", it)}") }
            appendLine("Computed Trend Bias: $trend")
        }.trim()
    }

    /**
     * Global Forex & Nairobi NSE market sessions computed using UTC clock (displayed in EAT UTC+3).
     */
    fun currentMarketSessions(nowMillis: Long = System.currentTimeMillis()): List<MarketSessionStatus> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = nowMillis }
        val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        val isWeekend = dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
        val utcHour = cal.get(Calendar.HOUR_OF_DAY)

        // Approximate standard session hours in UTC (EAT = UTC+3)
        return listOf(
            MarketSessionStatus(
                name = "Nairobi NSE",
                city = "Kenya",
                hoursLabelEat = "09:00 – 15:00 EAT",
                isOpen = !isWeekend && utcHour in 6..11
            ),
            MarketSessionStatus(
                name = "London",
                city = "UK",
                hoursLabelEat = "11:00 – 19:00 EAT",
                isOpen = !isWeekend && utcHour in 8..15
            ),
            MarketSessionStatus(
                name = "New York",
                city = "US",
                hoursLabelEat = "16:00 – 00:00 EAT",
                isOpen = !isWeekend && utcHour in 13..20
            ),
            MarketSessionStatus(
                name = "Tokyo",
                city = "Japan",
                hoursLabelEat = "03:00 – 12:00 EAT",
                isOpen = !isWeekend && utcHour in 0..8
            ),
            MarketSessionStatus(
                name = "Sydney",
                city = "Australia",
                hoursLabelEat = "01:00 – 10:00 EAT",
                isOpen = dayOfWeek != Calendar.SATURDAY && (utcHour >= 22 || utcHour < 7)
            )
        )
    }
}
