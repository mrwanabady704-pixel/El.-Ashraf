package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.media.MediaFileHelper
import com.example.data.model.MediaType
import com.example.data.model.QuizQuestion
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage
import com.example.data.model.UiState
import com.example.ui.components.AudioFilePlayerCard
import com.example.ui.components.GeminiGuideSheet
import com.example.ui.components.LanguageFileCard
import com.example.ui.components.MarwanGuideAvatar
import com.example.ui.components.MediaEditorDialog
import com.example.ui.components.QuizQuestionCard
import com.example.ui.components.QuizQuestionEditorDialog
import com.example.ui.components.QuizSectionControlBar
import com.example.ui.components.StopHeroImage
import com.example.ui.components.VideoPlayerCard
import com.example.ui.components.VoiceAssistantFloatingMiniBar
import com.example.ui.components.VoiceAssistantSheet
import com.example.ui.components.VoiceRecorderCard
import com.example.ui.components.rememberTourNarrationController
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.HeritageDossierBody
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.RoseError
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.AiQuizGenUiState
import com.example.ui.viewmodel.TourViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StopDetailScreen(
    stopId: String,
    viewModel: TourViewModel,
    onBack: () -> Unit,
    onEditStop: (String) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val stopsState by viewModel.stopsState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val mediaState by viewModel.selectedStopMedia.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizSelectedAnswers by viewModel.quizSelectedAnswers.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val aiChatUiState by viewModel.aiChatUiState.collectAsStateWithLifecycle()
    val aiQuizGenState by viewModel.aiQuizGenState.collectAsStateWithLifecycle()
    val language = preferences.preferredLanguage
    val creatorEditMode = preferences.creatorEditMode
    val narrationController = rememberTourNarrationController(context)

    var isRecordingVoice by remember { mutableStateOf(false) }
    var isCustomAudioPlaying by remember { mutableStateOf(false) }
    var isVideoPlaying by remember { mutableStateOf(false) }
    var showVoiceAssistantSheet by remember { mutableStateOf(false) }
    var showGeminiGuideSheet by remember { mutableStateOf(false) }

    LaunchedEffect(stopId) {
        viewModel.selectMediaStop(stopId)
    }

    LaunchedEffect(narrationController.isSpeaking, isCustomAudioPlaying) {
        viewModel.setNarrationSpeaking(narrationController.isSpeaking || isCustomAudioPlaying)
    }

    LaunchedEffect(isRecordingVoice, isVideoPlaying) {
        viewModel.setSoundtrackPausedForCapture(isRecordingVoice || isVideoPlaying)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.setNarrationSpeaking(false)
            viewModel.setSoundtrackPausedForCapture(false)
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val allStops = (stopsState as? UiState.Success)?.data.orEmpty()
    val stop = allStops.firstOrNull { it.id == stopId }
    val currentStopIndex = remember(allStops, stopId) {
        allStops.indexOfFirst { it.id == stopId }.coerceAtLeast(0)
    }
    var selectedVoiceStopIndex by remember(stopId, currentStopIndex) {
        mutableStateOf(currentStopIndex)
    }
    val stopQuizQuestions = remember(quizQuestions, stopId) {
        quizQuestions.filter { it.stopId == stopId }
    }

    var editingMediaItem by remember { mutableStateOf<Pair<StopMediaItem, Boolean>?>(null) }
    var editingQuizQuestion by remember { mutableStateOf<Pair<QuizQuestion, Boolean>?>(null) }
    var replacingTargetItem by remember { mutableStateOf<StopMediaItem?>(null) }

    val replaceHeroImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null && stop != null) {
            val (copiedUri, _) = MediaFileHelper.copyUriToInternalStorage(context, uri, "jpg")
            MediaFileHelper.deleteLocalFileIfOwned(stop.heroCustomUri)
            viewModel.saveStop(
                stop.copy(heroCustomUri = copiedUri, heroHidden = false),
                isNew = false
            )
        }
    }

    val addOrReplacePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val (copiedUri, mime) = MediaFileHelper.copyUriToInternalStorage(context, uri, "jpg")
            val target = replacingTargetItem
            if (target != null) {
                MediaFileHelper.deleteLocalFileIfOwned(target.uri)
                viewModel.saveMediaItem(
                    stopId = stopId,
                    item = target.copy(uri = copiedUri, mimeType = mime),
                    isNew = false
                )
                replacingTargetItem = null
            } else {
                val count = (mediaState as? UiState.Success)?.data?.size ?: 0
                editingMediaItem = StopMediaItem(
                    stopId = stopId,
                    mediaType = MediaType.IMAGE.name,
                    titleEn = "Monument Photo",
                    titleAr = "صورة للمعلم",
                    uri = copiedUri,
                    mimeType = mime,
                    languageCode = "bilingual",
                    orderIndex = count.toLong()
                ) to true
            }
        } else {
            replacingTargetItem = null
        }
    }

    val addOrReplaceVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val (copiedUri, mime) = MediaFileHelper.copyUriToInternalStorage(context, uri, "mp4")
            val target = replacingTargetItem
            if (target != null) {
                MediaFileHelper.deleteLocalFileIfOwned(target.uri)
                viewModel.saveMediaItem(
                    stopId = stopId,
                    item = target.copy(uri = copiedUri, mimeType = mime),
                    isNew = false
                )
                replacingTargetItem = null
            } else {
                val count = (mediaState as? UiState.Success)?.data?.size ?: 0
                editingMediaItem = StopMediaItem(
                    stopId = stopId,
                    mediaType = MediaType.VIDEO.name,
                    titleEn = "Tour Video Clip",
                    titleAr = "فيديو الجولة",
                    uri = copiedUri,
                    mimeType = mime,
                    languageCode = "bilingual",
                    orderIndex = count.toLong()
                ) to true
            }
        } else {
            replacingTargetItem = null
        }
    }

    val addOrReplaceAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (copiedUri, mime) = MediaFileHelper.copyUriToInternalStorage(context, uri, "mp3")
            val name = MediaFileHelper.queryDisplayName(context, uri)?.substringBeforeLast('.') ?: "Audio Track"
            val target = replacingTargetItem
            if (target != null) {
                MediaFileHelper.deleteLocalFileIfOwned(target.uri)
                viewModel.saveMediaItem(
                    stopId = stopId,
                    item = target.copy(uri = copiedUri, mimeType = mime),
                    isNew = false
                )
                replacingTargetItem = null
            } else {
                val count = (mediaState as? UiState.Success)?.data?.size ?: 0
                editingMediaItem = StopMediaItem(
                    stopId = stopId,
                    mediaType = MediaType.AUDIO.name,
                    titleEn = name,
                    titleAr = name,
                    uri = copiedUri,
                    mimeType = mime,
                    languageCode = language.code,
                    orderIndex = count.toLong()
                ) to true
            }
        } else {
            replacingTargetItem = null
        }
    }

    val addOrReplaceLanguageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (fileName, mime, content) = MediaFileHelper.readLanguageFileContent(context, uri)
            val target = replacingTargetItem
            if (target != null) {
                viewModel.saveMediaItem(
                    stopId = stopId,
                    item = target.copy(mimeType = mime, textContent = content),
                    isNew = false
                )
                replacingTargetItem = null
            } else {
                val count = (mediaState as? UiState.Success)?.data?.size ?: 0
                editingMediaItem = StopMediaItem(
                    stopId = stopId,
                    mediaType = MediaType.LANGUAGE_FILE.name,
                    titleEn = fileName,
                    titleAr = fileName,
                    mimeType = mime,
                    languageCode = "bilingual",
                    textContent = content,
                    orderIndex = count.toLong()
                ) to true
            }
        } else {
            replacingTargetItem = null
        }
    }

    val layoutDirection = if (language == TourLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF08201B), Color(0xFF051613), Color(0xFF030E0C))
                    )
                )
        ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xD8051713)),
                    navigationIcon = {
                        EdgelessGlassCircleButton(
                            onClick = {
                                narrationController.stop()
                                onBack()
                            },
                            size = 40.dp,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CairoGold)
                        }
                    },
                    title = {
                        Text(
                            text = stop?.title(language) ?: "",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    actions = {
                        EdgelessGlassCircleButton(
                            onClick = { viewModel.toggleLanguage() },
                            size = 38.dp,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = "Toggle language", tint = CairoGold, modifier = Modifier.size(18.dp))
                        }
                        EdgelessGlassPill(
                            onClick = { viewModel.toggleCreatorEditMode() },
                            isActive = creatorEditMode,
                            activeColor = MarwanNeon,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .padding(end = 4.dp)
                                .testTag("detail_creator_edit_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = "Toggle Creator Edit Mode",
                                tint = if (creatorEditMode) EmeraldNight else MarwanNeon,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (language == TourLanguage.AR) {
                                    if (creatorEditMode) "إنهاء" else "تعديل"
                                } else {
                                    if (creatorEditMode) "Done" else "Edit"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (creatorEditMode) EmeraldNight else MarwanNeon
                            )
                        }
                        if (stop != null && creatorEditMode) {
                            EdgelessGlassCircleButton(
                                onClick = { onEditStop(stop.id) },
                                size = 38.dp,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .testTag("detail_edit_stop_button")
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit stop text & pin", tint = CairoGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (stop == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CairoGold)
                }
            } else {
                val mediaItems = (mediaState as? UiState.Success)?.data.orEmpty()
                val pictures = mediaItems.filter { it.resolvedType() == MediaType.IMAGE }
                val audioFiles = mediaItems.filter { it.resolvedType() == MediaType.AUDIO }
                val videos = mediaItems.filter { it.resolvedType() == MediaType.VIDEO }
                val languageFiles = mediaItems.filter { it.resolvedType() == MediaType.LANGUAGE_FILE }

                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = if (narrationController.isSpeaking && narrationController.playingSourceLabel == "tts") 88.dp else 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .clip(RoundedCornerShape(22.dp))
                        ) {
                            StopHeroImage(
                                stop = stop,
                                language = language,
                                animateMotion = true,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (creatorEditMode) {
                                EdgelessGlassPill(
                                    onClick = {
                                        replaceHeroImageLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (language == TourLanguage.AR) "تغيير الصورة" else "Replace Photo",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CairoGold
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(
                                    shape = RoundedCornerShape(24.dp),
                                    highlighted = true,
                                    elevation = 10.dp
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MarwanGuideAvatar(
                                        modifier = Modifier.size(48.dp),
                                        isSpeaking = narrationController.isSpeaking
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stop.titleAr,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = CairoGold
                                        )
                                        Text(
                                            text = stop.titleEn,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    EdgelessGlassPill(
                                        onClick = {
                                            if (narrationController.isSpeaking) {
                                                narrationController.stop()
                                            } else {
                                                narrationController.playStopNarration(stop, mediaItems, language)
                                            }
                                        },
                                        isActive = narrationController.isSpeaking,
                                        activeColor = MarwanNeon,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = if (narrationController.isSpeaking) EmeraldNight else CairoGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (narrationController.isSpeaking) {
                                                if (language == TourLanguage.AR) "إيقاف" else "Stop"
                                            } else {
                                                if (language == TourLanguage.AR) "استمع" else "Voice"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (narrationController.isSpeaking) EmeraldNight else CairoGold
                                        )
                                    }
                                }

                                if (stop.era(language).isNotBlank()) {
                                    Text(
                                        text = "${stop.eraAr}  •  ${stop.eraEn}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MarwanNeon
                                    )
                                }

                                Text(
                                    text = stop.narration(language),
                                    style = MaterialTheme.typography.bodyLarge
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(18.dp),
                                            highlighted = false,
                                            elevation = 4.dp
                                        )
                                ) {
                                    HeritageDossierBody(
                                        text = stop.description(language),
                                        compactPreview = false,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isReadingThisStop = narrationController.isSpeaking &&
                                        narrationController.playingSourceLabel == "tts" &&
                                        narrationController.activeReadingStopId == stop.id
                                    val effectiveVoiceLang = narrationController.effectiveLanguage(language)
                                    EdgelessGlassPill(
                                        onClick = {
                                            if (isReadingThisStop) {
                                                narrationController.stop()
                                            } else {
                                                narrationController.readStopFullInfo(
                                                    stop = stop,
                                                    stopIndex = currentStopIndex,
                                                    totalStops = allStops.size.coerceAtLeast(1),
                                                    language = effectiveVoiceLang,
                                                    allStops = allStops
                                                )
                                            }
                                        },
                                        isActive = isReadingThisStop,
                                        activeColor = MarwanNeon,
                                        glowColor = if (isReadingThisStop) MarwanNeon else CairoGold,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("detail_read_full_info_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isReadingThisStop) Icons.Filled.Stop else Icons.Filled.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = if (isReadingThisStop) EmeraldNight else CairoGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isReadingThisStop) {
                                                if (language == TourLanguage.AR) "إيقاف القراءة" else "Stop Reading"
                                            } else {
                                                if (language == TourLanguage.AR) "اقرأ كل المعلومات" else "Read Full Info"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isReadingThisStop) EmeraldNight else CairoGold,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    EdgelessGlassPill(
                                        onClick = { showVoiceAssistantSheet = true },
                                        isActive = false,
                                        glowColor = CairoGold,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                                        modifier = Modifier.testTag("detail_open_voice_assistant_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Headset,
                                            contentDescription = "Open voice assistant panel",
                                            tint = MarwanNeon,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (language == TourLanguage.AR) "المساعد الصوتي" else "Voice Panel",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LimestoneCream,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                EdgelessGlassPill(
                                    onClick = { showGeminiGuideSheet = true },
                                    isActive = false,
                                    glowColor = MarwanNeon,
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("detail_ask_marwan_ai_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MarwanNeon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (language == TourLanguage.AR) {
                                            "اسأل مروان الذكي عن ${stop.titleAr}"
                                        } else {
                                            "Ask Marwan AI about ${stop.titleEn}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MarwanNeon,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (creatorEditMode) {
                                    EdgelessGlassPill(
                                        onClick = { onEditStop(stop.id) },
                                        isActive = false,
                                        glowColor = CairoGold,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = if (language == TourLanguage.AR) {
                                                "تعديل النصوص العربية والإنجليزية والموقع"
                                            } else {
                                                "Edit English & Arabic Texts & Map Pin"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = LimestoneCream,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val stopAnsweredCount = stopQuizQuestions.count { quizSelectedAnswers.containsKey(it.id) }
                        val stopCorrectCount = stopQuizQuestions.count { q ->
                            quizSelectedAnswers[q.id] == q.correctIndex
                        }
                        QuizSectionControlBar(
                            title = if (language == TourLanguage.AR) {
                                "اختبار المعلم (${stopQuizQuestions.size})"
                            } else {
                                "Landmark Quiz (${stopQuizQuestions.size})"
                            },
                            scoreText = if (language == TourLanguage.AR) {
                                "النتيجة: $stopCorrectCount / ${stopQuizQuestions.size}"
                            } else {
                                "Score: $stopCorrectCount / ${stopQuizQuestions.size}"
                            },
                            hasAnsweredAny = stopAnsweredCount > 0,
                            creatorEditMode = creatorEditMode,
                            language = language,
                            addButtonTag = "add_stop_quiz_question_button",
                            onReset = {
                                viewModel.resetQuizAnswers(stopQuizQuestions.map { it.id })
                            },
                            onAddQuestion = {
                                editingQuizQuestion = QuizQuestion(
                                    stopId = stopId,
                                    orderIndex = (quizQuestions.size + 1).toLong(),
                                    optionsEn = listOf("", "", ""),
                                    optionsAr = listOf("", "", "")
                                ) to true
                            },
                            modifier = Modifier.testTag("stop_quiz_header")
                        )
                    }

                    item {
                        val isGeneratingAi = aiQuizGenState is AiQuizGenUiState.Loading
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            EdgelessGlassPill(
                                onClick = {
                                    if (!isGeneratingAi) viewModel.generateAiBonusQuizQuestion(stop)
                                },
                                isActive = false,
                                glowColor = MarwanNeon,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_generate_ai_quiz_button")
                            ) {
                                if (isGeneratingAi) {
                                    CircularProgressIndicator(
                                        color = MarwanNeon,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (language == TourLanguage.AR) {
                                            "جارٍ توليد سؤال إضافي بالذكاء الاصطناعي..."
                                        } else {
                                            "Generating AI bonus question..."
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MarwanNeon,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = MarwanNeon,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = if (language == TourLanguage.AR) {
                                            "توليد سؤال إضافي بالذكاء الاصطناعي"
                                        } else {
                                            "Generate AI Bonus Question"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LimestoneCream,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (aiQuizGenState is AiQuizGenUiState.Error) {
                                val errorMsg = (aiQuizGenState as AiQuizGenUiState.Error).message
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0x99351418))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("detail_ai_quiz_error"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = RoseError, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = errorMsg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LimestoneCream,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    if (stopQuizQuestions.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(shape = RoundedCornerShape(18.dp), elevation = 4.dp)
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = if (language == TourLanguage.AR) {
                                        "لا توجد أسئلة اختبار لهذه المحطة بعد. فعّل وضع «تعديل» لإضافة أسئلة اختيار من متعدد."
                                    } else {
                                        "No quiz questions for this landmark yet. Enable Edit Mode to add multiple-choice questions."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        itemsIndexed(stopQuizQuestions, key = { _, q -> "detail_${q.id}" }) { qIndex, q ->
                            QuizQuestionCard(
                                question = q,
                                displayNumber = qIndex + 1,
                                selectedOptionIndex = quizSelectedAnswers[q.id],
                                language = language,
                                creatorEditMode = creatorEditMode,
                                testTagPrefix = "stop_quiz_q",
                                onSelectOption = { optIdx ->
                                    viewModel.recordQuizAnswer(q.id, optIdx)
                                },
                                onEdit = { editingQuizQuestion = q to false },
                                onDelete = { viewModel.deleteQuizQuestion(q.id) }
                            )
                        }
                    }

                    if (creatorEditMode) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(22.dp),
                                        highlighted = true,
                                        elevation = 8.dp
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (language == TourLanguage.AR) {
                                            "استوديو الوسائط — إضافة أو استبدال"
                                        } else {
                                            "Media Studio — Add or Replace"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MarwanNeon
                                    )

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        EdgelessGlassPill(
                                            onClick = {
                                                replacingTargetItem = null
                                                addOrReplacePictureLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            isActive = true,
                                            activeColor = CairoGold,
                                            glowColor = CairoGold,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier.testTag("add_picture_button")
                                        ) {
                                            Icon(Icons.Filled.Image, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "صورة" else "Picture",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldNight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        EdgelessGlassPill(
                                            onClick = {
                                                replacingTargetItem = null
                                                addOrReplaceAudioLauncher.launch(arrayOf("audio/*"))
                                            },
                                            isActive = true,
                                            activeColor = MarwanNeon,
                                            glowColor = MarwanNeon,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier.testTag("add_audio_button")
                                        ) {
                                            Icon(Icons.Filled.AudioFile, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "ملف صوتي" else "Audio",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldNight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        EdgelessGlassPill(
                                            onClick = {
                                                replacingTargetItem = null
                                                addOrReplaceVideoLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                                )
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier.testTag("add_video_button")
                                        ) {
                                            Icon(Icons.Filled.Videocam, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "فيديو" else "Video",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = LimestoneCream
                                            )
                                        }

                                        EdgelessGlassPill(
                                            onClick = {
                                                replacingTargetItem = null
                                                addOrReplaceLanguageLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier.testTag("import_language_file_button")
                                        ) {
                                            Icon(Icons.Filled.Description, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "ملف لغة" else "Language File",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = LimestoneCream
                                            )
                                        }

                                        EdgelessGlassPill(
                                            onClick = {
                                                editingMediaItem = StopMediaItem(
                                                    stopId = stopId,
                                                    mediaType = MediaType.LANGUAGE_FILE.name,
                                                    titleEn = "Bilingual Transcript",
                                                    titleAr = "نص ثنائي اللغة",
                                                    languageCode = "bilingual",
                                                    textContent = "AR: ${stop.narrationAr}\n\nEN: ${stop.narrationEn}",
                                                    orderIndex = mediaItems.size.toLong()
                                                ) to true
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                            modifier = Modifier.testTag("create_language_note_button")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, tint = MarwanNeon, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "كتابة نص لغة" else "Write Script",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = LimestoneCream
                                            )
                                        }

                                        EdgelessGlassPill(
                                            onClick = {
                                                editingMediaItem = StopMediaItem(
                                                    stopId = stopId,
                                                    mediaType = MediaType.IMAGE.name,
                                                    titleEn = "External Media URL",
                                                    titleAr = "رابط خارجي",
                                                    languageCode = "bilingual",
                                                    orderIndex = mediaItems.size.toLong()
                                                ) to true
                                            },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Icon(Icons.Filled.Link, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = if (language == TourLanguage.AR) "إضافة رابط" else "Add URL",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = LimestoneCream
                                            )
                                        }
                                    }

                                    VoiceRecorderCard(
                                        language = language,
                                        onRecordingStateChanged = { isRecordingVoice = it },
                                        onRecordingSaved = { uri, mime, defaultEn, defaultAr ->
                                            viewModel.saveMediaItem(
                                                stopId = stopId,
                                                item = StopMediaItem(
                                                    stopId = stopId,
                                                    mediaType = MediaType.AUDIO.name,
                                                    titleEn = "$defaultEn — ${stop.titleEn}",
                                                    titleAr = "$defaultAr — ${stop.titleAr}",
                                                    uri = uri,
                                                    mimeType = mime,
                                                    languageCode = language.code,
                                                    orderIndex = mediaItems.size.toLong()
                                                ),
                                                isNew = true
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    } else if (mediaItems.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(20.dp),
                                        highlighted = false,
                                        elevation = 4.dp
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Filled.PermMedia, contentDescription = null, tint = CairoGold)
                                    Text(
                                        text = if (language == TourLanguage.AR) {
                                            "فعّل وضع «تعديل» بالأعلى لإضافة صور أو صوت أو فيديو أو ملفات لغة خاصة بهذه المحطة."
                                        } else {
                                            "Tap 'Edit' in the top bar to attach custom pictures, audio files, videos, or language scripts to this stop."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (pictures.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (language == TourLanguage.AR) "الصور الإضافية (${pictures.size})" else "Gallery Pictures (${pictures.size})"
                            )
                        }
                        items(pictures, key = { it.id }) { pic ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .liquidGlassSurface(shape = RoundedCornerShape(20.dp), elevation = 6.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AsyncImage(
                                        model = pic.uri,
                                        contentDescription = pic.title(language),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pic.title(language), style = MaterialTheme.typography.titleMedium)
                                            if (pic.caption(language).isNotBlank()) {
                                                Text(
                                                    pic.caption(language),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        if (creatorEditMode) {
                                            IconButton(onClick = {
                                                replacingTargetItem = pic
                                                addOrReplacePictureLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }) {
                                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Replace picture", tint = CairoGold)
                                            }
                                            IconButton(onClick = { editingMediaItem = pic to false }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Edit picture metadata")
                                            }
                                            IconButton(onClick = {
                                                MediaFileHelper.deleteLocalFileIfOwned(pic.uri)
                                                viewModel.deleteMediaItem(pic.id)
                                            }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete picture", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (audioFiles.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (language == TourLanguage.AR) "الملفات الصوتية (${audioFiles.size})" else "Audio Files (${audioFiles.size})"
                            )
                        }
                        items(audioFiles, key = { it.id }) { audio ->
                            AudioFilePlayerCard(
                                item = audio,
                                language = language,
                                context = context,
                                showEditActions = creatorEditMode,
                                onPlaybackStateChanged = { isCustomAudioPlaying = it },
                                onEdit = { editingMediaItem = audio to false },
                                onReplaceFile = {
                                    replacingTargetItem = audio
                                    addOrReplaceAudioLauncher.launch(arrayOf("audio/*"))
                                },
                                onDelete = {
                                    MediaFileHelper.deleteLocalFileIfOwned(audio.uri)
                                    viewModel.deleteMediaItem(audio.id)
                                }
                            )
                        }
                    }

                    if (videos.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (language == TourLanguage.AR) "مقاطع الفيديو (${videos.size})" else "Videos (${videos.size})"
                            )
                        }
                        items(videos, key = { it.id }) { video ->
                            VideoPlayerCard(
                                item = video,
                                language = language,
                                showEditActions = creatorEditMode,
                                onPlaybackStateChanged = { isVideoPlaying = it },
                                onEdit = { editingMediaItem = video to false },
                                onReplaceFile = {
                                    replacingTargetItem = video
                                    addOrReplaceVideoLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                },
                                onDelete = {
                                    MediaFileHelper.deleteLocalFileIfOwned(video.uri)
                                    viewModel.deleteMediaItem(video.id)
                                }
                            )
                        }
                    }

                    if (languageFiles.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (language == TourLanguage.AR) "ملفات اللغة والنصوص (${languageFiles.size})" else "Language Input Files (${languageFiles.size})"
                            )
                        }
                        items(languageFiles, key = { it.id }) { langItem ->
                            LanguageFileCard(
                                item = langItem,
                                language = language,
                                showEditActions = creatorEditMode,
                                onEdit = { editingMediaItem = langItem to false },
                                onReplaceFile = {
                                    replacingTargetItem = langItem
                                    addOrReplaceLanguageLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                                },
                                onDelete = { viewModel.deleteMediaItem(langItem.id) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }

                VoiceAssistantFloatingMiniBar(
                    stops = allStops,
                    appLanguage = language,
                    controller = narrationController,
                    onSelectStopIndex = { idx -> selectedVoiceStopIndex = idx },
                    onOpenSheet = { showVoiceAssistantSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
                }
            }
        }
        }
    }

    if (showVoiceAssistantSheet && allStops.isNotEmpty()) {
        VoiceAssistantSheet(
            stops = allStops,
            currentStopIndex = selectedVoiceStopIndex,
            appLanguage = language,
            controller = narrationController,
            onSelectStopIndex = { idx -> selectedVoiceStopIndex = idx },
            onDismiss = { showVoiceAssistantSheet = false }
        )
    }

    if (showGeminiGuideSheet && allStops.isNotEmpty()) {
        GeminiGuideSheet(
            stops = allStops,
            focusedStop = stop,
            language = language,
            messages = aiChatMessages,
            uiState = aiChatUiState,
            onSendMessage = { prompt ->
                viewModel.sendAiChatMessage(
                    stops = allStops,
                    focusedStop = stop,
                    rawPrompt = prompt
                )
            },
            onRetryLast = {
                viewModel.retryLastAiChatMessage(
                    stops = allStops,
                    focusedStop = stop
                )
            },
            onClearChat = { viewModel.clearAiChat() },
            onDismiss = { showGeminiGuideSheet = false }
        )
    }

    editingMediaItem?.let { (item, isNew) ->
        MediaEditorDialog(
            initialItem = item,
            language = language,
            onDismiss = { editingMediaItem = null },
            onSave = { updated ->
                viewModel.saveMediaItem(stopId, updated, isNew = isNew) {
                    editingMediaItem = null
                }
            }
        )
    }

    editingQuizQuestion?.let { (question, isNew) ->
        QuizQuestionEditorDialog(
            initialQuestion = question,
            stops = allStops,
            language = language,
            onDismiss = { editingQuizQuestion = null },
            onSave = { updated ->
                viewModel.saveQuizQuestion(updated, isNew = isNew) {
                    editingQuizQuestion = null
                }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = CairoGold
    )
}
