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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.LimestoneCream
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTimelineSheet(
    stops: List<TourStop>,
    activeStopIndex: Int,
    visitedStopIds: Set<String>,
    language: TourLanguage,
    onJumpToStop: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val indexedFiltered = remember(stops, query) {
        val trimmed = query.trim().lowercase()
        stops.mapIndexed { idx, stop -> idx to stop }
            .filter { (_, stop) ->
                trimmed.isEmpty() ||
                    stop.titleAr.lowercase().contains(trimmed) ||
                    stop.titleEn.lowercase().contains(trimmed) ||
                    stop.subtitleAr.lowercase().contains(trimmed) ||
                    stop.subtitleEn.lowercase().contains(trimmed) ||
                    stop.eraAr.lowercase().contains(trimmed) ||
                    stop.eraEn.lowercase().contains(trimmed) ||
                    stop.descriptionAr.lowercase().contains(trimmed) ||
                    stop.descriptionEn.lowercase().contains(trimmed) ||
                    stop.narrationAr.lowercase().contains(trimmed) ||
                    stop.narrationEn.lowercase().contains(trimmed)
            }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF2061A16),
        contentColor = LimestoneCream
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = if (language == TourLanguage.AR) {
                    "بحث وخط سير شارع الأشراف"
                } else {
                    "Search & Street Timeline"
                },
                style = MaterialTheme.typography.titleLarge,
                color = CairoGold,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = CairoGold)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = LimestoneCream)
                        }
                    }
                },
                placeholder = {
                    Text(
                        if (language == TourLanguage.AR) {
                            "ابحث بالعربية أو الإنجليزية..."
                        } else {
                            "Search Arabic or English monument..."
                        }
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xB8092620),
                    unfocusedContainerColor = Color(0x8C061915),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = LimestoneCream,
                    unfocusedTextColor = LimestoneCream
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bilingual_search_input")
            )

            Spacer(Modifier.height(12.dp))

            if (indexedFiltered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (language == TourLanguage.AR) {
                            "لا توجد محطة مطابقة للبحث"
                        } else {
                            "No stops match your search"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(indexedFiltered, key = { (_, stop) -> stop.id }) { (origIdx, stop) ->
                        val isActive = origIdx == activeStopIndex
                        val isVisited = stop.id in visitedStopIds
                        val isStart = origIdx == 0
                        val isEnd = origIdx == stops.lastIndex

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(36.dp)
                            ) {
                                val badgeBrush = when {
                                    isActive -> Brush.radialGradient(
                                        listOf(MarwanNeon, CairoGold.copy(alpha = 0.85f))
                                    )
                                    isVisited -> Brush.radialGradient(
                                        listOf(CairoGold, Color(0xFFB78222))
                                    )
                                    else -> Brush.verticalGradient(
                                        listOf(Color(0xAA195348), Color(0x990C2E28))
                                    )
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .shadow(
                                            elevation = if (isActive) 8.dp else 3.dp,
                                            shape = CircleShape,
                                            ambientColor = if (isActive) MarwanNeon else CairoGold,
                                            spotColor = if (isActive) MarwanNeon else CairoGold
                                        )
                                        .clip(CircleShape)
                                        .background(badgeBrush, CircleShape)
                                ) {
                                    Text(
                                        text = "${stop.orderIndex}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive || isVisited) EmeraldNight else LimestoneCream
                                    )
                                }
                                if (!isEnd && query.isBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(14.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(CairoGold.copy(alpha = 0.6f), MarwanNeon.copy(alpha = 0.25f))
                                                )
                                            )
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .liquidGlassSurface(
                                        shape = RoundedCornerShape(18.dp),
                                        highlighted = isActive,
                                        elevation = if (isActive) 10.dp else 5.dp
                                    )
                                    .clickable {
                                        onJumpToStop(origIdx)
                                        onDismiss()
                                    }
                                    .testTag("timeline_stop_${origIdx + 1}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (isStart || isEnd || stop.era(language).isNotBlank()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (isStart || isEnd) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Flag,
                                                        contentDescription = null,
                                                        tint = MarwanNeon,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = if (isStart) {
                                                            if (language == TourLanguage.AR) "نقطة البداية" else "START"
                                                        } else {
                                                            if (language == TourLanguage.AR) "نقطة النهاية" else "END"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MarwanNeon,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                if (stop.era(language).isNotBlank()) {
                                                    Text(
                                                        text = stop.era(language),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CairoGold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = stop.title(language),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = LimestoneCream,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (stop.subtitle(language).isNotBlank()) {
                                            Text(
                                                text = stop.subtitle(language),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Filled.FlightTakeoff,
                                            contentDescription = "Marwan is here",
                                            tint = MarwanNeon,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (isVisited) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "Visited",
                                            tint = CairoGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
