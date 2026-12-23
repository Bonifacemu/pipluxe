package com.example.data.model

import androidx.annotation.Keep
import com.example.domain.MarketCategory
import com.example.domain.MarketInstrument
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val symbol: String = "",
    val displayCode: String = "",
    val name: String = "",
    val category: String = MarketCategory.COMMODITY.name,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedCategory: MarketCategory
        get() = MarketCategory.fromRaw(category)

    fun toInstrument(): MarketInstrument = MarketInstrument(
        symbol = symbol,
        displayCode = displayCode.ifBlank { symbol },
        name = name.ifBlank { symbol },
        category = parsedCategory,
        decimals = when {
            symbol.equals("HG=F", true) -> 4
            symbol.equals("SI=F", true) || symbol.equals("NG=F", true) || symbol.equals("DX-Y.NYB", true) -> 3
            else -> 2
        },
        currencyCode = when {
            parsedCategory == MarketCategory.KENYA_STOCK || symbol.endsWith(".KE", true) || symbol.endsWith(".NR", true) -> "KES"
            symbol.equals("^FTSE", true) -> "GBP"
            symbol.equals("^GDAXI", true) -> "EUR"
            symbol.equals("^N225", true) -> "JPY"
            else -> "USD"
        }
    )
}
