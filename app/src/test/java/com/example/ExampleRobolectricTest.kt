package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.media.TourLanguagePackHelper
import com.example.data.seed.DefaultElAshrafTour
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("El Ashraf Tour", appName)
  }

  @Test
  fun `default tour contains 10 ordered stops from Sayeda Nafisa to Sayeda Sukaina`() {
    val stops = DefaultElAshrafTour.defaultStops()
    assertEquals(10, stops.size)
    assertEquals("مسجد السيدة نفيسة", stops.first().titleAr)
    assertEquals("مسجد السيدة سكينة", stops.last().titleAr)
  }

  @Test
  fun `language pack json export and import preserves bilingual data`() {
    val stops = DefaultElAshrafTour.defaultStops()
    val json = TourLanguagePackHelper.exportStopsToJson(stops)
    val parsed = TourLanguagePackHelper.parseLanguagePackJson(json, stops)
    assertEquals(10, parsed.size)
    assertEquals(stops[0].titleAr, parsed[0].titleAr)
    assertEquals(stops[9].titleEn, parsed[9].titleEn)
  }
}
