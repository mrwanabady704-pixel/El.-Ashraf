package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.QuizQuestion
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.RoseError
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.AiQuizGenUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassportQuizSheet(
    stops: List<TourStop>,
    visitedStopIds: Set<String>,
    quizQuestions: List<QuizQuestion>,
    selectedAnswers: Map<String, Int>,
    language: TourLanguage,
    creatorEditMode: Boolean,
    initialTab: Int = 0,
    initialStopFilterId: String? = null,
    onAnswerQuestion: (String, Int) -> Unit,
    onResetAnswers: (Collection<String>?) -> Unit,
    onJumpToStop: (Int) -> Unit,
    onSaveQuestion: (QuizQuestion, Boolean) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    aiQuizGenState: AiQuizGenUiState = AiQuizGenUiState.Idle,
    onGenerateAiQuestion: (TourStop) -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var selectedStopFilterId by remember { mutableStateOf(initialStopFilterId) }
    var editingQuestion by remember { mutableStateOf<Pair<QuizQuestion, Boolean>?>(null) }

    val stopsById = remember(stops) { stops.associateBy { it.id } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF2061A16),
        contentColor = LimestoneCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 660.dp)
                .padding(horizontal = 16.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = CairoGold,
                divider = {},
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[selectedTab])
                            .clip(RoundedCornerShape(50)),
                        color = MarwanNeon
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("passport_tab"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (language == TourLanguage.AR) "جواز الشارع" else "Passport")
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("quiz_tab"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text(if (language == TourLanguage.AR) "اختبار التراث" else "Quiz")
                        }
                    }
                )
            }

            Spacer(Modifier.height(12.dp))

            if (selectedTab == 0) {
                val visitedCount = stops.count { it.id in visitedStopIds }
                val progress = if (stops.isNotEmpty()) visitedCount.toFloat() / stops.size else 0f
                val rankLabel = when {
                    stops.isNotEmpty() && visitedCount >= stops.size ->
                        if (language == TourLanguage.AR) "حارس شارع الأشراف" else "Master of El Ashraf Street"
                    visitedCount >= 7 ->
                        if (language == TourLanguage.AR) "مؤرخ القباب" else "Dome Historian"
                    visitedCount >= 3 ->
                        if (language == TourLanguage.AR) "رحالة الأشراف" else "Al-Ashraf Traveler"
                    else ->
                        if (language == TourLanguage.AR) "زائر جديد" else "Street Explorer"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(
                            shape = RoundedCornerShape(22.dp),
                            highlighted = true,
                            elevation = 10.dp
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MarwanGuideAvatar(modifier = Modifier.size(48.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rankLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CairoGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) {
                                        "جمعت $visitedCount من ${stops.size} أختام"
                                    } else {
                                        "Collected $visitedCount of ${stops.size} stamps"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = MarwanNeon,
                            trackColor = Color(0x55185348),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(stops, key = { _, s -> s.id }) { index, stop ->
                        val isStamped = stop.id in visitedStopIds
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(
                                    shape = RoundedCornerShape(18.dp),
                                    highlighted = isStamped,
                                    elevation = if (isStamped) 8.dp else 4.dp
                                )
                                .clickable {
                                    onJumpToStop(index)
                                    onDismiss()
                                }
                                .testTag("passport_stamp_${index + 1}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .shadow(
                                            elevation = if (isStamped) 6.dp else 2.dp,
                                            shape = CircleShape,
                                            ambientColor = if (isStamped) MarwanNeon else CairoGold,
                                            spotColor = if (isStamped) MarwanNeon else CairoGold
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            brush = if (isStamped) {
                                                Brush.radialGradient(listOf(MarwanNeon, CairoGold.copy(alpha = 0.85f)))
                                            } else {
                                                Brush.verticalGradient(listOf(Color(0xBB195348), Color(0xAA0C2E28)))
                                            },
                                            shape = CircleShape
                                        )
                                ) {
                                    if (isStamped) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Stamped",
                                            tint = EmeraldNight,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${stop.orderIndex}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CairoGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stop.title(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LimestoneCream,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stop.era(language).ifBlank { stop.subtitle(language) },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (isStamped) {
                                        if (language == TourLanguage.AR) "مختوم" else "Stamped"
                                    } else {
                                        if (language == TourLanguage.AR) "زيارة" else "Visit"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isStamped) MarwanNeon else CairoGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                val filteredQuestions = remember(quizQuestions, selectedStopFilterId) {
                    if (selectedStopFilterId == null) {
                        quizQuestions
                    } else {
                        quizQuestions.filter { it.stopId == selectedStopFilterId }
                    }
                }
                val answeredInScope = filteredQuestions.count { selectedAnswers.containsKey(it.id) }
                val correctInScope = filteredQuestions.count { q ->
                    selectedAnswers[q.id] == q.correctIndex
                }
                val activeStopTitle = selectedStopFilterId?.let { stopsById[it]?.title(language) }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_stop_filter_row")
                ) {
                    item {
                        val allSelected = selectedStopFilterId == null
                        EdgelessGlassPill(
                            onClick = { selectedStopFilterId = null },
                            isActive = allSelected,
                            activeColor = CairoGold,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("quiz_filter_all")
                        ) {
                            Text(
                                text = if (language == TourLanguage.AR) {
                                    "الكل (${quizQuestions.size})"
                                } else {
                                    "All (${quizQuestions.size})"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (allSelected) EmeraldNight else LimestoneCream,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    items(stops, key = { "filter_${it.id}" }) { stop ->
                        val isSelected = selectedStopFilterId == stop.id
                        val countForStop = quizQuestions.count { it.stopId == stop.id }
                        EdgelessGlassPill(
                            onClick = { selectedStopFilterId = stop.id },
                            isActive = isSelected,
                            activeColor = MarwanNeon,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("quiz_filter_${stop.orderIndex}")
                        ) {
                            Text(
                                text = "${stop.orderIndex}. ${stop.title(language)} ($countForStop)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) EmeraldNight else LimestoneCream,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                QuizSectionControlBar(
                    title = activeStopTitle ?: if (language == TourLanguage.AR) "اختبار كل المعالم" else "All Landmarks Quiz",
                    scoreText = if (language == TourLanguage.AR) {
                        "النتيجة: $correctInScope / ${filteredQuestions.size}"
                    } else {
                        "Score: $correctInScope / ${filteredQuestions.size}"
                    },
                    hasAnsweredAny = answeredInScope > 0,
                    creatorEditMode = creatorEditMode,
                    language = language,
                    addButtonTag = "add_quiz_question_button",
                    onReset = {
                        if (selectedStopFilterId == null) {
                            onResetAnswers(null)
                        } else {
                            onResetAnswers(filteredQuestions.map { it.id })
                        }
                    },
                    onAddQuestion = {
                        val defaultStopId = selectedStopFilterId ?: stops.firstOrNull()?.id.orEmpty()
                        editingQuestion = QuizQuestion(
                            stopId = defaultStopId,
                            orderIndex = (quizQuestions.size + 1).toLong(),
                            optionsEn = listOf("", "", ""),
                            optionsAr = listOf("", "", "")
                        ) to true
                    }
                )

                Spacer(Modifier.height(10.dp))

                val targetStopForAi = selectedStopFilterId?.let { stopsById[it] } ?: stops.firstOrNull()
                if (targetStopForAi != null) {
                    val isGeneratingAi = aiQuizGenState is AiQuizGenUiState.Loading
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EdgelessGlassPill(
                            onClick = {
                                if (!isGeneratingAi) onGenerateAiQuestion(targetStopForAi)
                            },
                            isActive = false,
                            glowColor = MarwanNeon,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("passport_generate_ai_quiz_button")
                        ) {
                            if (isGeneratingAi) {
                                CircularProgressIndicator(
                                    color = MarwanNeon,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) {
                                        "جارٍ توليد سؤال ذكي لـ ${targetStopForAi.titleAr}..."
                                    } else {
                                        "Generating AI question for ${targetStopForAi.titleEn}..."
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
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (language == TourLanguage.AR) {
                                        "توليد سؤال إضافي بالذكاء الاصطناعي (${targetStopForAi.titleAr})"
                                    } else {
                                        "Generate AI Bonus Question (${targetStopForAi.titleEn})"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LimestoneCream,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (aiQuizGenState is AiQuizGenUiState.Error) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0x99351418))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = RoseError, modifier = Modifier.size(18.dp))
                                Text(
                                    text = aiQuizGenState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LimestoneCream,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (filteredQuestions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(shape = RoundedCornerShape(18.dp), elevation = 4.dp)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (language == TourLanguage.AR) {
                                "لا توجد أسئلة لهذا المعلم بعد."
                            } else {
                                "No questions for this landmark yet."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(filteredQuestions, key = { _, q -> q.id }) { qIndex, q ->
                            val linkedStop = stopsById[q.stopId]
                            val badge = linkedStop?.let { "#${it.orderIndex} • ${it.title(language)}" }
                            QuizQuestionCard(
                                question = q,
                                displayNumber = qIndex + 1,
                                selectedOptionIndex = selectedAnswers[q.id],
                                language = language,
                                creatorEditMode = creatorEditMode,
                                stopBadgeLabel = badge,
                                testTagPrefix = "quiz_q",
                                onSelectOption = { optIdx -> onAnswerQuestion(q.id, optIdx) },
                                onEdit = { editingQuestion = q to false },
                                onDelete = { onDeleteQuestion(q.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    editingQuestion?.let { (question, isNew) ->
        QuizQuestionEditorDialog(
            initialQuestion = question,
            stops = stops,
            language = language,
            onDismiss = { editingQuestion = null },
            onSave = { updated ->
                onSaveQuestion(updated, isNew)
                editingQuestion = null
            }
        )
    }
}
