package com.example.data.repository

import android.content.Context
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.StopMediaEntity
import com.example.data.local.TourDao
import com.example.data.local.TourDatabase
import com.example.data.local.TourPreferencesStore
import com.example.data.local.TourStopEntity
import com.example.data.media.MediaFileHelper
import com.example.data.media.TourLanguagePackHelper
import com.example.data.model.MediaType
import com.example.data.model.QuizQuestion
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage
import com.example.data.model.TourPreferences
import com.example.data.model.TourStop
import com.example.data.seed.DefaultElAshrafTour
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

class TourRepository(
    private val dao: TourDao,
    private val prefsStore: TourPreferencesStore
) {
    constructor(context: Context) : this(
        dao = TourDatabase.getInstance(context).tourDao(),
        prefsStore = TourPreferencesStore(context.applicationContext)
    )

    val preferencesFlow: Flow<TourPreferences> = prefsStore.preferencesFlow

    fun observeStops(): Flow<List<TourStop>> =
        dao.observeStops().map { list -> list.map { it.toDomain() } }

    fun observeStopMedia(stopId: String): Flow<List<StopMediaItem>> =
        dao.observeStopMedia(stopId).map { list -> list.map { it.toDomain() } }

    fun observeAllMedia(): Flow<List<StopMediaItem>> =
        dao.observeAllMedia().map { list -> list.map { it.toDomain() } }

    fun observeQuizQuestions(): Flow<List<QuizQuestion>> =
        dao.observeQuizQuestions().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded(): Result<Unit> = runCatching {
        val prefs = prefsStore.preferencesFlow.first()
        val defaultStops = DefaultElAshrafTour.defaultStops()
        val defaultQuiz = DefaultElAshrafTour.defaultQuizQuestions()

        if (dao.getStopCount() == 0) {
            dao.upsertStops(defaultStops.map { TourStopEntity.fromDomain(it) })
            dao.upsertQuizQuestions(defaultQuiz.map { QuizQuestionEntity.fromDomain(it) })
            prefsStore.markSeeded(DefaultElAshrafTour.CURRENT_SEED_VERSION)
        } else if (prefs.seedVersion < DefaultElAshrafTour.CURRENT_SEED_VERSION) {
            val existingById = dao.getAllStopsOnce().associateBy { it.id }
            val forceRefreshHeroPhotos = prefs.seedVersion < 5
            val upgradedDefaults = defaultStops.map { def ->
                val existing = existingById[def.id]
                if (forceRefreshHeroPhotos && existing != null && existing.heroCustomUri.isNotBlank()) {
                    MediaFileHelper.deleteLocalFileIfOwned(existing.heroCustomUri)
                }
                val keepCustomHero = !forceRefreshHeroPhotos &&
                    existing != null &&
                    existing.heroDrawableKey == def.heroDrawableKey &&
                    existing.heroCustomUri.isNotBlank()
                TourStopEntity.fromDomain(
                    def.copy(
                        heroCustomUri = if (keepCustomHero) existing!!.heroCustomUri else "",
                        heroHidden = if (keepCustomHero) existing!!.heroHidden else false
                    )
                )
            }
            dao.upsertStops(upgradedDefaults)
            if (prefs.seedVersion < 6) {
                listOf("quiz_01", "quiz_02", "quiz_03", "quiz_04", "quiz_05").forEach { legacyId ->
                    dao.deleteQuizQuestionById(legacyId)
                }
            }
            dao.upsertQuizQuestions(defaultQuiz.map { QuizQuestionEntity.fromDomain(it) })
            prefsStore.markSeeded(DefaultElAshrafTour.CURRENT_SEED_VERSION)
        } else {
            if (dao.getQuizCount() == 0) {
                dao.upsertQuizQuestions(defaultQuiz.map { QuizQuestionEntity.fromDomain(it) })
            }
            prefsStore.markSeeded(DefaultElAshrafTour.CURRENT_SEED_VERSION)
        }
    }

    suspend fun restoreDefaultTour(): Result<Unit> = runCatching {
        val existingStops = dao.getAllStopsOnce()
        for (stop in existingStops) {
            MediaFileHelper.deleteLocalFileIfOwned(stop.heroCustomUri)
            val media = dao.getStopMediaOnce(stop.id)
            media.forEach { MediaFileHelper.deleteLocalFileIfOwned(it.uri) }
        }
        val defaults = DefaultElAshrafTour.defaultStops().map { TourStopEntity.fromDomain(it) }
        dao.replaceWithDefaults(defaults)
        val defaultQuiz = DefaultElAshrafTour.defaultQuizQuestions().map { QuizQuestionEntity.fromDomain(it) }
        dao.replaceQuizWithDefaults(defaultQuiz)
        prefsStore.resetProgress()
    }

    suspend fun setLanguage(language: TourLanguage) {
        prefsStore.setLanguage(language)
    }

    suspend fun setAutoNarrate(enabled: Boolean) {
        prefsStore.setAutoNarrate(enabled)
    }

    suspend fun setBackgroundMusicEnabled(enabled: Boolean) {
        prefsStore.setBackgroundMusicEnabled(enabled)
    }

    suspend fun setTransitionSfxEnabled(enabled: Boolean) {
        prefsStore.setTransitionSfxEnabled(enabled)
    }

    suspend fun setCreatorEditMode(enabled: Boolean) {
        prefsStore.setCreatorEditMode(enabled)
    }

    suspend fun markStopVisited(stopId: String) {
        prefsStore.markStopVisited(stopId)
    }

    suspend fun saveStop(stop: TourStop, isNew: Boolean): Result<String> = runCatching {
        require(stop.titleEn.trim().isNotEmpty() || stop.titleAr.trim().isNotEmpty()) {
            "Stop title is required."
        }
        val stopId = if (isNew || stop.id.isBlank()) {
            "stop_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        } else {
            stop.id
        }
        val normalized = stop.copy(
            id = stopId,
            orderIndex = stop.orderIndex.coerceIn(1L, 500L),
            titleEn = stop.titleEn.ifBlank { stop.titleAr }.trim().take(120),
            titleAr = stop.titleAr.ifBlank { stop.titleEn }.trim().take(120),
            subtitleEn = stop.subtitleEn.trim().take(200),
            subtitleAr = stop.subtitleAr.trim().take(200),
            eraEn = stop.eraEn.trim().take(120),
            eraAr = stop.eraAr.trim().take(120),
            descriptionEn = stop.descriptionEn.trim().take(12000),
            descriptionAr = stop.descriptionAr.trim().take(12000),
            narrationEn = stop.narrationEn.trim().take(6000),
            narrationAr = stop.narrationAr.trim().take(6000),
            mapX = stop.mapX.coerceIn(0.05, 0.95),
            mapY = stop.mapY.coerceIn(0.06, 0.94),
            heroDrawableKey = stop.heroDrawableKey.trim().take(100),
            heroCustomUri = stop.heroCustomUri.trim().take(2000),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertStop(TourStopEntity.fromDomain(normalized))
        stopId
    }

    suspend fun moveStop(stopId: String, moveUp: Boolean): Result<Unit> = runCatching {
        val stops = dao.getAllStopsOnce().sortedWith(compareBy({ it.orderIndex }, { it.updatedAt }))
        val idx = stops.indexOfFirst { it.id == stopId }
        if (idx < 0) return@runCatching
        val targetIdx = if (moveUp) idx - 1 else idx + 1
        if (targetIdx !in stops.indices) return@runCatching

        val reordered = stops.toMutableList()
        val moved = reordered.removeAt(idx)
        reordered.add(targetIdx, moved)

        val updated = reordered.mapIndexed { i, entity ->
            entity.copy(orderIndex = (i + 1).toLong(), updatedAt = System.currentTimeMillis())
        }
        dao.upsertStops(updated)
    }

    suspend fun deleteStop(stopId: String): Result<Unit> = runCatching {
        require(stopId.isNotBlank()) { "Stop ID cannot be blank" }
        val existing = dao.getAllStopsOnce().firstOrNull { it.id == stopId }
        existing?.let { MediaFileHelper.deleteLocalFileIfOwned(it.heroCustomUri) }
        val media = dao.getStopMediaOnce(stopId)
        media.forEach { MediaFileHelper.deleteLocalFileIfOwned(it.uri) }
        dao.deleteStopById(stopId)
    }

    suspend fun saveMediaItem(stopId: String, item: StopMediaItem, isNew: Boolean): Result<String> = runCatching {
        require(stopId.isNotBlank()) { "Stop ID cannot be blank" }
        val mediaId = if (isNew || item.id.isBlank()) {
            "media_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        } else {
            item.id
        }
        val type = MediaType.fromRaw(item.mediaType).name
        val langCode = when (item.languageCode.lowercase()) {
            "en", "ar", "bilingual" -> item.languageCode.lowercase()
            else -> "bilingual"
        }
        val normalized = item.copy(
            id = mediaId,
            stopId = stopId,
            mediaType = type,
            titleEn = item.titleEn.trim().take(160),
            titleAr = item.titleAr.trim().take(160),
            captionEn = item.captionEn.trim().take(500),
            captionAr = item.captionAr.trim().take(500),
            uri = item.uri.trim().take(2000),
            mimeType = item.mimeType.trim().take(120),
            languageCode = langCode,
            textContent = item.textContent.take(32000),
            orderIndex = item.orderIndex.coerceIn(0L, 500L),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertMedia(StopMediaEntity.fromDomain(normalized))
        mediaId
    }

    suspend fun deleteMediaItem(mediaId: String): Result<Unit> = runCatching {
        dao.deleteMediaById(mediaId)
    }

    suspend fun saveQuizQuestion(question: QuizQuestion, isNew: Boolean): Result<String> = runCatching {
        require(question.questionEn.isNotBlank() || question.questionAr.isNotBlank()) {
            "Question text is required."
        }
        val qId = if (isNew || question.id.isBlank()) {
            "quiz_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        } else {
            question.id
        }
        val normalized = question.copy(
            id = qId,
            questionEn = question.questionEn.ifBlank { question.questionAr }.trim().take(400),
            questionAr = question.questionAr.ifBlank { question.questionEn }.trim().take(400),
            optionsEn = question.optionsEn.map { it.trim().take(120) }.filter { it.isNotBlank() },
            optionsAr = question.optionsAr.map { it.trim().take(120) }.filter { it.isNotBlank() },
            correctIndex = question.correctIndex.coerceAtLeast(0),
            explanationEn = question.explanationEn.trim().take(600),
            explanationAr = question.explanationAr.trim().take(600)
        )
        dao.upsertQuizQuestion(QuizQuestionEntity.fromDomain(normalized))
        qId
    }

    suspend fun deleteQuizQuestion(questionId: String): Result<Unit> = runCatching {
        dao.deleteQuizQuestionById(questionId)
    }

    suspend fun exportLanguagePackJson(): Result<String> = runCatching {
        val stops = dao.getAllStopsOnce().map { it.toDomain() }
        TourLanguagePackHelper.exportStopsToJson(stops)
    }

    suspend fun importLanguagePackJson(rawJson: String): Result<Int> = runCatching {
        val existing = dao.getAllStopsOnce().map { it.toDomain() }
        val parsed = TourLanguagePackHelper.parseLanguagePackJson(rawJson, existing)
        require(parsed.isNotEmpty()) { "No valid stops found in language file." }
        dao.upsertStops(parsed.map { TourStopEntity.fromDomain(it) })
        parsed.size
    }
}
