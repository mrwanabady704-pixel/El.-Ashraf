package com.example.data.media

import com.example.data.model.TourLanguage
import com.example.data.model.TourStop

data class SpokenSection(
    val sectionKey: String,
    val labelEn: String,
    val labelAr: String,
    val text: String
) {
    fun label(language: TourLanguage): String =
        if (language == TourLanguage.AR) labelAr else labelEn
}

object VoiceScriptBuilder {

    fun buildFullStopSections(
        stop: TourStop,
        stopNumber: Int,
        totalStops: Int,
        language: TourLanguage
    ): List<SpokenSection> {
        val sections = mutableListOf<SpokenSection>()

        val title = cleanForSpeech(stop.title(language))
        val subtitle = cleanForSpeech(stop.subtitle(language))
        val era = cleanForSpeech(stop.era(language))

        val headerText = if (language == TourLanguage.AR) {
            buildString {
                append("المحطة رقم $stopNumber من $totalStops: $title.")
                if (subtitle.isNotBlank() && !subtitle.equals(title, ignoreCase = true)) {
                    append(" $subtitle.")
                }
                if (era.isNotBlank()) {
                    append(" الحقبة التاريخية: $era.")
                }
            }
        } else {
            buildString {
                append("Stop $stopNumber of $totalStops: $title.")
                if (subtitle.isNotBlank() && !subtitle.equals(title, ignoreCase = true)) {
                    append(" $subtitle.")
                }
                if (era.isNotBlank()) {
                    append(" Historical era: $era.")
                }
            }
        }
        if (headerText.isNotBlank()) {
            sections += SpokenSection(
                sectionKey = "header",
                labelEn = "Landmark Overview",
                labelAr = "تعريف بالمعلم",
                text = headerText
            )
        }

        val narration = cleanForSpeech(stop.narration(language))
        if (narration.isNotBlank()) {
            sections += SpokenSection(
                sectionKey = "narration",
                labelEn = "Guide Introduction",
                labelAr = "مقدمة المرشد مروان",
                text = narration
            )
        }

        val description = cleanForSpeech(stop.description(language))
        if (description.isNotBlank() && description != narration) {
            val chunks = splitForTts(description)
            chunks.forEachIndexed { idx, chunk ->
                sections += SpokenSection(
                    sectionKey = "dossier_$idx",
                    labelEn = "History & Architecture",
                    labelAr = "التاريخ والعمارة",
                    text = chunk
                )
            }
        }

        return sections
    }

    fun cleanForSpeech(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace("•", ". ")
            .replace("—", ", ")
            .replace("|", ". ")
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(". ") { line ->
                if (line.endsWith(".") || line.endsWith("!") || line.endsWith("?") || line.endsWith("؟") || line.endsWith("۔")) {
                    line
                } else {
                    "$line."
                }
            }
            .replace("..", ".")
            .replace(Regex("\\s+([.!?،,])"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun splitForTts(text: String, maxChunkChars: Int = 1200): List<String> {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return emptyList()
        if (cleaned.length <= maxChunkChars) return listOf(cleaned)

        val result = mutableListOf<String>()
        var remaining = cleaned
        while (remaining.length > maxChunkChars) {
            val window = remaining.substring(0, maxChunkChars)
            val breakIdx = listOf(
                window.lastIndexOf(". "),
                window.lastIndexOf("؟ "),
                window.lastIndexOf("! "),
                window.lastIndexOf("، "),
                window.lastIndexOf(", "),
                window.lastIndexOf(' ')
            ).maxOrNull()?.takeIf { it > maxChunkChars / 3 } ?: maxChunkChars

            val piece = remaining.substring(0, (breakIdx + 1).coerceAtMost(remaining.length)).trim()
            if (piece.isNotBlank()) result += piece
            remaining = remaining.substring((breakIdx + 1).coerceAtMost(remaining.length)).trim()
        }
        if (remaining.isNotBlank()) {
            result += remaining
        }
        return result
    }
}
