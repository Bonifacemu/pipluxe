package com.example.domain

import java.util.Locale
import kotlin.math.abs

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val flag: String,
    val region: String = "Global"
)

data class ForexPair(
    val base: String,
    val quote: String,
    val category: String = "Major"
) {
    val label: String get() = "$base/$quote"
    val isJpyQuote: Boolean get() = quote == "JPY"
    val pipSize: Double get() = if (isJpyQuote) 0.01 else 0.0001
}

data class LotCalculationResult(
    val recommendedLots: Double,
    val miniLots: Double,
    val microLots: Double,
    val units: Long,
    val amountAtRisk: Double,
    val pipValuePerStandardLot: Double,
    val pipValueAtPosition: Double,
    val pipSize: Double,
    val usedLiveRate: Boolean,
    val riskRewardRatio: Double? = null,
    val potentialProfit: Double? = null,
    val breakevenWinRatePercent: Double? = null,
    val estimatedMargin: Double? = null,
    val leverage: Int = 100
)

object ForexCatalog {
    /**
     * Comprehensive worldwide ISO 4217 catalog with priority East/West/South African local currencies
     * (including Kenyan Shilling KES), major FX pairs, Americas, Europe, Asia-Pacific & Middle East.
     */
    val currencies: List<CurrencyInfo> = listOf(
        // Local & East Africa priority
        CurrencyInfo("KES", "Kenyan Shilling", "KSh ", "🇰🇪", "Africa"),
        CurrencyInfo("USD", "US Dollar", "$", "🇺🇸", "Americas"),
        CurrencyInfo("EUR", "Euro", "€", "🇪🇺", "Europe"),
        CurrencyInfo("GBP", "British Pound", "£", "🇬🇧", "Europe"),
        CurrencyInfo("UGX", "Ugandan Shilling", "USh ", "🇺🇬", "Africa"),
        CurrencyInfo("TZS", "Tanzanian Shilling", "TSh ", "🇹🇿", "Africa"),
        CurrencyInfo("RWF", "Rwandan Franc", "RF ", "🇷🇼", "Africa"),
        CurrencyInfo("ZAR", "South African Rand", "R", "🇿🇦", "Africa"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "🇳🇬", "Africa"),
        CurrencyInfo("GHS", "Ghanaian Cedi", "GH₵", "🇬🇭", "Africa"),
        CurrencyInfo("EGP", "Egyptian Pound", "E£", "🇪🇬", "Africa"),
        CurrencyInfo("ETB", "Ethiopian Birr", "Br ", "🇪🇹", "Africa"),
        CurrencyInfo("ZMW", "Zambian Kwacha", "ZK ", "🇿🇲", "Africa"),
        CurrencyInfo("MWK", "Malawian Kwacha", "MK ", "🇲🇼", "Africa"),
        CurrencyInfo("BIF", "Burundian Franc", "FBu ", "🇧🇮", "Africa"),
        CurrencyInfo("SOS", "Somali Shilling", "Sh ", "🇸🇴", "Africa"),
        CurrencyInfo("SSP", "South Sudanese Pound", "£", "🇸🇸", "Africa"),
        CurrencyInfo("BWP", "Botswana Pula", "P ", "🇧🇼", "Africa"),
        CurrencyInfo("NAD", "Namibian Dollar", "N$", "🇳🇦", "Africa"),
        CurrencyInfo("MZN", "Mozambican Metical", "MT ", "🇲🇿", "Africa"),
        CurrencyInfo("AOA", "Angolan Kwanza", "Kz ", "🇦🇴", "Africa"),
        CurrencyInfo("MAD", "Moroccan Dirham", "MAD ", "🇲🇦", "Africa"),
        CurrencyInfo("TND", "Tunisian Dinar", "DT ", "🇹🇳", "Africa"),
        CurrencyInfo("DZD", "Algerian Dinar", "DA ", "🇩🇿", "Africa"),
        CurrencyInfo("XOF", "West African CFA Franc", "CFA ", "🇸🇳", "Africa"),
        CurrencyInfo("XAF", "Central African CFA Franc", "FCFA ", "🇨🇲", "Africa"),
        CurrencyInfo("MUR", "Mauritian Rupee", "₨", "🇲🇺", "Africa"),
        CurrencyInfo("SCR", "Seychellois Rupee", "SR ", "🇸🇨", "Africa"),
        CurrencyInfo("SZL", "Swazi Lilangeni", "E ", "🇸🇿", "Africa"),
        CurrencyInfo("LSL", "Lesotho Loti", "L ", "🇱🇸", "Africa"),
        CurrencyInfo("MGA", "Malagasy Ariary", "Ar ", "🇲🇬", "Africa"),
        CurrencyInfo("CDF", "Congolese Franc", "FC ", "🇨🇩", "Africa"),
        CurrencyInfo("DJF", "Djiboutian Franc", "Fdj ", "🇩🇯", "Africa"),
        CurrencyInfo("ERN", "Eritrean Nakfa", "Nfk ", "🇪🇷", "Africa"),
        CurrencyInfo("GMD", "Gambian Dalasi", "D ", "🇬🇲", "Africa"),
        CurrencyInfo("GNF", "Guinean Franc", "FG ", "🇬🇳", "Africa"),
        CurrencyInfo("KMF", "Comorian Franc", "CF ", "🇰🇲", "Africa"),
        CurrencyInfo("LRD", "Liberian Dollar", "L$", "🇱🇷", "Africa"),
        CurrencyInfo("LYD", "Libyan Dinar", "LD ", "🇱🇾", "Africa"),
        CurrencyInfo("MRU", "Mauritanian Ouguiya", "UM ", "🇲🇷", "Africa"),
        CurrencyInfo("SDG", "Sudanese Pound", "SDG ", "🇸🇩", "Africa"),
        CurrencyInfo("SLE", "Sierra Leonean Leone", "Le ", "🇸🇱", "Africa"),
        CurrencyInfo("STN", "São Tomé Dobra", "Db ", "🇸🇹", "Africa"),
        CurrencyInfo("ZWL", "Zimbabwean Dollar", "Z$", "🇿🇼", "Africa"),
        CurrencyInfo("CVE", "Cape Verdean Escudo", "Esc ", "🇨🇻", "Africa"),

        // Global Majors & Europe
        CurrencyInfo("JPY", "Japanese Yen", "¥", "🇯🇵", "Asia-Pacific"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF ", "🇨🇭", "Europe"),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "🇦🇺", "Asia-Pacific"),
        CurrencyInfo("CAD", "Canadian Dollar", "C$", "🇨🇦", "Americas"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "🇳🇿", "Asia-Pacific"),
        CurrencyInfo("SEK", "Swedish Krona", "kr ", "🇸🇪", "Europe"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr ", "🇳🇴", "Europe"),
        CurrencyInfo("DKK", "Danish Krone", "kr ", "🇩🇰", "Europe"),
        CurrencyInfo("PLN", "Polish Zloty", "zł ", "🇵🇱", "Europe"),
        CurrencyInfo("CZK", "Czech Koruna", "Kč ", "🇨🇿", "Europe"),
        CurrencyInfo("HUF", "Hungarian Forint", "Ft ", "🇭🇺", "Europe"),
        CurrencyInfo("RON", "Romanian Leu", "lei ", "🇷🇴", "Europe"),
        CurrencyInfo("BGN", "Bulgarian Lev", "лв ", "🇧🇬", "Europe"),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "🇹🇷", "Europe"),
        CurrencyInfo("RUB", "Russian Ruble", "₽", "🇷🇺", "Europe"),
        CurrencyInfo("UAH", "Ukrainian Hryvnia", "₴", "🇺🇦", "Europe"),
        CurrencyInfo("ISK", "Icelandic Króna", "kr ", "🇮🇸", "Europe"),
        CurrencyInfo("RSD", "Serbian Dinar", "RSD ", "🇷🇸", "Europe"),
        CurrencyInfo("ALL", "Albanian Lek", "L ", "🇦🇱", "Europe"),
        CurrencyInfo("BAM", "Bosnian Mark", "KM ", "🇧🇦", "Europe"),
        CurrencyInfo("MKD", "Macedonian Denar", "ден ", "🇲🇰", "Europe"),
        CurrencyInfo("MDL", "Moldovan Leu", "L ", "🇲🇩", "Europe"),
        CurrencyInfo("BYN", "Belarusian Ruble", "Br ", "🇧🇾", "Europe"),
        CurrencyInfo("GEL", "Georgian Lari", "₾", "🇬🇪", "Europe"),
        CurrencyInfo("AMD", "Armenian Dram", "֏", "🇦🇲", "Europe"),
        CurrencyInfo("AZN", "Azerbaijani Manat", "₼", "🇦🇿", "Europe"),

        // Middle East
        CurrencyInfo("AED", "UAE Dirham", "د.إ ", "🇦🇪", "Middle East"),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼ ", "🇸🇦", "Middle East"),
        CurrencyInfo("QAR", "Qatari Riyal", "QR ", "🇶🇦", "Middle East"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KD ", "🇰🇼", "Middle East"),
        CurrencyInfo("BHD", "Bahraini Dinar", "BD ", "🇧🇭", "Middle East"),
        CurrencyInfo("OMR", "Omani Rial", "OMR ", "🇴🇲", "Middle East"),
        CurrencyInfo("JOD", "Jordanian Dinar", "JD ", "🇯🇴", "Middle East"),
        CurrencyInfo("ILS", "Israeli New Shekel", "₪", "🇮🇱", "Middle East"),
        CurrencyInfo("LBP", "Lebanese Pound", "L£", "🇱🇧", "Middle East"),
        CurrencyInfo("IQD", "Iraqi Dinar", "IQD ", "🇮🇶", "Middle East"),
        CurrencyInfo("IRR", "Iranian Rial", "IRR ", "🇮🇷", "Middle East"),
        CurrencyInfo("YER", "Yemeni Rial", "YER ", "🇾🇪", "Middle East"),
        CurrencyInfo("SYP", "Syrian Pound", "SYP ", "🇸🇾", "Middle East"),

        // Asia-Pacific
        CurrencyInfo("CNY", "Chinese Yuan", "¥", "🇨🇳", "Asia-Pacific"),
        CurrencyInfo("CNH", "Chinese Yuan (Offshore)", "¥", "🇨🇳", "Asia-Pacific"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "🇭🇰", "Asia-Pacific"),
        CurrencyInfo("TWD", "New Taiwan Dollar", "NT$", "🇹🇼", "Asia-Pacific"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "🇸🇬", "Asia-Pacific"),
        CurrencyInfo("INR", "Indian Rupee", "₹", "🇮🇳", "Asia-Pacific"),
        CurrencyInfo("PKR", "Pakistani Rupee", "Rs ", "🇵🇰", "Asia-Pacific"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "🇧🇩", "Asia-Pacific"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs ", "🇱🇰", "Asia-Pacific"),
        CurrencyInfo("NPR", "Nepalese Rupee", "Rs ", "🇳🇵", "Asia-Pacific"),
        CurrencyInfo("KRW", "South Korean Won", "₩", "🇰🇷", "Asia-Pacific"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp ", "🇮🇩", "Asia-Pacific"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM ", "🇲🇾", "Asia-Pacific"),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "🇵🇭", "Asia-Pacific"),
        CurrencyInfo("THB", "Thai Baht", "฿", "🇹🇭", "Asia-Pacific"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "🇻🇳", "Asia-Pacific"),
        CurrencyInfo("KHR", "Cambodian Riel", "៛", "🇰🇭", "Asia-Pacific"),
        CurrencyInfo("LAK", "Lao Kip", "₭", "🇱🇦", "Asia-Pacific"),
        CurrencyInfo("MMK", "Myanmar Kyat", "K ", "🇲🇲", "Asia-Pacific"),
        CurrencyInfo("BND", "Brunei Dollar", "B$", "🇧🇳", "Asia-Pacific"),
        CurrencyInfo("MNT", "Mongolian Tögrög", "₮", "🇲🇳", "Asia-Pacific"),
        CurrencyInfo("KZT", "Kazakhstani Tenge", "₸", "🇰🇿", "Asia-Pacific"),
        CurrencyInfo("UZS", "Uzbekistani Som", "UZS ", "🇺🇿", "Asia-Pacific"),
        CurrencyInfo("KGS", "Kyrgyzstani Som", "KGS ", "🇰🇬", "Asia-Pacific"),
        CurrencyInfo("TJS", "Tajikistani Somoni", "SM ", "🇹🇯", "Asia-Pacific"),
        CurrencyInfo("TMT", "Turkmenistani Manat", "T ", "🇹🇲", "Asia-Pacific"),
        CurrencyInfo("AFN", "Afghan Afghani", "؋", "🇦🇫", "Asia-Pacific"),
        CurrencyInfo("MVR", "Maldivian Rufiyaa", "Rf ", "🇲🇻", "Asia-Pacific"),
        CurrencyInfo("BTN", "Bhutanese Ngultrum", "Nu ", "🇧🇹", "Asia-Pacific"),
        CurrencyInfo("MOP", "Macanese Pataca", "MOP$", "🇲🇴", "Asia-Pacific"),
        CurrencyInfo("FJD", "Fijian Dollar", "FJ$", "🇫🇯", "Asia-Pacific"),
        CurrencyInfo("PGK", "Papua New Guinean Kina", "K ", "🇵🇬", "Asia-Pacific"),
        CurrencyInfo("SBD", "Solomon Islands Dollar", "SI$", "🇸🇧", "Asia-Pacific"),
        CurrencyInfo("TOP", "Tongan Paʻanga", "T$", "🇹🇴", "Asia-Pacific"),
        CurrencyInfo("VUV", "Vanuatu Vatu", "VT ", "🇻🇺", "Asia-Pacific"),
        CurrencyInfo("WST", "Samoan Tālā", "WS$", "🇼🇸", "Asia-Pacific"),
        CurrencyInfo("XPF", "CFP Franc", "F ", "🇵🇫", "Asia-Pacific"),

        // Americas & Caribbean
        CurrencyInfo("MXN", "Mexican Peso", "MX$", "🇲🇽", "Americas"),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "🇧🇷", "Americas"),
        CurrencyInfo("ARS", "Argentine Peso", "AR$", "🇦🇷", "Americas"),
        CurrencyInfo("CLP", "Chilean Peso", "CL$", "🇨🇱", "Americas"),
        CurrencyInfo("COP", "Colombian Peso", "CO$", "🇨🇴", "Americas"),
        CurrencyInfo("PEN", "Peruvian Sol", "S/ ", "🇵🇪", "Americas"),
        CurrencyInfo("UYU", "Uruguayan Peso", "\$U ", "🇺🇾", "Americas"),
        CurrencyInfo("PYG", "Paraguayan Guaraní", "₲", "🇵🇾", "Americas"),
        CurrencyInfo("BOB", "Bolivian Boliviano", "Bs ", "🇧🇴", "Americas"),
        CurrencyInfo("VES", "Venezuelan Bolívar", "Bs.S ", "🇻🇪", "Americas"),
        CurrencyInfo("CRC", "Costa Rican Colón", "₡", "🇨🇷", "Americas"),
        CurrencyInfo("GTQ", "Guatemalan Quetzal", "Q ", "🇬🇹", "Americas"),
        CurrencyInfo("HNL", "Honduran Lempira", "L ", "🇭🇳", "Americas"),
        CurrencyInfo("NIO", "Nicaraguan Córdoba", "C$", "🇳🇮", "Americas"),
        CurrencyInfo("PAB", "Panamanian Balboa", "B/. ", "🇵🇦", "Americas"),
        CurrencyInfo("DOP", "Dominican Peso", "RD$", "🇩🇴", "Americas"),
        CurrencyInfo("JMD", "Jamaican Dollar", "J$", "🇯🇲", "Americas"),
        CurrencyInfo("TTD", "Trinidad & Tobago Dollar", "TT$", "🇹🇹", "Americas"),
        CurrencyInfo("BBD", "Barbadian Dollar", "Bds$", "🇧🇧", "Americas"),
        CurrencyInfo("BSD", "Bahamian Dollar", "B$", "🇧🇸", "Americas"),
        CurrencyInfo("BZD", "Belize Dollar", "BZ$", "🇧🇿", "Americas"),
        CurrencyInfo("GYD", "Guyanese Dollar", "G$", "🇬🇾", "Americas"),
        CurrencyInfo("SRD", "Surinamese Dollar", "SR$", "🇸🇷", "Americas"),
        CurrencyInfo("HTG", "Haitian Gourde", "G ", "🇭🇹", "Americas"),
        CurrencyInfo("CUP", "Cuban Peso", "CUP ", "🇨🇺", "Americas"),
        CurrencyInfo("AWG", "Aruban Florin", "ƒ", "🇦🇼", "Americas"),
        CurrencyInfo("ANG", "Netherlands Antillean Guilder", "ƒ", "🇨🇼", "Americas"),
        CurrencyInfo("KYD", "Cayman Islands Dollar", "CI$", "🇰🇾", "Americas"),
        CurrencyInfo("BMD", "Bermudian Dollar", "BD$", "🇧🇲", "Americas"),
        CurrencyInfo("XCD", "East Caribbean Dollar", "EC$", "🇦🇬", "Americas"),
        CurrencyInfo("XDR", "IMF Special Drawing Rights", "SDR ", "🌐", "Global")
    )

    private val currencyMap: Map<String, CurrencyInfo> =
        currencies.associateBy { it.code.uppercase(Locale.US) }

    val accountCurrencies: List<String> = listOf("USD", "KES", "EUR", "GBP", "JPY", "AUD", "CAD", "CHF", "ZAR", "NGN")

    val leverageOptions: List<Int> = listOf(30, 50, 100, 200, 500)

    val matrixCurrencies: List<String> = listOf("KES", "USD", "EUR", "GBP", "UGX", "TZS", "ZAR", "NGN", "JPY", "AED", "INR")

    val zeroDecimalCurrencies: Set<String> = setOf("JPY", "UGX", "TZS", "RWF", "BIF", "KRW", "VND", "IDR", "CLP", "PYG", "GNF", "XOF", "XAF", "KMF", "MGA")

    val pairs: List<ForexPair> = listOf(
        ForexPair("EUR", "USD", "Major"),
        ForexPair("GBP", "USD", "Major"),
        ForexPair("USD", "JPY", "Major"),
        ForexPair("USD", "CHF", "Major"),
        ForexPair("AUD", "USD", "Major"),
        ForexPair("USD", "CAD", "Major"),
        ForexPair("NZD", "USD", "Major"),
        ForexPair("USD", "KES", "Local"),
        ForexPair("EUR", "KES", "Local"),
        ForexPair("GBP", "KES", "Local"),
        ForexPair("EUR", "GBP", "Cross"),
        ForexPair("EUR", "JPY", "Cross"),
        ForexPair("GBP", "JPY", "Cross"),
        ForexPair("AUD", "JPY", "Cross"),
        ForexPair("EUR", "AUD", "Cross"),
        ForexPair("GBP", "CHF", "Cross"),
        ForexPair("CAD", "JPY", "Cross"),
        ForexPair("USD", "ZAR", "Local"),
        ForexPair("USD", "NGN", "Local")
    )

    fun availableCurrencies(liveCodes: Set<String>): List<CurrencyInfo> {
        if (liveCodes.isEmpty()) return currencies
        val extras = liveCodes
            .map { it.uppercase(Locale.US) }
            .filter { it !in currencyMap }
            .sorted()
            .map { code -> CurrencyInfo(code, code, "$code ", flagForIsoCurrency(code), "Global") }
        return currencies + extras
    }

    fun currencyByCode(code: String): CurrencyInfo {
        val upper = code.uppercase(Locale.US)
        return currencyMap[upper] ?: CurrencyInfo(upper, upper, "$upper ", flagForIsoCurrency(upper), "Global")
    }

    private fun flagForIsoCurrency(code: String): String {
        if (code.length < 2 || !code[0].isLetter() || !code[1].isLetter()) return "🌐"
        val first = Character.codePointAt(code, 0) - 'A'.code + 0x1F1E6
        val second = Character.codePointAt(code, 1) - 'A'.code + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    fun symbolFor(code: String): String = currencyByCode(code).symbol

    fun calculateLotSize(
        accountBalance: Double,
        riskPercent: Double,
        stopLossPips: Double,
        pair: ForexPair,
        accountCurrency: String,
        rateBase: String,
        rates: Map<String, Double>,
        takeProfitPips: Double? = null,
        leverage: Int = 100
    ): LotCalculationResult? {
        if (accountBalance <= 0.0 || riskPercent <= 0.0 || stopLossPips <= 0.0) return null
        if (!accountBalance.isFinite() || !riskPercent.isFinite() || !stopLossPips.isFinite()) return null

        val standardLotUnits = 100_000.0
        val pipSize = pair.pipSize
        val pipValueInQuote = standardLotUnits * pipSize

        val quoteToAccount = resolveCrossRate(
            from = pair.quote,
            to = accountCurrency,
            rateBase = rateBase,
            rates = rates
        )

        val usedLiveRate = quoteToAccount != null
        val conversionFactor = quoteToAccount ?: if (pair.quote.equals(accountCurrency, true)) 1.0 else {
            return null
        }

        val pipValuePerStdLot = pipValueInQuote * conversionFactor
        if (pipValuePerStdLot <= 0.0 || !pipValuePerStdLot.isFinite()) return null

        val amountAtRisk = accountBalance * (riskPercent / 100.0)
        val recommendedLots = amountAtRisk / (stopLossPips * pipValuePerStdLot)
        if (!recommendedLots.isFinite()) return null

        val unitsDouble = recommendedLots * standardLotUnits
        val pipValueAtPosition = recommendedLots * pipValuePerStdLot

        val validTp = takeProfitPips?.takeIf { it > 0.0 && it.isFinite() }
        val rr = validTp?.let { it / stopLossPips }
        val potentialProfit = validTp?.let { it * pipValueAtPosition }
        val breakevenWinRate = rr?.let { (1.0 / (1.0 + it)) * 100.0 }

        val safeLeverage = leverage.coerceAtLeast(1)
        val baseToAccount = resolveCrossRate(
            from = pair.base,
            to = accountCurrency,
            rateBase = rateBase,
            rates = rates
        )
        val estimatedMargin = baseToAccount?.let { (unitsDouble * it) / safeLeverage.toDouble() }

        return LotCalculationResult(
            recommendedLots = recommendedLots,
            miniLots = recommendedLots * 10.0,
            microLots = recommendedLots * 100.0,
            units = unitsDouble.toLong(),
            amountAtRisk = amountAtRisk,
            pipValuePerStandardLot = pipValuePerStdLot,
            pipValueAtPosition = pipValueAtPosition,
            pipSize = pipSize,
            usedLiveRate = usedLiveRate,
            riskRewardRatio = rr,
            potentialProfit = potentialProfit,
            breakevenWinRatePercent = breakevenWinRate,
            estimatedMargin = estimatedMargin,
            leverage = safeLeverage
        )
    }

    fun resolveCrossRate(
        from: String,
        to: String,
        rateBase: String,
        rates: Map<String, Double>
    ): Double? {
        if (from.equals(to, ignoreCase = true)) return 1.0
        val fullRates = rates.toMutableMap().apply {
            put(rateBase.uppercase(Locale.US), 1.0)
        }
        val fromRate = fullRates[from.uppercase(Locale.US)] ?: return null
        val toRate = fullRates[to.uppercase(Locale.US)] ?: return null
        if (fromRate <= 0.0 || toRate <= 0.0) return null
        return toRate / fromRate
    }

    fun formatMoney(amount: Double, currencyCode: String = "USD", showPlus: Boolean = false): String {
        val sym = symbolFor(currencyCode)
        val sign = when {
            amount < 0 -> "-"
            showPlus && amount > 0 -> "+"
            else -> ""
        }
        val absVal = abs(amount)
        val decimals = if (currencyCode.uppercase(Locale.US) in zeroDecimalCurrencies) 0 else 2
        return "$sign$sym${String.format(Locale.US, "%,.${decimals}f", absVal)}"
    }
}
