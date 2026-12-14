package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SettingsVoice
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceAssistantSheet(
    stops: List<TourStop>,
    currentStopIndex: Int,
    appLanguage: TourLanguage,
    controller: TourNarrationController,
    onSelectStopIndex: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val voiceLang = controller.effectiveLanguage(appLanguage)
    val displayIndex = if (controller.isSpeaking) {
        controller.activeReadingStopIndex.coerceIn(0, (stops.size - 1).coerceAtLeast(0))
    } else {
        currentStopIndex.coerceIn(0, (stops.size - 1).coerceAtLeast(0))
    }
    val focusedStop = stops.getOrNull(displayIndex)
    val isVoiceReadyForSelected = if (voiceLang == TourLanguage.AR) controller.arOfflineReady else controller.enOfflineReady

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF2061A16),
        contentColor = LimestoneCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Offline readiness indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MarwanGuideAvatar(
                    modifier = Modifier.size(48.dp),
                    isSpeaking = controller.isSpeaking
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (appLanguage == TourLanguage.AR) {
                            "المساعد الصوتي المدمج"
                        } else {
                            "Offline Voice Assistant"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = CairoGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when {
                            !controller.isTtsReady -> if (appLanguage == TourLanguage.AR) "جارٍ تهيئة محرك الصوت..." else "Preparing offline speech engine..."
                            isVoiceReadyForSelected -> if (appLanguage == TourLanguage.AR) {
                                "يعمل بدون إنترنت • قراءة شاملة لكل المعلومات"
                            } else {
                                "100% Offline • Reads full dossier, history & intro"
                            }
                            else -> if (appLanguage == TourLanguage.AR) {
                                "قد يتطلب تحميل حزمة الصوت لهذه اللغة"
                            } else {
                                "Offline voice pack may need system download"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isVoiceReadyForSelected) MarwanNeon else CairoGold
                    )
                }

                if (controller.isTtsReady && (!controller.arOfflineReady || !controller.enOfflineReady)) {
                    EdgelessGlassCircleButton(
                        onClick = { controller.openTtsVoiceSettings() },
                        size = 44.dp,
                        modifier = Modifier.testTag("voice_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SettingsVoice,
                            contentDescription = "Open offline TTS voice settings",
                            tint = CairoGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Voice Language Switch (AR / EN) + Speed Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val arSelected = voiceLang == TourLanguage.AR
                    EdgelessGlassPill(
                        onClick = {
                            controller.setVoiceLanguage(
                                language = TourLanguage.AR,
                                replayStops = stops,
                                onStopChanged = onSelectStopIndex
                            )
                        },
                        isActive = arSelected,
                        activeColor = MarwanNeon,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("voice_lang_ar_button")
                    ) {
                        Text(
                            text = "العربية",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (arSelected) EmeraldNight else LimestoneCream,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val enSelected = voiceLang == TourLanguage.EN
                    EdgelessGlassPill(
                        onClick = {
                            controller.setVoiceLanguage(
                                language = TourLanguage.EN,
                                replayStops = stops,
                                onStopChanged = onSelectStopIndex
                            )
                        },
                        isActive = enSelected,
                        activeColor = CairoGold,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("voice_lang_en_button")
                    ) {
                        Text(
                            text = "English",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (enSelected) EmeraldNight else LimestoneCream,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Speed,
                        contentDescription = "Reading speed",
                        tint = CairoGold,
                        modifier = Modifier.size(16.dp)
                    )
                    listOf(
                        0.85f to "0.85x",
                        1.0f to "1.0x",
                        1.2f to "1.2x"
                    ).forEach { (rate, label) ->
                        val active = kotlin.math.abs(controller.speechRate - rate) < 0.05f
                        EdgelessGlassPill(
                            onClick = {
                                controller.setSpeechRate(
                                    rate = rate,
                                    replayStops = stops,
                                    appLanguage = voiceLang,
                                    onStopChanged = onSelectStopIndex
                                )
                            },
                            isActive = active,
                            activeColor = CairoGold,
                            contentPadding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
                            modifier = Modifier.testTag("voice_speed_${label.replace(".", "_")}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) EmeraldNight else LimestoneCream,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Now Playing & Transport Card
            if (focusedStop != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(22.dp),
                            highlighted = controller.isSpeaking,
                            elevation = 10.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                if (controller.isSpeaking) MarwanNeon else CairoGold,
                                                Color(0xFF14493F)
                                            )
                                        )
                                    )
                            ) {
                                Icon(
                                    imageVector = if (controller.isSpeaking) Icons.Filled.GraphicEq else Icons.Filled.Headset,
                                    contentDescription = null,
                                    tint = EmeraldNight,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${focusedStop.orderIndex} / ${stops.size} • ${focusedStop.title(voiceLang)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CairoGold,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val statusLine = when {
                                    controller.isSpeaking && controller.activeSectionLabel != null ->
                                        "${controller.activeSectionLabel} (${if (voiceLang == TourLanguage.AR) "بالعربية" else "English"})"
                                    else ->
                                        focusedStop.era(voiceLang).ifBlank { focusedStop.subtitle(voiceLang) }
                                }
                                Text(
                                    text = statusLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (controller.isSpeaking) MarwanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EdgelessGlassCircleButton(
                                onClick = {
                                    controller.skipStop(stops, -1, voiceLang, onSelectStopIndex)
                                },
                                size = 48.dp,
                                modifier = Modifier.testTag("voice_prev_stop_button")
                            ) {
                                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous location", tint = CairoGold)
                            }

                            val readingThisStopOnly = controller.isSpeaking && !controller.isTourReadingAll
                            EdgelessGlassPill(
                                onClick = {
                                    if (controller.isSpeaking && !controller.isTourReadingAll) {
                                        controller.stop()
                                    } else {
                                        controller.readStopFullInfo(
                                            stop = focusedStop,
                                            stopIndex = displayIndex,
                                            totalStops = stops.size,
                                            language = voiceLang,
                                            allStops = stops,
                                            onStopFocus = onSelectStopIndex
                                        )
                                    }
                                },
                                isActive = true,
                                activeColor = if (readingThisStopOnly) MarwanNeon else CairoGold,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_read_current_button")
                            ) {
                                Icon(
                                    imageVector = if (readingThisStopOnly) Icons.Filled.Stop else Icons.Filled.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = EmeraldNight,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = if (readingThisStopOnly) {
                                        if (appLanguage == TourLanguage.AR) "إيقاف" else "Stop"
                                    } else {
                                        if (appLanguage == TourLanguage.AR) "اقرأ المحطة" else "Read Stop"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldNight,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            val readingAllActive = controller.isSpeaking && controller.isTourReadingAll
                            EdgelessGlassPill(
                                onClick = {
                                    if (readingAllActive) {
                                        controller.stop()
                                    } else {
                                        controller.readAllStopsTour(
                                            stops = stops,
                                            startIndex = displayIndex,
                                            language = voiceLang,
                                            onStopChanged = onSelectStopIndex
                                        )
                                    }
                                },
                                isActive = readingAllActive,
                                activeColor = MarwanNeon,
                                glowColor = MarwanNeon,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("voice_read_all_button")
                            ) {
                                Icon(
                                    imageVector = if (readingAllActive) Icons.Filled.Stop else Icons.Filled.PlaylistPlay,
                                    contentDescription = null,
                                    tint = if (readingAllActive) EmeraldNight else MarwanNeon,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (readingAllActive) {
                                        if (appLanguage == TourLanguage.AR) "إيقاف الكل" else "Stop Tour"
                                    } else {
                                        if (appLanguage == TourLanguage.AR) "اقرأ الـ ١٠" else "Read All 10"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (readingAllActive) EmeraldNight else MarwanNeon,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            EdgelessGlassCircleButton(
                                onClick = {
                                    controller.skipStop(stops, +1, voiceLang, onSelectStopIndex)
                                },
                                size = 48.dp,
                                modifier = Modifier.testTag("voice_next_stop_button")
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = "Next location", tint = CairoGold)
                            }
                        }
                    }
                }
            }

            Text(
                text = if (appLanguage == TourLanguage.AR) {
                    "قائمة المعالم الصوتية (${stops.size})"
                } else {
                    "All Locations Audio Guide (${stops.size})"
                },
                style = MaterialTheme.typography.titleSmall,
                color = CairoGold,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                itemsIndexed(stops, key = { _, s -> "va_list_${s.id}" }) { index, stop ->
                    val isThisSpeaking = controller.isSpeaking && controller.activeReadingStopId == stop.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(18.dp),
                                highlighted = isThisSpeaking,
                                elevation = if (isThisSpeaking) 8.dp else 4.dp
                            )
                            .clickable {
                                onSelectStopIndex(index)
                                if (isThisSpeaking) {
                                    controller.stop()
                                } else {
                                    controller.readStopFullInfo(
                                        stop = stop,
                                        stopIndex = index,
                                        totalStops = stops.size,
                                        language = voiceLang,
                                        allStops = stops,
                                        onStopFocus = onSelectStopIndex
                                    )
                                }
                            }
                            .testTag("voice_playlist_stop_${stop.orderIndex}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isThisSpeaking) MarwanNeon else Color(0xAA14493F)
                                    )
                            ) {
                                Text(
                                    text = "${stop.orderIndex}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isThisSpeaking) EmeraldNight else CairoGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stop.title(voiceLang),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LimestoneCream,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isThisSpeaking && controller.activeSectionLabel != null) {
                                        controller.activeSectionLabel!!
                                    } else {
                                        stop.era(voiceLang).ifBlank { stop.subtitle(voiceLang) }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isThisSpeaking) MarwanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            EdgelessGlassCircleButton(
                                onClick = {
                                    onSelectStopIndex(index)
                                    if (isThisSpeaking) {
                                        controller.stop()
                                    } else {
                                        controller.readStopFullInfo(
                                            stop = stop,
                                            stopIndex = index,
                                            totalStops = stops.size,
                                            language = voiceLang,
                                            allStops = stops,
                                            onStopFocus = onSelectStopIndex
                                        )
                                    }
                                },
                                size = 48.dp,
                                isActive = isThisSpeaking,
                                activeColor = MarwanNeon
                            ) {
                                Icon(
                                    imageVector = if (isThisSpeaking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                    contentDescription = if (isThisSpeaking) "Stop reading" else "Read full stop info",
                                    tint = if (isThisSpeaking) EmeraldNight else CairoGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VoiceAssistantFloatingMiniBar(
    stops: List<TourStop>,
    appLanguage: TourLanguage,
    controller: TourNarrationController,
    onSelectStopIndex: (Int) -> Unit,
    onOpenSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = controller.isSpeaking && controller.playingSourceLabel == "tts",
        modifier = modifier
    ) {
        val activeIdx = controller.activeReadingStopIndex.coerceIn(0, (stops.size - 1).coerceAtLeast(0))
        val activeStop = stops.getOrNull(activeIdx)
        val voiceLang = controller.effectiveLanguage(appLanguage)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    highlighted = true,
                    elevation = 10.dp
                )
                .clickable(onClick = onOpenSheet)
                .testTag("voice_assistant_mini_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MarwanGuideAvatar(
                    modifier = Modifier.size(38.dp),
                    isSpeaking = true
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeStop != null) {
                            "${activeStop.orderIndex}/${stops.size} • ${activeStop.title(voiceLang)}"
                        } else {
                            if (appLanguage == TourLanguage.AR) "المساعد الصوتي يقرأ" else "Voice Guide Speaking"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = CairoGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            controller.activeSectionLabel?.let { append(it) }
                            append(if (voiceLang == TourLanguage.AR) " • عربي" else " • EN")
                            if (controller.isTourReadingAll) {
                                append(if (appLanguage == TourLanguage.AR) " • قراءة الكل" else " • All 10")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MarwanNeon,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (stops.size > 1) {
                    EdgelessGlassCircleButton(
                        onClick = { controller.skipStop(stops, +1, voiceLang, onSelectStopIndex) },
                        size = 42.dp,
                        modifier = Modifier.testTag("voice_mini_next_button")
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Next stop", tint = CairoGold, modifier = Modifier.size(20.dp))
                    }
                }

                EdgelessGlassCircleButton(
                    onClick = { controller.stop() },
                    size = 42.dp,
                    isActive = true,
                    activeColor = MarwanNeon,
                    modifier = Modifier.testTag("voice_mini_stop_button")
                ) {
                    Icon(Icons.Filled.Stop, contentDescription = "Stop voice assistant", tint = EmeraldNight, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
