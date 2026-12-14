package com.example

import com.example.ai.ElAshrafAiService
import com.example.data.model.TourLanguage
import com.example.data.seed.DefaultElAshrafTour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ElAshrafAiServiceTest {

  @Test
  fun parseQuizQuestionJson_parsesValidBilingualMcq() {
    val rawJson = """
      {
        "questionAr": "من أمر ببناء قبة الأشرف خليل بن قلاوون؟",
        "questionEn": "Who commissioned the Dome of Al-Ashraf Khalil ibn Qalawun?",
        "optionsAr": ["السلطان الأشرف خليل", "صلاح الدين الأيوبي", "محمد علي باشا"],
        "optionsEn": ["Sultan Al-Ashraf Khalil", "Saladin", "Muhammad Ali Pasha"],
        "correctIndex": 0,
        "explanationAr": "أنشأها السلطان المملوكي الأشرف خليل بن قلاوون عام ٦٨٧هـ.",
        "explanationEn": "Mamluk Sultan Al-Ashraf Khalil ibn Qalawun commissioned it in 687 AH."
      }
    """.trimIndent()

    val parsed = ElAshrafAiService.parseQuizQuestionJson(
      rawJson = rawJson,
      stopId = "stop_02",
      nextOrderIndex = 31L
    )

    assertEquals("stop_02", parsed.stopId)
    assertEquals(31L, parsed.orderIndex)
    assertEquals(3, parsed.optionsAr.size)
    assertEquals(3, parsed.optionsEn.size)
    assertEquals(0, parsed.correctIndex)
    assertTrue(parsed.questionAr.contains("الأشرف خليل"))
    assertTrue(parsed.explanationEn.contains("687 AH"))
  }

  @Test
  fun buildTourContextPrompt_containsRouteAndFocusedMonument() {
    val stops = DefaultElAshrafTour.defaultStops()
    val focused = stops[6]
    val prompt = ElAshrafAiService.buildTourContextPrompt(
      stops = stops,
      focusedStop = focused,
      language = TourLanguage.AR
    )

    assertTrue(prompt.contains("مسجد السيدة نفيسة"))
    assertTrue(prompt.contains("سبيل أم عباس"))
    assertTrue(prompt.contains(focused.titleEn))
    assertTrue(prompt.contains(focused.titleAr))
  }
}
