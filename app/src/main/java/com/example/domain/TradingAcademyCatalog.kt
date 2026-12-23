package com.example.domain

enum class AcademyCategory(val label: String) {
    FOREX("Forex"),
    RISK("Risk"),
    KENYA_NSE("NSE Kenya"),
    CHARTS("Charts"),
    MINDSET("Psychology")
}

enum class AcademyTrack(val label: String) {
    CORE("Core Basics"),
    CANDLESTICK_BIBLE("Candlestick Bible"),
    REALPIZZOFX("RealPizzofx")
}

enum class AcademyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    PRO("Pro")
}

enum class AcademyPracticeTarget(val buttonLabel: String) {
    LOT_CALCULATOR("Try Lot Calculator"),
    RATES("Open Currency Converter"),
    MARKETS_NSE("Browse NSE Stocks"),
    TOOLS("Open Trader Tools"),
    JOURNAL("Open Trading Journal")
}

data class AcademyQuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AcademySection(
    val heading: String,
    val body: String,
    val bullets: List<String> = emptyList()
)

data class AcademySourceLink(
    val title: String,
    val publisher: String,
    val description: String,
    val url: String
)

data class AcademyLesson(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val category: AcademyCategory,
    val track: AcademyTrack = AcademyTrack.CORE,
    val level: AcademyLevel = AcademyLevel.BEGINNER,
    val readMinutes: Int,
    val summary: String,
    val sections: List<AcademySection>,
    val workedExampleTitle: String,
    val workedExampleBody: String,
    val beginnerMistake: String,
    val quiz: List<AcademyQuizQuestion>,
    val aiTutorPrompt: String,
    val practiceTarget: AcademyPracticeTarget,
    val sourceLabel: String,
    val sourceUrl: String,
    val videoMeta: String? = null
)

data class GlossaryEntry(
    val term: String,
    val category: AcademyCategory,
    val definition: String,
    val simpleExample: String
)

/**
 * Bundled beginner-to-pro trading curriculum grounded in:
 * - Authoritative web guides (BabyPips, Investopedia, NSE Kenya, CDSC, CMA Kenya)
 * - Simplified sessions from The Candlestick Trading Bible (Beginner -> Pro)
 * - Readable study notes inspired by the @Realpizzofx YouTube channel videos
 */
object TradingAcademyCatalog {

    const val REALPIZZOFX_CHANNEL_URL = "https://www.youtube.com/@Realpizzofx"
    const val REALPIZZOFX_HANDLE = "@Realpizzofx"
    const val REALPIZZOFX_STATS = "6.74K subscribers · 10 videos"

    val lessons: List<AcademyLesson> = listOf(
        // ============================================================
        // TRACK 1: CORE BASICS (Beginner)
        // ============================================================
        AcademyLesson(
            id = "fx_pips_lots",
            order = 1,
            title = "Forex Basics: Pips, Lots & Pairs",
            subtitle = "Understand how currency prices move and how big each trade is",
            category = AcademyCategory.FOREX,
            track = AcademyTrack.CORE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 3,
            summary = "In Forex you always buy one currency while selling another. Price moves are measured in pips, and trade sizes come in standard, mini, micro, or nano lots.",
            sections = listOf(
                AcademySection(
                    heading = "Base vs. Quote Currency",
                    body = "A currency pair like EUR/USD shows how much of the second currency (Quote: USD) you need to buy 1 unit of the first currency (Base: EUR).",
                    bullets = listOf(
                        "If EUR/USD = 1.0850, then 1 Euro costs $1.0850.",
                        "Buying EUR/USD means you expect the Euro to strengthen against the US Dollar.",
                        "Selling EUR/USD means you expect the Euro to weaken against the US Dollar."
                    )
                ),
                AcademySection(
                    heading = "What Is a Pip?",
                    body = "A pip (Percentage in Point) is the standard unit used to measure small price changes in Forex.",
                    bullets = listOf(
                        "Most pairs (EUR/USD, GBP/USD): 1 pip = 0.0001 (4th decimal place).",
                        "Japanese Yen pairs (USD/JPY): 1 pip = 0.01 (2nd decimal place).",
                        "A pipette (fractional pip) is the extra 5th decimal digit (or 3rd for JPY)."
                    )
                ),
                AcademySection(
                    heading = "The 4 Lot Sizes",
                    body = "Currencies are traded in standardized batches called lots. Beginners should start small with micro or nano lots.",
                    bullets = listOf(
                        "Standard Lot (1.00) = 100,000 units (~$10 per pip on USD pairs).",
                        "Mini Lot (0.10) = 10,000 units (~$1 per pip).",
                        "Micro Lot (0.01) = 1,000 units (~$0.10 per pip).",
                        "Nano Lot = 100 units (~$0.01 per pip)."
                    )
                )
            ),
            workedExampleTitle = "Quick Pip Example",
            workedExampleBody = "EUR/USD moves from 1.0850 to 1.0870 — that is +20 pips.\n• With 1 Micro Lot (0.01), +20 pips ≈ +$2.00.\n• With 1 Mini Lot (0.10), +20 pips ≈ +$20.00.\n• With 1 Standard Lot (1.00), +20 pips ≈ +$200.00.",
            beginnerMistake = "Jumping straight into Standard Lots (1.00) on a small account. A tiny 15-pip swing can wipe out $150 in minutes!",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "If EUR/USD moves from 1.0850 to 1.0858, how many pips did it move?",
                    options = listOf("0.8 pips", "8 pips", "80 pips"),
                    correctIndex = 1,
                    explanation = "For EUR/USD, 1 pip is 0.0001 (4th decimal place). 1.0858 - 1.0850 = 0.0008, which is 8 pips."
                ),
                AcademyQuizQuestion(
                    question = "How many units are in a Micro Lot (0.01)?",
                    options = listOf("100 units", "1,000 units", "10,000 units"),
                    correctIndex = 1,
                    explanation = "A Micro Lot is 1,000 units of the base currency (~$0.10 per pip on USD-quoted pairs)."
                ),
                AcademyQuizQuestion(
                    question = "Which decimal place is 1 pip for JPY pairs like USD/JPY?",
                    options = listOf("2nd decimal (0.01)", "4th decimal (0.0001)", "1st decimal (0.1)"),
                    correctIndex = 0,
                    explanation = "Yen pairs are quoted with fewer decimals, so 1 pip is the 2nd decimal place (0.01)."
                )
            ),
            aiTutorPrompt = "Teach me Forex basics like I'm a complete beginner: explain pips, spreads, and lot sizes using a simple $100 account example, then ask me 1 quick practice question.",
            practiceTarget = AcademyPracticeTarget.LOT_CALCULATOR,
            sourceLabel = "BabyPips School of Pipsology",
            sourceUrl = "https://www.babypips.com/learn/forex"
        ),
        AcademyLesson(
            id = "fx_leverage_margin",
            order = 2,
            title = "Leverage & Margin Made Simple",
            subtitle = "The double-edged sword every trader must respect",
            category = AcademyCategory.FOREX,
            track = AcademyTrack.CORE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 3,
            summary = "Leverage lets you control a larger trade with a smaller deposit (called margin). It magnifies both profits AND losses equally.",
            sections = listOf(
                AcademySection(
                    heading = "How Leverage Works",
                    body = "Think of leverage as a temporary loan from your broker to hold a bigger position. It is shown as a ratio like 1:10, 1:50, or 1:100.",
                    bullets = listOf(
                        "With 1:100 leverage, $100 of margin can control a $10,000 (0.10 mini lot) trade.",
                        "Higher leverage does NOT make a trade safer — it only lowers the required margin deposit.",
                        "Even with high leverage, your risk should still be controlled by lot size and stop-loss."
                    )
                ),
                AcademySection(
                    heading = "What Is a Margin Call?",
                    body = "Margin is the slice of your money locked up to keep trades open. If losses drain your remaining free cash (equity), the broker warns you or closes trades automatically to protect against negative balances.",
                    bullets = listOf(
                        "Keep plenty of free margin in reserve.",
                        "Never max out your account opening multiple huge positions at once.",
                        "Notice high leverage can lose your deposit rapidly during news spikes."
                    )
                )
            ),
            workedExampleTitle = "Same Trade, Different Leverage",
            workedExampleBody = "Account: $500 · Trade: 0.10 Mini Lot ($10,000 value)\n• At 1:100 leverage → margin required is $100.\n• At 1:50 leverage → margin required is $200.\nIf the trade drops 25 pips, the loss is the SAME (~$25) either way — your lot size sets risk, not leverage!",
            beginnerMistake = "Thinking 1:500 leverage means you should open massive lot sizes. High leverage multiplies mistakes just as fast as wins.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "With 1:100 leverage, how much margin is needed to control a $10,000 position?",
                    options = listOf("$10", "$100", "$1,000"),
                    correctIndex = 1,
                    explanation = "$10,000 ÷ 100 = $100 required margin."
                ),
                AcademyQuizQuestion(
                    question = "What happens if a leveraged trade goes strongly against you without a stop-loss?",
                    options = listOf("Nothing until you close it", "Losses shrink automatically", "Your losses magnify fast and can trigger a margin call"),
                    correctIndex = 2,
                    explanation = "Leverage amplifies both profits and losses equally and can liquidate your account via margin call."
                )
            ),
            aiTutorPrompt = "Explain leverage, margin, and margin calls to a beginner using an everyday real-world analogy, and explain why risk depends on lot size instead of just leverage.",
            practiceTarget = AcademyPracticeTarget.LOT_CALCULATOR,
            sourceLabel = "Investopedia: Leverage & Margin",
            sourceUrl = "https://www.investopedia.com/terms/l/leverage.asp"
        ),
        AcademyLesson(
            id = "risk_1_percent",
            order = 3,
            title = "Risk Management: The 1% Rule",
            subtitle = "Protect your capital so one bad trade never wipes you out",
            category = AcademyCategory.RISK,
            track = AcademyTrack.CORE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 4,
            summary = "Top traders agree: risk management matters more than finding perfect entries. The 1% Rule ensures you can survive a losing streak and stay in the game.",
            sections = listOf(
                AcademySection(
                    heading = "The Golden 1% Rule",
                    body = "Never risk more than 1% to 2% of your total account balance on any single trade. Risking 1% means even 10 losses in a row still leave you ~90% of your capital.",
                    bullets = listOf(
                        "On a $1,000 account → max risk per trade = $10 (1%).",
                        "On a KSh 20,000 account → max risk per trade = KSh 200 (1%).",
                        "Use PipLuxe's Lot Calculator BEFORE entering every trade."
                    )
                ),
                AcademySection(
                    heading = "Stop-Loss Is Your Seatbelt",
                    body = "A stop-loss automatically closes your trade if price hits your invalidation level. Always place it right when you open the position.",
                    bullets = listOf(
                        "Match your lot size to your stop-loss distance — never guess!",
                        "Wider stop-loss = smaller lot size (so dollar risk stays at 1%).",
                        "Never move your stop-loss further away hoping price will turn around."
                    )
                ),
                AcademySection(
                    heading = "Risk-to-Reward (R:R)",
                    body = "Aim for trades where your potential reward is at least twice your risk (1:2 R:R).",
                    bullets = listOf(
                        "At 1:1 R:R, you must win >50% of trades to profit.",
                        "At 1:2 R:R, you only need to win >33.3% of trades to break even!",
                        "At 1:3 R:R, winning just 1 out of 4 trades breaks even."
                    )
                )
            ),
            workedExampleTitle = "The Math in Action",
            workedExampleBody = "Account: $1,000 · Risk: 1% ($10) · Stop-Loss: 20 pips · Take-Profit: 40 pips (1:2 R:R)\n• Micro lot (0.01) = $0.10/pip → 20 pips risk = $2.\n• Safe lot size = 0.05 lots ($0.50/pip × 20 = $10 max loss).\n• If TP hits (+40 pips) = +$20 profit!",
            beginnerMistake = "Risking 20%–50% of your account on 'one sure trade'. Remember: losing 50% requires a +100% gain just to get back to even!",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "With a $1,000 account and the 1% rule, what is your maximum loss on one trade?",
                    options = listOf("$10", "$50", "$100"),
                    correctIndex = 0,
                    explanation = "1% of $1,000 is $10."
                ),
                AcademyQuizQuestion(
                    question = "With a 1:2 Risk-to-Reward ratio, what is your breakeven win rate?",
                    options = listOf("50%", "33.3%", "25%"),
                    correctIndex = 1,
                    explanation = "When winners pay 2x your losers, winning 1 trade cancels out 2 losses (1 ÷ 3 = 33.3%)."
                ),
                AcademyQuizQuestion(
                    question = "If your account drops 50%, how much gain do you need to recover to breakeven?",
                    options = listOf("50%", "75%", "100%"),
                    correctIndex = 2,
                    explanation = "Dropping from $1,000 to $500 requires making +$500 on $500 — a 100% gain!"
                )
            ),
            aiTutorPrompt = "Quiz me step by step on Forex risk management, the 1% rule, and Risk-to-Reward math using my current PipLuxe account balance. Keep it friendly and simple.",
            practiceTarget = AcademyPracticeTarget.LOT_CALCULATOR,
            sourceLabel = "Investopedia: Risk Management",
            sourceUrl = "https://www.investopedia.com/articles/trading/09/risk-management.asp"
        ),
        AcademyLesson(
            id = "nse_kenya_beginner",
            order = 4,
            title = "Buying Kenyan Stocks (NSE Guide)",
            subtitle = "Step-by-step guide to CDS accounts, M-PESA funding & blue-chips",
            category = AcademyCategory.KENYA_NSE,
            track = AcademyTrack.CORE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 4,
            summary = "You can own shares in Kenyan companies like Safaricom, Equity Group, KCB, and EABL by opening a free CDS account through a CMA-licensed stockbroker.",
            sections = listOf(
                AcademySection(
                    heading = "1. Open a CDS Account (Free)",
                    body = "A CDS (Central Depository System) account is like a digital bank account that safely holds your shares under your name via CDSC Kenya.",
                    bullets = listOf(
                        "You open it through a CMA-licensed stockbroker (CDA), such as SBG Securities, Faida, AIB-AXYS Africa, Kingdom Securities, Genghis Capital, or Dyer & Blair.",
                        "Required documents: National ID / Passport, KRA PIN Certificate, and a passport photo or selfie.",
                        "Apply digitally using broker apps or the official CDSC Dosikaa app (usually approved in 24–48 hours)."
                    )
                ),
                AcademySection(
                    heading = "2. Fund via M-PESA & Pick Stocks",
                    body = "Once approved, deposit capital through your broker's M-PESA Paybill or bank transfer. Minimum deposits are often around KSh 1,000–3,000, and the NSE lets you buy as little as 1 share.",
                    bullets = listOf(
                        "Telcos: Safaricom (SCOM)",
                        "Banking: Equity Group (EQTY), KCB Group, Co-op Bank, StanChart",
                        "Manufacturing: EABL, BAT Kenya"
                    )
                ),
                AcademySection(
                    heading = "3. Place Order & Settlement (T+3)",
                    body = "Place either a Market Order (immediate fill at market price) or a Limit Order (only buy at your chosen maximum price).",
                    bullets = listOf(
                        "Under T+3 settlement, shares officially reflect in your CDS account 3 business days after execution.",
                        "Check brokerage fees/commissions before buying tiny 1-share orders.",
                        "Owning shares makes you eligible for dividends announced by the company."
                    )
                )
            ),
            workedExampleTitle = "Starter NSE Checklist",
            workedExampleBody = "1. Prepare ID + KRA PIN\n2. Register CDS account via a CMA-licensed broker or Dosikaa\n3. Fund broker account via M-PESA\n4. Place a Limit Order on a blue-chip company you understand\n5. Track dividends — NSE trading hours are Mon–Fri, 09:00–15:00 EAT.",
            beginnerMistake = "Using unlicensed Telegram/WhatsApp 'brokers' promising guaranteed daily returns. Always verify your broker is licensed by Kenya's Capital Markets Authority (CMA).",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "What account holds your Kenyan NSE shares electronically in your name?",
                    options = listOf("CDS Account", "Checking Account", "SWIFT Account"),
                    correctIndex = 0,
                    explanation = "A Central Depository System (CDS) account stores your NSE shares electronically with CDSC."
                ),
                AcademyQuizQuestion(
                    question = "Who licenses legal stockbrokers in Kenya?",
                    options = listOf("Any social media group", "Capital Markets Authority (CMA)", "Private forex bots"),
                    correctIndex = 1,
                    explanation = "Always trade through brokers licensed and regulated by the Capital Markets Authority (CMA)."
                ),
                AcademyQuizQuestion(
                    question = "How long does standard NSE share settlement (T+3) take?",
                    options = listOf("Instant (0 days)", "3 business days", "30 calendar days"),
                    correctIndex = 1,
                    explanation = "T+3 means trade execution day plus 3 business days for shares to settle in your CDS account."
                )
            ),
            aiTutorPrompt = "Explain how a beginner in Kenya starts investing on the Nairobi Securities Exchange (NSE): how to pick a CMA-licensed broker, open a CDS account, fund with M-PESA, and compare Safaricom, KCB, Equity, and EABL safely without fabricating live share prices.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Nairobi Securities Exchange (NSE)",
            sourceUrl = "https://www.nse.co.ke/"
        ),
        AcademyLesson(
            id = "orders_and_psychology",
            order = 5,
            title = "Order Types & Trading Psychology",
            subtitle = "Master execution and avoid emotional mistakes",
            category = AcademyCategory.MINDSET,
            track = AcademyTrack.CORE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 4,
            summary = "Even a winning strategy fails if emotions run the show. Knowing the 4 basic order types and taming FOMO/revenge trading separates pros from gamblers.",
            sections = listOf(
                AcademySection(
                    heading = "The 4 Core Order Types",
                    body = "Orders are exact instructions you give your broker:",
                    bullets = listOf(
                        "Market Order: Buy/sell immediately at the current best price (fast, but possible slippage).",
                        "Limit Order: Wait to buy lower or sell higher at your exact chosen price (guarantees price, not fill).",
                        "Stop-Loss (SL): Closes your trade automatically to cap max loss.",
                        "Take-Profit (TP): Locks in profits automatically at your target price."
                    )
                ),
                AcademySection(
                    heading = "Top Emotional Traps",
                    body = "Markets test your patience and ego every day.",
                    bullets = listOf(
                        "Revenge Trading: Jumping right back in with double lot size after a loss to 'win it back'.",
                        "FOMO: Chasing a big green candle at the absolute top out of fear of missing out.",
                        "Hope & Denial: Moving or deleting a stop-loss while watching losses pile up.",
                        "Cutting Winners Early: Closing good trades too fast out of anxiety while holding losers forever."
                    )
                )
            ),
            workedExampleTitle = "Pre-Trade Ritual (30 Seconds)",
            workedExampleBody = "Before clicking Buy or Sell, write in your Trading Journal:\n• Why am I taking this trade?\n• Where is my Stop-Loss (1% max risk)?\n• Where is my Take-Profit (at least 1:2 R:R)?\nIf you can't answer all 3 calmly, skip the trade!",
            beginnerMistake = "Opening live real-money accounts before practicing on a free demo account and logging at least 20–30 journaled trades.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "Which order type guarantees price control but NOT guaranteed execution?",
                    options = listOf("Market Order", "Limit Order", "Margin Call"),
                    correctIndex = 1,
                    explanation = "A Limit Order only fills if the market reaches your specified price (or better)."
                ),
                AcademyQuizQuestion(
                    question = "What is 'revenge trading'?",
                    options = listOf("Taking a calm break after a loss", "Doubling up impulsively to win back a loss immediately", "Using a 1% stop-loss"),
                    correctIndex = 1,
                    explanation = "Revenge trading lets anger override your risk rules and is one of the fastest ways to blow an account."
                )
            ),
            aiTutorPrompt = "Act as my trading psychology coach. Help me build a simple 5-point beginner pre-trade checklist to avoid FOMO, revenge trading, and moving my stop-loss.",
            practiceTarget = AcademyPracticeTarget.JOURNAL,
            sourceLabel = "BabyPips: Trading Psychology",
            sourceUrl = "https://www.babypips.com/learn/forex/trading-psychology"
        ),

        // ============================================================
        // TRACK 2: SIMPLIFIED CANDLESTICK TRADING BIBLE (Beginner -> Pro)
        // ============================================================
        AcademyLesson(
            id = "ctb_1_anatomy",
            order = 1,
            title = "Session 1: Candle Anatomy & Psychology",
            subtitle = "Candlestick Bible · Learn who won the battle on every bar",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 3,
            summary = "Japanese candlesticks show the tug-of-war between buyers (bulls) and sellers (bears) inside one timeframe using Open, High, Low, and Close (OHLC).",
            sections = listOf(
                AcademySection(
                    heading = "Read the Body & Wicks Like a Story",
                    body = "Don't memorize names first — ask 'Who was in control at the close?'",
                    bullets = listOf(
                        "Long green/bullish body: Buyers dominated from open to close.",
                        "Long red/bearish body: Sellers dominated from open to close.",
                        "Long lower wick: Sellers pushed price down, but buyers fought back hard and rejected lows.",
                        "Long upper wick: Buyers pushed price up, but sellers slammed it back down."
                    )
                ),
                AcademySection(
                    heading = "Starter Single-Candle Signals",
                    body = "Three simple shapes you will spot on every chart:",
                    bullets = listOf(
                        "Doji: Open ≈ Close (looks like a + cross). Pure indecision between buyers and sellers.",
                        "Dragonfly Doji: Long lower wick at support → bullish hint.",
                        "Gravestone Doji: Long upper wick at resistance → bearish hint.",
                        "Hammer / Shooting Star: Tiny body + 2× wick rejecting a key level."
                    )
                )
            ),
            workedExampleTitle = "Quick Reading Test",
            workedExampleBody = "Look at the last candle on your chart:\n• Is the body big or tiny? (Big = strong momentum, tiny = hesitation)\n• Where is the longest wick? (Wick on bottom = buyers rejecting lower prices)\n• Always read candles at key levels, never in random empty space!",
            beginnerMistake = "Memorizing 40 pattern names without understanding buyer vs. seller rejection. Understand the story behind the wicks first.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "What does a very long lower wick at a support zone tell you?",
                    options = listOf("Sellers easily broke lower", "Buyers rejected lower prices strongly", "The market is closed"),
                    correctIndex = 1,
                    explanation = "A long lower wick shows price fell, then buyers stepped in aggressively to push it back up before the close."
                ),
                AcademyQuizQuestion(
                    question = "Which Doji shape forms a long lower wick and hints at bullish rejection at support?",
                    options = listOf("Dragonfly Doji", "Gravestone Doji", "Bearish Marubozu"),
                    correctIndex = 0,
                    explanation = "A Dragonfly Doji looks like a 'T' with a long lower wick showing strong buying rejection."
                )
            ),
            aiTutorPrompt = "Teach me Session 1 of the Candlestick Trading Bible in super simple words: OHLC anatomy, body vs wicks, and Dragonfly vs Gravestone Doji.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Investopedia: Candlestick Charting",
            sourceUrl = "https://www.investopedia.com/trading/candlestick-charting-what-is-it/"
        ),
        AcademyLesson(
            id = "ctb_2_reversals",
            order = 2,
            title = "Session 2: Core Reversal Patterns",
            subtitle = "Candlestick Bible · Engulfing, Stars, Harami & Tweezers",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.BEGINNER,
            readMinutes = 4,
            summary = "When a trend loses steam at a key ceiling or floor, multi-candle reversal patterns reveal momentum shifting from one side to the other.",
            sections = listOf(
                AcademySection(
                    heading = "Two-Candle Power Moves",
                    body = "These two formations are the backbone of price action reversals:",
                    bullets = listOf(
                        "Bullish Engulfing: Small red candle followed by a large green candle that completely covers the red body (buyers took over).",
                        "Bearish Engulfing: Small green candle followed by a big red candle that swallows it (sellers took over).",
                        "Harami ('pregnant'): A tiny inside candle after a strong trend candle — momentum is slowing down.",
                        "Tweezer Tops / Bottoms: Two candles matching nearly the exact same high or low, proving price cannot break through."
                    )
                ),
                AcademySection(
                    heading = "Three-Candle Turning Points",
                    body = "Great for catching major swing highs and swing lows on Daily/4H charts:",
                    bullets = listOf(
                        "Morning Star (Bullish): Big red candle → small indecision candle → strong green candle closing back above midpoint.",
                        "Evening Star (Bearish): Big green candle → small indecision candle → strong red candle confirming sellers."
                    )
                )
            ),
            workedExampleTitle = "Morning Star Flow",
            workedExampleBody = "1. Day 1: Strong drop into support (sellers confident).\n2. Day 2: Tiny Doji/spinning top (sellers exhausted).\n3. Day 3: Strong green candle (buyers take control!).\nPro check: Wait for Day 3 to CLOSE before acting — never guess mid-candle.",
            beginnerMistake = "Entering BEFORE the candle closes! A pattern can completely disappear in the final 5 minutes before close.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "When is a candlestick reversal pattern officially confirmed?",
                    options = listOf("While it is still forming", "Only after the final candle closes", "Whenever a friend texts you"),
                    correctIndex = 1,
                    explanation = "Always wait for candle close — intra-bar spikes often pull back and erase the signal."
                ),
                AcademyQuizQuestion(
                    question = "A 3-candle pattern at a market bottom showing Red → Tiny Indecision → Strong Green is called:",
                    options = listOf("Morning Star", "Evening Star", "Shooting Star"),
                    correctIndex = 0,
                    explanation = "A Morning Star marks a bullish momentum shift at the bottom of a downtrend."
                )
            ),
            aiTutorPrompt = "Simplify Bullish/Bearish Engulfing, Morning Star, Evening Star, Harami, and Tweezers with easy memory tricks for a beginner.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Candlestick Reversal Guide",
            sourceUrl = "https://www.babypips.com/learn/forex/japanese-candlesticks-cheat-sheet"
        ),
        AcademyLesson(
            id = "ctb_3_structure",
            order = 3,
            title = "Session 3: Market Structure & Top-Down",
            subtitle = "Candlestick Bible · Map the big picture before zooming in",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.INTERMEDIATE,
            readMinutes = 4,
            summary = "The biggest secret in the Candlestick Trading Bible: patterns ONLY work when paired with market structure, support/resistance zones, and top-down timeframe alignment.",
            sections = listOf(
                AcademySection(
                    heading = "Read the 3 Market States",
                    body = "Before looking for ANY candle pattern, label the chart:",
                    bullets = listOf(
                        "Uptrend: Higher Highs (HH) and Higher Lows (HL) → focus on BUY setups at pullbacks.",
                        "Downtrend: Lower Highs (LH) and Lower Lows (LL) → focus on SELL setups at rallies.",
                        "Range / Sideways: Bouncing between a clear Support floor and Resistance ceiling."
                    )
                ),
                AcademySection(
                    heading = "Top-Down Analysis (3-Timeframe Map)",
                    body = "Pros never live on the 1-minute chart blindly:",
                    bullets = listOf(
                        "Daily / Weekly: Mark major Support & Resistance zones (the map).",
                        "4-Hour (4H): Confirm trend direction & pullbacks (the plan).",
                        "1-Hour / 15-Min: Look for your Pin Bar, Engulfing, or Inside Bar entry trigger!"
                    )
                )
            ),
            workedExampleTitle = "Zone vs. Thin Line",
            workedExampleBody = "Instead of drawing a razor-thin line at 1.0850, draw a Support ZONE (e.g., 1.0842 – 1.0858). Markets rarely turn at one exact pip — zones prevent you from missing great setups or getting shaken out early.",
            beginnerMistake = "Trading bullish candles straight underneath a massive Daily Resistance ceiling — you're buying right into a brick wall!",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "An uptrend is clearly identified by which structure?",
                    options = listOf("Higher Highs & Higher Lows", "Lower Highs & Lower Lows", "Random flat spikes"),
                    correctIndex = 0,
                    explanation = "Higher Highs (HH) and Higher Lows (HL) prove buyers are stepping in at higher prices each swing."
                ),
                AcademyQuizQuestion(
                    question = "In top-down analysis, which timeframe is best for marking major structural zones?",
                    options = listOf("1-minute chart", "Daily / 4H higher timeframe", "Tick chart"),
                    correctIndex = 1,
                    explanation = "Higher timeframes carry far more institutional weight and filter out lower-timeframe noise."
                )
            ),
            aiTutorPrompt = "Walk me through a simple top-down analysis workflow (Daily -> 4H -> 1H) so I stop trading candlestick patterns in the wrong market context.",
            practiceTarget = AcademyPracticeTarget.TOOLS,
            sourceLabel = "Investopedia: Support & Resistance",
            sourceUrl = "https://www.investopedia.com/trading/support-and-resistance-basics/"
        ),
        AcademyLesson(
            id = "ctb_4_pin_bar",
            order = 4,
            title = "Session 4: Pro Pin Bar Strategy",
            subtitle = "Candlestick Bible · High-probability rejection entries",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.PRO,
            readMinutes = 4,
            summary = "The Pin Bar (rejection bar) is the signature setup of the Candlestick Trading Bible: a tiny body with a long wick (2–3× the body) slicing through a key level and rejecting hard.",
            sections = listOf(
                AcademySection(
                    heading = "Rules of a True Pro Pin Bar",
                    body = "Skip weak, messy candles. Filter strictly for A+ Pin Bars:",
                    bullets = listOf(
                        "Long rejection wick is at least 2× to 3× longer than the real body.",
                        "Very small opposite wick ('nose') — clean one-sided rejection.",
                        "Must protrude beyond nearby price or poke cleanly through a key S&R zone."
                    )
                ),
                AcademySection(
                    heading = "2 Ways Pros Trade the Pin Bar",
                    body = "Always demand structural confluence:",
                    bullets = listOf(
                        "1. Trend-Continuation Pin Bar: Wait for price to pull back to an upward trendline or EMA 20/50 and print a bullish Pin Bar in the trend's direction.",
                        "2. Range-Boundary Pin Bar: Fade clean Pin Bars formed right at the top ceiling or bottom floor of a sideways range."
                    )
                )
            ),
            workedExampleTitle = "Entry & Stop-Loss Placement",
            workedExampleBody = "Bullish Pin Bar bouncing off Support:\n• Aggressive Entry: Right after candle close.\n• Conservative Entry: Limit order at 50% retracement of the Pin Bar wick (better R:R, may miss some fills).\n• Stop-Loss: A few pips BELOW the bottom tip of the rejection wick.\n• Target: Next major Resistance zone (aim for ≥ 1:2 R:R).",
            beginnerMistake = "Trading tiny Pin Bars in the middle of a choppy range with zero confluence. Location beats shape every single time.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "Where should your stop-loss typically sit on a bullish Pin Bar trade?",
                    options = listOf("Right at the entry price", "Slightly below the Pin Bar's long rejection wick", "200 pips away randomly"),
                    correctIndex = 1,
                    explanation = "If price breaks back past the rejection wick tip, your rejection thesis is invalidated."
                ),
                AcademyQuizQuestion(
                    question = "How long should a textbook Pin Bar's rejection wick be relative to its body?",
                    options = listOf("Shorter than the body", "Equal to the body", "At least 2–3× the body"),
                    correctIndex = 2,
                    explanation = "A wick 2–3× longer than the small body proves sharp, decisive institutional rejection."
                )
            ),
            aiTutorPrompt = "Explain the Pro Pin Bar Strategy from the Candlestick Trading Bible, including the 50% wick entry trick and when to skip a bad Pin Bar.",
            practiceTarget = AcademyPracticeTarget.LOT_CALCULATOR,
            sourceLabel = "Price Action Pin Bar Guide",
            sourceUrl = "https://www.investopedia.com/terms/p/pinbar.asp"
        ),
        AcademyLesson(
            id = "ctb_5_engulfing_pro",
            order = 5,
            title = "Session 5: Pro Engulfing & Supply/Demand",
            subtitle = "Candlestick Bible · Momentum confirmation at key zones",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.PRO,
            readMinutes = 4,
            summary = "When a fresh Supply/Demand zone, Fibonacci retracement, or Moving Average meets a decisive Engulfing Bar, it shows strong institutional orders stepping in.",
            sections = listOf(
                AcademySection(
                    heading = "Stack Confluence Before Clicking",
                    body = "Look for Engulfing Bars aligning with at least 2 of these:",
                    bullets = listOf(
                        "Key horizontal Support/Resistance or fresh Supply/Demand base.",
                        "Fibonacci 50% or 61.8% retracement of the previous impulse leg.",
                        "Dynamic Moving Average bounce (e.g., 20 EMA / 50 EMA in a trending market)."
                    )
                ),
                AcademySection(
                    heading = "Execution Blueprint",
                    body = "Keep rules simple and repeatable:",
                    bullets = listOf(
                        "Wait for the engulfing candle to CLOSE fully past the prior candle's body.",
                        "Place SL slightly beyond the engulfing pattern's extreme high/low.",
                        "Target the previous swing high/low or next S&R zone for minimum 1:2 R:R."
                    )
                )
            ),
            workedExampleTitle = "Checklist Example",
            workedExampleBody = "Uptrend pullback lands on:\n1. Prior broken Resistance (now Support).\n2. 61.8% Fibonacci zone.\n3. Decisive Bullish Engulfing candle closes.\n→ Size your lot in PipLuxe's Lot Calculator for 1% max risk based on the distance from entry to below the candle low.",
            beginnerMistake = "Chasing an unusually huge news engulfing bar (e.g. 5× normal candle size) — your stop-loss becomes way too wide and R:R is ruined.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "Which Fibonacci levels are most commonly watched for Engulfing Bar pullbacks?",
                    options = listOf("5% and 10%", "50% and 61.8%", "120% and 150%"),
                    correctIndex = 1,
                    explanation = "The 50% and 61.8% retracement zones are classic pullback areas for trend continuation confluence."
                ),
                AcademyQuizQuestion(
                    question = "Why should you skip an abnormally gigantic news Engulfing candle?",
                    options = listOf("It makes stop-loss distance huge and hurts R:R", "Brokers ban trading green candles", "It always reverses 100%"),
                    correctIndex = 0,
                    explanation = "Huge spike candles stretch your stop distance far from structure, hurting risk-to-reward efficiency."
                )
            ),
            aiTutorPrompt = "Show me a pro Engulfing Bar + Supply/Demand + Fibonacci 50/61.8% checklist and explain how to tell a valid institutional engulfing bar from random noise.",
            practiceTarget = AcademyPracticeTarget.TOOLS,
            sourceLabel = "Investopedia: Engulfing Patterns",
            sourceUrl = "https://www.investopedia.com/terms/b/bullishengulfingpattern.asp"
        ),
        AcademyLesson(
            id = "ctb_6_inside_bar",
            order = 6,
            title = "Session 6: Inside Bar & Fakeout Trap",
            subtitle = "Candlestick Bible · Trade compression & institutional traps",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.PRO,
            readMinutes = 4,
            summary = "An Inside Bar forms when a candle stays completely inside the High-Low range of the previous 'Mother Bar'. It acts like a coiled spring before an explosive move.",
            sections = listOf(
                AcademySection(
                    heading = "Standard Breakout Continuation",
                    body = "Best used in strong, clean trends (not messy sideways chop):",
                    bullets = listOf(
                        "Mother Bar: Large candle setting the High & Low boundaries.",
                        "Inside Bar: Smaller candle fully tucked inside that range (volatility pause).",
                        "Classic entry: Trade the breakout above the Mother Bar high in an uptrend (or below its low in a downtrend)."
                    )
                ),
                AcademySection(
                    heading = "The Pro Fakeout (False Breakout) Setup",
                    body = "Retail traders often get trapped on breakouts against the real trend:",
                    bullets = listOf(
                        "Price briefly pokes out of the Mother Bar in one direction (grabbing stop-losses).",
                        "Then it snaps right back inside and closes aggressively with a long rejection wick.",
                        "Pros enter in the OPPOSITE direction once the trap confirms — catching trapped traders fueling the real move!"
                    )
                )
            ),
            workedExampleTitle = "Mother Bar + Fakeout",
            workedExampleBody = "1. Daily uptrend pauses with a Mother Bar + Inside Bar.\n2. Price dips briefly below the Inside Bar low, triggering panic sellers.\n3. Price whipsaws back up and closes strongly above the Inside Bar → bullish rejection confirming buyers are in charge!",
            beginnerMistake = "Trading every single Inside Bar inside a tight, dead-volume consolidation box where price keeps chopping both ways.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "What defines an Inside Bar?",
                    options = listOf("Its High is lower AND Low is higher than the prior Mother Bar", "It is twice as large as the previous bar", "It has no wicks"),
                    correctIndex = 0,
                    explanation = "The entire Inside Bar range is contained within the High-Low range of the preceding Mother Bar."
                ),
                AcademyQuizQuestion(
                    question = "In a pro Fakeout (False Breakout) setup, what happens right after price pokes outside the range?",
                    options = listOf("It trends smoothly away forever", "It sharply rejects back inside, trapping breakout traders", "Volume permanently hits zero"),
                    correctIndex = 1,
                    explanation = "False breakouts sweep liquidity/stops outside the bar before reversing sharply into the true move."
                )
            ),
            aiTutorPrompt = "Explain the Inside Bar breakout vs. the Pro Fakeout (False Breakout) strategy simply, with stop-loss and take-profit rules.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Investopedia: Inside Day Pattern",
            sourceUrl = "https://www.investopedia.com/terms/i/inside-day.asp"
        ),
        AcademyLesson(
            id = "ctb_7_mastery",
            order = 7,
            title = "Session 7: Pro Mastery & Execution Plan",
            subtitle = "Candlestick Bible · Turn patterns into a calm trading business",
            category = AcademyCategory.MINDSET,
            track = AcademyTrack.CANDLESTICK_BIBLE,
            level = AcademyLevel.PRO,
            readMinutes = 3,
            summary = "Consistent pros don't chase 20 patterns — they pick 1–2 A+ setups (e.g., Pin Bar or Engulfing at structure), cap risk at 1%, journal every trade, and let probability work.",
            sections = listOf(
                AcademySection(
                    heading = "The 4-Step A+ Filter",
                    body = "If ANY step fails, simply pass on the trade:",
                    bullets = listOf(
                        "1. Trend / Structure: Do I clearly know if we are trending or ranging?",
                        "2. Level: Is price at a real Support/Resistance, Supply/Demand, or Trendline?",
                        "3. Signal: Did a textbook Pin Bar, Engulfing, or Inside Bar fakeout CLOSE here?",
                        "4. Math: Is R:R at least 1:2 and risk capped at 1% in PipLuxe's Lot Calculator?"
                    )
                ),
                AcademySection(
                    heading = "Build Real Skill Safely",
                    body = "Treat your first 100 journaled setups like university tuition:",
                    bullets = listOf(
                        "Test your favorite single setup for 30 demo trades in the PipLuxe Journal.",
                        "Review screenshots of winning vs. losing trades every weekend.",
                        "Never tweak your rules after just 1 or 2 losses."
                    )
                )
            ),
            workedExampleTitle = "Weekly Review Routine",
            workedExampleBody = "Every Saturday (15 minutes):\n• Open PipLuxe Trading Journal → check Win Rate & Profit Factor.\n• Tag your top 2 mistakes (FOMO? Early exit? No confluence?).\n• Pick ONE rule to improve next week!",
            beginnerMistake = "Switching strategies every week ('indicator hopping') instead of mastering one proven price-action setup across 30+ logged trades.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "How many A+ setups should a developing trader focus on mastering first?",
                    options = listOf("1 to 2 clear setups", "15 different setups simultaneously", "Zero rules — pure gut feeling"),
                    correctIndex = 0,
                    explanation = "Deep mastery of 1–2 high-confluence setups builds consistency far faster than juggling dozens."
                )
            ),
            aiTutorPrompt = "Help me write a 1-page personal trading plan based on the Candlestick Trading Bible rules (1–2 setups, 1% risk, 1:2 R:R, and weekly journaling).",
            practiceTarget = AcademyPracticeTarget.JOURNAL,
            sourceLabel = "BabyPips: Building a Trading Plan",
            sourceUrl = "https://www.babypips.com/learn/forex/trading-plans"
        ),

        // ============================================================
        // TRACK 3: @REALPIZZOFX YOUTUBE CHANNEL STUDY NOTES
        // ============================================================
        AcademyLesson(
            id = "rpfx_options_table",
            order = 1,
            title = "PUT & CALLS Options Table Explained",
            subtitle = "RealPizzofx Study Notes · Read Strike, Delta & Implied Volatility",
            category = AcademyCategory.FOREX,
            track = AcademyTrack.REALPIZZOFX,
            level = AcademyLevel.PRO,
            readMinutes = 5,
            videoMeta = "42:05 · 17K views · 9mo ago",
            summary = "Study guide based on @Realpizzofx's top video showing how institutional traders read GBP/JPY & FX Call/Put options tables to spot key strike magnets, Delta exposure, and Implied Volatility.",
            sections = listOf(
                AcademySection(
                    heading = "Calls vs. Puts (Plain English)",
                    body = "Options give the buyer the RIGHT (not obligation) to buy or sell at a set Strike price before expiration:",
                    bullets = listOf(
                        "CALL Option: Bullish bet or upside protection (expecting price UP above Strike).",
                        "PUT Option: Bearish bet or downside protection (expecting price DOWN below Strike).",
                        "High Put/Call skew shows big players paying extra to hedge one direction."
                    )
                ),
                AcademySection(
                    heading = "How to Read the Options Table Columns",
                    body = "When scanning an options chain like the one shown in the @Realpizzofx video (Strike, Delta, Implied Vol):",
                    bullets = listOf(
                        "Strike Price: The exact price level where large contracts sit — heavy strikes often act like short-term magnets or S&R walls.",
                        "Delta (Δ): How fast option price moves per unit move in spot price — AND roughly the probability of finishing in-the-money (e.g., 0.30 Delta ≈ 30% chance; Calls 0 to +1, Puts 0 to -1).",
                        "Implied Volatility (IV): Market's forecast of expected price swings baked into the option price. High IV = big expected move / nervous market."
                    )
                ),
                AcademySection(
                    heading = "How Forex Traders Use This Data",
                    body = "You don't have to trade options yourself to benefit from watching the table:",
                    bullets = listOf(
                        "Spot where banks are heavily positioned (large Call vs. Put open interest).",
                        "Check Implied Volatility before big news — rising IV warns of wider stop-loss needs.",
                        "Compare FX Put/Call risk reversals to validate your directional bias on GBP/JPY, EUR/USD, or Gold."
                    )
                )
            ),
            workedExampleTitle = "Quick Delta Example",
            workedExampleBody = "On a GBP/JPY options chain:\n• A 0.50 Delta Call is roughly At-The-Money (~50/50 odds).\n• A 0.25 Delta Put is Out-Of-The-Money (~25% market-implied odds of finishing below that strike).\nIf Put IV is much higher than Call IV at 25-Delta, institutions are aggressively paying up for downside protection!",
            beginnerMistake = "Treating Delta probabilities as guarantees. Implied Volatility & Delta reflect current market pricing — surprise news can blow right through a strike.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "Which option type is associated with hedging downside risk / bearish bets?",
                    options = listOf("PUT Option", "CALL Option", "Limit Order"),
                    correctIndex = 0,
                    explanation = "A PUT option gains value when price drops below the strike price, making it the standard downside hedge."
                ),
                AcademyQuizQuestion(
                    question = "What does a 0.30 Delta Call roughly approximate?",
                    options = listOf("30% chance of finishing in-the-money", "300 pip guaranteed profit", "30% leverage ratio"),
                    correctIndex = 0,
                    explanation = "Delta approximates both option price sensitivity and rough probability of expiring in-the-money."
                ),
                AcademyQuizQuestion(
                    question = "What does rising Implied Volatility (IV) signal?",
                    options = listOf("Market expects larger price swings / higher uncertainty", "Market is completely flat", "Trading fees dropped to zero"),
                    correctIndex = 0,
                    explanation = "High IV means traders are paying more for options because they anticipate bigger volatility."
                )
            ),
            aiTutorPrompt = "Explain the @Realpizzofx video topic 'PUT and CALLS options table' (Strike, Delta, Implied Volatility, and Put/Call skew) for a Forex trader analyzing GBP/JPY and EUR/USD in plain English.",
            practiceTarget = AcademyPracticeTarget.TOOLS,
            sourceLabel = "Watch on @Realpizzofx (YouTube)",
            sourceUrl = REALPIZZOFX_CHANNEL_URL
        ),
        AcademyLesson(
            id = "rpfx_fear_greed_vix",
            order = 2,
            title = "Fear & Greed Index vs. VIX Index",
            subtitle = "RealPizzofx Study Notes · Read Risk-On vs. Risk-Off currency flows",
            category = AcademyCategory.FOREX,
            track = AcademyTrack.REALPIZZOFX,
            level = AcademyLevel.INTERMEDIATE,
            readMinutes = 4,
            videoMeta = "39:54 · 8.3K views · 1y ago",
            summary = "Study guide based on @Realpizzofx's sentiment breakdown comparing the VIX volatility gauge, Fear & Greed composite score, and FX currency strength boards (like FX Blue).",
            sections = listOf(
                AcademySection(
                    heading = "VIX vs. Fear & Greed (The Real Difference)",
                    body = "Both measure market mood, but they use completely different math:",
                    bullets = listOf(
                        "VIX (CBOE Volatility Index): Pure 30-day expected volatility priced from S&P 500 options. Spikes UP sharply when markets panic (no 'greed' side — mainly tracks expected fear/turbulence).",
                        "Fear & Greed Index: A composite score from 0 (Extreme Fear) to 100 (Extreme Greed) blending momentum, breadth, safe-haven demand, junk bonds, Put/Call ratio, AND the VIX itself."
                    )
                ),
                AcademySection(
                    heading = "How Sentiment Moves Forex Pairs",
                    body = "Pair global sentiment with a currency strength board to spot the strongest vs. weakest currencies:",
                    bullets = listOf(
                        "Risk-OFF (VIX spiking / Extreme Fear): Capital hides in safe havens → USD, CHF, and JPY often strengthen while AUD, NZD, and emerging currencies weaken.",
                        "Risk-ON (VIX calm / Greed): Investors chase growth → AUD, NZD, Equities, and Risk currencies tend to outperform safe havens."
                    )
                )
            ),
            workedExampleTitle = "Daily Sentiment Routine",
            workedExampleBody = "1. Check VIX trend: Is fear rising or falling?\n2. Check Fear & Greed (0–100): Are traders overly greedy (>75) or panicking (<25)?\n3. Pair STRONGEST currency vs. WEAKEST currency (e.g. if JPY is strongest in Risk-OFF and AUD is weakest, watch AUD/JPY short setups!).",
            beginnerMistake = "Blindly buying the dip just because Fear & Greed hits 'Fear', or ignoring VIX spikes when trading carry/emerging currencies.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "When the VIX spikes sharply, which currencies historically act as safe havens?",
                    options = listOf("USD, CHF, and JPY", "AUD and NZD only", "All currencies drop equally"),
                    correctIndex = 0,
                    explanation = "During Risk-Off spikes, global capital typically rotates into safe havens like USD, CHF, and JPY."
                ),
                AcademyQuizQuestion(
                    question = "How is the Fear & Greed Index scaled?",
                    options = listOf("0 (Extreme Fear) to 100 (Extreme Greed)", "-50 to +50", "1:10 to 1:500"),
                    correctIndex = 0,
                    explanation = "The Fear & Greed Index scores composite market sentiment on a 0 to 100 scale."
                )
            ),
            aiTutorPrompt = "Explain the difference between the VIX index and Fear & Greed index for Forex trading, and show me how to align Risk-On/Risk-Off mood with currency strength pairs.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Watch on @Realpizzofx (YouTube)",
            sourceUrl = REALPIZZOFX_CHANNEL_URL
        ),
        AcademyLesson(
            id = "rpfx_volume_profile_fvg",
            order = 3,
            title = "Volume Profile, FVG & Liquidity Voids",
            subtitle = "RealPizzofx Study Notes · Spot institutional footprints & gaps",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.REALPIZZOFX,
            level = AcademyLevel.PRO,
            readMinutes = 5,
            videoMeta = "42:07 · 7.7K views · 1y ago",
            summary = "Study guide based on @Realpizzofx's Volume Profile & Smart Money video: combine horizontal Volume Profile (POC/HVN/LVN) with Imbalances, Fair Value Gaps (FVG), and Liquidity Voids.",
            sections = listOf(
                AcademySection(
                    heading = "1. Imbalance & Fair Value Gap (FVG)",
                    body = "When banks slam huge orders into the market, price flies vertically leaving one side unfilled — a 3-candle imbalance called an FVG:",
                    bullets = listOf(
                        "Candle 1: Normal candle before the push.",
                        "Candle 2: Huge impulsive green or red displacement candle.",
                        "Candle 3: The candle after — when Candle 1's wick and Candle 3's wick DO NOT overlap, the empty space across Candle 2 is the FVG!",
                        "Markets often retrace back into an FVG to 'rebalance' unfilled orders before continuing."
                    )
                ),
                AcademySection(
                    heading = "2. Liquidity Voids",
                    body = "A Liquidity Void is a larger, fast run of consecutive one-sided candles with almost no pullbacks (often from CPI/NFP news).",
                    bullets = listOf(
                        "Very little counter-volume traded in that thin stretch.",
                        "Price frequently slices swiftly back through voids later to fill the empty space."
                    )
                ),
                AcademySection(
                    heading = "3. Volume Profile & Point of Control (POC)",
                    body = "Unlike bottom volume bars (volume over time), Volume Profile draws volume HORIZONTALLY at every price level:",
                    bullets = listOf(
                        "POC (Point of Control): The exact price level with the HIGHEST traded volume — acts like a strong magnet and key institutional level.",
                        "HVN (High Volume Node): Heavy acceptance/battle zones where price tends to slow down.",
                        "LVN (Low Volume Node): Thin zones where price moves quickly — often overlaps right with FVGs!"
                    )
                )
            ),
            workedExampleTitle = "High-Confluence Setup",
            workedExampleBody = "1. Spot an aggressive impulse move on Gold (XAU/USD) or EUR/USD leaving a clean 3-candle FVG.\n2. Pull a Fixed Range Volume Profile across the swing.\n3. Wait patiently for price to pull back into the FVG + POC/LVN zone + print a confirmation candle before sizing at 1% risk.",
            beginnerMistake = "Marking every tiny gap on the 1-minute chart and blindly placing Limit Orders with no trend direction or confirmation.",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "How many candles make up a classic Fair Value Gap (FVG)?",
                    options = listOf("1 candle", "3 candles (gap between C1 and C3 across C2)", "10 candles"),
                    correctIndex = 1,
                    explanation = "An FVG forms across 3 candles when Candle 1 and Candle 3 wicks do not overlap around an impulsive Candle 2."
                ),
                AcademyQuizQuestion(
                    question = "In a Volume Profile, what does POC (Point of Control) represent?",
                    options = listOf("The price level with the highest traded volume", "The highest candle wick of the year", "The broker's commission"),
                    correctIndex = 0,
                    explanation = "POC marks the single price level where the greatest volume changed hands during that range."
                )
            ),
            aiTutorPrompt = "Teach me Volume Profile (POC, HVN, LVN), Fair Value Gaps (FVG), Imbalances, and Liquidity Voids inspired by the @Realpizzofx video — explain step by step how to combine them on Gold or EUR/USD.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Watch on @Realpizzofx (YouTube)",
            sourceUrl = REALPIZZOFX_CHANNEL_URL
        ),
        AcademyLesson(
            id = "rpfx_4_indicators",
            order = 4,
            title = "4 Major Confluence Indicators",
            subtitle = "RealPizzofx Study Notes · Keep charts clean with 4 complementary roles",
            category = AcademyCategory.CHARTS,
            track = AcademyTrack.REALPIZZOFX,
            level = AcademyLevel.INTERMEDIATE,
            readMinutes = 4,
            videoMeta = "42:12 · 5K views · 1y ago",
            summary = "Study guide based on @Realpizzofx's '4 major perfect indicators' concept: instead of stacking 4 redundant oscillators that say the same thing, give every indicator ONE distinct job.",
            sections = listOf(
                AcademySection(
                    heading = "The 4 Non-Overlapping Jobs",
                    body = "True indicator confluence means combining 4 DIFFERENT lenses — never 4 clones:",
                    bullets = listOf(
                        "1. Trend Filter (e.g., EMA 50 / SMA 200): Tells you whether to look for BUYS or SELLS.",
                        "2. Momentum Oscillator (e.g., RSI 14): Spots stretched pullbacks & turning-point circles near 30/70 or divergences.",
                        "3. Volatility Envelope (e.g., Bollinger Bands / ATR): Measures if price is coiled tight or stretched wide (and helps size Stop-Loss).",
                        "4. Volume / Structure (e.g., Volume Profile / Support & Resistance): Confirms real participation behind a bounce or breakout."
                    )
                ),
                AcademySection(
                    heading = "How to Spot Turning-Point Clusters",
                    body = "In the chart walkthrough style shown on @Realpizzofx, circle past reversals where the oscillator AND price structure aligned together:",
                    bullets = listOf(
                        "Mark where oscillator exhaustion coincided with clean Support/Resistance bounces.",
                        "Ignore oscillator extremes that fight a roaring higher-timeframe trend.",
                        "Require at least 3 of the 4 jobs to agree before taking any setup."
                    )
                )
            ),
            workedExampleTitle = "PipLuxe Chart Terminal Setup",
            workedExampleBody = "Open any symbol in PipLuxe's Chart Terminal:\n• Turn ON SMA 20 / EMA 50 (Trend)\n• Turn ON Bollinger (Volatility)\n• Turn ON RSI 14 (Momentum)\n• Check Volume bars below candles!\nYou already have all 4 roles built right into PipLuxe.",
            beginnerMistake = "Putting RSI + Stochastic + CCI + MACD all on one screen — they all measure momentum and trick beginners into 'false' triple confirmation!",
            quiz = listOf(
                AcademyQuizQuestion(
                    question = "Why shouldn't you use RSI, Stochastic, and CCI all together as your 'confluence'?",
                    options = listOf("They all measure momentum (redundant signals)", "They crash trading apps", "They only work on weekends"),
                    correctIndex = 0,
                    explanation = "True confluence combines distinct roles (Trend + Momentum + Volatility + Volume/Structure), not duplicate oscillators."
                ),
                AcademyQuizQuestion(
                    question = "Which indicator job helps measure whether price volatility is expanding or tightening?",
                    options = listOf("Bollinger Bands / ATR", "CDS Account", "Lot Size"),
                    correctIndex = 0,
                    explanation = "Bollinger Bands and ATR track volatility expansion and compression."
                )
            ),
            aiTutorPrompt = "Explain the 4 major complementary indicator roles (Trend, Momentum, Volatility, Volume/Structure) and give me a simple checklist to test them inside PipLuxe's Chart Terminal.",
            practiceTarget = AcademyPracticeTarget.MARKETS_NSE,
            sourceLabel = "Watch on @Realpizzofx (YouTube)",
            sourceUrl = REALPIZZOFX_CHANNEL_URL
        )
    )

    val glossary: List<GlossaryEntry> = listOf(
        GlossaryEntry("Pip", AcademyCategory.FOREX, "Standard unit measuring price movement: 0.0001 for most pairs, 0.01 for JPY pairs.", "EUR/USD 1.0850 → 1.0855 = 5 pips."),
        GlossaryEntry("Pipette", AcademyCategory.FOREX, "One-tenth of a pip (the 5th decimal place on standard pairs).", "EUR/USD 1.08505 shows 5 pipettes."),
        GlossaryEntry("Lot", AcademyCategory.FOREX, "Standardized trade size batch: Standard (100k), Mini (10k), Micro (1k), Nano (100).", "0.01 lot is 1 Micro Lot."),
        GlossaryEntry("Spread", AcademyCategory.FOREX, "The small difference between the Buy (Ask) and Sell (Bid) price charged by brokers.", "Ask 1.0852 - Bid 1.0850 = 2 pip spread."),
        GlossaryEntry("Leverage", AcademyCategory.FOREX, "Broker-provided ratio that lets small deposits control bigger positions.", "1:100 lets $100 control $10,000."),
        GlossaryEntry("Margin", AcademyCategory.FOREX, "The portion of your balance set aside to keep a leveraged trade open.", "At 1:50, $10,000 trade locks $200 margin."),
        GlossaryEntry("Margin Call", AcademyCategory.RISK, "Broker warning/auto-close when losses reduce equity below required margin.", "Happens when over-leveraged without a stop-loss."),
        GlossaryEntry("Stop-Loss (SL)", AcademyCategory.RISK, "Automatic order closing a losing trade at a preset price to cap risk.", "Risk max 1% by matching lot size to SL."),
        GlossaryEntry("Take-Profit (TP)", AcademyCategory.RISK, "Automatic order closing a winning trade when your target price is hit.", "Set TP at 2× your SL distance for 1:2 R:R."),
        GlossaryEntry("Risk-to-Reward (R:R)", AcademyCategory.RISK, "Ratio comparing potential loss to potential profit on a trade.", "Risking $10 to make $20 is 1:2 R:R."),
        GlossaryEntry("Pin Bar", AcademyCategory.CHARTS, "Candle with a tiny body and long rejection wick (2–3× body) at key structure.", "Long lower wick at support = bullish rejection."),
        GlossaryEntry("Engulfing Bar", AcademyCategory.CHARTS, "Two-candle reversal where the second body fully swallows the first.", "Big green bar covering a small red bar."),
        GlossaryEntry("Inside Bar", AcademyCategory.CHARTS, "Candle fully tucked inside the High-Low range of the previous Mother Bar.", "Signals compression before a breakout."),
        GlossaryEntry("Fakeout (False Breakout)", AcademyCategory.CHARTS, "When price briefly breaks a level to trap traders before reversing sharply.", "Classic institutional stop-hunt move."),
        GlossaryEntry("FVG (Fair Value Gap)", AcademyCategory.CHARTS, "3-candle imbalance where Candle 1 & 3 wicks leave a gap across impulsive Candle 2.", "Price often retraces to rebalance FVGs."),
        GlossaryEntry("Imbalance", AcademyCategory.CHARTS, "One-sided rapid price push where heavy orders leave the opposite side unfilled.", "Visible as tall impulsive candles with thin wicks."),
        GlossaryEntry("Liquidity Void", AcademyCategory.CHARTS, "Extended streak of rapid candles with little pullback and thin trading volume.", "Common after major CPI / NFP news releases."),
        GlossaryEntry("Volume Profile & POC", AcademyCategory.CHARTS, "Horizontal volume histogram by price; POC is the single highest-volume price.", "Institutions defend/revisit POC zones."),
        GlossaryEntry("VIX Index", AcademyCategory.FOREX, "CBOE Volatility Index measuring 30-day expected turbulence from S&P 500 options.", "VIX spike → Risk-Off favors USD/CHF/JPY."),
        GlossaryEntry("Fear & Greed Index", AcademyCategory.FOREX, "0 (Extreme Fear) to 100 (Extreme Greed) composite market sentiment score.", "Combines momentum, breadth, Put/Call & VIX."),
        GlossaryEntry("Call & Put Options", AcademyCategory.FOREX, "Calls bet/hedge UP; Puts bet/hedge DOWN at a set Strike before expiration.", "High Put/Call skew shows defensive hedging."),
        GlossaryEntry("Delta (Δ) & IV", AcademyCategory.FOREX, "Delta tracks option sensitivity (~expiry odds); IV prices expected future volatility.", "0.25 Delta Put ≈ 25% implied odds."),
        GlossaryEntry("Market Order", AcademyCategory.MINDSET, "Buy or sell right now at the best available live price.", "Instant fill, minor slippage possible."),
        GlossaryEntry("Limit Order", AcademyCategory.MINDSET, "Order to buy at/below or sell at/above a chosen price.", "Waits patiently for price to reach your zone."),
        GlossaryEntry("Slippage", AcademyCategory.MINDSET, "Difference between expected order price and actual fill price during fast moves.", "Common during major news releases."),
        GlossaryEntry("Support", AcademyCategory.CHARTS, "Price floor where strong buying interest tends to pause a downtrend.", "Previous lows often act as support."),
        GlossaryEntry("Resistance", AcademyCategory.CHARTS, "Price ceiling where strong selling interest tends to slow an uptrend.", "Previous highs often act as resistance."),
        GlossaryEntry("SMA / EMA", AcademyCategory.CHARTS, "Moving Averages that smooth prices to show trend. EMA reacts faster than SMA.", "Price above EMA 50 favors uptrend bias."),
        GlossaryEntry("RSI (14)", AcademyCategory.CHARTS, "Momentum oscillator (0–100). >70 is overbought; <30 is oversold.", "Check trend direction before reacting to RSI."),
        GlossaryEntry("Confluence", AcademyCategory.CHARTS, "When multiple independent clues point to the same setup.", "Support + EMA 50 + Pin Bar."),
        GlossaryEntry("CDS Account", AcademyCategory.KENYA_NSE, "Electronic account holding your Kenyan NSE shares securely via CDSC.", "Opened free via any CMA-licensed broker."),
        GlossaryEntry("T+3 Settlement", AcademyCategory.KENYA_NSE, "NSE settlement timeline: trade date plus 3 business days to reflect shares.", "Buy Monday → settles Thursday."),
        GlossaryEntry("Blue-Chip Stock", AcademyCategory.KENYA_NSE, "Large, well-established company with steady performance and dividend history.", "Examples: Safaricom, Equity, KCB, EABL."),
        GlossaryEntry("Dividend", AcademyCategory.KENYA_NSE, "Portion of a company's profits distributed to shareholders.", "Paid per share owned on the record date."),
        GlossaryEntry("FOMO", AcademyCategory.MINDSET, "Fear Of Missing Out — impulsively chasing a big move without a plan.", "Wait for pullbacks and stick to your rules.")
    )

    val webGuides: List<AcademySourceLink> = listOf(
        AcademySourceLink(
            title = "RealPizzofx (@Realpizzofx)",
            publisher = "YouTube Channel",
            description = "Full video walkthroughs on Options Tables, Fear & Greed vs VIX, Volume Profile/FVG & confluence indicators (6.74K subs · 10 videos).",
            url = REALPIZZOFX_CHANNEL_URL
        ),
        AcademySourceLink(
            title = "School of Pipsology",
            publisher = "BabyPips",
            description = "The most popular free step-by-step Forex course from preschool to graduation.",
            url = "https://www.babypips.com/learn/forex"
        ),
        AcademySourceLink(
            title = "Trading & Investing Dictionary",
            publisher = "Investopedia",
            description = "Clear institutional definitions for indicators, risk ratios, stocks, and macro news.",
            url = "https://www.investopedia.com/trading-4427765"
        ),
        AcademySourceLink(
            title = "Nairobi Securities Exchange (NSE)",
            publisher = "NSE Kenya",
            description = "Official Kenyan stock exchange portal, listed equities, and investor education.",
            url = "https://www.nse.co.ke/"
        ),
        AcademySourceLink(
            title = "CDSC Kenya & Dosikaa",
            publisher = "CDSC",
            description = "Official Central Depository guide for opening and checking your CDS share account.",
            url = "https://www.cdsckenya.com/"
        ),
        AcademySourceLink(
            title = "Licensed Brokers Directory",
            publisher = "CMA Kenya",
            description = "Verify any Kenyan stockbroker or investment bank is licensed before depositing money.",
            url = "https://www.cma.or.ke/"
        )
    )
}
