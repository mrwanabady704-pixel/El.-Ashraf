package com.example

import com.example.data.seed.DefaultElAshrafTour
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun defaultTour_containsAll10StopsInOrder() {
    val stops = DefaultElAshrafTour.defaultStops()
    assertEquals(10, stops.size)
    assertEquals("مسجد السيدة نفيسة", stops.first().titleAr)
    assertEquals("قبة الأشرف خليل بن قلاوون", stops[1].titleAr)
    assertEquals("قبة فاطمة خاتون", stops[2].titleAr)
    assertEquals("مقام محمد بن سيرين", stops[3].titleAr)
    assertEquals("مسجد السيدة رقية", stops[4].titleAr)
    assertEquals("قبة الجعفري وعاتكة", stops[5].titleAr)
    assertEquals("قبة شجرة الدر", stops[6].titleAr)
    assertEquals("مسجد السيدة سكينة", stops[7].titleAr)
    assertEquals("مسجد سيدي محمد الأنور", stops[8].titleAr)
    assertEquals("سبيل أم عباس", stops.last().titleAr)
  }

  @Test
  fun defaultQuiz_hasValidBilingualOptionsAndIndices() {
    val questions = DefaultElAshrafTour.defaultQuizQuestions()
    assertEquals(30, questions.size)
    questions.forEach { q ->
      org.junit.Assert.assertTrue(q.stopId.isNotBlank())
      org.junit.Assert.assertTrue(q.questionAr.isNotBlank())
      org.junit.Assert.assertTrue(q.questionEn.isNotBlank())
      org.junit.Assert.assertTrue(q.optionsAr.size >= 3)
      org.junit.Assert.assertEquals(q.optionsAr.size, q.optionsEn.size)
      org.junit.Assert.assertTrue(q.correctIndex in q.optionsAr.indices)
      org.junit.Assert.assertTrue(q.explanationAr.isNotBlank())
      org.junit.Assert.assertTrue(q.explanationEn.isNotBlank())
    }
  }

  @Test
  fun defaultQuiz_coversAll10LocationsWithThreeMcqsEach() {
    val stops = DefaultElAshrafTour.defaultStops()
    val questionsByStop = DefaultElAshrafTour.defaultQuizQuestions().groupBy { it.stopId }
    stops.forEach { stop ->
      assertEquals(
        "Expected 3 MCQs for ${stop.id}",
        3,
        questionsByStop[stop.id]?.size ?: 0
      )
    }
  }

  @Test
  fun defaultPreferences_enableSoundtrackAndTransitionWhoosh() {
    val prefs = com.example.data.model.TourPreferences()
    org.junit.Assert.assertTrue(prefs.backgroundMusicEnabled)
    org.junit.Assert.assertTrue(prefs.transitionSfxEnabled)
    assertEquals(com.example.data.model.TourLanguage.AR, prefs.preferredLanguage)
  }

  @Test
  fun defaultTour_resolvesUniqueHeroDrawablesForAll10Stops() {
    val stops = DefaultElAshrafTour.defaultStops()
    val resolvedIds = stops.mapNotNull { DefaultElAshrafTour.resolveDrawableRes(it.heroDrawableKey) }
    assertEquals(10, resolvedIds.size)
    assertEquals(10, resolvedIds.toSet().size)
  }

  @Test
  fun voiceScriptBuilder_buildsCompleteBilingualSectionsForAll10Stops() {
    val stops = DefaultElAshrafTour.defaultStops()
    stops.forEachIndexed { idx, stop ->
      val arSections = com.example.data.media.VoiceScriptBuilder.buildFullStopSections(
        stop = stop,
        stopNumber = idx + 1,
        totalStops = stops.size,
        language = com.example.data.model.TourLanguage.AR
      )
      val arCombined = arSections.joinToString(" ") { it.text }
      org.junit.Assert.assertTrue(arCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.titleAr)))
      org.junit.Assert.assertTrue(arCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.eraAr)))
      org.junit.Assert.assertTrue(arCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.narrationAr)))
      org.junit.Assert.assertTrue(arCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.descriptionAr)))

      val enSections = com.example.data.media.VoiceScriptBuilder.buildFullStopSections(
        stop = stop,
        stopNumber = idx + 1,
        totalStops = stops.size,
        language = com.example.data.model.TourLanguage.EN
      )
      val enCombined = enSections.joinToString(" ") { it.text }
      org.junit.Assert.assertTrue(enCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.titleEn)))
      org.junit.Assert.assertTrue(enCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.eraEn)))
      org.junit.Assert.assertTrue(enCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.narrationEn)))
      org.junit.Assert.assertTrue(enCombined.contains(com.example.data.media.VoiceScriptBuilder.cleanForSpeech(stop.descriptionEn)))
    }
  }

  @Test
  fun voiceScriptBuilder_splitsLongDossiersSafelyWithinLimit() {
    val stop = DefaultElAshrafTour.defaultStops().first()
    val sections = com.example.data.media.VoiceScriptBuilder.buildFullStopSections(
      stop = stop,
      stopNumber = 1,
      totalStops = 10,
      language = com.example.data.model.TourLanguage.EN
    )
    val dossier = sections.last().text
    val chunks = com.example.data.media.VoiceScriptBuilder.splitForTts(dossier, maxChunkChars = 90)
    org.junit.Assert.assertTrue(chunks.size >= 2)
    chunks.forEach { chunk ->
      org.junit.Assert.assertTrue("Chunk exceeded max length: ${chunk.length}", chunk.length <= 90)
      org.junit.Assert.assertTrue(chunk.isNotBlank())
    }
  }
}
