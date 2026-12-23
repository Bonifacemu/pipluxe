package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.example.data.model.JournalSummary
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.data.model.WatchlistItem
import com.example.data.settings.PinHasher
import com.example.ui.JournalDraftPrefill
import com.example.domain.AcademyCategory
import com.example.domain.AcademyLevel
import com.example.domain.AcademyTrack
import com.example.domain.ChartTimeframe
import com.example.domain.ForexCatalog
import com.example.domain.MarketCatalog
import com.example.domain.MarketCategory
import com.example.domain.MarketQuote
import com.example.domain.OhlcCandle
import com.example.domain.TechnicalIndicators
import com.example.domain.TradingAcademyCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StartupSmokeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_launchesWithoutCrash() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_calculator").assertExists()
    }

    @Test
    fun lotSizeCalculator_eurUsdWithRiskRewardAndMargin() {
        val pair = ForexCatalog.pairs.first { it.label == "EUR/USD" }
        val result = ForexCatalog.calculateLotSize(
            accountBalance = 10_000.0,
            riskPercent = 1.0,
            stopLossPips = 20.0,
            pair = pair,
            accountCurrency = "USD",
            rateBase = "USD",
            rates = mapOf("USD" to 1.0, "EUR" to 0.92, "JPY" to 150.0),
            takeProfitPips = 40.0,
            leverage = 100
        )
        assertNotNull(result)
        assertEquals(0.50, result!!.recommendedLots, 0.001)
        assertEquals(100.0, result.amountAtRisk, 0.01)
        assertEquals(2.0, result.riskRewardRatio!!, 0.001)
        assertEquals(200.0, result.potentialProfit!!, 0.01)
        assertEquals(33.33, result.breakevenWinRatePercent!!, 0.1)
        assertNotNull(result.estimatedMargin)
    }

    @Test
    fun lotSizeCalculator_usdJpyExact() {
        val pair = ForexCatalog.pairs.first { it.label == "USD/JPY" }
        val result = ForexCatalog.calculateLotSize(
            accountBalance = 10_000.0,
            riskPercent = 1.0,
            stopLossPips = 20.0,
            pair = pair,
            accountCurrency = "USD",
            rateBase = "USD",
            rates = mapOf("USD" to 1.0, "JPY" to 150.0)
        )
        assertNotNull(result)
        assertEquals(0.75, result!!.recommendedLots, 0.001)
    }

    @Test
    fun journalSummary_computesEquityCurveAndProfitFactor() {
        val trades = listOf(
            TradeEntry(id = "1", pair = "EUR/USD", profitLoss = 200.0, entryTime = "2026-12-20 09:00"),
            TradeEntry(id = "2", pair = "GBP/USD", profitLoss = -100.0, entryTime = "2026-12-21 10:00"),
            TradeEntry(id = "3", pair = "USD/JPY", profitLoss = 150.0, entryTime = "2026-12-22 11:00")
        )
        val summary = JournalSummary.fromTrades(trades)
        assertEquals(2, summary.totalWins)
        assertEquals(1, summary.totalLosses)
        assertEquals(250.0, summary.netProfit, 0.01)
        assertEquals(3.5, summary.profitFactor!!, 0.01)
        assertEquals(listOf(0.0, 200.0, 100.0, 250.0), summary.equityCurvePoints)
    }

    @Test
    fun marketCatalog_safeDocIdAndQuoteCalculations() {
        assertEquals("GC_F", MarketCatalog.toSafeDocId("GC=F"))
        assertEquals("GSPC", MarketCatalog.toSafeDocId("^GSPC"))
        assertEquals("DX-Y_NYB", MarketCatalog.toSafeDocId("dx-y.nyb"))

        val quote = MarketQuote(
            symbol = "GC=F",
            price = 2652.50,
            previousClose = 2600.00,
            currency = "USD",
            sparkline = listOf(2590.0, 2610.0, 2652.50),
            marketTimeEpochSec = 1_700_000_000L,
            fetchedAtMillis = 1_700_000_000_000L
        )
        assertEquals(52.50, quote.change, 0.001)
        assertEquals(2.019, quote.changePercent, 0.001)
        assertEquals(true, quote.isPositive)

        val item = WatchlistItem(
            id = "GC_F",
            symbol = "GC=F",
            displayCode = "XAU/USD",
            name = "Gold Futures",
            category = MarketCategory.COMMODITY.name
        )
        val instrument = item.toInstrument()
        assertEquals("GC=F", instrument.symbol)
        assertEquals(MarketCategory.COMMODITY, instrument.category)
        assertEquals("GC_F", instrument.docId)
        assertEquals(2, instrument.decimals)

        val kenyaItem = WatchlistItem(
            id = "SCOM_KE",
            symbol = "SCOM.KE",
            displayCode = "SCOM",
            name = "Safaricom PLC",
            category = MarketCategory.KENYA_STOCK.name
        )
        val kenyaInstrument = kenyaItem.toInstrument()
        assertEquals("KES", kenyaInstrument.currencyCode)
        assertEquals(MarketCategory.KENYA_STOCK, kenyaInstrument.category)
        assertEquals("NSE", kenyaInstrument.category.badge)

        assertEquals("KSh ", ForexCatalog.currencyByCode("KES").symbol)
        assertEquals(true, ForexCatalog.currencies.size >= 140)
        assertEquals(true, MarketCatalog.kenyanStocks.any { it.displayCode == "SCOM" })
        assertEquals(true, MarketCatalog.globalStocks.any { it.displayCode == "AAPL" })
        val merged = ForexCatalog.availableCurrencies(setOf("KES", "XYZ"))
        assertEquals(true, merged.any { it.code == "XYZ" })
    }

    @Test
    fun pinHasher_verifiesCorrectPinAndUsesUniqueSalts() {
        val salt1 = PinHasher.generateSaltHex()
        val salt2 = PinHasher.generateSaltHex()
        assertNotEquals(salt1, salt2)

        val hash1 = PinHasher.hashPin("2580", salt1)
        val hash2 = PinHasher.hashPin("2580", salt2)
        assertNotEquals(hash1, hash2)

        assertTrue(PinHasher.verify("2580", salt1, hash1))
        assertFalse(PinHasher.verify("1234", salt1, hash1))
        assertFalse(PinHasher.verify("", salt1, hash1))
    }

    @Test
    fun pinHasher_securityAnswerNormalizationAndVerification() {
        assertEquals("nairobi kenya", PinHasher.normalizeAnswer("  Nairobi   KENYA  "))
        val salt = PinHasher.generateSaltHex()
        val hash = PinHasher.hashAnswer("  Nairobi   Kenya ", salt)

        assertTrue(PinHasher.verifyAnswer("nairobi kenya", salt, hash))
        assertTrue(PinHasher.verifyAnswer("NAIROBI   KENYA", salt, hash))
        assertFalse(PinHasher.verifyAnswer("mombasa kenya", salt, hash))
        assertFalse(PinHasher.verifyAnswer("   ", salt, hash))
    }

    @Test
    fun journalDraftPrefill_preservesDirectionAndNotes() {
        val prefill = JournalDraftPrefill(
            pair = "KCB",
            lotSize = "1.50",
            direction = TradeDirection.SELL,
            notes = "Breakout pullback setup"
        )
        assertEquals("KCB", prefill.pair)
        assertEquals("1.50", prefill.lotSize)
        assertEquals(TradeDirection.SELL, prefill.direction)
        assertEquals("Breakout pullback setup", prefill.notes)
    }

    @Test
    fun technicalIndicators_computesOverlaysPivotsRecoveryAndSummary() {
        val values = (1..25).map { it.toDouble() }
        val sma5 = TechnicalIndicators.computeSma(values, 5)
        assertNull(sma5[3])
        assertEquals(3.0, sma5[4]!!, 0.001)
        assertEquals(23.0, sma5.last()!!, 0.001)

        val ema5 = TechnicalIndicators.computeEma(values, 5)
        assertNull(ema5[3])
        assertEquals(3.0, ema5[4]!!, 0.001)
        assertTrue(ema5.last()!! > 20.0)

        val bb = TechnicalIndicators.computeBollingerBands(values, period = 5, stdDevMultiplier = 2.0)
        assertTrue(bb.upper.last()!! > bb.middle.last()!!)
        assertTrue(bb.lower.last()!! < bb.middle.last()!!)

        val rsi = TechnicalIndicators.computeRsi(values, period = 14)
        assertNull(rsi[13])
        assertEquals(100.0, rsi.last()!!, 0.001)

        val classic = TechnicalIndicators.computeClassicPivots(high = 1.10, low = 1.00, close = 1.05)
        assertEquals(1.05, classic.pivot, 0.0001)
        assertEquals(1.10, classic.r1, 0.0001)
        assertEquals(1.00, classic.s1, 0.0001)

        val fib = TechnicalIndicators.computeFibonacciPivots(high = 1.10, low = 1.00, close = 1.05)
        assertEquals(1.05, fib.pivot, 0.0001)
        assertEquals(1.0882, fib.r1, 0.0001)
        assertEquals(1.0118, fib.s1, 0.0001)

        assertEquals(25.0, TechnicalIndicators.computeRecoveryPercent(20.0)!!, 0.001)
        assertEquals(100.0, TechnicalIndicators.computeRecoveryPercent(50.0)!!, 0.001)
        assertNull(TechnicalIndicators.computeRecoveryPercent(0.0))
        assertNull(TechnicalIndicators.computeRecoveryPercent(100.0))

        val candles = values.mapIndexed { i, v ->
            OhlcCandle(epochSec = 1_700_000_000L + i * 3600L, open = v - 0.5, high = v + 1.0, low = v - 1.0, close = v, volume = 1000L)
        }
        val inst = MarketCatalog.kenyanStocks.first { it.displayCode == "SCOM" }
        val summary = TechnicalIndicators.buildMarketSummaryForAi(inst, ChartTimeframe.M1, candles)
        assertTrue(summary.contains("SCOM"))
        assertTrue(summary.contains("SMA(20)"))
        assertTrue(summary.contains("RSI(14)"))

        val sessions = TechnicalIndicators.currentMarketSessions()
        assertEquals(5, sessions.size)
        assertTrue(sessions.any { it.name == "Nairobi NSE" })
    }

    @Test
    fun tradingAcademyCatalog_hasValidLessonsQuizzesGlossaryAndGuides() {
        assertEquals(16, TradingAcademyCatalog.lessons.size)
        assertTrue(TradingAcademyCatalog.lessons.any { it.category == AcademyCategory.KENYA_NSE })
        assertTrue(TradingAcademyCatalog.glossary.size >= 30)
        assertTrue(
            TradingAcademyCatalog.webGuides.any { it.url == TradingAcademyCatalog.REALPIZZOFX_CHANNEL_URL }
        )

        val ctbLessons = TradingAcademyCatalog.lessons.filter { it.track == AcademyTrack.CANDLESTICK_BIBLE }
        assertEquals(7, ctbLessons.size)
        assertTrue(ctbLessons.any { it.level == AcademyLevel.BEGINNER })
        assertTrue(ctbLessons.any { it.level == AcademyLevel.INTERMEDIATE })
        assertTrue(ctbLessons.any { it.level == AcademyLevel.PRO })

        val rpfxLessons = TradingAcademyCatalog.lessons.filter { it.track == AcademyTrack.REALPIZZOFX }
        assertEquals(4, rpfxLessons.size)
        rpfxLessons.forEach { assertTrue(!it.videoMeta.isNullOrBlank()) }

        val ids = TradingAcademyCatalog.lessons.map { it.id }.toSet()
        assertEquals(TradingAcademyCatalog.lessons.size, ids.size)

        TradingAcademyCatalog.lessons.forEach { lesson ->
            assertTrue(lesson.sections.isNotEmpty())
            assertTrue(lesson.quiz.isNotEmpty())
            assertTrue(lesson.aiTutorPrompt.isNotBlank())
            assertTrue(lesson.sourceUrl.startsWith("https://"))
            lesson.quiz.forEach { q ->
                assertTrue(q.options.size >= 2)
                assertTrue(q.correctIndex in q.options.indices)
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }
}
