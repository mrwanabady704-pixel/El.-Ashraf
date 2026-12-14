package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.media.MediaFileHelper
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.data.model.UiState
import com.example.ui.components.StopHeroImage
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.TourViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StopEditorScreen(
    stopId: String?,
    viewModel: TourViewModel,
    onBack: () -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    val stopsState by viewModel.stopsState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val stops = (stopsState as? UiState.Success)?.data.orEmpty()
    val existingStop = stopId?.let { id -> stops.firstOrNull { it.id == id } }
    val isNew = existingStop == null
    val language = preferences.preferredLanguage

    var orderIndex by remember(existingStop) {
        mutableLongStateOf(existingStop?.orderIndex ?: ((stops.maxOfOrNull { it.orderIndex } ?: 0L) + 1L))
    }
    var titleEn by remember(existingStop) { mutableStateOf(existingStop?.titleEn.orEmpty()) }
    var titleAr by remember(existingStop) { mutableStateOf(existingStop?.titleAr.orEmpty()) }
    var subtitleEn by remember(existingStop) { mutableStateOf(existingStop?.subtitleEn.orEmpty()) }
    var subtitleAr by remember(existingStop) { mutableStateOf(existingStop?.subtitleAr.orEmpty()) }
    var eraEn by remember(existingStop) { mutableStateOf(existingStop?.eraEn.orEmpty()) }
    var eraAr by remember(existingStop) { mutableStateOf(existingStop?.eraAr.orEmpty()) }
    var descriptionEn by remember(existingStop) { mutableStateOf(existingStop?.descriptionEn.orEmpty()) }
    var descriptionAr by remember(existingStop) { mutableStateOf(existingStop?.descriptionAr.orEmpty()) }
    var narrationEn by remember(existingStop) { mutableStateOf(existingStop?.narrationEn.orEmpty()) }
    var narrationAr by remember(existingStop) { mutableStateOf(existingStop?.narrationAr.orEmpty()) }
    var mapX by remember(existingStop) { mutableDoubleStateOf(existingStop?.mapX ?: 0.5) }
    var mapY by remember(existingStop) { mutableDoubleStateOf(existingStop?.mapY ?: 0.5) }
    var heroDrawableKey by remember(existingStop) { mutableStateOf(existingStop?.heroDrawableKey.orEmpty()) }
    var heroCustomUri by remember(existingStop) { mutableStateOf(existingStop?.heroCustomUri.orEmpty()) }
    var heroHidden by remember(existingStop) { mutableStateOf(existingStop?.heroHidden ?: false) }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val heroPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val (copiedUri, _) = MediaFileHelper.copyUriToInternalStorage(context, uri, "jpg")
            heroCustomUri = copiedUri
            heroHidden = false
        }
    }

    val previewStop = TourStop(
        id = existingStop?.id.orEmpty(),
        orderIndex = orderIndex,
        titleEn = titleEn,
        titleAr = titleAr,
        heroDrawableKey = heroDrawableKey,
        heroCustomUri = heroCustomUri,
        heroHidden = heroHidden
    )

    val layoutDirection = if (language == TourLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color(0xFF051613),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xD8051713)),
                    navigationIcon = {
                        EdgelessGlassCircleButton(
                            onClick = onBack,
                            size = 40.dp,
                            modifier = Modifier.padding(start = 6.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CairoGold)
                        }
                    },
                    title = {
                        Text(
                            text = if (isNew) {
                                if (language == TourLanguage.AR) "إضافة محطة جديدة" else "Add New Stop"
                            } else {
                                if (language == TourLanguage.AR) "تعديل المحطة" else "Edit Stop"
                            }
                        )
                    },
                    actions = {
                        if (!isNew) {
                            IconButton(
                                onClick = { showDeleteConfirm = true },
                                modifier = Modifier.testTag("delete_stop_button")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete stop", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF08201B), Color(0xFF051613), Color(0xFF030E0C))
                        )
                    )
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (validationError != null) {
                    Text(
                        text = validationError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Interactive Map Coordinate Picker (Always LTR to align coordinates!)
                Text(
                    text = if (language == TourLanguage.AR) {
                        "اضغط على الخريطة لتحديد موقع المحطة في شارع الأشراف:"
                    } else {
                        "Tap anywhere on El Ashraf Street map to place this stop:"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = CairoGold
                )

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val density = LocalDensity.current
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(20.dp),
                                highlighted = false,
                                elevation = 8.dp
                            )
                    ) {
                        val widthPx = with(density) { maxWidth.toPx() }
                        val heightPx = with(density) { maxHeight.toPx() }

                        Image(
                            painter = painterResource(id = R.drawable.map_el_ashraf_bg),
                            contentDescription = "Tap map to position stop",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(widthPx, heightPx) {
                                    detectTapGestures { offset ->
                                        mapX = (offset.x / widthPx).toDouble().coerceIn(0.05, 0.95)
                                        mapY = (offset.y / heightPx).toDouble().coerceIn(0.06, 0.94)
                                    }
                                }
                        )

                        val pinPx = with(density) { 36.dp.toPx() }
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (mapX.toFloat() * widthPx - pinPx / 2).roundToInt(),
                                        (mapY.toFloat() * heightPx - pinPx / 2).roundToInt()
                                    )
                                }
                                .size(36.dp)
                                .shadow(6.dp, CircleShape, ambientColor = MarwanNeon, spotColor = MarwanNeon)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(listOf(MarwanNeon, CairoGold.copy(alpha = 0.85f))),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                // Order Index Stepper
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(18.dp),
                            highlighted = false,
                            elevation = 6.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (language == TourLanguage.AR) "ترتيب المحطة في المسار:" else "Stop Order Index:",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(onClick = { if (orderIndex > 1L) orderIndex -= 1L }) {
                                Icon(Icons.Filled.Remove, contentDescription = "Decrease order")
                            }
                            Text(
                                text = "$orderIndex",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = CairoGold
                            )
                            IconButton(onClick = { if (orderIndex < 500L) orderIndex += 1L }) {
                                Icon(Icons.Filled.Add, contentDescription = "Increase order")
                            }
                        }
                    }
                }

                // Hero Picture Manager
                Text(
                    text = if (language == TourLanguage.AR) "الصورة الرئيسية للمحطة:" else "Stop Hero Picture:",
                    style = MaterialTheme.typography.titleMedium,
                    color = CairoGold
                )
                StopHeroImage(
                    stop = previewStop,
                    language = language,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EdgelessGlassPill(
                        onClick = {
                            heroPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        isActive = true,
                        activeColor = CairoGold,
                        glowColor = CairoGold,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                        Text(
                            text = if (language == TourLanguage.AR) "اختيار صورة" else "Pick Photo",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldNight,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (heroDrawableKey.isNotBlank()) {
                        EdgelessGlassPill(
                            onClick = {
                                heroCustomUri = ""
                                heroHidden = false
                            },
                            isActive = false,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = "Restore default art", tint = CairoGold, modifier = Modifier.size(16.dp))
                        }
                    }
                    EdgelessGlassPill(
                        onClick = { heroHidden = !heroHidden },
                        isActive = heroHidden,
                        activeColor = MarwanNeon,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = if (heroHidden) {
                                if (language == TourLanguage.AR) "إظهار" else "Show"
                            } else {
                                if (language == TourLanguage.AR) "إخفاء" else "Hide"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (heroHidden) EmeraldNight else LimestoneCream
                        )
                    }
                }
                OutlinedTextField(
                    value = heroCustomUri,
                    onValueChange = {
                        heroCustomUri = it.take(2000)
                        if (it.isNotBlank()) heroHidden = false
                    },
                    label = { Text(if (language == TourLanguage.AR) "أو رابط صورة مخصص (URL)" else "Or Custom Hero Image URL / URI") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Bilingual Text Fields
                OutlinedTextField(
                    value = titleEn,
                    onValueChange = { titleEn = it.take(120) },
                    label = { Text("Title (English)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_en")
                )
                OutlinedTextField(
                    value = titleAr,
                    onValueChange = { titleAr = it.take(120) },
                    label = { Text("اسم المعلم (بالعربية)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_ar")
                )
                OutlinedTextField(
                    value = subtitleEn,
                    onValueChange = { subtitleEn = it.take(200) },
                    label = { Text("Subtitle (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitleAr,
                    onValueChange = { subtitleAr = it.take(200) },
                    label = { Text("العنوان الفرعي (بالعربية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = eraEn,
                    onValueChange = { eraEn = it.take(100) },
                    label = { Text("Historical Era (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = eraAr,
                    onValueChange = { eraAr = it.take(100) },
                    label = { Text("العصر التاريخي (بالعربية)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = narrationEn,
                    onValueChange = { narrationEn = it.take(6000) },
                    label = { Text("Marwan's Tour Explanation (English)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = narrationAr,
                    onValueChange = { narrationAr = it.take(6000) },
                    label = { Text("شرح مروان السياحي (بالعربية)") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descriptionEn,
                    onValueChange = { descriptionEn = it.take(12000) },
                    label = { Text("Historical Description (English)") },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = descriptionAr,
                    onValueChange = { descriptionAr = it.take(12000) },
                    label = { Text("الوصف التاريخي (بالعربية)") },
                    minLines = 3,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )

                EdgelessGlassPill(
                    onClick = {
                        if (titleEn.isBlank() && titleAr.isBlank()) {
                            validationError = if (language == TourLanguage.AR) {
                                "يرجى إدخال اسم المحطة بالإنجليزية أو العربية"
                            } else {
                                "Please enter a stop title in English or Arabic."
                            }
                            return@EdgelessGlassPill
                        }
                        validationError = null
                        val updated = (existingStop ?: TourStop()).copy(
                            orderIndex = orderIndex,
                            titleEn = titleEn.ifBlank { titleAr },
                            titleAr = titleAr.ifBlank { titleEn },
                            subtitleEn = subtitleEn,
                            subtitleAr = subtitleAr,
                            eraEn = eraEn,
                            eraAr = eraAr,
                            descriptionEn = descriptionEn,
                            descriptionAr = descriptionAr,
                            narrationEn = narrationEn,
                            narrationAr = narrationAr,
                            mapX = mapX,
                            mapY = mapY,
                            heroDrawableKey = heroDrawableKey,
                            heroCustomUri = heroCustomUri,
                            heroHidden = heroHidden
                        )
                        viewModel.saveStop(updated, isNew = isNew) {
                            onBack()
                        }
                    },
                    isActive = true,
                    activeColor = MarwanNeon,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("save_stop_button")
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = EmeraldNight)
                    Text(
                        text = if (language == TourLanguage.AR) "حفظ المحطة" else "Save Stop",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldNight,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showDeleteConfirm && existingStop != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(if (language == TourLanguage.AR) "حذف المحطة؟" else "Delete Stop?") },
            text = {
                Text(
                    if (language == TourLanguage.AR) {
                        "سيتم حذف ${existingStop.titleAr} وجميع الوسائط المرتبطة بها."
                    } else {
                        "Delete ${existingStop.titleEn} and all its attached media?"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.deleteStop(existingStop.id) {
                            onDeleted()
                        }
                    }
                ) {
                    Text(
                        if (language == TourLanguage.AR) "حذف" else "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (language == TourLanguage.AR) "إلغاء" else "Cancel")
                }
            }
        )
    }
}
