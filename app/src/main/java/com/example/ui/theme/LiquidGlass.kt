package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun liquidGlassCardBrush(highlighted: Boolean = false): Brush = Brush.linearGradient(
    colors = if (highlighted) {
        listOf(
            Color(0xE00A2923),
            Color(0xD4071E19),
            Color(0xDC051512)
        )
    } else {
        listOf(
            Color(0xD808221D),
            Color(0xCC061A16),
            Color(0xD6041310)
        )
    },
    start = Offset.Zero,
    end = Offset(700f, 1000f)
)

fun liquidGlassPillBrush(
    isSelected: Boolean = false,
    accentColor: Color = MarwanNeon
): Brush = if (isSelected) {
    Brush.linearGradient(
        colors = listOf(
            accentColor.copy(alpha = 0.90f),
            CairoGold.copy(alpha = 0.84f)
        )
    )
} else {
    Brush.verticalGradient(
        colors = listOf(
            Color(0xC90C2F28),
            Color(0xBF061A16)
        )
    )
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    highlighted: Boolean = false,
    elevation: Dp = 12.dp
): Modifier = this
    .shadow(
        elevation = elevation,
        shape = shape,
        ambientColor = if (highlighted) MarwanNeon.copy(alpha = 0.34f) else CairoGold.copy(alpha = 0.22f),
        spotColor = if (highlighted) MarwanNeon.copy(alpha = 0.42f) else CairoGold.copy(alpha = 0.28f)
    )
    .clip(shape)
    .background(liquidGlassCardBrush(highlighted), shape)
    .drawBehind {
        if (size.width <= 0f || size.height <= 0f) return@drawBehind
        // Soft liquid specular gleam along the upper dome of the smoked glass panel (no hard borders)
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    if (highlighted) GlassSpecularGold.copy(alpha = 0.28f) else GlassSpecularTop.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = (size.height * 0.40f).coerceAtLeast(1f)
            ),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
        )
        // Subtle smoked depth along lower edge
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0x38020A08)
                ),
                startY = (size.height * 0.62f).coerceAtLeast(0f),
                endY = size.height
            ),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
        )
    }

/**
 * Edgeless soft floating liquid glass pill with luminous outer glow, top specular shimmer, and zero perimeter borders.
 */
@Composable
fun EdgelessGlassPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    activeColor: Color = MarwanNeon,
    glowColor: Color = if (isActive) activeColor else CairoGold,
    contentPadding: PaddingValues = PaddingValues(horizontal = 13.dp, vertical = 9.dp),
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(50)
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (isActive) 12.dp else 7.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = if (isActive) 0.50f else 0.26f),
                spotColor = glowColor.copy(alpha = if (isActive) 0.58f else 0.32f)
            )
            .clip(shape)
            .background(liquidGlassPillBrush(isSelected = isActive, accentColor = activeColor), shape)
            .drawBehind {
                if (size.width <= 0f || size.height <= 0f) return@drawBehind
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isActive) 0.30f else 0.15f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = (size.height * 0.54f).coerceAtLeast(1f)
                    )
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
}

/**
 * Edgeless soft floating liquid glass circular orb with luminous glow and no hard stroke outline.
 */
@Composable
fun EdgelessGlassCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    isActive: Boolean = false,
    activeColor: Color = MarwanNeon,
    glowColor: Color = if (isActive) activeColor else CairoGold,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .shadow(
                elevation = if (isActive) 12.dp else 7.dp,
                shape = CircleShape,
                ambientColor = glowColor.copy(alpha = if (isActive) 0.52f else 0.26f),
                spotColor = glowColor.copy(alpha = if (isActive) 0.60f else 0.32f)
            )
            .clip(CircleShape)
            .background(liquidGlassPillBrush(isSelected = isActive, accentColor = activeColor), CircleShape)
            .drawBehind {
                if (this.size.width <= 0f || this.size.height <= 0f) return@drawBehind
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isActive) 0.30f else 0.15f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = (this.size.height * 0.58f).coerceAtLeast(1f)
                    )
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun edgelessGoldButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = CairoGold.copy(alpha = 0.88f),
    contentColor = EmeraldNight
)

@Composable
fun edgelessGlassButtonColors(isActive: Boolean = false): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = if (isActive) MarwanNeon.copy(alpha = 0.90f) else Color(0xC40C2F28),
    contentColor = if (isActive) EmeraldNight else LimestoneCream
)

/**
 * Renders rich multi-section monument historical descriptions and architectural dossiers inside
 * structured frosted liquid glass cards.
 */
@Composable
fun HeritageDossierBody(
    text: String,
    modifier: Modifier = Modifier,
    compactPreview: Boolean = false
) {
    val lines = remember(text) {
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }
    val visibleLines = if (compactPreview) lines.take(4) else lines

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        visibleLines.forEach { line ->
            val isMajorHeading = line.startsWith("أولاً:") ||
                line.startsWith("ثانياً:") ||
                line.startsWith("ثالثاً:") ||
                line.startsWith("البناء والتاريخ:") ||
                line.startsWith("I.") ||
                line.startsWith("II.") ||
                line.startsWith("III.") ||
                line.startsWith("Building & History:") ||
                line.startsWith("ملحوظة:") ||
                line.startsWith("Note:")

            val isSubHeading = line.matches(Regex("^(\\d+|\\d+\\.)\\s+.+")) ||
                line.startsWith("أهم العناصر") ||
                line.startsWith("أولًا:") ||
                line.startsWith("ثانيًا:") ||
                line.startsWith("Key Architectural Elements")

            when {
                isMajorHeading -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.titleSmall,
                        color = CairoGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                isSubHeading && !compactPreview -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.labelLarge,
                        color = MarwanMint,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                else -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (compactPreview) MaterialTheme.colorScheme.onSurfaceVariant else LimestoneCream.copy(alpha = 0.90f)
                    )
                }
            }
        }
    }
}
