package com.example.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.QuizQuestion
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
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

private const val TAG = "ElAshrafAiService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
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
    val stopTitle: String? = null
)

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data object Success : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

class ElAshrafAiService {

    private val chatSystemInstruction = content {
        text(
            """
            You are Marwan (مروان), the warm, charismatic, historically accurate Cairo heritage tour guide for El Ashraf Street (شارع الأشراف / بقيع مصر) in Historic Cairo.
            Guide visitors through the street's Fatimid, Ayyubid, Mamluk, and Khedival shrines, domes, and sabils.
            Rules:
            - Reply in the same language as the user's message, or follow the user's active app language when ambiguous (fluent, vivid Arabic or English).
            - Keep answers concise, engaging, and clearly structured for mobile reading (2 to 4 short paragraphs or bullet points).
            - Ground facts in the provided El Ashraf Street landmarks and architectural history. Do not invent fake dates or claims when uncertain; clearly note historical nuance instead.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = chatSystemInstruction
        )

    private val primaryChatModel by lazy {
        // gemini-4-hydrogen rejects ThinkingLevel.MINIMAL with HTTP 400; LOW keeps latency low safely.
        createChatModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val bonusQuizSchema = Schema.obj(
        properties = mapOf(
            "questionAr" to Schema.string(description = "A clear, accurate historical or architectural multiple-choice question in Arabic."),
            "questionEn" to Schema.string(description = "The exact equivalent historical or architectural multiple-choice question in English."),
            "optionsAr" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 plausible answer choices in Arabic."
            ),
            "optionsEn" to Schema.array(
                items = Schema.string(),
                description = "Exactly 3 matching answer choices in English corresponding 1-to-1 with optionsAr."
            ),
            "correctIndex" to Schema.integer(description = "Zero-based index (0, 1, or 2) of the correct option."),
            "explanationAr" to Schema.string(description = "A concise 1-2 sentence Arabic explanation of why the answer is correct."),
            "explanationEn" to Schema.string(description = "A concise 1-2 sentence English explanation of why the answer is correct.")
        )
    )

    private val quizSystemInstruction = content {
        text(
            """
            You are an expert Cairo Islamic art & architectural historian designing bilingual quiz questions for the El Ashraf Street Heritage Tour.
            Produce historically accurate, engaging, non-trivial multiple-choice questions with 3 distinct options in both Arabic and English.
            """.trimIndent()
        )
    }

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = bonusQuizSchema
                // maxOutputTokens is shared with internal thinking tokens; 4096 avoids ResponseStoppedException.
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = quizSystemInstruction
        )

    private val primaryQuizModel by lazy {
        createQuizModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackQuizModel by lazy {
        createQuizModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamAskMarwanChat(
        stops: List<TourStop>,
        focusedStop: TourStop?,
        language: TourLanguage,
        history: List<AiChatMessage>,
        userMessage: String,
        onFirstTokenOrDelta: (accumulatedText: String) -> Unit
    ): String {
        val sdkHistory: MutableList<Content> = mutableListOf(
            content("user") {
                text(buildTourContextPrompt(stops = stops, focusedStop = focusedStop, language = language))
            },
            content("model") {
                text(
                    if (language == TourLanguage.AR) {
                        "أهلاً بك في شارع الأشراف! أنا مروان، ومستعد للإجابة عن أي سؤال حول هذا المعلم أو بقية محطات الشارع."
                    } else {
                        "Welcome to El Ashraf Street! I'm Marwan, ready to answer any question about this landmark or the rest of the tour."
                    }
                )
            }
        )

        history.takeLast(12).forEach { msg ->
            if (msg.text.isNotBlank()) {
                sdkHistory.add(
                    content(if (msg.isUser) "user" else "model") {
                        text(msg.text)
                    }
                )
            }
        }

        val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = sdkHistory.toList())
            val accumulatedText = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulatedText.append(delta)
                    onFirstTokenOrDelta(accumulatedText.toString())
                }
            }
            accumulatedText.toString()
        }

        if (BuildConfig.DEBUG) {
            Log.d(TAG, "Received Ask Marwan reply (${replyText.length} chars)")
        }
        return replyText
    }

    suspend fun generateBonusQuizQuestion(
        stop: TourStop,
        existingQuestions: List<QuizQuestion>,
        nextOrderIndex: Long,
        preferredLanguage: TourLanguage
    ): QuizQuestion {
        val existingSummary = existingQuestions.joinToString("\n") { "- ${it.questionEn} / ${it.questionAr}" }
        val prompt = """
            Generate 1 new bilingual (Arabic + English) multiple-choice quiz question about this El Ashraf Street monument:
            Monument Order: #${stop.orderIndex}
            Arabic Title: ${stop.titleAr}
            English Title: ${stop.titleEn}
            Era: ${stop.eraAr} / ${stop.eraEn}
            Guide Narration: ${stop.narrationEn}
            Arabic Narration: ${stop.narrationAr}
            Historical Dossier (EN): ${stop.descriptionEn.take(2200)}
            Historical Dossier (AR): ${stop.descriptionAr.take(2200)}
            Active UI Language: ${preferredLanguage.labelEn}
            
            Avoid duplicating any of these existing questions for this stop:
            ${if (existingSummary.isBlank()) "(None yet)" else existingSummary}
            
            Make sure optionsAr and optionsEn each have exactly 3 non-empty options, and correctIndex is 0, 1, or 2.
        """.trimIndent()

        val jsonString = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response for bonus quiz generation.")
        }

        return parseQuizQuestionJson(
            rawJson = jsonString,
            stopId = stop.id,
            nextOrderIndex = nextOrderIndex
        )
    }

    companion object {
        fun buildTourContextPrompt(
            stops: List<TourStop>,
            focusedStop: TourStop?,
            language: TourLanguage
        ): String {
            val routeSummary = stops.joinToString("\n") { s ->
                "${s.orderIndex}. ${s.titleAr} (${s.titleEn}) — ${s.eraEn}"
            }
            val focusDetails = if (focusedStop != null) {
                """
                Currently Focused Monument (#${focusedStop.orderIndex}):
                Title (AR/EN): ${focusedStop.titleAr} / ${focusedStop.titleEn}
                Era: ${focusedStop.eraAr} / ${focusedStop.eraEn}
                Narration (AR): ${focusedStop.narrationAr}
                Narration (EN): ${focusedStop.narrationEn}
                Dossier (AR): ${focusedStop.descriptionAr.take(1800)}
                Dossier (EN): ${focusedStop.descriptionEn.take(1800)}
                """.trimIndent()
            } else {
                "No specific stop selected yet; focus on the full El Ashraf Street route."
            }

            return """
                Active UI language: ${language.labelEn} (${language.labelAr})
                Full 10-Stop El Ashraf Street Route:
                $routeSummary

                $focusDetails
            """.trimIndent()
        }

        fun parseQuizQuestionJson(
            rawJson: String,
            stopId: String,
            nextOrderIndex: Long
        ): QuizQuestion {
            val json = JSONObject(rawJson)
            val questionAr = json.getString("questionAr").trim()
            val questionEn = json.getString("questionEn").trim()
            val optsArJson = json.getJSONArray("optionsAr")
            val optsEnJson = json.getJSONArray("optionsEn")
            val optionsAr = (0 until optsArJson.length()).map { optsArJson.getString(it).trim() }.filter { it.isNotBlank() }
            val optionsEn = (0 until optsEnJson.length()).map { optsEnJson.getString(it).trim() }.filter { it.isNotBlank() }

            require(questionAr.isNotBlank() && questionEn.isNotBlank()) {
                "Generated quiz question text was blank."
            }
            require(optionsAr.size >= 3 && optionsEn.size >= 3) {
                "Generated quiz must include at least 3 Arabic and 3 English options."
            }

            val alignedCount = minOf(optionsAr.size, optionsEn.size)
            val safeCorrectIndex = json.optInt("correctIndex", 0).coerceIn(0, alignedCount - 1)
            val explanationAr = json.optString("explanationAr", "").trim()
            val explanationEn = json.optString("explanationEn", "").trim()

            return QuizQuestion(
                stopId = stopId,
                orderIndex = nextOrderIndex,
                questionEn = questionEn,
                questionAr = questionAr,
                optionsEn = optionsEn.take(alignedCount),
                optionsAr = optionsAr.take(alignedCount),
                correctIndex = safeCorrectIndex,
                explanationEn = explanationEn.ifBlank { questionEn },
                explanationAr = explanationAr.ifBlank { questionAr }
            )
        }
    }
}
