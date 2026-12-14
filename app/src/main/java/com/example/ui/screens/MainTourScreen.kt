package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.media.MediaFileHelper
import com.example.data.model.MediaType
import com.example.data.model.StopMediaItem
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.data.model.UiState
import com.example.ui.components.GeminiGuideSheet
import com.example.ui.components.LiveStreetMapCanvas
import com.example.ui.components.MarwanGuideAvatar
import com.example.ui.components.PassportQuizSheet
import com.example.ui.components.SearchTimelineSheet
import com.example.ui.components.StopHeroImage
import com.example.ui.components.VoiceAssistantFloatingMiniBar
import com.example.ui.components.VoiceAssistantSheet
import com.example.ui.components.rememberTourNarrationController
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.HeritageDossierBody
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.TourViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTourScreen(
    viewModel: TourViewModel,
    onOpenStopDetail: (String) -> Unit,
    onAddNewStop: () -> Unit,
    onEditStop: (String) -> Unit,
    onOpenWebsitePreview: () -> Unit = {},
    onFlightTransitionStart: () -> Unit = {},
    onPreviewTransitionWhoosh: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val stopsState by viewModel.stopsState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val allMedia by viewModel.allMedia.collectAsStateWithLifecycle()
    val quizQuestions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val quizSelectedAnswers by viewModel.quizSelectedAnswers.collectAsStateWithLifecycle()
    val activeStopIndex by viewModel.activeStopIndex.collectAsStateWithLifecycle()
    val isFullMapOverview by viewModel.isFullMapOverview.collectAsStateWithLifecycle()
    val isCinemaMode by viewModel.isCinemaMode.collectAsStateWithLifecycle()
    val isMotionCruisePlaying by viewModel.isMotionCruisePlaying.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val aiChatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val aiChatUiState by viewModel.aiChatUiState.collectAsStateWithLifecycle()
    val aiQuizGenState by viewModel.aiQuizGenState.collectAsStateWithLifecycle()

    val language = preferences.preferredLanguage
    val autoNarrate = preferences.autoNarrate
    val backgroundMusicEnabled = preferences.backgroundMusicEnabled
    val transitionSfxEnabled = preferences.transitionSfxEnabled
    val creatorEditMode = preferences.creatorEditMode
    val narrationController = rememberTourNarrationController(context)
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    var showPassportQuizSheet by remember { mutableStateOf(false) }
    var passportSheetTab by remember { mutableIntStateOf(0) }
    var showSearchTimelineSheet by remember { mutableStateOf(false) }
    var showVoiceAssistantSheet by remember { mutableStateOf(false) }
    var showGeminiGuideSheet by remember { mutableStateOf(false) }

    LaunchedEffect(narrationController.isSpeaking) {
        viewModel.setNarrationSpeaking(narrationController.isSpeaking)
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.setNarrationSpeaking(false) }
    }

    BackHandler(enabled = isCinemaMode) {
        viewModel.toggleCinemaMode()
    }

    val importLangPackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (_, _, content) = MediaFileHelper.readLanguageFileContent(context, uri)
            if (content.isNotBlank()) {
                viewModel.importLanguagePackJson(content)
            }
        }
    }

    val exportLangPackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val payload = pendingExportJson
        pendingExportJson = null
        if (uri != null && payload != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
            }
        }
    }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val saved = runCatching {
                    withContext(Dispatchers.IO) {
                        context.assets.open("website/index.html").use { input ->
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                input.copyTo(out)
                            } ?: error("Cannot open output stream")
                        }
                    }
                }.isSuccess
                snackbarHostState.showSnackbar(
                    if (saved) {
                        if (language == TourLanguage.AR) "تم حفظ ملف index.html المستقل بنجاح" else "Saved standalone index.html"
                    } else {
                        if (language == TourLanguage.AR) "تعذر حفظ ملف HTML" else "Could not save HTML file"
                    }
                )
            }
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val layoutDirection = if (language == TourLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF08201B),
                            Color(0xFF051613),
                            Color(0xFF030E0C)
                        )
                    )
                )
        ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = if (isCinemaMode) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (!isCinemaMode) {
                    Column(modifier = Modifier.background(Color.Transparent)) {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color(0xD8051713),
                                titleContentColor = MaterialTheme.colorScheme.onBackground
                            ),
                            title = {
                                Column {
                                    Text(
                                        text = if (language == TourLanguage.AR) "خط سير شارع الأشراف" else "El Ashraf Street",
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (language == TourLanguage.AR) "مروان • جولة سينمائية حية" else "Marwan • Live Cinema Tour",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CairoGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            },
                            actions = {
                                // Bilingual Instant Switch (AR default <-> EN) - Edgeless Glass Pill
                                EdgelessGlassPill(
                                    onClick = { viewModel.toggleLanguage() },
                                    isActive = false,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .testTag("language_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Language,
                                        contentDescription = "Switch language",
                                        tint = CairoGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (language == TourLanguage.AR) "EN" else "عربي",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CairoGold
                                    )
                                }

                                // Creator Edit Mode Toggle in Top Bar - Edgeless Glass Pill
                                EdgelessGlassPill(
                                    onClick = { viewModel.toggleCreatorEditMode() },
                                    isActive = creatorEditMode,
                                    activeColor = MarwanNeon,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .testTag("creator_edit_mode_toggle")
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

                                // Voice Auto-Narrate toggle - Edgeless Glass Circle
                                EdgelessGlassCircleButton(
                                    onClick = {
                                        viewModel.toggleAutoNarrate()
                                        if (autoNarrate) narrationController.stop()
                                    },
                                    size = 38.dp,
                                    isActive = autoNarrate,
                                    activeColor = MarwanNeon,
                                    modifier = Modifier
                                        .padding(end = 2.dp)
                                        .testTag("auto_narrate_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = "Toggle voice auto-narration",
                                        tint = if (autoNarrate) EmeraldNight else CairoGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // In-app WebView Website Copy Preview - Edgeless Glass Circle
                                EdgelessGlassCircleButton(
                                    onClick = onOpenWebsitePreview,
                                    size = 38.dp,
                                    isActive = false,
                                    modifier = Modifier
                                        .padding(end = if (creatorEditMode) 2.dp else 4.dp)
                                        .testTag("website_preview_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = if (language == TourLanguage.AR) "معاينة نسخة الويب" else "Preview website copy",
                                        tint = CairoGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (creatorEditMode) {
                                    EdgelessGlassCircleButton(
                                        onClick = onAddNewStop,
                                        size = 38.dp,
                                        isActive = false,
                                        modifier = Modifier
                                            .padding(end = 4.dp)
                                            .testTag("add_stop_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Add new stop",
                                            tint = CairoGold,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        )

                        // Creator Studio Quick Toolbar - Frosted Liquid Glass (edgeless)
                        AnimatedVisibility(visible = creatorEditMode) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(18.dp),
                                        highlighted = true,
                                        elevation = 6.dp
                                    )
                            ) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    item {
                                        EdgelessGlassPill(
                                            onClick = onAddNewStop,
                                            isActive = true,
                                            activeColor = MarwanNeon,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_add_stop")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "إضافة محطة" else "Add Stop", color = EmeraldNight, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    item {
                                        EdgelessGlassPill(
                                            onClick = {
                                                passportSheetTab = 1
                                                showPassportQuizSheet = true
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_edit_quiz")
                                        ) {
                                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "تعديل الاختبار" else "Edit Quiz", color = CairoGold, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    item {
                                        EdgelessGlassPill(
                                            onClick = {
                                                importLangPackLauncher.launch(arrayOf("application/json", "text/*", "*/*"))
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_import_lang")
                                        ) {
                                            Icon(Icons.Filled.UploadFile, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "استيراد ملف لغة" else "Import Language JSON", color = CairoGold, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    item {
                                        EdgelessGlassPill(
                                            onClick = {
                                                viewModel.exportLanguagePackJson { json ->
                                                    pendingExportJson = json
                                                    exportLangPackLauncher.launch("el_ashraf_bilingual_tour.json")
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_export_lang")
                                        ) {
                                            Icon(Icons.Filled.Download, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "تصدير ملف لغة" else "Export JSON", color = CairoGold, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    item {
                                        EdgelessGlassPill(
                                            onClick = {
                                                exportHtmlLauncher.launch("el_ashraf_tour_index.html")
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_export_html")
                                        ) {
                                            Icon(Icons.Filled.Public, contentDescription = null, tint = MarwanNeon, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "حفظ index.html" else "Save index.html", color = MarwanNeon, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    item {
                                        EdgelessGlassPill(
                                            onClick = { viewModel.restoreDefaultStops() },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
                                            modifier = Modifier.testTag("studio_restore_defaults")
                                        ) {
                                            Icon(Icons.Filled.Restore, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            Text(if (language == TourLanguage.AR) "استعادة الـ ١٠ محطات" else "Restore 10 Stops", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            when (val state = stopsState) {
                UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = CairoGold)
                            Text(
                                text = if (language == TourLanguage.AR) "جاري تحميل خريطة شارع الأشراف..." else "Loading El Ashraf Street Map...",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                            EdgelessGlassPill(
                                onClick = { viewModel.restoreDefaultStops() },
                                isActive = true,
                                activeColor = CairoGold,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = if (language == TourLanguage.AR) "إعادة المحاولة" else "Retry",
                                    color = EmeraldNight,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    val stops = state.data
                    if (stops.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                MarwanGuideAvatar(modifier = Modifier.size(90.dp))
                                Text(
                                    text = if (language == TourLanguage.AR) {
                                        "لا توجد محطات في جولتك حالياً"
                                    } else {
                                        "No stops in your El Ashraf Street tour yet"
                                    },
                                    style = MaterialTheme.typography.headlineSmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    EdgelessGlassPill(
                                        onClick = onAddNewStop,
                                        isActive = true,
                                        activeColor = CairoGold,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null, tint = EmeraldNight)
                                        Text(
                                            text = if (language == TourLanguage.AR) "إضافة محطة" else "Add Stop",
                                            color = EmeraldNight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    EdgelessGlassPill(
                                        onClick = { viewModel.restoreDefaultStops() },
                                        isActive = false,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = if (language == TourLanguage.AR) "استعادة الـ ١٠ محطات" else "Restore 10 Stops",
                                            color = LimestoneCream,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val safeIndex = activeStopIndex.coerceIn(0, stops.lastIndex)
                        val pagerState = rememberPagerState(
                            initialPage = safeIndex,
                            pageCount = { stops.size }
                        )
                        val railState = rememberLazyListState()
                        val visitedSet = preferences.visitedStopIds
                        val mediaByStop = remember(allMedia) { allMedia.groupBy { it.stopId } }

                        val latestAutoNarrate by rememberUpdatedState(autoNarrate)
                        val latestLanguage by rememberUpdatedState(language)
                        val latestMediaByStop by rememberUpdatedState(mediaByStop)

                        // Sync vertical snap scroll -> Marwan flies on map & plays custom audio (or TTS fallback)
                        LaunchedEffect(pagerState, stops) {
                            snapshotFlow { pagerState.settledPage }
                                .distinctUntilChanged()
                                .collect { page ->
                                    if (page in stops.indices) {
                                        val stop = stops[page]
                                        viewModel.onStopIndexSelected(page, stops)
                                        railState.animateScrollToItem(page)
                                        if (latestAutoNarrate) {
                                            narrationController.playStopNarration(
                                                stop = stop,
                                                stopMedia = latestMediaByStop[stop.id].orEmpty(),
                                                language = latestLanguage
                                            )
                                        }
                                    }
                                }
                        }

                        // Sync Motion Cruise auto-advance -> Pager snap scroll
                        LaunchedEffect(activeStopIndex) {
                            if (activeStopIndex in stops.indices && pagerState.currentPage != activeStopIndex) {
                                pagerState.animateScrollToPage(activeStopIndex)
                            }
                        }

                        if (isCinemaMode) {
                            // FULL-SCREEN CINEMA MODE over the clean El Ashraf Street map
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    LiveStreetMapCanvas(
                                        stops = stops,
                                        activeStopIndex = safeIndex,
                                        visitedStopIds = visitedSet,
                                        language = language,
                                        isFullMapOverview = isFullMapOverview,
                                        isSpeaking = narrationController.isSpeaking,
                                        onToggleOverview = { viewModel.toggleFullMapOverview() },
                                        onStopMarkerClicked = { idx ->
                                            viewModel.stopMotionCruise()
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        },
                                        isCinemaMode = true,
                                        onFlightTransitionStart = onFlightTransitionStart,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Top translucent Cinema HUD controls
                                MapFloatingQuickHud(
                                    visitedCount = visitedSet.count { id -> stops.any { it.id == id } },
                                    totalStops = stops.size,
                                    language = language,
                                    isCinemaMode = true,
                                    autoNarrate = autoNarrate,
                                    backgroundMusicEnabled = backgroundMusicEnabled,
                                    transitionSfxEnabled = transitionSfxEnabled,
                                    onToggleCinemaMode = { viewModel.toggleCinemaMode() },
                                    onToggleLanguage = { viewModel.toggleLanguage() },
                                    onToggleAutoNarrate = {
                                        viewModel.toggleAutoNarrate()
                                        if (autoNarrate) narrationController.stop()
                                    },
                                    onToggleBackgroundMusic = { viewModel.toggleBackgroundMusic() },
                                    onToggleTransitionSfx = {
                                        val willEnable = !transitionSfxEnabled
                                        viewModel.toggleTransitionSfx()
                                        if (willEnable) onPreviewTransitionWhoosh()
                                    },
                                    onOpenSearch = { showSearchTimelineSheet = true },
                                    onOpenPassport = {
                                        passportSheetTab = 0
                                        showPassportQuizSheet = true
                                    },
                                    onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                    onOpenAiGuide = { showGeminiGuideSheet = true },
                                    onOpenWebsitePreview = onOpenWebsitePreview,
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .statusBarsPadding()
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )

                                // Bottom floating translucent Story Card Pager + Tour strip
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(bottom = 8.dp)
                                ) {
                                    VoiceAssistantFloatingMiniBar(
                                        stops = stops,
                                        appLanguage = language,
                                        controller = narrationController,
                                        onSelectStopIndex = { idx ->
                                            viewModel.stopMotionCruise()
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        },
                                        onOpenSheet = { showVoiceAssistantSheet = true },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )

                                    TourControlStrip(
                                        stops = stops,
                                        safeIndex = safeIndex,
                                        language = language,
                                        isMotionCruisePlaying = isMotionCruisePlaying,
                                        isVoiceAssistantSpeaking = narrationController.isSpeaking && narrationController.playingSourceLabel == "tts",
                                        railState = railState,
                                        onToggleCruise = {
                                            viewModel.toggleMotionCruise(stops.size) { nextIdx ->
                                                scope.launch { pagerState.animateScrollToPage(nextIdx) }
                                            }
                                        },
                                        onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                        onOpenAiGuide = { showGeminiGuideSheet = true },
                                        onJumpToIndex = { idx ->
                                            viewModel.stopMotionCruise()
                                            scope.launch { pagerState.animateScrollToPage(idx) }
                                        }
                                    )

                                    VerticalPager(
                                        state = pagerState,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        pageSpacing = 10.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(215.dp)
                                            .testTag("cinema_storyboard_pager")
                                    ) { page ->
                                        val stop = stops.getOrNull(page) ?: return@VerticalPager
                                        val stopMedia = mediaByStop[stop.id].orEmpty()
                                        CinemaOverlayStopCard(
                                            stop = stop,
                                            pageIndex = page,
                                            totalStops = stops.size,
                                            language = language,
                                            hasCustomAudio = stopMedia.any { it.resolvedType() == MediaType.AUDIO && it.uri.isNotBlank() },
                                            isSpeaking = narrationController.isSpeaking && page == safeIndex,
                                            onSpeakClick = {
                                                if (narrationController.isSpeaking) {
                                                    narrationController.stop()
                                                } else {
                                                    narrationController.playStopNarration(stop, stopMedia, language)
                                                }
                                            },
                                            onPrevStop = if (page > 0) {
                                                { scope.launch { pagerState.animateScrollToPage(page - 1) } }
                                            } else null,
                                            onNextStop = if (page < stops.lastIndex) {
                                                { scope.launch { pagerState.animateScrollToPage(page + 1) } }
                                            } else null,
                                            onOpenMedia = { onOpenStopDetail(stop.id) }
                                        )
                                    }
                                }
                            }
                        } else {
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                val isWideScreen = maxWidth >= 700.dp

                                if (isWideScreen) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1.05f)
                                                .fillMaxHeight()
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                LiveStreetMapCanvas(
                                                    stops = stops,
                                                    activeStopIndex = safeIndex,
                                                    visitedStopIds = visitedSet,
                                                    language = language,
                                                    isFullMapOverview = isFullMapOverview,
                                                    isSpeaking = narrationController.isSpeaking,
                                                    onToggleOverview = { viewModel.toggleFullMapOverview() },
                                                    onStopMarkerClicked = { idx ->
                                                        viewModel.stopMotionCruise()
                                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                                    },
                                                    onFlightTransitionStart = onFlightTransitionStart,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            MapFloatingQuickHud(
                                                visitedCount = visitedSet.count { id -> stops.any { it.id == id } },
                                                totalStops = stops.size,
                                                language = language,
                                                isCinemaMode = false,
                                                autoNarrate = autoNarrate,
                                                backgroundMusicEnabled = backgroundMusicEnabled,
                                                transitionSfxEnabled = transitionSfxEnabled,
                                                onToggleCinemaMode = { viewModel.toggleCinemaMode() },
                                                onToggleLanguage = { viewModel.toggleLanguage() },
                                                onToggleAutoNarrate = {
                                                    viewModel.toggleAutoNarrate()
                                                    if (autoNarrate) narrationController.stop()
                                                },
                                                onToggleBackgroundMusic = { viewModel.toggleBackgroundMusic() },
                                                onToggleTransitionSfx = {
                                                    val willEnable = !transitionSfxEnabled
                                                    viewModel.toggleTransitionSfx()
                                                    if (willEnable) onPreviewTransitionWhoosh()
                                                },
                                                onOpenSearch = { showSearchTimelineSheet = true },
                                                onOpenPassport = {
                                                    passportSheetTab = 0
                                                    showPassportQuizSheet = true
                                                },
                                                onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                                onOpenAiGuide = { showGeminiGuideSheet = true },
                                                onOpenWebsitePreview = onOpenWebsitePreview,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .padding(10.dp)
                                            )
                                        }

                                        Column(
                                            modifier = Modifier
                                                .weight(0.95f)
                                                .fillMaxHeight()
                                                .navigationBarsPadding()
                                        ) {
                                            VoiceAssistantFloatingMiniBar(
                                                stops = stops,
                                                appLanguage = language,
                                                controller = narrationController,
                                                onSelectStopIndex = { idx ->
                                                    viewModel.stopMotionCruise()
                                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                                },
                                                onOpenSheet = { showVoiceAssistantSheet = true },
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )

                                            TourControlStrip(
                                                stops = stops,
                                                safeIndex = safeIndex,
                                                language = language,
                                                isMotionCruisePlaying = isMotionCruisePlaying,
                                                isVoiceAssistantSpeaking = narrationController.isSpeaking && narrationController.playingSourceLabel == "tts",
                                                railState = railState,
                                                onToggleCruise = {
                                                    viewModel.toggleMotionCruise(stops.size) { nextIdx ->
                                                        scope.launch { pagerState.animateScrollToPage(nextIdx) }
                                                    }
                                                },
                                                onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                                onOpenAiGuide = { showGeminiGuideSheet = true },
                                                onJumpToIndex = { idx ->
                                                    viewModel.stopMotionCruise()
                                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                                }
                                            )
                                            VerticalPager(
                                                state = pagerState,
                                                contentPadding = PaddingValues(12.dp),
                                                pageSpacing = 12.dp,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("tour_storyboard_pager")
                                            ) { page ->
                                                val stop = stops.getOrNull(page) ?: return@VerticalPager
                                                val stopMedia = mediaByStop[stop.id].orEmpty()
                                                StoryStopCard(
                                                    stop = stop,
                                                    pageIndex = page,
                                                    totalStops = stops.size,
                                                    language = language,
                                                    creatorEditMode = creatorEditMode,
                                                    stopMedia = stopMedia,
                                                    isSpeaking = narrationController.isSpeaking && page == safeIndex,
                                                    onSpeakClick = {
                                                        if (narrationController.isSpeaking) {
                                                            narrationController.stop()
                                                        } else {
                                                            narrationController.playStopNarration(stop, stopMedia, language)
                                                        }
                                                    },
                                                    onPrevStop = if (page > 0) {
                                                        { scope.launch { pagerState.animateScrollToPage(page - 1) } }
                                                    } else null,
                                                    onNextStop = if (page < stops.lastIndex) {
                                                        { scope.launch { pagerState.animateScrollToPage(page + 1) } }
                                                    } else null,
                                                    onMoveUp = if (creatorEditMode && page > 0) {
                                                        { viewModel.moveStop(stop.id, moveUp = true) }
                                                    } else null,
                                                    onMoveDown = if (creatorEditMode && page < stops.lastIndex) {
                                                        { viewModel.moveStop(stop.id, moveUp = false) }
                                                    } else null,
                                                    onOpenMedia = { onOpenStopDetail(stop.id) },
                                                    onEditStop = { onEditStop(stop.id) }
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .navigationBarsPadding()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.46f)
                                        ) {
                                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                                LiveStreetMapCanvas(
                                                    stops = stops,
                                                    activeStopIndex = safeIndex,
                                                    visitedStopIds = visitedSet,
                                                    language = language,
                                                    isFullMapOverview = isFullMapOverview,
                                                    isSpeaking = narrationController.isSpeaking,
                                                    onToggleOverview = { viewModel.toggleFullMapOverview() },
                                                    onStopMarkerClicked = { idx ->
                                                        viewModel.stopMotionCruise()
                                                        scope.launch { pagerState.animateScrollToPage(idx) }
                                                    },
                                                    onFlightTransitionStart = onFlightTransitionStart,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            MapFloatingQuickHud(
                                                visitedCount = visitedSet.count { id -> stops.any { it.id == id } },
                                                totalStops = stops.size,
                                                language = language,
                                                isCinemaMode = false,
                                                autoNarrate = autoNarrate,
                                                backgroundMusicEnabled = backgroundMusicEnabled,
                                                transitionSfxEnabled = transitionSfxEnabled,
                                                onToggleCinemaMode = { viewModel.toggleCinemaMode() },
                                                onToggleLanguage = { viewModel.toggleLanguage() },
                                                onToggleAutoNarrate = {
                                                    viewModel.toggleAutoNarrate()
                                                    if (autoNarrate) narrationController.stop()
                                                },
                                                onToggleBackgroundMusic = { viewModel.toggleBackgroundMusic() },
                                                onToggleTransitionSfx = {
                                                    val willEnable = !transitionSfxEnabled
                                                    viewModel.toggleTransitionSfx()
                                                    if (willEnable) onPreviewTransitionWhoosh()
                                                },
                                                onOpenSearch = { showSearchTimelineSheet = true },
                                                onOpenPassport = {
                                                    passportSheetTab = 0
                                                    showPassportQuizSheet = true
                                                },
                                                onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                                onOpenAiGuide = { showGeminiGuideSheet = true },
                                                onOpenWebsitePreview = onOpenWebsitePreview,
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .padding(10.dp)
                                            )
                                        }

                                        VoiceAssistantFloatingMiniBar(
                                            stops = stops,
                                            appLanguage = language,
                                            controller = narrationController,
                                            onSelectStopIndex = { idx ->
                                                viewModel.stopMotionCruise()
                                                scope.launch { pagerState.animateScrollToPage(idx) }
                                            },
                                            onOpenSheet = { showVoiceAssistantSheet = true },
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )

                                        TourControlStrip(
                                            stops = stops,
                                            safeIndex = safeIndex,
                                            language = language,
                                            isMotionCruisePlaying = isMotionCruisePlaying,
                                            isVoiceAssistantSpeaking = narrationController.isSpeaking && narrationController.playingSourceLabel == "tts",
                                            railState = railState,
                                            onToggleCruise = {
                                                viewModel.toggleMotionCruise(stops.size) { nextIdx ->
                                                    scope.launch { pagerState.animateScrollToPage(nextIdx) }
                                                }
                                            },
                                            onOpenVoiceAssistant = { showVoiceAssistantSheet = true },
                                            onOpenAiGuide = { showGeminiGuideSheet = true },
                                            onJumpToIndex = { idx ->
                                                viewModel.stopMotionCruise()
                                                scope.launch { pagerState.animateScrollToPage(idx) }
                                            }
                                        )

                                        VerticalPager(
                                            state = pagerState,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            pageSpacing = 12.dp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(0.54f)
                                                .testTag("tour_storyboard_pager")
                                        ) { page ->
                                            val stop = stops.getOrNull(page) ?: return@VerticalPager
                                            val stopMedia = mediaByStop[stop.id].orEmpty()
                                            StoryStopCard(
                                                stop = stop,
                                                pageIndex = page,
                                                totalStops = stops.size,
                                                language = language,
                                                creatorEditMode = creatorEditMode,
                                                stopMedia = stopMedia,
                                                isSpeaking = narrationController.isSpeaking && page == safeIndex,
                                                onSpeakClick = {
                                                    if (narrationController.isSpeaking) {
                                                        narrationController.stop()
                                                    } else {
                                                        narrationController.playStopNarration(stop, stopMedia, language)
                                                    }
                                                },
                                                onPrevStop = if (page > 0) {
                                                    { scope.launch { pagerState.animateScrollToPage(page - 1) } }
                                                } else null,
                                                onNextStop = if (page < stops.lastIndex) {
                                                    { scope.launch { pagerState.animateScrollToPage(page + 1) } }
                                                } else null,
                                                onMoveUp = if (creatorEditMode && page > 0) {
                                                    { viewModel.moveStop(stop.id, moveUp = true) }
                                                } else null,
                                                onMoveDown = if (creatorEditMode && page < stops.lastIndex) {
                                                    { viewModel.moveStop(stop.id, moveUp = false) }
                                                } else null,
                                                onOpenMedia = { onOpenStopDetail(stop.id) },
                                                onEditStop = { onEditStop(stop.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (showPassportQuizSheet) {
                            PassportQuizSheet(
                                stops = stops,
                                visitedStopIds = visitedSet,
                                quizQuestions = quizQuestions,
                                selectedAnswers = quizSelectedAnswers,
                                language = language,
                                creatorEditMode = creatorEditMode,
                                initialTab = passportSheetTab,
                                onAnswerQuestion = { qId, optIdx ->
                                    viewModel.recordQuizAnswer(qId, optIdx)
                                },
                                onResetAnswers = { ids ->
                                    viewModel.resetQuizAnswers(ids)
                                },
                                onJumpToStop = { idx ->
                                    viewModel.stopMotionCruise()
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                },
                                onSaveQuestion = { q, isNew ->
                                    viewModel.saveQuizQuestion(q, isNew)
                                },
                                onDeleteQuestion = { qId ->
                                    viewModel.deleteQuizQuestion(qId)
                                },
                                aiQuizGenState = aiQuizGenState,
                                onGenerateAiQuestion = { stopForQuiz ->
                                    viewModel.generateAiBonusQuizQuestion(stopForQuiz)
                                },
                                onDismiss = { showPassportQuizSheet = false }
                            )
                        }

                        if (showSearchTimelineSheet) {
                            SearchTimelineSheet(
                                stops = stops,
                                activeStopIndex = safeIndex,
                                visitedStopIds = visitedSet,
                                language = language,
                                onJumpToStop = { idx ->
                                    viewModel.stopMotionCruise()
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                },
                                onDismiss = { showSearchTimelineSheet = false }
                            )
                        }

                        if (showVoiceAssistantSheet) {
                            VoiceAssistantSheet(
                                stops = stops,
                                currentStopIndex = safeIndex,
                                appLanguage = language,
                                controller = narrationController,
                                onSelectStopIndex = { idx ->
                                    viewModel.stopMotionCruise()
                                    scope.launch { pagerState.animateScrollToPage(idx) }
                                },
                                onDismiss = { showVoiceAssistantSheet = false }
                            )
                        }

                        if (showGeminiGuideSheet) {
                            val focusedStop = stops.getOrNull(safeIndex)
                            GeminiGuideSheet(
                                stops = stops,
                                focusedStop = focusedStop,
                                language = language,
                                messages = aiChatMessages,
                                uiState = aiChatUiState,
                                onSendMessage = { prompt ->
                                    viewModel.sendAiChatMessage(
                                        stops = stops,
                                        focusedStop = focusedStop,
                                        rawPrompt = prompt
                                    )
                                },
                                onRetryLast = {
                                    viewModel.retryLastAiChatMessage(
                                        stops = stops,
                                        focusedStop = focusedStop
                                    )
                                },
                                onClearChat = { viewModel.clearAiChat() },
                                onDismiss = { showGeminiGuideSheet = false }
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
private fun MapFloatingQuickHud(
    visitedCount: Int,
    totalStops: Int,
    language: TourLanguage,
    isCinemaMode: Boolean,
    autoNarrate: Boolean,
    backgroundMusicEnabled: Boolean,
    transitionSfxEnabled: Boolean,
    onToggleCinemaMode: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleAutoNarrate: () -> Unit,
    onToggleBackgroundMusic: () -> Unit,
    onToggleTransitionSfx: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPassport: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onOpenWebsitePreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAudioMenu by remember { mutableStateOf(false) }
    val isAnyAtmosphereActive = backgroundMusicEnabled || transitionSfxEnabled

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            // Search & Street Timeline Pill - Edgeless Liquid Glass
            EdgelessGlassPill(
                onClick = onOpenSearch,
                isActive = false,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("search_timeline_button")
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Search & Timeline", tint = CairoGold, modifier = Modifier.size(16.dp))
                Text(
                    text = if (language == TourLanguage.AR) "بحث" else "Map List",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }

            // Passport & Quiz Badge Pill - Edgeless Liquid Glass
            EdgelessGlassPill(
                onClick = onOpenPassport,
                isActive = false,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("passport_quiz_button")
            ) {
                Icon(Icons.Filled.WorkspacePremium, contentDescription = "Passport & Quiz", tint = MarwanNeon, modifier = Modifier.size(16.dp))
                Text(
                    text = "$visitedCount/$totalStops",
                    style = MaterialTheme.typography.labelMedium,
                    color = MarwanNeon,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (isCinemaMode) {
                EdgelessGlassCircleButton(
                    onClick = onToggleLanguage,
                    size = 36.dp,
                    isActive = false
                ) {
                    Text(
                        text = if (language == TourLanguage.AR) "EN" else "ع",
                        style = MaterialTheme.typography.labelMedium,
                        color = CairoGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                EdgelessGlassCircleButton(
                    onClick = onToggleAutoNarrate,
                    size = 36.dp,
                    isActive = autoNarrate,
                    activeColor = MarwanNeon
                ) {
                    Icon(
                        imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = "Toggle narration",
                        tint = if (autoNarrate) EmeraldNight else Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            // Soundtrack & Transition Whoosh Audio Controls Menu - Edgeless Glass Circle
            Box {
                EdgelessGlassCircleButton(
                    onClick = { showAudioMenu = true },
                    size = if (isCinemaMode) 36.dp else 40.dp,
                    isActive = false,
                    modifier = Modifier.testTag("audio_mix_menu_button")
                ) {
                    Icon(
                        imageVector = if (backgroundMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        contentDescription = if (language == TourLanguage.AR) "التحكم في الموسيقى والمؤثرات" else "Soundtrack & Effects Controls",
                        tint = if (backgroundMusicEnabled) MarwanNeon else CairoGold,
                        modifier = Modifier.size(if (isCinemaMode) 17.dp else 19.dp)
                    )
                }

                DropdownMenu(
                    expanded = showAudioMenu,
                    onDismissRequest = { showAudioMenu = false },
                    modifier = Modifier.background(Color(0xF0061B17))
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = if (backgroundMusicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                contentDescription = null,
                                tint = if (backgroundMusicEnabled) MarwanNeon else CairoGold,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "موسيقى الخلفية" else "Background Soundtrack",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "The City 5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CairoGold
                                )
                            }
                        },
                        trailingIcon = {
                            Switch(
                                checked = backgroundMusicEnabled,
                                onCheckedChange = null,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldNight,
                                    checkedTrackColor = MarwanNeon
                                )
                            )
                        },
                        onClick = onToggleBackgroundMusic,
                        modifier = Modifier.testTag("toggle_background_music")
                    )

                    HorizontalDivider(color = CairoGold.copy(alpha = 0.22f))

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Air,
                                contentDescription = null,
                                tint = if (transitionSfxEnabled) MarwanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "صوت انتقال مروان" else "Character Transition Sound",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) "تأثير طيران سريع (Whoosh)" else "Whoosh Flight Effect",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CairoGold
                                )
                            }
                        },
                        trailingIcon = {
                            Switch(
                                checked = transitionSfxEnabled,
                                onCheckedChange = null,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldNight,
                                    checkedTrackColor = MarwanNeon
                                )
                            )
                        },
                        onClick = onToggleTransitionSfx,
                        modifier = Modifier.testTag("toggle_whoosh_sfx")
                    )

                    HorizontalDivider(color = CairoGold.copy(alpha = 0.22f))

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = if (autoNarrate) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = null,
                                tint = if (autoNarrate) MarwanNeon else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "الشرح الصوتي التلقائي" else "Auto-Narrate Stops",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) "تهدئة الموسيقى تلقائياً عند الشرح" else "Auto-ducks music while speaking",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CairoGold
                                )
                            }
                        },
                        trailingIcon = {
                            Switch(
                                checked = autoNarrate,
                                onCheckedChange = null,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldNight,
                                    checkedTrackColor = MarwanNeon
                                )
                            )
                        },
                        onClick = onToggleAutoNarrate,
                        modifier = Modifier.testTag("menu_toggle_auto_narrate")
                    )

                    HorizontalDivider(color = CairoGold.copy(alpha = 0.22f))

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Headset,
                                contentDescription = null,
                                tint = CairoGold,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "المساعد الصوتي المدمج" else "Offline Voice Assistant",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) "قراءة الـ ١٠ معالم بالكامل (عربي / EN)" else "Read all 10 locations offline (AR / EN)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CairoGold
                                )
                            }
                        },
                        onClick = {
                            showAudioMenu = false
                            onOpenVoiceAssistant()
                        },
                        modifier = Modifier.testTag("menu_open_voice_assistant")
                    )

                    HorizontalDivider(color = CairoGold.copy(alpha = 0.22f))

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = MarwanNeon,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "اسأل مروان الذكي" else "Ask Marwan AI",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) "إجابات فورية عن شارع الأشراف" else "Gemini live Q&A on El Ashraf Street",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MarwanNeon
                                )
                            }
                        },
                        onClick = {
                            showAudioMenu = false
                            onOpenAiGuide()
                        },
                        modifier = Modifier.testTag("menu_open_ai_guide")
                    )

                    HorizontalDivider(color = CairoGold.copy(alpha = 0.22f))

                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Public,
                                contentDescription = null,
                                tint = MarwanNeon,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        text = {
                            Column {
                                Text(
                                    text = if (language == TourLanguage.AR) "نسخة الويب المطابقة" else "Website Copy Preview",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) "معاينة وتنزيل index.html المستقل" else "Standalone single-file index.html",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CairoGold
                                )
                            }
                        },
                        onClick = {
                            showAudioMenu = false
                            onOpenWebsitePreview()
                        },
                        modifier = Modifier.testTag("menu_open_website_preview")
                    )
                }
            }

            // Full-Screen Cinema Mode Toggle - Edgeless Glass Pill
            EdgelessGlassPill(
                onClick = onToggleCinemaMode,
                isActive = isCinemaMode,
                activeColor = MarwanNeon,
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                modifier = Modifier.testTag("cinema_mode_toggle")
            ) {
                Icon(
                    imageVector = if (isCinemaMode) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                    contentDescription = if (isCinemaMode) "Exit Cinema Mode" else "Full-Screen Cinema Mode",
                    tint = if (isCinemaMode) EmeraldNight else CairoGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isCinemaMode) {
                        if (language == TourLanguage.AR) "إنهاء" else "Exit"
                    } else {
                        if (language == TourLanguage.AR) "سينما" else "Cinema"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isCinemaMode) EmeraldNight else CairoGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CinemaOverlayStopCard(
    stop: TourStop,
    pageIndex: Int,
    totalStops: Int,
    language: TourLanguage,
    hasCustomAudio: Boolean,
    isSpeaking: Boolean,
    onSpeakClick: () -> Unit,
    onPrevStop: (() -> Unit)?,
    onNextStop: (() -> Unit)?,
    onOpenMedia: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlassSurface(
                shape = RoundedCornerShape(24.dp),
                highlighted = true,
                elevation = 14.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenMedia)
                ) {
                    StopHeroImage(
                        stop = stop,
                        language = language,
                        animateMotion = true,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(EmeraldNight.copy(alpha = 0.82f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${stop.orderIndex}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MarwanNeon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when {
                            pageIndex == 0 -> if (language == TourLanguage.AR) "نقطة البداية • ${stop.era(language)}" else "START POINT • ${stop.era(language)}"
                            pageIndex == totalStops - 1 -> if (language == TourLanguage.AR) "نقطة النهاية • ${stop.era(language)}" else "END POINT • ${stop.era(language)}"
                            else -> "${stop.orderIndex} / $totalStops • ${stop.era(language)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CairoGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stop.title(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stop.narration(language).ifBlank { stop.description(language) },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EdgelessGlassPill(
                    onClick = onSpeakClick,
                    isActive = isSpeaking,
                    activeColor = MarwanNeon,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                    modifier = Modifier.testTag("cinema_speak_button_${stop.orderIndex}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.RecordVoiceOver,
                        contentDescription = "Listen",
                        tint = if (isSpeaking) EmeraldNight else CairoGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isSpeaking) {
                            if (language == TourLanguage.AR) "إيقاف" else "Stop"
                        } else if (hasCustomAudio) {
                            if (language == TourLanguage.AR) "صوت مسجل" else "Custom Audio"
                        } else {
                            if (language == TourLanguage.AR) "استمع" else "Listen"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSpeaking) EmeraldNight else CairoGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                EdgelessGlassPill(
                    onClick = onOpenMedia,
                    isActive = true,
                    activeColor = CairoGold,
                    glowColor = CairoGold,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.PermMedia, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (language == TourLanguage.AR) "التفاصيل" else "Story & Media",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (onPrevStop != null) {
                    EdgelessGlassCircleButton(onClick = onPrevStop, size = 40.dp) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Previous stop", tint = CairoGold)
                    }
                }
                if (onNextStop != null) {
                    EdgelessGlassCircleButton(onClick = onNextStop, size = 40.dp, isActive = true, activeColor = MarwanNeon) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Next stop", tint = EmeraldNight)
                    }
                }
            }
        }
    }
}

@Composable
private fun TourControlStrip(
    stops: List<TourStop>,
    safeIndex: Int,
    language: TourLanguage,
    isMotionCruisePlaying: Boolean,
    isVoiceAssistantSpeaking: Boolean,
    railState: androidx.compose.foundation.lazy.LazyListState,
    onToggleCruise: () -> Unit,
    onOpenVoiceAssistant: () -> Unit,
    onOpenAiGuide: () -> Unit,
    onJumpToIndex: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EdgelessGlassPill(
            onClick = onToggleCruise,
            isActive = true,
            activeColor = if (isMotionCruisePlaying) MarwanNeon else CairoGold,
            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
            modifier = Modifier.testTag("motion_cruise_button")
        ) {
            Icon(
                imageVector = if (isMotionCruisePlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                contentDescription = null,
                tint = EmeraldNight,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = if (isMotionCruisePlaying) {
                    if (language == TourLanguage.AR) "إيقاف" else "Pause"
                } else {
                    if (language == TourLanguage.AR) "تشغيل" else "Play"
                },
                style = MaterialTheme.typography.labelLarge,
                color = EmeraldNight,
                fontWeight = FontWeight.Bold
            )
        }

        EdgelessGlassPill(
            onClick = onOpenVoiceAssistant,
            isActive = isVoiceAssistantSpeaking,
            activeColor = MarwanNeon,
            glowColor = if (isVoiceAssistantSpeaking) MarwanNeon else CairoGold,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
            modifier = Modifier.testTag("voice_assistant_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Headset,
                contentDescription = "Open offline voice assistant",
                tint = if (isVoiceAssistantSpeaking) EmeraldNight else CairoGold,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = if (language == TourLanguage.AR) "صوت" else "Voice",
                style = MaterialTheme.typography.labelLarge,
                color = if (isVoiceAssistantSpeaking) EmeraldNight else CairoGold,
                fontWeight = FontWeight.Bold
            )
        }

        EdgelessGlassPill(
            onClick = onOpenAiGuide,
            isActive = false,
            glowColor = MarwanNeon,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
            modifier = Modifier.testTag("ask_ai_strip_button")
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = if (language == TourLanguage.AR) "اسأل مروان الذكي" else "Ask Marwan AI",
                tint = MarwanNeon,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (language == TourLanguage.AR) "اسأل AI" else "Ask AI",
                style = MaterialTheme.typography.labelLarge,
                color = MarwanNeon,
                fontWeight = FontWeight.Bold
            )
        }

        LazyRow(
            state = railState,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(stops) { index, stop ->
                val selected = index == safeIndex
                EdgelessGlassCircleButton(
                    onClick = { onJumpToIndex(index) },
                    size = 38.dp,
                    isActive = selected,
                    activeColor = MarwanNeon,
                    modifier = Modifier.testTag("reel_chip_${index + 1}")
                ) {
                    Text(
                        text = "${stop.orderIndex}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) EmeraldNight else Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryStopCard(
    stop: TourStop,
    pageIndex: Int,
    totalStops: Int,
    language: TourLanguage,
    creatorEditMode: Boolean,
    stopMedia: List<StopMediaItem>,
    isSpeaking: Boolean,
    onSpeakClick: () -> Unit,
    onPrevStop: (() -> Unit)?,
    onNextStop: (() -> Unit)?,
    onMoveUp: (() -> Unit)?,
    onMoveDown: (() -> Unit)?,
    onOpenMedia: () -> Unit,
    onEditStop: () -> Unit
) {
    val imgCount = stopMedia.count { it.resolvedType() == MediaType.IMAGE }
    val audCount = stopMedia.count { it.resolvedType() == MediaType.AUDIO }
    val vidCount = stopMedia.count { it.resolvedType() == MediaType.VIDEO }
    val langCount = stopMedia.count { it.resolvedType() == MediaType.LANGUAGE_FILE }
    val hasCustomAudio = stopMedia.any { it.resolvedType() == MediaType.AUDIO && it.uri.isNotBlank() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                highlighted = creatorEditMode,
                elevation = 12.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenMedia)
            ) {
                StopHeroImage(
                    stop = stop,
                    language = language,
                    animateMotion = true,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, EmeraldNight.copy(alpha = 0.88f))
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .liquidGlassSurface(shape = RoundedCornerShape(50), highlighted = true, elevation = 4.dp)
                ) {
                    Text(
                        text = when {
                            pageIndex == 0 -> if (language == TourLanguage.AR) "١ • نقطة البداية" else "#1 • START POINT"
                            pageIndex == totalStops - 1 -> if (language == TourLanguage.AR) "${stop.orderIndex} • نقطة النهاية" else "#${stop.orderIndex} • END POINT"
                            else -> if (language == TourLanguage.AR) "محطة ${stop.orderIndex} / $totalStops" else "STOP ${stop.orderIndex} / $totalStops"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MarwanNeon,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (stopMedia.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .liquidGlassSurface(shape = RoundedCornerShape(50), highlighted = false, elevation = 4.dp)
                    ) {
                        Text(
                            text = if (language == TourLanguage.AR) {
                                "${stopMedia.size} وسائط"
                            } else {
                                "${stopMedia.size} Media"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CairoGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    if (stop.era(language).isNotBlank()) {
                        Text(
                            text = stop.era(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = CairoGold
                        )
                    }
                    Text(
                        text = stop.title(language),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Marwan's Live Tour Guide Speech Bubble - Frosted Liquid Glass
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        highlighted = true,
                        elevation = 4.dp
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MarwanGuideAvatar(
                        modifier = Modifier.size(44.dp),
                        isSpeaking = isSpeaking
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (language == TourLanguage.AR) "مروان يقول:" else "Marwan explains:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MarwanNeon
                            )
                            EdgelessGlassPill(
                                onClick = onSpeakClick,
                                isActive = isSpeaking,
                                activeColor = MarwanNeon,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                                modifier = Modifier.testTag("speak_narration_button_${stop.orderIndex}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RecordVoiceOver,
                                    contentDescription = "Listen to Marwan",
                                    tint = if (isSpeaking) EmeraldNight else CairoGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSpeaking) {
                                        if (language == TourLanguage.AR) "إيقاف" else "Stop"
                                    } else if (hasCustomAudio) {
                                        if (language == TourLanguage.AR) "استمع (مسجل)" else "Play Audio"
                                    } else {
                                        if (language == TourLanguage.AR) "استمع" else "Listen"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSpeaking) EmeraldNight else CairoGold
                                )
                            }
                        }
                        Text(
                            text = stop.narration(language).ifBlank { stop.description(language) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (stop.description(language).isNotBlank()) {
                HeritageDossierBody(
                    text = stop.description(language),
                    compactPreview = true
                )
            }

            if (stopMedia.isNotEmpty()) {
                val summaryParts = buildList {
                    if (imgCount > 0) add(if (language == TourLanguage.AR) "$imgCount صور" else "$imgCount photos")
                    if (audCount > 0) add(if (language == TourLanguage.AR) "$audCount صوت" else "$audCount audio")
                    if (vidCount > 0) add(if (language == TourLanguage.AR) "$vidCount فيديو" else "$vidCount video")
                    if (langCount > 0) add(if (language == TourLanguage.AR) "$langCount نصوص لغة" else "$langCount scripts")
                }
                Text(
                    text = summaryParts.joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = CairoGold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EdgelessGlassPill(
                    onClick = onOpenMedia,
                    isActive = true,
                    activeColor = CairoGold,
                    glowColor = CairoGold,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_media_button_${stop.orderIndex}")
                ) {
                    Icon(Icons.Filled.PermMedia, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (creatorEditMode) {
                            if (language == TourLanguage.AR) "الوسائط والاستوديو" else "Media Studio"
                        } else {
                            if (language == TourLanguage.AR) "الوسائط والتفاصيل" else "Story & Details"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNight,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (creatorEditMode) {
                    EdgelessGlassCircleButton(
                        onClick = onEditStop,
                        size = 48.dp,
                        isActive = false,
                        modifier = Modifier.testTag("edit_stop_button_${stop.orderIndex}")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit stop", tint = CairoGold, modifier = Modifier.size(19.dp))
                    }
                    if (onMoveUp != null) {
                        EdgelessGlassCircleButton(onClick = onMoveUp, size = 40.dp) {
                            Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move stop earlier", tint = CairoGold)
                        }
                    }
                    if (onMoveDown != null) {
                        EdgelessGlassCircleButton(onClick = onMoveDown, size = 40.dp) {
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move stop later", tint = CairoGold)
                        }
                    }
                }

                if (onPrevStop != null) {
                    EdgelessGlassCircleButton(
                        onClick = onPrevStop,
                        size = 48.dp,
                        modifier = Modifier.testTag("prev_stop_button")
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = "Previous stop", tint = CairoGold)
                    }
                }

                if (onNextStop != null) {
                    EdgelessGlassCircleButton(
                        onClick = onNextStop,
                        size = 48.dp,
                        isActive = true,
                        activeColor = MarwanNeon,
                        modifier = Modifier.testTag("next_stop_button")
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = "Next stop", tint = EmeraldNight)
                    }
                }
            }

            Text(
                text = if (language == TourLanguage.AR) {
                    "اسحب للأعلى أو الأسفل ليطير مروان بين محطات شارع الأشراف"
                } else {
                    "Scroll vertically to fly Marwan between El Ashraf Street stops"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
