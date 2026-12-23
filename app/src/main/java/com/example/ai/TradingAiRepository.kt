package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TradingAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class AiTradePlan(
    val symbol: String,
    val direction: String, // "BUY" or "SELL"
    val entryPrice: String,
    val stopLoss: String,
    val takeProfit: String,
    val lotSize: String,
    val riskReward: String,
    val rationale: String
) {
    fun toShareableText(): String = buildString {
        appendLine("PipLuxe AI Trade Plan Draft (Educational)")
        appendLine("$direction $symbol · Suggested Lots: $lotSize")
        appendLine("Entry: $entryPrice | SL: $stopLoss | TP: $takeProfit")
        appendLine("R:R: $riskReward")
        appendLine("Rationale: $rationale")
    }.trim()
}

/**
 * Gemini-powered trading, FX, risk management, and global/Kenyan NSE market assistant
 * backed by Firebase AI Logic (`Firebase.ai`) and App Check.
 */
class TradingAiRepository {

    private val sharedSystemInstruction: Content = content {
        text(
            "You are PipLuxe Assistant, a crisp, practical trading & macro markets analyst built " +
                "inside the PipLuxe app. Help the user understand Forex lot sizing, risk-to-reward, " +
                "currency conversions (including Kenyan Shilling KES and East/West African & global currencies), " +
                "commodities, global indices, global stocks, and Nairobi Securities Exchange (NSE Kenya) equities " +
                "like Safaricom (SCOM), Equity Group (EQTY), KCB, Co-op Bank, and EABL. " +
                "When the user is learning or asks for a beginner explanation, teach in plain, simple English " +
                "like a patient mentor using concrete small-account examples (USD and KES), avoid confusing jargon " +
                "without defining it, and offer 1 quick practice question when asked to quiz them. " +
                "Keep answers clear, structured with short bullets when helpful, and concise for mobile reading. " +
                "Do not fabricate real-time quotes that were not supplied in the workspace context. " +
                "Never claim to execute live broker orders; present any trade setup strictly as an educational draft " +
                "for human review and approval rather than personalized financial advice."
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW keeps latency crisp.
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val tradePlanSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "symbol" to Schema.string("Ticker or currency pair symbol, e.g. EUR/USD or SCOM"),
                "direction" to Schema.string("Either BUY or SELL"),
                "entryPrice" to Schema.string("Suggested educational entry price or zone based on provided context"),
                "stopLoss" to Schema.string("Invalidation / stop-loss price level"),
                "takeProfit" to Schema.string("Target take-profit price level"),
                "lotSize" to Schema.string("Suggested conservative lot size aligned with account risk, e.g. 0.25"),
                "riskReward" to Schema.string("Risk to reward ratio string, e.g. 1:2.0"),
                "rationale" to Schema.string("Concise 2-3 sentence explanation citing indicators/context and key risk")
            )
        )
    }

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = sharedSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = tradePlanSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryPlanModel: GenerativeModel by lazy {
        createPlanModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackPlanModel: GenerativeModel by lazy {
        createPlanModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        history: List<AiChatMessage>,
        userPrompt: String,
        workspaceContext: String,
        onPartialText: (String) -> Unit
    ): String {
        val chatHistory = history
            .filter { it.text.isNotBlank() && !it.isStreaming }
            .takeLast(14)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        val enrichedPrompt = if (workspaceContext.isNotBlank()) {
            "[Current PipLuxe Workspace Context]\n$workspaceContext\n\n[User Question]\n$userPrompt"
        } else {
            userPrompt
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateTradePlan(
        symbol: String,
        marketContext: String,
        accountContext: String
    ): AiTradePlan {
        val prompt = buildString {
            appendLine("Draft ONE educational, risk-controlled trade plan JSON object for $symbol.")
            appendLine("Use only the prices/indicators below when available; if exact spot price is unavailable, state 'Market price' clearly in entryPrice and express SL/TP in realistic pip or % distance.")
            appendLine()
            appendLine("[Market Context]")
            appendLine(marketContext.ifBlank { "No live candle data attached; use workspace context." })
            appendLine()
            appendLine("[Account & Risk Context]")
            appendLine(accountContext)
        }.trim()

        val rawJson = runWithFallback(primary = primaryPlanModel, fallback = fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString()
        }

        val cleaned = rawJson.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val obj = JSONObject(cleaned)
        val rawDir = obj.optString("direction", "BUY").trim().uppercase()
        val direction = if (rawDir.contains("SELL")) "SELL" else "BUY"
        return AiTradePlan(
            symbol = obj.optString("symbol", symbol).ifBlank { symbol },
            direction = direction,
            entryPrice = obj.optString("entryPrice", "Market").ifBlank { "Market" },
            stopLoss = obj.optString("stopLoss", "Define SL").ifBlank { "Define SL" },
            takeProfit = obj.optString("takeProfit", "Define TP").ifBlank { "Define TP" },
            lotSize = obj.optString("lotSize", "0.10").ifBlank { "0.10" },
            riskReward = obj.optString("riskReward", "1:2.0").ifBlank { "1:2.0" },
            rationale = obj.optString("rationale", "Educational draft based on provided context.").trim()
        )
    }
}
