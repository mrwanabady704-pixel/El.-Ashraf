package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TourLanguage
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.MarwanNeon
import com.example.ui.viewmodel.TourViewModel
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val WEBSITE_ENTRY_URL = "file:///android_asset/website/index.html"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebsitePreviewScreen(
    viewModel: TourViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val language = preferences.preferredLanguage
    val isAr = language == TourLanguage.AR

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingPermissionRequest by remember { mutableStateOf<PermissionRequest?>(null) }

    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        pendingFileCallback?.onReceiveValue(uris.toTypedArray())
        pendingFileCallback = null
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val payload = pendingExportJson
        pendingExportJson = null
        if (uri != null && payload != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (isAr) "تم حفظ ملف الجولة بنجاح" else "Saved website tour JSON"
                    )
                }
            }
        }
    }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.assets.open("website/index.html").use { input ->
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                input.copyTo(out)
                            } ?: error("Unable to open destination file")
                        }
                    }
                }
                snackbarHostState.showSnackbar(
                    if (result.isSuccess) {
                        if (isAr) "تم حفظ ملف index.html المستقل بنجاح" else "Saved standalone index.html"
                    } else {
                        if (isAr) "تعذر حفظ ملف HTML" else "Could not save HTML file"
                    }
                )
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val req = pendingPermissionRequest
        pendingPermissionRequest = null
        if (req != null) {
            if (granted) {
                req.grant(req.resources)
            } else {
                req.deny()
            }
        }
    }

    val offlineVoiceBridge = remember { AndroidOfflineVoiceBridge(context.applicationContext) }

    // Pause native Android soundtrack while the mirrored website is open so its own BGM/SFX plays cleanly
    DisposableEffect(Unit) {
        viewModel.setSoundtrackPausedForCapture(true)
        onDispose {
            viewModel.setSoundtrackPausedForCapture(false)
            offlineVoiceBridge.shutdown()
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    BackHandler {
        val currentWebView = webViewRef
        if (currentWebView != null && currentWebView.canGoBack()) {
            currentWebView.goBack()
        } else {
            onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF041310),
                        EmeraldNight,
                        Color(0xFF030E0C)
                    )
                )
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color(0xE6051713),
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("website_preview_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isAr) "العودة للتطبيق" else "Back to app",
                                    tint = CairoGold
                                )
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = null,
                                    tint = MarwanNeon,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isAr) "نسخة الويب المطابقة" else "El Ashraf Web Copy",
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isAr) "ملف واحد مستقل • index.html" else "Single standalone file • index.html",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CairoGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        },
                        actions = {
                            EdgelessGlassPill(
                                onClick = {
                                    exportHtmlLauncher.launch("el_ashraf_tour_index.html")
                                },
                                isActive = true,
                                activeColor = MarwanNeon,
                                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 7.dp),
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .testTag("website_preview_download_html")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = if (isAr) "تنزيل ملف index.html" else "Download index.html",
                                    tint = EmeraldNight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isAr) "حفظ HTML" else "Save HTML",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldNight
                                )
                            }

                            EdgelessGlassCircleButton(
                                onClick = {
                                if (rendererCrashed) {
                                    rendererCrashed = false
                                    webViewGeneration += 1
                                } else {
                                    webViewRef?.reload()
                                }
                            },
                            size = 40.dp,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("website_preview_reload")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = if (isAr) "إعادة تحميل الموقع" else "Reload website",
                                tint = CairoGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    )
                    if (loadProgress in 1..99 && !rendererCrashed) {
                        LinearProgressIndicator(
                            progress = { loadProgress / 100f },
                            color = MarwanNeon,
                            trackColor = Color(0x440D322B),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (rendererCrashed) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isAr) "تمت إعادة تهيئة عارض الويب" else "Web preview renderer paused",
                            style = MaterialTheme.typography.titleMedium,
                            color = CairoGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "اضغط لإعادة تحميل نسخة الويب فوراً أو احفظ ملف index.html" else "Tap to reload the web copy or save standalone index.html",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp)
                        )
                        EdgelessGlassPill(
                            onClick = {
                                rendererCrashed = false
                                webViewGeneration += 1
                            },
                            isActive = true,
                            activeColor = MarwanNeon
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isAr) "إعادة التحميل" else "Reload Web Preview",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldNight
                            )
                        }
                    }
                } else {
                    key(webViewGeneration) {
                        AndroidView(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("website_preview_webview"),
                            factory = { ctx ->
                                createConfiguredWebView(
                                    context = ctx,
                                    offlineVoiceBridge = offlineVoiceBridge,
                                    onProgressChanged = { progress -> loadProgress = progress },
                                    onShowFileChooser = { filePathCallback, acceptTypes ->
                                        pendingFileCallback?.onReceiveValue(null)
                                        pendingFileCallback = filePathCallback
                                        val mimeFilters = acceptTypes
                                            ?.filter { it.contains("/") }
                                            ?.takeIf { it.isNotEmpty() }
                                            ?.toTypedArray()
                                            ?: arrayOf("*/*")
                                        fileChooserLauncher.launch(mimeFilters)
                                    },
                                    onAudioCaptureRequested = { req ->
                                        val hasMic = ContextCompat.checkSelfPermission(
                                            ctx,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasMic) {
                                            req.grant(req.resources)
                                        } else {
                                            pendingPermissionRequest = req
                                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    onExportJson = { fileName, jsonPayload ->
                                        pendingExportJson = jsonPayload
                                        exportJsonLauncher.launch(fileName.ifBlank { "el_ashraf_bilingual_tour.json" })
                                    },
                                    onRequestHtmlDownload = {
                                        exportHtmlLauncher.launch("el_ashraf_tour_index.html")
                                    },
                                    onRendererGone = { failedView ->
                                        failedView?.let {
                                            (it.parent as? ViewGroup)?.removeView(it)
                                            it.destroy()
                                        }
                                        webViewRef = null
                                        rendererCrashed = true
                                    }
                                ).also { created ->
                                    offlineVoiceBridge.attachWebView(created)
                                    webViewRef = created
                                    created.loadUrl(WEBSITE_ENTRY_URL)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
private fun createConfiguredWebView(
    context: Context,
    offlineVoiceBridge: AndroidOfflineVoiceBridge,
    onProgressChanged: (Int) -> Unit,
    onShowFileChooser: (ValueCallback<Array<Uri>>, Array<String>?) -> Unit,
    onAudioCaptureRequested: (PermissionRequest) -> Unit,
    onExportJson: (String, String) -> Unit,
    onRequestHtmlDownload: () -> Unit,
    onRendererGone: (WebView?) -> Unit
): WebView {
    return WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(android.graphics.Color.parseColor("#041310"))
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = true
            allowFileAccessFromFileURLs = true
            allowUniversalAccessFromFileURLs = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = false
            displayZoomControls = false
            cacheMode = WebSettings.LOAD_DEFAULT
        }
        webViewClient = object : WebViewClient() {
            @TargetApi(Build.VERSION_CODES.O)
            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                onRendererGone(view)
                return true
            }
        }
        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                onProgressChanged(newProgress)
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                if (filePathCallback == null) return false
                onShowFileChooser(filePathCallback, fileChooserParams?.acceptTypes)
                return true
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                if (request == null) return
                val wantsAudio = request.resources.contains(PermissionRequest.RESOURCE_AUDIO_CAPTURE)
                if (wantsAudio) {
                    onAudioCaptureRequested(request)
                } else {
                    request.deny()
                }
            }
        }

        addJavascriptInterface(offlineVoiceBridge, "AndroidOfflineVoice")
        addJavascriptInterface(
            object {
                @JavascriptInterface
                fun exportJson(fileName: String, content: String) {
                    Handler(Looper.getMainLooper()).post {
                        onExportJson(fileName, content)
                    }
                }

                @JavascriptInterface
                fun requestHtmlDownload() {
                    Handler(Looper.getMainLooper()).post {
                        onRequestHtmlDownload()
                    }
                }
            },
            "AndroidFileExport"
        )
    }
}

private class AndroidOfflineVoiceBridge(context: Context) {
    private data class BridgeUtteranceMeta(
        val token: Long,
        val stopId: String,
        val stopIdx: Int,
        val sectionLabel: String,
        val isLastInQueue: Boolean
    )

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var webView: WebView? = null
    private var tts: TextToSpeech? = null
    private var isReady = false
    private val metaMap = mutableMapOf<String, BridgeUtteranceMeta>()

    init {
        val engine = TextToSpeech(appContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val meta = utteranceId?.let { metaMap[it] } ?: return
                notifyWeb(meta.token, "start", meta.stopId, meta.stopIdx, meta.sectionLabel)
            }

            override fun onDone(utteranceId: String?) {
                val meta = utteranceId?.let { metaMap.remove(it) } ?: return
                if (meta.isLastInQueue) {
                    notifyWeb(meta.token, "done", meta.stopId, meta.stopIdx, meta.sectionLabel)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                val meta = utteranceId?.let { metaMap.remove(it) } ?: return
                if (meta.isLastInQueue) {
                    notifyWeb(meta.token, "done", meta.stopId, meta.stopIdx, meta.sectionLabel)
                }
            }
        })
        tts = engine
    }

    fun attachWebView(view: WebView) {
        webView = view
    }

    @JavascriptInterface
    fun isLanguageReady(lang: String): Boolean {
        val engine = tts ?: return false
        if (!isReady) return false
        val code = if (lang.equals("ar", ignoreCase = true)) "ar" else "en"
        val locales = if (code == "ar") {
            listOf(Locale("ar", "EG"), Locale("ar", "SA"), Locale("ar"))
        } else {
            listOf(Locale.US, Locale.UK, Locale("en"))
        }
        return locales.any { loc ->
            runCatching { engine.isLanguageAvailable(loc) >= TextToSpeech.LANG_AVAILABLE }
                .getOrDefault(false)
        }
    }

    @JavascriptInterface
    fun speakQueue(jsonPayload: String) {
        mainHandler.post {
            val engine = tts ?: return@post
            if (!isReady) return@post
            runCatching {
                val root = JSONObject(jsonPayload)
                val token = root.optLong("token", 1L)
                val lang = root.optString("language", "ar")
                val rate = root.optDouble("rate", 1.0).toFloat().coerceIn(0.65f, 1.6f)
                val items = root.optJSONArray("items") ?: return@post
                if (items.length() == 0) return@post

                configureOfflineVoice(engine, lang, rate)
                metaMap.clear()
                engine.stop()

                for (i in 0 until items.length()) {
                    val obj = items.getJSONObject(i)
                    val stopId = obj.optString("stopId", "")
                    val stopIdx = obj.optInt("stopIdx", 0)
                    val sectionLabel = obj.optString("sectionLabel", "")
                    val text = obj.optString("text", "")
                    if (text.isBlank()) continue
                    val uttId = "web_utt_${token}_$i"
                    val isLast = (i == items.length() - 1)
                    metaMap[uttId] = BridgeUtteranceMeta(
                        token = token,
                        stopId = stopId,
                        stopIdx = stopIdx,
                        sectionLabel = sectionLabel,
                        isLastInQueue = isLast
                    )
                    val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    engine.speak(text, mode, null, uttId)
                }
            }
        }
    }

    @JavascriptInterface
    fun stop() {
        mainHandler.post {
            metaMap.clear()
            tts?.stop()
        }
    }

    fun shutdown() {
        mainHandler.post {
            metaMap.clear()
            tts?.stop()
            tts?.shutdown()
            tts = null
            webView = null
        }
    }

    private fun configureOfflineVoice(engine: TextToSpeech, lang: String, rate: Float) {
        val isAr = lang.equals("ar", ignoreCase = true)
        val targetCode = if (isAr) "ar" else "en"
        val candidateLocales = if (isAr) {
            listOf(Locale("ar", "EG"), Locale("ar", "SA"), Locale("ar"))
        } else {
            listOf(Locale.US, Locale.UK, Locale("en"))
        }
        val bestOffline: Voice? = runCatching {
            val voices = engine.voices.orEmpty().filter {
                it.locale.language.equals(targetCode, ignoreCase = true)
            }
            val pool = voices.filter { !it.isNetworkConnectionRequired }.ifEmpty { voices }
            candidateLocales.firstNotNullOfOrNull { pref ->
                pool.firstOrNull {
                    it.locale.language == pref.language && it.locale.country == pref.country
                }
            } ?: pool.maxByOrNull { it.quality }
        }.getOrNull()

        if (bestOffline != null) {
            engine.voice = bestOffline
            engine.language = bestOffline.locale
        } else {
            engine.language = if (isAr) Locale("ar") else Locale.US
        }
        engine.setSpeechRate(rate)
    }

    private fun notifyWeb(
        token: Long,
        eventType: String,
        stopId: String,
        stopIdx: Int,
        sectionLabel: String
    ) {
        mainHandler.post {
            val script = "window.__elAshrafBridgeUpdate && window.__elAshrafBridgeUpdate(" +
                "$token, ${JSONObject.quote(eventType)}, ${JSONObject.quote(stopId)}, $stopIdx, ${JSONObject.quote(sectionLabel)});"
            webView?.evaluateJavascript(script, null)
        }
    }
}
