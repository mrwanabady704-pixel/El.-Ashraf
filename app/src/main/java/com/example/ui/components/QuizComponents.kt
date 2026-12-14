package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.edgelessGoldButtonColors
import com.example.ui.theme.liquidGlassSurface

@Composable
fun QuizSectionControlBar(
    title: String,
    scoreText: String,
    hasAnsweredAny: Boolean,
    creatorEditMode: Boolean,
    language: TourLanguage,
    addButtonTag: String = "add_quiz_question_button",
    onReset: () -> Unit,
    onAddQuestion: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = CairoGold,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = CairoGold,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = scoreText,
                style = MaterialTheme.typography.labelLarge,
                color = MarwanNeon,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (hasAnsweredAny) {
                EdgelessGlassPill(
                    onClick = onReset,
                    isActive = false,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = CairoGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (language == TourLanguage.AR) "إعادة" else "Reset",
                        style = MaterialTheme.typography.labelLarge,
                        color = LimestoneCream
                    )
                }
            }
            if (creatorEditMode) {
                EdgelessGlassPill(
                    onClick = onAddQuestion,
                    isActive = true,
                    activeColor = MarwanNeon,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier.testTag(addButtonTag)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = EmeraldNight, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (language == TourLanguage.AR) "سؤال" else "Add",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldNight,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuizQuestionCard(
    question: QuizQuestion,
    displayNumber: Int,
    selectedOptionIndex: Int?,
    language: TourLanguage,
    creatorEditMode: Boolean,
    stopBadgeLabel: String? = null,
    testTagPrefix: String = "quiz_q",
    onSelectOption: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val options = question.options(language)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(22.dp),
                highlighted = selectedOptionIndex != null,
                elevation = 8.dp
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!stopBadgeLabel.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x8814493F))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stopBadgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = CairoGold,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$displayNumber. ${question.question(language)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = LimestoneCream,
                    modifier = Modifier.weight(1f)
                )
                if (creatorEditMode) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit question", tint = CairoGold, modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete question", tint = RoseError, modifier = Modifier.size(18.dp))
                    }
                }
            }

            options.forEachIndexed { optIdx, optText ->
                val isChosen = selectedOptionIndex == optIdx
                val isCorrect = optIdx == question.correctIndex
                val optionBrush = when {
                    selectedOptionIndex == null -> Brush.verticalGradient(
                        listOf(Color(0x99175146), Color(0x880D322C))
                    )
                    isCorrect -> Brush.linearGradient(
                        listOf(MarwanNeon.copy(alpha = 0.36f), CairoGold.copy(alpha = 0.24f))
                    )
                    isChosen -> Brush.linearGradient(
                        listOf(RoseError.copy(alpha = 0.36f), RoseError.copy(alpha = 0.20f))
                    )
                    else -> Brush.verticalGradient(
                        listOf(Color(0x55123D35), Color(0x440A2722))
                    )
                }
                val glowColor = when {
                    selectedOptionIndex != null && isCorrect -> MarwanNeon.copy(alpha = 0.45f)
                    selectedOptionIndex != null && isChosen -> RoseError.copy(alpha = 0.40f)
                    else -> Color.Black.copy(alpha = 0.2f)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .shadow(
                            elevation = if (selectedOptionIndex != null && (isCorrect || isChosen)) 6.dp else 2.dp,
                            shape = RoundedCornerShape(14.dp),
                            ambientColor = glowColor,
                            spotColor = glowColor
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(optionBrush, RoundedCornerShape(14.dp))
                        .clickable(enabled = selectedOptionIndex == null) {
                            onSelectOption(optIdx)
                        }
                        .testTag("${testTagPrefix}${displayNumber}_opt_${optIdx + 1}"),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = optText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LimestoneCream,
                            modifier = Modifier.weight(1f)
                        )
                        if (selectedOptionIndex != null && isCorrect) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Correct option",
                                tint = MarwanNeon,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (selectedOptionIndex != null && isChosen) {
                            Icon(
                                imageVector = Icons.Filled.Cancel,
                                contentDescription = "Incorrect option",
                                tint = RoseError,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedOptionIndex != null && question.explanation(language).isNotBlank()) {
                val gotItRight = selectedOptionIndex == question.correctIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (gotItRight) Color(0x880B2E25) else Color(0x88241418),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (gotItRight) {
                                if (language == TourLanguage.AR) "إجابة صحيحة!" else "Correct!"
                            } else {
                                if (language == TourLanguage.AR) "معلومة تاريخية:" else "Good to know:"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (gotItRight) MarwanNeon else CairoGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = question.explanation(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = LimestoneCream.copy(alpha = 0.94f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizQuestionEditorDialog(
    initialQuestion: QuizQuestion,
    stops: List<TourStop>,
    language: TourLanguage,
    onDismiss: () -> Unit,
    onSave: (QuizQuestion) -> Unit
) {
    var selectedStopId by remember {
        mutableStateOf(
            initialQuestion.stopId.ifBlank { stops.firstOrNull()?.id.orEmpty() }
        )
    }
    var questionAr by remember { mutableStateOf(initialQuestion.questionAr) }
    var questionEn by remember { mutableStateOf(initialQuestion.questionEn) }
    var opt1Ar by remember { mutableStateOf(initialQuestion.optionsAr.getOrElse(0) { "" }) }
    var opt2Ar by remember { mutableStateOf(initialQuestion.optionsAr.getOrElse(1) { "" }) }
    var opt3Ar by remember { mutableStateOf(initialQuestion.optionsAr.getOrElse(2) { "" }) }
    var opt1En by remember { mutableStateOf(initialQuestion.optionsEn.getOrElse(0) { "" }) }
    var opt2En by remember { mutableStateOf(initialQuestion.optionsEn.getOrElse(1) { "" }) }
    var opt3En by remember { mutableStateOf(initialQuestion.optionsEn.getOrElse(2) { "" }) }
    var correctIdx by remember { mutableIntStateOf(initialQuestion.correctIndex.coerceIn(0, 2)) }
    var explanationAr by remember { mutableStateOf(initialQuestion.explanationAr) }
    var explanationEn by remember { mutableStateOf(initialQuestion.explanationEn) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (language == TourLanguage.AR) "تعديل سؤال الاختبار" else "Edit Quiz Question")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (stops.isNotEmpty()) {
                    Text(
                        text = if (language == TourLanguage.AR) "المعلم المرتبط بالسؤال" else "Linked Landmark",
                        style = MaterialTheme.typography.labelLarge,
                        color = CairoGold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(stops, key = { it.id }) { stop ->
                            val isSelected = stop.id == selectedStopId
                            EdgelessGlassPill(
                                onClick = { selectedStopId = stop.id },
                                isActive = isSelected,
                                activeColor = MarwanNeon,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${stop.orderIndex}. ${stop.title(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) EmeraldNight else LimestoneCream,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = questionAr,
                    onValueChange = { questionAr = it },
                    label = { Text(if (language == TourLanguage.AR) "السؤال بالعربية" else "Question (Arabic)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = questionEn,
                    onValueChange = { questionEn = it },
                    label = { Text(if (language == TourLanguage.AR) "السؤال بالإنجليزية" else "Question (English)") },
                    modifier = Modifier.fillMaxWidth()
                )

                listOf(0, 1, 2).forEach { idx ->
                    val arVal = when (idx) {
                        0 -> opt1Ar
                        1 -> opt2Ar
                        else -> opt3Ar
                    }
                    val enVal = when (idx) {
                        0 -> opt1En
                        1 -> opt2En
                        else -> opt3En
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx }
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = arVal,
                                onValueChange = { v ->
                                    when (idx) {
                                        0 -> opt1Ar = v
                                        1 -> opt2Ar = v
                                        else -> opt3Ar = v
                                    }
                                },
                                label = { Text("${idx + 1} AR") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = enVal,
                                onValueChange = { v ->
                                    when (idx) {
                                        0 -> opt1En = v
                                        1 -> opt2En = v
                                        else -> opt3En = v
                                    }
                                },
                                label = { Text("${idx + 1} EN") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = explanationAr,
                    onValueChange = { explanationAr = it },
                    label = { Text(if (language == TourLanguage.AR) "التوضيح بالعربية" else "Explanation (Arabic)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = explanationEn,
                    onValueChange = { explanationEn = it },
                    label = { Text(if (language == TourLanguage.AR) "التوضيح بالإنجليزية" else "Explanation (English)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        containerColor = Color(0xF2061A16),
        confirmButton = {
            Button(
                onClick = {
                    val optsAr = listOf(opt1Ar, opt2Ar, opt3Ar).map { it.trim() }.filter { it.isNotBlank() }
                    val optsEn = listOf(opt1En, opt2En, opt3En).map { it.trim() }.filter { it.isNotBlank() }
                    val maxOpt = maxOf(optsAr.size, optsEn.size).coerceAtLeast(1)
                    onSave(
                        initialQuestion.copy(
                            stopId = selectedStopId,
                            questionAr = questionAr.ifBlank { questionEn }.trim(),
                            questionEn = questionEn.ifBlank { questionAr }.trim(),
                            optionsAr = if (optsAr.isNotEmpty()) optsAr else optsEn,
                            optionsEn = if (optsEn.isNotEmpty()) optsEn else optsAr,
                            correctIndex = correctIdx.coerceIn(0, maxOpt - 1),
                            explanationAr = explanationAr.trim(),
                            explanationEn = explanationEn.trim()
                        )
                    )
                },
                colors = edgelessGoldButtonColors(),
                shape = RoundedCornerShape(50),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                enabled = (questionAr.isNotBlank() || questionEn.isNotBlank()) &&
                    ((opt1Ar.isNotBlank() || opt1En.isNotBlank()) && (opt2Ar.isNotBlank() || opt2En.isNotBlank()))
            ) {
                Text(if (language == TourLanguage.AR) "حفظ" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (language == TourLanguage.AR) "إلغاء" else "Cancel")
            }
        }
    )
}
