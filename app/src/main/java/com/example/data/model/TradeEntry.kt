package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TradeDirection(val label: String) {
    BUY("BUY"),
    SELL("SELL");

    companion object {
        fun fromRaw(raw: String?): TradeDirection =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BUY
    }
}

@Keep
@IgnoreExtraProperties
data class TradeEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val pair: String = "EUR/USD",
    val direction: String = TradeDirection.BUY.name,
    val entryTime: String = "",
    val exitTime: String = "",
    val lotSize: Double = 0.0,
    val profitLoss: Double = 0.0,
    val notes: String = "",
    val screenshotUri: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedDirection: TradeDirection
        get() = TradeDirection.fromRaw(direction)

    val isWin: Boolean get() = profitLoss > 0.0
    val isLoss: Boolean get() = profitLoss < 0.0
}

data class JournalSummary(
    val totalTrades: Int = 0,
    val totalWins: Int = 0,
    val totalLosses: Int = 0,
    val breakevens: Int = 0,
    val netProfit: Double = 0.0,
    val grossProfit: Double = 0.0,
    val grossLoss: Double = 0.0,
    val averageWin: Double = 0.0,
    val averageLoss: Double = 0.0,
    val profitFactor: Double? = null,
    val winRatePercent: Double = 0.0,
    val bestTrade: Double = 0.0,
    val worstTrade: Double = 0.0,
    val equityCurvePoints: List<Double> = emptyList()
) {
    companion object {
        fun fromTrades(trades: List<TradeEntry>): JournalSummary {
            if (trades.isEmpty()) return JournalSummary()
            val winsList = trades.filter { it.profitLoss > 0.0 }
            val lossesList = trades.filter { it.profitLoss < 0.0 }
            val wins = winsList.size
            val losses = lossesList.size
            val breakevens = trades.size - wins - losses
            val net = trades.sumOf { it.profitLoss }
            val grossProfit = winsList.sumOf { it.profitLoss }
            val grossLoss = lossesList.sumOf { -it.profitLoss }
            val avgWin = if (wins > 0) grossProfit / wins else 0.0
            val avgLoss = if (losses > 0) grossLoss / losses else 0.0
            val profitFactor = when {
                grossLoss > 0.0 -> grossProfit / grossLoss
                grossProfit > 0.0 -> Double.POSITIVE_INFINITY
                else -> null
            }
            val winRate = (wins.toDouble() / trades.size.toDouble()) * 100.0
            val best = trades.maxOf { it.profitLoss }
            val worst = trades.minOf { it.profitLoss }

            // Build cumulative equity curve from oldest trade -> newest trade
            val chronological = trades.sortedWith(
                compareBy<TradeEntry> { it.createdAt?.seconds ?: 0L }
                    .thenBy { it.entryTime }
            )
            val curve = mutableListOf(0.0)
            var running = 0.0
            chronological.forEach { t ->
                running += t.profitLoss
                curve.add(running)
            }

            return JournalSummary(
                totalTrades = trades.size,
                totalWins = wins,
                totalLosses = losses,
                breakevens = breakevens,
                netProfit = net,
                grossProfit = grossProfit,
                grossLoss = grossLoss,
                averageWin = avgWin,
                averageLoss = avgLoss,
                profitFactor = profitFactor,
                winRatePercent = winRate,
                bestTrade = best,
                worstTrade = worst,
                equityCurvePoints = curve
            )
        }
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
