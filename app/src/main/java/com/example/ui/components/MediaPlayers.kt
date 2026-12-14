package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.media.MediaFileHelper
import com.example.data.media.VoiceScriptBuilder
import com.example.data.model.MediaType
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

@Stable
class TourNarrationController(context: Context) {

    private data class UtteranceMeta(
        val stopId: String,
        val stopIndex: Int,
        val sectionLabel: String,
        val isFirstOfStop: Boolean,
        val isLastInQueue: Boolean
    )

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var activeMediaPlayer: MediaPlayer? = null
    private val utteranceMeta = mutableMapOf<String, UtteranceMeta>()
    private var lastQueuedStops: List<TourStop> = emptyList()
    private var lastQueueLanguage: TourLanguage = TourLanguage.AR
    private var onAutoStopAdvance: ((Int) -> Unit)? = null
    private var queueToken: Long = 0L

    var isTtsReady by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var playingSourceLabel by mutableStateOf<String?>(null)
        private set
    var isTourReadingAll by mutableStateOf(false)
        private set
    var activeReadingStopId by mutableStateOf<String?>(null)
        private set
    var activeReadingStopIndex by mutableIntStateOf(0)
        private set
    var activeSectionLabel by mutableStateOf<String?>(null)
        private set
    var voiceLanguageOverride by mutableStateOf<TourLanguage?>(null)
        private set
    var speechRate by mutableFloatStateOf(1.0f)
        private set
    var arOfflineReady by mutableStateOf(false)
        private set
    var enOfflineReady by mutableStateOf(false)
        private set

    init {
        val engine = TextToSpeech(appContext) { status ->
            mainHandler.post {
                val ready = (status == TextToSpeech.SUCCESS)
                isTtsReady = ready
                if (ready) {
                    tts?.let { refreshOfflineVoiceAvailability(it) }
                }
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val meta = utteranceId?.let { utteranceMeta[it] }
                mainHandler.post {
                    isSpeaking = true
                    playingSourceLabel = "tts"
                    if (meta != null) {
                        activeReadingStopId = meta.stopId
                        activeReadingStopIndex = meta.stopIndex
                        activeSectionLabel = meta.sectionLabel
                        if (meta.isFirstOfStop) {
                            onAutoStopAdvance?.invoke(meta.stopIndex)
                        }
                    }
                }
            }

            override fun onDone(utteranceId: String?) {
                val meta = utteranceId?.let { utteranceMeta.remove(it) }
                mainHandler.post {
                    if (meta == null || meta.isLastInQueue) {
                        isSpeaking = false
                        isTourReadingAll = false
                        playingSourceLabel = null
                        activeSectionLabel = null
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                val meta = utteranceId?.let { utteranceMeta.remove(it) }
                mainHandler.post {
                    if (meta == null || meta.isLastInQueue) {
                        isSpeaking = false
                        isTourReadingAll = false
                        playingSourceLabel = null
                        activeSectionLabel = null
                    }
                }
            }
        })
        tts = engine
    }

    private fun refreshOfflineVoiceAvailability(engine: TextToSpeech) {
        arOfflineReady = hasLanguageSupport(engine, TourLanguage.AR)
        enOfflineReady = hasLanguageSupport(engine, TourLanguage.EN)
    }

    private fun hasLanguageSupport(engine: TextToSpeech, language: TourLanguage): Boolean {
        val code = if (language == TourLanguage.AR) "ar" else "en"
        val hasVoice = try {
            engine.voices.orEmpty().any { v ->
                v.locale.language.equals(code, ignoreCase = true) && !v.isNetworkConnectionRequired
            }
        } catch (_: Exception) {
            false
        }
        if (hasVoice) return true
        val locales = if (language == TourLanguage.AR) {
            listOf(Locale("ar", "EG"), Locale("ar", "SA"), Locale("ar"))
        } else {
            listOf(Locale.US, Locale.UK, Locale("en"))
        }
        return locales.any { loc ->
            try {
                engine.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE
            } catch (_: Exception) {
                false
            }
        }
    }

    private fun configureOfflineVoice(engine: TextToSpeech, language: TourLanguage) {
        val targetLangCode = if (language == TourLanguage.AR) "ar" else "en"
        val candidateLocales = if (language == TourLanguage.AR) {
            listOf(Locale("ar", "EG"), Locale("ar", "SA"), Locale("ar"))
        } else {
            listOf(Locale.US, Locale.UK, Locale("en"))
        }

        val bestOfflineVoice: Voice? = try {
            val voices = engine.voices.orEmpty()
                .filter { it.locale.language.equals(targetLangCode, ignoreCase = true) }
            val offlineVoices = voices.filter { !it.isNetworkConnectionRequired }
            val pool = offlineVoices.ifEmpty { voices }
            candidateLocales.firstNotNullOfOrNull { preferredLocale ->
                pool.firstOrNull {
                    it.locale.language == preferredLocale.language &&
                        it.locale.country == preferredLocale.country
                }
            } ?: pool.maxByOrNull { it.quality }
        } catch (_: Exception) {
            null
        }

        if (bestOfflineVoice != null) {
            engine.voice = bestOfflineVoice
            engine.language = bestOfflineVoice.locale
        } else {
            val fallbackLocale = candidateLocales.firstOrNull { loc ->
                try {
                    engine.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE
                } catch (_: Exception) {
                    false
                }
            } ?: if (language == TourLanguage.AR) Locale("ar") else Locale.US
            engine.language = fallbackLocale
        }
        engine.setSpeechRate(speechRate)
    }

    fun effectiveLanguage(appLanguage: TourLanguage): TourLanguage =
        voiceLanguageOverride ?: appLanguage

    fun setVoiceLanguage(
        language: TourLanguage,
        replayStops: List<TourStop> = lastQueuedStops,
        onStopChanged: ((Int) -> Unit)? = onAutoStopAdvance
    ) {
        voiceLanguageOverride = language
        if (isSpeaking && playingSourceLabel == "tts" && replayStops.isNotEmpty()) {
            val idx = activeReadingStopIndex.coerceIn(0, replayStops.lastIndex)
            if (isTourReadingAll) {
                readAllStopsTour(replayStops, idx, language) { nextIdx ->
                    onStopChanged?.invoke(nextIdx)
                }
            } else {
                readStopFullInfo(
                    stop = replayStops[idx],
                    stopIndex = idx,
                    totalStops = replayStops.size,
                    language = language,
                    allStops = replayStops,
                    onStopFocus = onStopChanged
                )
            }
        }
    }

    fun setSpeechRate(
        rate: Float,
        replayStops: List<TourStop> = lastQueuedStops,
        appLanguage: TourLanguage = lastQueueLanguage,
        onStopChanged: ((Int) -> Unit)? = onAutoStopAdvance
    ) {
        val clamped = rate.coerceIn(0.75f, 1.4f)
        speechRate = clamped
        tts?.setSpeechRate(clamped)
        if (isSpeaking && playingSourceLabel == "tts" && replayStops.isNotEmpty()) {
            val lang = effectiveLanguage(appLanguage)
            val idx = activeReadingStopIndex.coerceIn(0, replayStops.lastIndex)
            if (isTourReadingAll) {
                readAllStopsTour(replayStops, idx, lang) { nextIdx ->
                    onStopChanged?.invoke(nextIdx)
                }
            } else {
                readStopFullInfo(
                    stop = replayStops[idx],
                    stopIndex = idx,
                    totalStops = replayStops.size,
                    language = lang,
                    allStops = replayStops,
                    onStopFocus = onStopChanged
                )
            }
        }
    }

    fun readStopFullInfo(
        stop: TourStop,
        stopIndex: Int,
        totalStops: Int,
        language: TourLanguage,
        allStops: List<TourStop> = listOf(stop),
        onStopFocus: ((Int) -> Unit)? = null
    ) {
        val engine = tts ?: return
        if (!isTtsReady) return
        stop()
        val sections = VoiceScriptBuilder.buildFullStopSections(
            stop = stop,
            stopNumber = stopIndex + 1,
            totalStops = totalStops.coerceAtLeast(1),
            language = language
        )
        if (sections.isEmpty()) return

        lastQueuedStops = allStops
        lastQueueLanguage = language
        onAutoStopAdvance = onStopFocus
        isTourReadingAll = false
        activeReadingStopId = stop.id
        activeReadingStopIndex = stopIndex
        activeSectionLabel = sections.first().label(language)

        configureOfflineVoice(engine, language)
        queueToken++
        val token = queueToken
        utteranceMeta.clear()

        sections.forEachIndexed { idx, section ->
            val uId = "va_${token}_${stop.id}_$idx"
            utteranceMeta[uId] = UtteranceMeta(
                stopId = stop.id,
                stopIndex = stopIndex,
                sectionLabel = section.label(language),
                isFirstOfStop = idx == 0,
                isLastInQueue = idx == sections.lastIndex
            )
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(section.text, mode, null, uId)
        }
        isSpeaking = true
        playingSourceLabel = "tts"
    }

    fun readAllStopsTour(
        stops: List<TourStop>,
        startIndex: Int,
        language: TourLanguage,
        onStopChanged: (Int) -> Unit
    ) {
        val engine = tts ?: return
        if (!isTtsReady || stops.isEmpty()) return
        stop()

        val clampedStart = startIndex.coerceIn(0, stops.lastIndex)
        lastQueuedStops = stops
        lastQueueLanguage = language
        onAutoStopAdvance = onStopChanged
        isTourReadingAll = true

        configureOfflineVoice(engine, language)
        queueToken++
        val token = queueToken
        utteranceMeta.clear()

        data class QueuedChunk(
            val stopId: String,
            val stopIndex: Int,
            val sectionLabel: String,
            val text: String,
            val isFirstOfStop: Boolean
        )

        val allChunks = mutableListOf<QueuedChunk>()
        for (idx in clampedStart..stops.lastIndex) {
            val stop = stops[idx]
            val sections = VoiceScriptBuilder.buildFullStopSections(
                stop = stop,
                stopNumber = idx + 1,
                totalStops = stops.size,
                language = language
            )
            sections.forEachIndexed { secIdx, section ->
                allChunks += QueuedChunk(
                    stopId = stop.id,
                    stopIndex = idx,
                    sectionLabel = section.label(language),
                    text = section.text,
                    isFirstOfStop = secIdx == 0
                )
            }
        }

        if (allChunks.isEmpty()) return
        activeReadingStopId = allChunks.first().stopId
        activeReadingStopIndex = allChunks.first().stopIndex
        activeSectionLabel = allChunks.first().sectionLabel

        allChunks.forEachIndexed { flatIdx, chunk ->
            val uId = "va_all_${token}_$flatIdx"
            utteranceMeta[uId] = UtteranceMeta(
                stopId = chunk.stopId,
                stopIndex = chunk.stopIndex,
                sectionLabel = chunk.sectionLabel,
                isFirstOfStop = chunk.isFirstOfStop,
                isLastInQueue = flatIdx == allChunks.lastIndex
            )
            val mode = if (flatIdx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(chunk.text, mode, null, uId)
        }
        isSpeaking = true
        playingSourceLabel = "tts"
    }

    fun skipStop(
        stops: List<TourStop>,
        delta: Int,
        fallbackLanguage: TourLanguage,
        onStopChanged: (Int) -> Unit
    ) {
        if (stops.isEmpty()) return
        val baseIndex = if (isSpeaking) activeReadingStopIndex else 0
        val nextIndex = (baseIndex + delta).coerceIn(0, stops.lastIndex)
        val lang = effectiveLanguage(fallbackLanguage)
        onStopChanged(nextIndex)
        if (isTourReadingAll) {
            readAllStopsTour(stops, nextIndex, lang, onStopChanged)
        } else {
            readStopFullInfo(
                stop = stops[nextIndex],
                stopIndex = nextIndex,
                totalStops = stops.size,
                language = lang,
                allStops = stops,
                onStopFocus = onStopChanged
            )
        }
    }

    fun openTtsVoiceSettings() {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val settingsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            appContext.startActivity(installIntent)
        } catch (_: Exception) {
            try {
                appContext.startActivity(settingsIntent)
            } catch (_: Exception) {
            }
        }
    }

    fun playStopNarration(
        stop: TourStop,
        stopMedia: List<StopMediaItem>,
        language: TourLanguage
    ) {
        stop()
        val audioCandidates = stopMedia
            .filter { it.resolvedType() == MediaType.AUDIO && it.uri.isNotBlank() }
        val preferredAudio = audioCandidates.firstOrNull {
            it.languageCode.equals(language.code, ignoreCase = true)
        } ?: audioCandidates.firstOrNull {
            it.languageCode.equals("bilingual", ignoreCase = true)
        } ?: audioCandidates.firstOrNull()

        val fallbackText = stop.narration(language).ifBlank { stop.description(language) }

        if (preferredAudio != null) {
            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setOnPreparedListener { player ->
                        isSpeaking = true
                        playingSourceLabel = "audio"
                        activeReadingStopId = stop.id
                        player.start()
                    }
                    setOnCompletionListener {
                        stopAudioOnly()
                    }
                    setOnErrorListener { _, _, _ ->
                        stopAudioOnly()
                        speak(fallbackText, language)
                        true
                    }
                    setDataSource(appContext, Uri.parse(preferredAudio.uri))
                    prepareAsync()
                }
                activeMediaPlayer = mp
                isSpeaking = true
                playingSourceLabel = "audio"
                activeReadingStopId = stop.id
                return
            } catch (_: Exception) {
                stopAudioOnly()
            }
        }

        activeReadingStopId = stop.id
        speak(fallbackText, language)
    }

    fun speak(text: String, language: TourLanguage) {
        val engine = tts ?: return
        if (!isTtsReady || text.isBlank()) return
        stopAudioOnly()
        isTourReadingAll = false
        utteranceMeta.clear()
        configureOfflineVoice(engine, language)
        val chunks = VoiceScriptBuilder.splitForTts(VoiceScriptBuilder.cleanForSpeech(text))
        chunks.forEachIndexed { idx, chunk ->
            val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(chunk, mode, null, "marwan_narration_$idx")
        }
    }

    private fun stopAudioOnly() {
        try {
            activeMediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Exception) {
        }
        activeMediaPlayer = null
        if (playingSourceLabel == "audio") {
            isSpeaking = false
            playingSourceLabel = null
        }
    }

    fun stop() {
        stopAudioOnly()
        utteranceMeta.clear()
        tts?.stop()
        isSpeaking = false
        isTourReadingAll = false
        playingSourceLabel = null
        activeSectionLabel = null
    }

    fun shutdown() {
        stopAudioOnly()
        utteranceMeta.clear()
        tts?.stop()
        tts?.shutdown()
        tts = null
        isSpeaking = false
        isTourReadingAll = false
        playingSourceLabel = null
        activeSectionLabel = null
    }
}

@Composable
fun rememberTourNarrationController(context: Context): TourNarrationController {
    val controller = remember(context.applicationContext) {
        TourNarrationController(context.applicationContext)
    }
    DisposableEffect(controller) {
        onDispose { controller.shutdown() }
    }
    return controller
}

@Stable
class TourAtmosphereAudioController(context: Context) {
    private val appContext = context.applicationContext
    private var bgmPlayer: MediaPlayer? = null
    private var isBgmPrepared: Boolean = false
    private var isBgmPreparing: Boolean = false

    private var whooshPlayer: MediaPlayer? = null
    private var isWhooshPrepared: Boolean = false
    private var isWhooshPreparing: Boolean = false
    private var pendingWhooshOnPrepared: Boolean = false
    private var lastWhooshTimestampMs: Long = 0L

    private var isMusicEnabled: Boolean = true
    private var isSfxEnabled: Boolean = true
    private var isAppInForeground: Boolean = true
    private var isDucked: Boolean = false
    private var isTemporarilyPaused: Boolean = false

    init {
        prepareWhooshPlayerIfNeeded()
    }

    private fun prepareWhooshPlayerIfNeeded() {
        if (whooshPlayer != null || isWhooshPreparing) return
        val afd = try {
            appContext.resources.openRawResourceFd(R.raw.sfx_marwan_whoosh)
        } catch (_: Exception) {
            null
        } ?: return

        isWhooshPreparing = true
        val player = MediaPlayer()
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            player.isLooping = false
            player.setOnPreparedListener { mp ->
                isWhooshPreparing = false
                if (whooshPlayer !== mp) return@setOnPreparedListener
                isWhooshPrepared = true
                mp.setVolume(WHOOSH_VOLUME, WHOOSH_VOLUME)
                if (pendingWhooshOnPrepared && isSfxEnabled && isAppInForeground) {
                    pendingWhooshOnPrepared = false
                    startWhooshFromBeginning(mp)
                }
            }
            player.setOnErrorListener { mp, _, _ ->
                isWhooshPreparing = false
                isWhooshPrepared = false
                pendingWhooshOnPrepared = false
                if (whooshPlayer === mp) {
                    whooshPlayer = null
                }
                try {
                    mp.release()
                } catch (_: Exception) {
                }
                true
            }
            whooshPlayer = player
            player.prepareAsync()
        } catch (_: Exception) {
            isWhooshPreparing = false
            isWhooshPrepared = false
            whooshPlayer = null
            try {
                player.release()
            } catch (_: Exception) {
            }
        } finally {
            try {
                afd.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun ensureBgmPlayerPrepared() {
        if (bgmPlayer != null || isBgmPreparing) return
        val afd = try {
            appContext.resources.openRawResourceFd(R.raw.bg_soundtrack_city5)
        } catch (_: Exception) {
            null
        } ?: return

        isBgmPreparing = true
        val player = MediaPlayer()
        try {
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            player.isLooping = true
            player.setOnPreparedListener { mp ->
                isBgmPreparing = false
                if (bgmPlayer !== mp) return@setOnPreparedListener
                isBgmPrepared = true
                val vol = currentTargetVolume()
                mp.setVolume(vol, vol)
                if (shouldPlayMusic() && !mp.isPlaying) {
                    mp.start()
                }
            }
            player.setOnErrorListener { mp, _, _ ->
                isBgmPreparing = false
                isBgmPrepared = false
                if (bgmPlayer === mp) {
                    bgmPlayer = null
                }
                try {
                    mp.release()
                } catch (_: Exception) {
                }
                true
            }
            bgmPlayer = player
            player.prepareAsync()
        } catch (_: Exception) {
            isBgmPreparing = false
            isBgmPrepared = false
            bgmPlayer = null
            try {
                player.release()
            } catch (_: Exception) {
            }
        } finally {
            try {
                afd.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun shouldPlayMusic(): Boolean =
        isMusicEnabled && isAppInForeground && !isTemporarilyPaused

    private fun currentTargetVolume(): Float = if (isDucked) BGM_DUCKED_VOLUME else BGM_NORMAL_VOLUME

    fun updateSettings(
        musicEnabled: Boolean,
        sfxEnabled: Boolean,
        ducked: Boolean,
        temporarilyPaused: Boolean
    ) {
        isMusicEnabled = musicEnabled
        isSfxEnabled = sfxEnabled
        isDucked = ducked
        isTemporarilyPaused = temporarilyPaused
        syncMusicPlayback()
    }

    fun onLifecyclePause() {
        isAppInForeground = false
        syncMusicPlayback()
    }

    fun onLifecycleResume() {
        isAppInForeground = true
        syncMusicPlayback()
    }

    private fun syncMusicPlayback() {
        try {
            if (shouldPlayMusic()) {
                ensureBgmPlayerPrepared()
                val player = bgmPlayer ?: return
                if (!isBgmPrepared) return
                val vol = currentTargetVolume()
                player.setVolume(vol, vol)
                if (!player.isPlaying) {
                    player.start()
                }
            } else {
                val player = bgmPlayer ?: return
                if (isBgmPrepared && player.isPlaying) {
                    player.pause()
                }
            }
        } catch (_: Exception) {
        }
    }

    fun playTransitionWhoosh(enabled: Boolean = isSfxEnabled) {
        if (!enabled || !isAppInForeground) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastWhooshTimestampMs < WHOOSH_DEBOUNCE_MS) return
        lastWhooshTimestampMs = now

        prepareWhooshPlayerIfNeeded()
        val player = whooshPlayer ?: return
        if (isWhooshPrepared) {
            startWhooshFromBeginning(player)
        } else {
            pendingWhooshOnPrepared = true
        }
    }

    private fun startWhooshFromBeginning(player: MediaPlayer) {
        try {
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)
            player.setVolume(WHOOSH_VOLUME, WHOOSH_VOLUME)
            player.start()
        } catch (_: Exception) {
            isWhooshPrepared = false
            isWhooshPreparing = false
            whooshPlayer = null
            try {
                player.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        isBgmPrepared = false
        isBgmPreparing = false
        try {
            bgmPlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.release()
            }
        } catch (_: Exception) {
        }
        bgmPlayer = null

        isWhooshPrepared = false
        isWhooshPreparing = false
        pendingWhooshOnPrepared = false
        try {
            whooshPlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.release()
            }
        } catch (_: Exception) {
        }
        whooshPlayer = null
    }

    private companion object {
        const val BGM_NORMAL_VOLUME = 0.28f
        const val BGM_DUCKED_VOLUME = 0.06f
        const val WHOOSH_VOLUME = 0.88f
        const val WHOOSH_DEBOUNCE_MS = 140L
    }
}

@Composable
fun rememberTourAtmosphereController(
    context: Context,
    musicEnabled: Boolean,
    sfxEnabled: Boolean,
    isDucked: Boolean,
    isTemporarilyPaused: Boolean = false
): TourAtmosphereAudioController {
    val controller = remember(context.applicationContext) {
        TourAtmosphereAudioController(context.applicationContext)
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(controller, musicEnabled, sfxEnabled, isDucked, isTemporarilyPaused) {
        controller.updateSettings(
            musicEnabled = musicEnabled,
            sfxEnabled = sfxEnabled,
            ducked = isDucked,
            temporarilyPaused = isTemporarilyPaused
        )
    }

    DisposableEffect(controller, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> controller.onLifecycleResume()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> controller.onLifecyclePause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.release()
        }
    }
    return controller
}

@Composable
fun VoiceRecorderCard(
    language: TourLanguage,
    onRecordingSaved: (uri: String, mime: String, defaultTitleEn: String, defaultTitleAr: String) -> Unit,
    modifier: Modifier = Modifier,
    onRecordingStateChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }

    LaunchedEffect(isRecording) {
        onRecordingStateChanged(isRecording)
    }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var recorderRef by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentOutputFile by remember { mutableStateOf<File?>(null) }

    fun releaseRecorder(deleteFile: Boolean) {
        try {
            recorderRef?.apply {
                try {
                    stop()
                } catch (_: Exception) {
                }
                release()
            }
        } catch (_: Exception) {
        }
        recorderRef = null
        if (deleteFile) {
            currentOutputFile?.delete()
            currentOutputFile = null
        }
        isRecording = false
        elapsedSeconds = 0
    }

    fun startRecordingInternal() {
        errorMessage = null
        try {
            val file = MediaFileHelper.createRecordedAudioFile(context)
            @Suppress("DEPRECATION")
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128_000)
                setAudioSamplingRate(44_100)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorderRef = recorder
            currentOutputFile = file
            elapsedSeconds = 0
            isRecording = true
        } catch (e: Exception) {
            releaseRecorder(deleteFile = true)
            errorMessage = if (language == TourLanguage.AR) {
                "تعذر بدء التسجيل الصوتي على هذا الجهاز"
            } else {
                "Could not start microphone recording (${e.localizedMessage ?: "error"})"
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRecordingInternal()
        } else {
            errorMessage = if (language == TourLanguage.AR) {
                "يلزم إذن الميكروفون لتسجيل صوت مروان"
            } else {
                "Microphone permission is required to record Marwan's voice"
            }
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onRecordingStateChanged(false)
            if (recorderRef != null) {
                releaseRecorder(deleteFile = true)
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "dotAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                highlighted = isRecording,
                elevation = 6.dp
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = MarwanNeon,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = if (isRecording) {
                        if (language == TourLanguage.AR) "جاري تسجيل تعليق مروان..." else "Recording Marwan narration..."
                    } else {
                        if (language == TourLanguage.AR) "مسجل صوت مروان المدمج" else "In-App Voice Recorder"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isRecording) Color.White else CairoGold,
                    modifier = Modifier.weight(1f)
                )
                if (isRecording) {
                    Text(
                        text = formatMillis(elapsedSeconds * 1000),
                        style = MaterialTheme.typography.titleMedium,
                        color = MarwanNeon,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isRecording) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EdgelessGlassPill(
                        onClick = {
                            val savedFile = currentOutputFile
                            releaseRecorder(deleteFile = false)
                            currentOutputFile = null
                            if (savedFile != null && savedFile.exists() && savedFile.length() > 0L) {
                                onRecordingSaved(
                                    Uri.fromFile(savedFile).toString(),
                                    "audio/mp4",
                                    "Marwan Voice Recording",
                                    "تسجيل صوت مروان"
                                )
                            } else {
                                savedFile?.delete()
                                errorMessage = if (language == TourLanguage.AR) "التسجيل فارغ" else "Recording was empty"
                            }
                        },
                        isActive = true,
                        activeColor = MarwanNeon,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_voice_recording_button")
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (language == TourLanguage.AR) "حفظ التسجيل" else "Stop & Save",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldNight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    EdgelessGlassPill(
                        onClick = { releaseRecorder(deleteFile = true) },
                        isActive = false,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp),
                        modifier = Modifier.testTag("cancel_voice_recording_button")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = null, tint = LimestoneCream, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (language == TourLanguage.AR) "إلغاء" else "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = LimestoneCream
                        )
                    }
                }
            } else {
                EdgelessGlassPill(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            startRecordingInternal()
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    isActive = true,
                    activeColor = CairoGold,
                    glowColor = CairoGold,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_voice_recording_button")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (language == TourLanguage.AR) "تسجيل صوت جديد لمروان" else "Record Marwan Voice",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun AudioFilePlayerCard(
    item: StopMediaItem,
    language: TourLanguage,
    context: Context,
    showEditActions: Boolean,
    onEdit: () -> Unit,
    onReplaceFile: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onPlaybackStateChanged: (Boolean) -> Unit = {}
) {
    var isPlaying by remember(item.uri) { mutableStateOf(false) }
    var durationMs by remember(item.uri) { mutableIntStateOf(0) }
    var positionMs by remember(item.uri) { mutableIntStateOf(0) }
    var errorText by remember(item.uri) { mutableStateOf<String?>(null) }

    LaunchedEffect(isPlaying) {
        onPlaybackStateChanged(isPlaying)
    }

    val mediaPlayer = remember(item.uri) {
        MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                durationMs = mp.duration.coerceAtLeast(1)
            }
            setOnCompletionListener {
                isPlaying = false
                positionMs = 0
            }
            setOnErrorListener { _, _, _ ->
                isPlaying = false
                errorText = if (language == TourLanguage.AR) "تعذر تشغيل الملف الصوتي" else "Unable to play audio URI"
                true
            }
            if (item.uri.isNotBlank()) {
                try {
                    setDataSource(context, Uri.parse(item.uri))
                    prepareAsync()
                } catch (_: Exception) {
                    errorText = if (language == TourLanguage.AR) "مسار الصوت غير صالح" else "Invalid audio source"
                }
            }
        }
    }

    DisposableEffect(mediaPlayer) {
        onDispose {
            onPlaybackStateChanged(false)
            try {
                if (mediaPlayer.isPlaying) mediaPlayer.stop()
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying) {
            try {
                if (mediaPlayer.isPlaying) {
                    positionMs = mediaPlayer.currentPosition
                }
            } catch (_: Exception) {
            }
            delay(250L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), highlighted = isPlaying, elevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EdgelessGlassCircleButton(
                    onClick = {
                        if (errorText != null || item.uri.isBlank()) return@EdgelessGlassCircleButton
                        try {
                            if (mediaPlayer.isPlaying) {
                                mediaPlayer.pause()
                                isPlaying = false
                            } else {
                                mediaPlayer.start()
                                isPlaying = true
                            }
                        } catch (_: Exception) {
                            errorText = "Playback failed"
                        }
                    },
                    size = 48.dp,
                    isActive = true,
                    activeColor = if (isPlaying) MarwanNeon else CairoGold,
                    glowColor = if (isPlaying) MarwanNeon else CairoGold
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                        tint = EmeraldNight
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AudioFile,
                            contentDescription = null,
                            tint = MarwanNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.title(language).ifBlank {
                                if (language == TourLanguage.AR) "تسجيل صوتي" else "Audio Narration"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (item.caption(language).isNotBlank()) {
                        Text(
                            text = item.caption(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (showEditActions) {
                    IconButton(onClick = onReplaceFile) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Replace audio file", tint = CairoGold)
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit audio info", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete audio", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText ?: "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    color = MarwanNeon,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatMillis(positionMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.languageCode.uppercase(), style = MaterialTheme.typography.labelSmall, color = CairoGold)
                    Text(formatMillis(durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun VideoPlayerCard(
    item: StopMediaItem,
    language: TourLanguage,
    showEditActions: Boolean,
    onEdit: () -> Unit,
    onReplaceFile: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    onPlaybackStateChanged: (Boolean) -> Unit = {}
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var isPlaying by remember(item.uri) { mutableStateOf(false) }
    var hasError by remember(item.uri) { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        onPlaybackStateChanged(isPlaying)
    }

    DisposableEffect(item.uri) {
        onDispose {
            onPlaybackStateChanged(false)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), highlighted = isPlaying, elevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Videocam, contentDescription = null, tint = MarwanNeon, modifier = Modifier.size(18.dp))
                Text(
                    text = item.title(language).ifBlank {
                        if (language == TourLanguage.AR) "مقطع فيديو" else "Video Clip"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showEditActions) {
                    IconButton(onClick = onReplaceFile) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Replace video", tint = CairoGold)
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit video info", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete video", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (item.uri.isNotBlank() && !hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setOnPreparedListener { mp ->
                                    mp.isLooping = false
                                    seekTo(1)
                                }
                                setOnCompletionListener {
                                    isPlaying = false
                                }
                                setOnErrorListener { _, _, _ ->
                                    hasError = true
                                    isPlaying = false
                                    true
                                }
                                setVideoURI(Uri.parse(item.uri))
                                videoViewRef = this
                            }
                        },
                        update = { view ->
                            videoViewRef = view
                        },
                        modifier = Modifier.fillMaxWidth().height(210.dp)
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(10.dp)
                            .liquidGlassSurface(shape = RoundedCornerShape(50), highlighted = isPlaying, elevation = 6.dp)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val v = videoViewRef ?: return@IconButton
                                if (v.isPlaying) {
                                    v.pause()
                                    isPlaying = false
                                } else {
                                    v.start()
                                    isPlaying = true
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause video" else "Play video",
                                tint = MarwanNeon
                            )
                        }
                        IconButton(
                            onClick = {
                                val v = videoViewRef ?: return@IconButton
                                v.seekTo(0)
                                v.start()
                                isPlaying = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay,
                                contentDescription = "Restart video",
                                tint = CairoGold
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = if (language == TourLanguage.AR) "تعذر تحميل الفيديو — استبدل الملف أو الرابط" else "Video unavailable — replace file or URL",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (item.caption(language).isNotBlank()) {
                Text(
                    text = item.caption(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LanguageFileCard(
    item: StopMediaItem,
    language: TourLanguage,
    showEditActions: Boolean,
    onEdit: () -> Unit,
    onReplaceFile: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(20.dp), highlighted = false, elevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, tint = CairoGold, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title(language).ifBlank { "Language Script" },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.languageCode.uppercase()} • ${item.mimeType.ifBlank { "text/plain" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MarwanNeon,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (showEditActions) {
                    IconButton(onClick = onReplaceFile) {
                        Icon(Icons.Filled.SwapHoriz, contentDescription = "Replace language file", tint = CairoGold)
                    }
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit language content", tint = MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete language file", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (item.textContent.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x99051613), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = item.textContent,
                        style = MaterialTheme.typography.bodyMedium,
                        color = LimestoneCream,
                        maxLines = 10,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

private fun formatMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "%02d:%02d".format(mins, secs)
}
