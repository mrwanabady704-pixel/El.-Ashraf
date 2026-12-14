package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ai.AiChatUiState
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EdgelessGlassPill
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanMint
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.RoseError
import com.example.ui.theme.liquidGlassSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiGuideSheet(
    stops: List<TourStop>,
    focusedStop: TourStop?,
    language: TourLanguage,
    messages: List<AiChatMessage>,
    uiState: AiChatUiState,
    onSendMessage: (String) -> Unit,
    onRetryLast: () -> Unit,
    onClearChat: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    var inputText by remember { mutableStateOf("") }

    val isBusy = uiState is AiChatUiState.Loading || uiState is AiChatUiState.Streaming

    val quickPrompts = remember(focusedStop?.id, language) {
        if (language == TourLanguage.AR) {
            if (focusedStop != null) {
                listOf(
                    "احكِ لي قصة ${focusedStop.titleAr} باختصار",
                    "ما أبرز الزخارف والعناصر المعمارية هنا؟",
                    "ما علاقة هذا المعلم بتاريخ شارع الأشراف؟",
                    "ما أفضل زاوية للتصوير وتوقيت للزيارة؟"
                )
            } else {
                listOf(
                    "ما سر تسمية شارع الأشراف ببقيع مصر؟",
                    "رتب لي جولة سريعة في أهم ٣ قباب بالشارع",
                    "ما العصور الإسلامية الممثلة في هذا المسار؟"
                )
            }
        } else {
            if (focusedStop != null) {
                listOf(
                    "Tell me the story of ${focusedStop.titleEn}",
                    "What are the key architectural details here?",
                    "How does this monument fit into El Ashraf Street?",
                    "Best photography angle & visiting tips?"
                )
            } else {
                listOf(
                    "Why is El Ashraf Street called Cairo's Baqi?",
                    "Summarize the top 3 shrines along the street",
                    "Which Islamic dynasties built these monuments?"
                )
            }
        }
    }

    LaunchedEffect(messages.size, uiState) {
        val totalItems = messages.size + if (uiState is AiChatUiState.Loading || uiState is AiChatUiState.Streaming || uiState is AiChatUiState.Error) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF5051613),
        contentColor = LimestoneCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 690.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MarwanGuideAvatar(
                    modifier = Modifier.size(46.dp),
                    isSpeaking = isBusy
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MarwanNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (language == TourLanguage.AR) "اسأل مروان الذكي" else "Ask Marwan AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = CairoGold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (focusedStop != null) {
                            if (language == TourLanguage.AR) {
                                "المرشد التفاعلي • محطة ${focusedStop.orderIndex}: ${focusedStop.titleAr}"
                            } else {
                                "Interactive Guide • Stop #${focusedStop.orderIndex}: ${focusedStop.titleEn}"
                            }
                        } else {
                            if (language == TourLanguage.AR) {
                                "المرشد التفاعلي • كامل مسار شارع الأشراف"
                            } else {
                                "Interactive Guide • Full El Ashraf Street (${stops.size} stops)"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MarwanMint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (messages.isNotEmpty()) {
                    EdgelessGlassCircleButton(
                        onClick = onClearChat,
                        size = 48.dp,
                        modifier = Modifier.testTag("ai_clear_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = if (language == TourLanguage.AR) "مسح المحادثة" else "Clear conversation",
                            tint = CairoGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Quick Suggested Questions
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_quick_prompts_row")
            ) {
                items(quickPrompts) { suggestion ->
                    EdgelessGlassPill(
                        onClick = {
                            if (!isBusy) onSendMessage(suggestion)
                        },
                        isActive = false,
                        glowColor = MarwanNeon,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MarwanNeon,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelMedium,
                            color = LimestoneCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Messages Stream Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = true)
            ) {
                if (messages.isEmpty() && uiState is AiChatUiState.Idle) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .liquidGlassSurface(
                                shape = RoundedCornerShape(22.dp),
                                highlighted = true,
                                elevation = 8.dp
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (language == TourLanguage.AR) {
                                    "مرحباً! أنا مروان، رفيقك الذكي في شارع الأشراف."
                                } else {
                                    "Welcome! I'm Marwan, your AI heritage companion on El Ashraf Street."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = CairoGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (language == TourLanguage.AR) {
                                    "اسألني عن العمارة الفاطمية والمملوكية، النقوش، الشخصيات التاريخية المدفونة في الشارع، أو اختر أحد الأسئلة السريعة أعلاه."
                                } else {
                                    "Ask me about Fatimid & Mamluk architecture, historical inscriptions, biographies along the street, or tap a quick question above."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = LimestoneCream.copy(alpha = 0.90f)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_chat_message_list")
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            AiMessageBubble(
                                message = msg,
                                language = language
                            )
                        }

                        if (uiState is AiChatUiState.Loading) {
                            item(key = "ai_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .liquidGlassSurface(
                                            shape = RoundedCornerShape(18.dp),
                                            highlighted = true,
                                            elevation = 6.dp
                                        )
                                        .padding(14.dp)
                                        .testTag("ai_loading_indicator")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = MarwanNeon,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (language == TourLanguage.AR) {
                                                "مروان يجهّز الإجابة..."
                                            } else {
                                                "Marwan is thinking..."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MarwanNeon
                                        )
                                    }
                                }
                            }
                        }

                        if (uiState is AiChatUiState.Streaming) {
                            item(key = "ai_streaming") {
                                AiMessageBubble(
                                    message = AiChatMessage(
                                        id = "streaming",
                                        isUser = false,
                                        text = uiState.partialText
                                    ),
                                    language = language,
                                    isStreaming = true
                                )
                            }
                        }

                        if (uiState is AiChatUiState.Error) {
                            item(key = "ai_error") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color(0x99351418))
                                        .padding(14.dp)
                                        .testTag("ai_error_banner")
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ErrorOutline,
                                                contentDescription = null,
                                                tint = RoseError,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = uiState.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = LimestoneCream,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        EdgelessGlassPill(
                                            onClick = onRetryLast,
                                            isActive = true,
                                            activeColor = CairoGold,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("ai_retry_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = null,
                                                tint = EmeraldNight,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (language == TourLanguage.AR) "إعادة المحاولة" else "Retry",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = EmeraldNight,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Composer Input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (language == TourLanguage.AR) {
                                "اكتب سؤالك لمروان عن الشارع..."
                            } else {
                                "Ask Marwan about El Ashraf Street..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (!isBusy && inputText.isNotBlank()) {
                                val toSend = inputText
                                inputText = ""
                                onSendMessage(toSend)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MarwanNeon,
                        unfocusedBorderColor = CairoGold.copy(alpha = 0.45f),
                        focusedContainerColor = Color(0xAA08221D),
                        unfocusedContainerColor = Color(0x99061A16),
                        focusedTextColor = LimestoneCream,
                        unfocusedTextColor = LimestoneCream,
                        cursorColor = MarwanNeon
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                EdgelessGlassCircleButton(
                    onClick = {
                        if (!isBusy && inputText.isNotBlank()) {
                            val toSend = inputText
                            inputText = ""
                            onSendMessage(toSend)
                        }
                    },
                    size = 48.dp,
                    isActive = inputText.isNotBlank() && !isBusy,
                    activeColor = MarwanNeon,
                    modifier = Modifier.testTag("ai_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (language == TourLanguage.AR) "إرسال" else "Send message",
                        tint = if (inputText.isNotBlank() && !isBusy) EmeraldNight else CairoGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun AiMessageBubble(
    message: AiChatMessage,
    language: TourLanguage,
    isStreaming: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        val bubbleShape = RoundedCornerShape(
            topStart = 18.dp,
            topEnd = 18.dp,
            bottomStart = if (message.isUser) 18.dp else 4.dp,
            bottomEnd = if (message.isUser) 4.dp else 18.dp
        )
        Box(
            modifier = Modifier
                .widthIn(max = 310.dp)
                .then(
                    if (message.isUser) {
                        Modifier
                            .clip(bubbleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xD81B5B4D), Color(0xCC113B32))
                                ),
                                bubbleShape
                            )
                    } else {
                        Modifier.liquidGlassSurface(
                            shape = bubbleShape,
                            highlighted = true,
                            elevation = 6.dp
                        )
                    }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (!message.isUser) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MarwanNeon,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isStreaming) {
                                if (language == TourLanguage.AR) "مروان • يكتب..." else "Marwan • Streaming..."
                            } else {
                                if (language == TourLanguage.AR) "مروان الذكي" else "Marwan AI"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MarwanNeon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LimestoneCream
                )
            }
        }
    }
}
