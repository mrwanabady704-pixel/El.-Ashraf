package com.example.data.media

import com.example.data.model.TourStop
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object TourLanguagePackHelper {

    fun exportStopsToJson(stops: List<TourStop>): String {
        val root = JSONObject()
        root.put("tourName", "El Ashraf Street - خط سير شارع الأشراف")
        root.put("version", 1)
        val array = JSONArray()
        stops.sortedBy { it.orderIndex }.forEach { stop ->
            array.put(
                JSONObject().apply {
                    put("id", stop.id)
                    put("orderIndex", stop.orderIndex)
                    put("titleEn", stop.titleEn)
                    put("titleAr", stop.titleAr)
                    put("subtitleEn", stop.subtitleEn)
                    put("subtitleAr", stop.subtitleAr)
                    put("eraEn", stop.eraEn)
                    put("eraAr", stop.eraAr)
                    put("descriptionEn", stop.descriptionEn)
                    put("descriptionAr", stop.descriptionAr)
                    put("narrationEn", stop.narrationEn)
                    put("narrationAr", stop.narrationAr)
                    put("mapX", stop.mapX)
                    put("mapY", stop.mapY)
                    put("heroDrawableKey", stop.heroDrawableKey)
                }
            )
        }
        root.put("stops", array)
        return root.toString(2)
    }

    fun parseLanguagePackJson(
        rawJson: String,
        existingStops: List<TourStop>
    ): List<TourStop> {
        val trimmed = rawJson.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            val obj = JSONObject(trimmed)
            obj.optJSONArray("stops")
                ?: throw IllegalArgumentException("JSON must contain a 'stops' array.")
        }

        val existingById = existingStops.associateBy { it.id }
        val existingByOrder = existingStops.associateBy { it.orderIndex }
        val results = mutableListOf<TourStop>()

        for (i in 0 until array.length()) {
            val item = array.getJSONObject(i)
            val idRaw = item.optString("id", "").trim()
            val order = item.optLong("orderIndex", (i + 1).toLong()).coerceIn(1L, 500L)
            val base = existingById[idRaw] ?: existingByOrder[order]

            val id = idRaw.ifBlank {
                base?.id ?: "stop_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            }

            val titleEn = item.optString("titleEn", base?.titleEn.orEmpty()).trim().take(120)
            val titleAr = item.optString("titleAr", base?.titleAr.orEmpty()).trim().take(120)
            if (titleEn.isBlank() && titleAr.isBlank()) continue

            results.add(
                TourStop(
                    id = id,
                    orderIndex = order,
                    titleEn = titleEn.ifBlank { titleAr },
                    titleAr = titleAr.ifBlank { titleEn },
                    subtitleEn = item.optString("subtitleEn", base?.subtitleEn.orEmpty()).trim().take(200),
                    subtitleAr = item.optString("subtitleAr", base?.subtitleAr.orEmpty()).trim().take(200),
                    eraEn = item.optString("eraEn", base?.eraEn.orEmpty()).trim().take(120),
                    eraAr = item.optString("eraAr", base?.eraAr.orEmpty()).trim().take(120),
                    descriptionEn = item.optString("descriptionEn", base?.descriptionEn.orEmpty()).trim().take(12000),
                    descriptionAr = item.optString("descriptionAr", base?.descriptionAr.orEmpty()).trim().take(12000),
                    narrationEn = item.optString("narrationEn", base?.narrationEn.orEmpty()).trim().take(6000),
                    narrationAr = item.optString("narrationAr", base?.narrationAr.orEmpty()).trim().take(6000),
                    mapX = if (item.has("mapX")) item.optDouble("mapX", 0.5).coerceIn(0.05, 0.95) else (base?.mapX ?: 0.5),
                    mapY = if (item.has("mapY")) item.optDouble("mapY", 0.5).coerceIn(0.06, 0.94) else (base?.mapY ?: 0.5),
                    heroDrawableKey = item.optString("heroDrawableKey", base?.heroDrawableKey.orEmpty()).trim().take(100),
                    heroCustomUri = base?.heroCustomUri.orEmpty(),
                    heroHidden = base?.heroHidden ?: false,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        return results
    }
}
