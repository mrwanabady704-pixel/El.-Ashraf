package com.example.data.model

enum class TourLanguage(val code: String, val labelEn: String, val labelAr: String) {
    AR("ar", "Arabic", "العربية"),
    EN("en", "English", "الإنجليزية");

    companion object {
        fun fromCode(raw: String?): TourLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: AR
    }
}

enum class MediaType(val labelEn: String, val labelAr: String) {
    IMAGE("Picture", "صورة"),
    AUDIO("Audio File", "ملف صوتي"),
    VIDEO("Video", "فيديو"),
    LANGUAGE_FILE("Language File", "ملف لغة / نص");

    companion object {
        fun fromRaw(raw: String?): MediaType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: IMAGE
    }
}

data class TourPreferences(
    val preferredLanguage: TourLanguage = TourLanguage.AR,
    val autoNarrate: Boolean = false,
    val backgroundMusicEnabled: Boolean = true,
    val transitionSfxEnabled: Boolean = true,
    val creatorEditMode: Boolean = false,
    val visitedStopIds: Set<String> = setOf("stop_01"),
    val tourSeeded: Boolean = false,
    val seedVersion: Int = 0
)

data class TourStop(
    val id: String = "",
    val orderIndex: Long = 1L,
    val titleEn: String = "",
    val titleAr: String = "",
    val subtitleEn: String = "",
    val subtitleAr: String = "",
    val eraEn: String = "",
    val eraAr: String = "",
    val descriptionEn: String = "",
    val descriptionAr: String = "",
    val narrationEn: String = "",
    val narrationAr: String = "",
    val mapX: Double = 0.5,
    val mapY: Double = 0.5,
    val heroDrawableKey: String = "",
    val heroCustomUri: String = "",
    val heroHidden: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun title(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) titleAr.ifBlank { titleEn } else titleEn.ifBlank { titleAr }

    fun subtitle(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) subtitleAr.ifBlank { subtitleEn } else subtitleEn.ifBlank { subtitleAr }

    fun era(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) eraAr.ifBlank { eraEn } else eraEn.ifBlank { eraAr }

    fun description(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) descriptionAr.ifBlank { descriptionEn } else descriptionEn.ifBlank { descriptionAr }

    fun narration(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) narrationAr.ifBlank { narrationEn } else narrationEn.ifBlank { narrationAr }
}

data class StopMediaItem(
    val id: String = "",
    val stopId: String = "",
    val mediaType: String = MediaType.IMAGE.name,
    val titleEn: String = "",
    val titleAr: String = "",
    val captionEn: String = "",
    val captionAr: String = "",
    val uri: String = "",
    val mimeType: String = "",
    val languageCode: String = "bilingual",
    val textContent: String = "",
    val orderIndex: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun resolvedType(): MediaType = MediaType.fromRaw(mediaType)
    fun title(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) titleAr.ifBlank { titleEn } else titleEn.ifBlank { titleAr }

    fun caption(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) captionAr.ifBlank { captionEn } else captionEn.ifBlank { captionAr }
}

data class QuizQuestion(
    val id: String = "",
    val stopId: String = "",
    val orderIndex: Long = 1L,
    val questionEn: String = "",
    val questionAr: String = "",
    val optionsEn: List<String> = emptyList(),
    val optionsAr: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanationEn: String = "",
    val explanationAr: String = ""
) {
    fun question(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) questionAr.ifBlank { questionEn } else questionEn.ifBlank { questionAr }

    fun options(lang: TourLanguage): List<String> =
        if (lang == TourLanguage.AR) optionsAr.ifEmpty { optionsEn } else optionsEn.ifEmpty { optionsAr }

    fun explanation(lang: TourLanguage): String =
        if (lang == TourLanguage.AR) explanationAr.ifBlank { explanationEn } else explanationEn.ifBlank { explanationAr }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
