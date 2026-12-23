package com.example.domain

enum class MarketCategory(val label: String, val badge: String) {
    COMMODITY("Commodity", "CMDTY"),
    INDEX("Index", "IDX"),
    STOCK("Global Stock", "STOCK"),
    KENYA_STOCK("NSE Kenya", "NSE");

    val isStockCategory: Boolean get() = this == STOCK || this == KENYA_STOCK

    companion object {
        fun fromRaw(raw: String?): MarketCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: COMMODITY
    }
}

data class MarketInstrument(
    val symbol: String,
    val displayCode: String,
    val name: String,
    val category: MarketCategory,
    val decimals: Int = 2,
    val currencyCode: String = "USD"
) {
    val docId: String get() = MarketCatalog.toSafeDocId(symbol)
}

data class MarketQuote(
    val symbol: String,
    val price: Double,
    val previousClose: Double,
    val currency: String,
    val sparkline: List<Double>,
    val marketTimeEpochSec: Long,
    val fetchedAtMillis: Long
) {
    val change: Double get() = price - previousClose
    val changePercent: Double
        get() = if (previousClose > 0.0) ((price - previousClose) / previousClose) * 100.0 else 0.0
    val isPositive: Boolean get() = change >= 0.0
}

object MarketCatalog {
    val commodities: List<MarketInstrument> = listOf(
        MarketInstrument("GC=F", "XAU/USD", "Gold Futures", MarketCategory.COMMODITY, 2, "USD"),
        MarketInstrument("SI=F", "XAG/USD", "Silver Futures", MarketCategory.COMMODITY, 3, "USD"),
        MarketInstrument("CL=F", "WTI", "WTI Crude Oil", MarketCategory.COMMODITY, 2, "USD"),
        MarketInstrument("BZ=F", "BRENT", "Brent Crude Oil", MarketCategory.COMMODITY, 2, "USD"),
        MarketInstrument("NG=F", "NATGAS", "Natural Gas", MarketCategory.COMMODITY, 3, "USD"),
        MarketInstrument("HG=F", "COPPER", "Copper Futures", MarketCategory.COMMODITY, 4, "USD"),
        MarketInstrument("PL=F", "XPT/USD", "Platinum Futures", MarketCategory.COMMODITY, 2, "USD")
    )

    val indices: List<MarketInstrument> = listOf(
        MarketInstrument("^GSPC", "SPX500", "S&P 500", MarketCategory.INDEX, 2, "USD"),
        MarketInstrument("^NDX", "NAS100", "Nasdaq 100", MarketCategory.INDEX, 2, "USD"),
        MarketInstrument("^DJI", "US30", "Dow Jones 30", MarketCategory.INDEX, 2, "USD"),
        MarketInstrument("^RUT", "US2000", "Russell 2000", MarketCategory.INDEX, 2, "USD"),
        MarketInstrument("^FTSE", "UK100", "FTSE 100", MarketCategory.INDEX, 2, "GBP"),
        MarketInstrument("^GDAXI", "GER40", "DAX 40", MarketCategory.INDEX, 2, "EUR"),
        MarketInstrument("^N225", "JPN225", "Nikkei 225", MarketCategory.INDEX, 2, "JPY"),
        MarketInstrument("DX-Y.NYB", "DXY", "US Dollar Index", MarketCategory.INDEX, 3, "USD")
    )

    val globalStocks: List<MarketInstrument> = listOf(
        MarketInstrument("AAPL", "AAPL", "Apple Inc.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("MSFT", "MSFT", "Microsoft Corp.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("NVDA", "NVDA", "NVIDIA Corp.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("GOOGL", "GOOGL", "Alphabet Inc.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("AMZN", "AMZN", "Amazon.com Inc.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("TSLA", "TSLA", "Tesla Inc.", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("META", "META", "Meta Platforms", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("JPM", "JPM", "JPMorgan Chase", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("BRK-B", "BRK.B", "Berkshire Hathaway", MarketCategory.STOCK, 2, "USD"),
        MarketInstrument("V", "V", "Visa Inc.", MarketCategory.STOCK, 2, "USD")
    )

    /**
     * Nairobi Securities Exchange (NSE) blue-chip & actively traded Kenyan equities.
     * Quotes queried via Yahoo Finance (.KE with .NR fallback); if a ticker has no public
     * feed, the UI honestly shows quote status without inventing mock prices.
     */
    val kenyanStocks: List<MarketInstrument> = listOf(
        MarketInstrument("SCOM.KE", "SCOM", "Safaricom PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("EQTY.KE", "EQTY", "Equity Group Holdings", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("KCB.KE", "KCB", "KCB Group PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("COOP.KE", "COOP", "Co-operative Bank Kenya", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("EABL.KE", "EABL", "East African Breweries", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("ABSA.KE", "ABSA", "Absa Bank Kenya PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("NCBA.KE", "NCBA", "NCBA Group PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("BAT.KE", "BAT", "BAT Kenya PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("SCBK.KE", "SCBK", "Standard Chartered Kenya", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("SBIC.KE", "SBIC", "Stanbic Holdings PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("KPLC.KE", "KPLC", "Kenya Power & Lighting", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("BRIT.KE", "BRIT", "Britam Holdings PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("DTK.KE", "DTK", "Diamond Trust Bank", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("JUB.KE", "JUB", "Jubilee Holdings PLC", MarketCategory.KENYA_STOCK, 2, "KES"),
        MarketInstrument("KQ.KE", "KQ", "Kenya Airways PLC", MarketCategory.KENYA_STOCK, 2, "KES")
    )

    val allInstruments: List<MarketInstrument> = commodities + indices + globalStocks + kenyanStocks

    fun toSafeDocId(symbol: String): String {
        val cleaned = symbol.trim().uppercase()
            .replace(Regex("[^A-Z0-9_\\-]"), "_")
            .trim('_')
            .take(64)
        return cleaned.ifEmpty { "ITEM" }
    }

    fun formatQuotePrice(price: Double, decimals: Int = 2, currencyCode: String = ""): String {
        val num = String.format(java.util.Locale.US, "%,.${decimals}f", price)
        return when (currencyCode.uppercase()) {
            "KES" -> "KSh $num"
            "GBP" -> "£$num"
            "EUR" -> "€$num"
            "JPY" -> "¥$num"
            else -> num
        }
    }
}
