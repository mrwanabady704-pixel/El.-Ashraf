package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

private data class GhostTrailStage(
    val lagWeight: Float,
    val alphaWeight: Float,
    val blurDp: Float,
    val wash: Color
)

@Composable
fun MarwanGuideAvatar(
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        drawCircle(
            color = if (isSpeaking) Color(0x5539FF6E) else Color(0x3339FF6E),
            radius = w * 0.48f,
            center = Offset(cx, h * 0.50f)
        )

        val torsoPath = Path().apply {
            moveTo(w * 0.22f, h * 0.96f)
            quadraticTo(w * 0.24f, h * 0.66f, cx, h * 0.66f)
            quadraticTo(w * 0.76f, h * 0.66f, w * 0.78f, h * 0.96f)
            close()
        }
        drawPath(torsoPath, color = Color(0xFF1A2844))

        val vNeck = Path().apply {
            moveTo(w * 0.39f, h * 0.68f)
            lineTo(cx, h * 0.79f)
            lineTo(w * 0.61f, h * 0.68f)
        }
        drawPath(
            path = vNeck,
            color = Color(0xFFE9EFF7),
            style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
        )

        drawLine(
            color = Color(0xFF3E8DF5),
            start = Offset(w * 0.42f, h * 0.68f),
            end = Offset(cx, h * 0.85f),
            strokeWidth = w * 0.024f
        )
        drawLine(
            color = Color(0xFF3E8DF5),
            start = Offset(w * 0.58f, h * 0.68f),
            end = Offset(cx, h * 0.85f),
            strokeWidth = w * 0.024f
        )
        drawRoundRect(
            color = Color(0xFFFDFBF6),
            topLeft = Offset(cx - w * 0.085f, h * 0.83f),
            size = Size(w * 0.17f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.025f)
        )
        drawRoundRect(
            color = Color(0xFF1A2844),
            topLeft = Offset(cx - w * 0.055f, h * 0.86f),
            size = Size(w * 0.11f, h * 0.035f),
            cornerRadius = CornerRadius(w * 0.01f)
        )

        drawRect(
            color = Color(0xFF161A1D),
            topLeft = Offset(cx - w * 0.065f, h * 0.56f),
            size = Size(w * 0.13f, h * 0.14f)
        )

        drawOval(
            color = Color(0xFF1B2024),
            topLeft = Offset(w * 0.25f, h * 0.21f),
            size = Size(w * 0.50f, h * 0.42f)
        )
        drawOval(
            color = Color(0xFF47535C),
            topLeft = Offset(w * 0.25f, h * 0.21f),
            size = Size(w * 0.50f, h * 0.42f),
            style = Stroke(width = w * 0.02f)
        )

        val beanieDome = Path().apply {
            moveTo(w * 0.23f, h * 0.31f)
            quadraticTo(w * 0.26f, h * 0.08f, cx, h * 0.08f)
            quadraticTo(w * 0.74f, h * 0.08f, w * 0.77f, h * 0.31f)
            close()
        }
        drawPath(beanieDome, color = Color(0xFF6B737A))

        drawRoundRect(
            color = Color(0xFF88929A),
            topLeft = Offset(w * 0.21f, h * 0.25f),
            size = Size(w * 0.58f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawRoundRect(
            color = Color(0xFF3E454C),
            topLeft = Offset(w * 0.21f, h * 0.25f),
            size = Size(w * 0.58f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.05f),
            style = Stroke(width = w * 0.018f)
        )

        drawOval(
            color = Color(0xFF39FF6E),
            topLeft = Offset(w * 0.32f, h * 0.39f),
            size = Size(w * 0.145f, h * 0.095f)
        )
        drawOval(
            color = Color(0xFF39FF6E),
            topLeft = Offset(w * 0.535f, h * 0.39f),
            size = Size(w * 0.145f, h * 0.095f)
        )
        drawCircle(
            color = Color(0xFFCEFFDA),
            radius = w * 0.02f,
            center = Offset(w * 0.37f, h * 0.425f)
        )
        drawCircle(
            color = Color(0xFFCEFFDA),
            radius = w * 0.02f,
            center = Offset(w * 0.585f, h * 0.425f)
        )

        if (isSpeaking) {
            drawCircle(
                color = Color(0xFF39FF6E),
                radius = w * 0.045f,
                center = Offset(w * 0.85f, h * 0.24f)
            )
        }
    }
}

/**
 * Full-body animated Flying Marwan sprite matching his iconic silhouette:
 * grey beanie, black mask with glowing green eyes, navy V-neck sweater,
 * white gloved arms, blue jeans, and magenta sneakers, banking across the street map
 * with a smooth 4-stage directional afterimage trail and speed streaks.
 */
@Composable
fun FlyingMarwanSprite(
    isFlying: Boolean,
    isSpeaking: Boolean,
    facingLeft: Boolean,
    bankDegrees: Float,
    modifier: Modifier = Modifier,
    flightVelocityX: Float = 0f,
    flightVelocityY: Float = 0f,
    flightSpeed: Float = 0f
) {
    val hoverTransition = rememberInfiniteTransition(label = "marwanHover")
    val hoverBob by hoverTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hoverBob"
    )
    val glowPulse by hoverTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    val effectiveBlurIntensity = if (isFlying) flightSpeed.coerceIn(0f, 1f) else 0f

    Box(modifier = modifier) {
        // 4-step smooth directional trailing ghost afterimages opposite flight velocity vector
        if (isFlying && effectiveBlurIntensity > 0.05f) {
            val ghostSteps = listOf(
                GhostTrailStage(1.00f, 0.18f, 7.5f, Color(0xFF39FF6E)),
                GhostTrailStage(0.72f, 0.28f, 5.2f, Color(0xFF56FF88)),
                GhostTrailStage(0.45f, 0.40f, 3.2f, Color(0xFFE5A93B)),
                GhostTrailStage(0.20f, 0.56f, 1.5f, Color(0xFFF6C667))
            )
            ghostSteps.forEach { stage ->
                val ghostModifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val maxTrailPx = size.width * 0.56f * effectiveBlurIntensity * stage.lagWeight
                        translationX = -flightVelocityX * maxTrailPx
                        translationY = -flightVelocityY * maxTrailPx
                        alpha = stage.alphaWeight * effectiveBlurIntensity
                        scaleX = 1f + 0.07f * effectiveBlurIntensity * stage.lagWeight
                        scaleY = 1f - 0.03f * effectiveBlurIntensity * stage.lagWeight
                    }
                    .let { base ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            base.blur(
                                radius = (stage.blurDp * effectiveBlurIntensity).dp,
                                edgeTreatment = BlurredEdgeTreatment.Unbounded
                            )
                        } else {
                            base
                        }
                    }

                Canvas(modifier = ghostModifier) {
                    drawMarwanFlyingSilhouette(
                        facingLeft = facingLeft,
                        bankDegrees = bankDegrees,
                        bobOffset = 0f,
                        auraAlpha = 0.36f * effectiveBlurIntensity,
                        streakIntensity = effectiveBlurIntensity * 0.85f,
                        tintWash = stage.wash
                    )
                }
            }
        }

        // Foreground Marwan sprite with subtle aerodynamic speed blur mid-arc, crisp on landing
        val mainSpriteModifier = Modifier
            .fillMaxSize()
            .let { base ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isFlying && effectiveBlurIntensity > 0.25f) {
                    base.blur(
                        radius = (1.2f * effectiveBlurIntensity).dp,
                        edgeTreatment = BlurredEdgeTreatment.Unbounded
                    )
                } else {
                    base
                }
            }

        Canvas(modifier = mainSpriteModifier) {
            val bobOffset = if (isFlying) 0f else hoverBob
            drawMarwanFlyingSilhouette(
                facingLeft = facingLeft,
                bankDegrees = bankDegrees,
                bobOffset = bobOffset,
                auraAlpha = if (isFlying || isSpeaking) 0.56f else glowPulse,
                streakIntensity = effectiveBlurIntensity,
                tintWash = null
            )
        }
    }
}

private fun DrawScope.drawMarwanFlyingSilhouette(
    facingLeft: Boolean,
    bankDegrees: Float,
    bobOffset: Float,
    auraAlpha: Float,
    streakIntensity: Float,
    tintWash: Color?
) {
    val w = size.width
    val h = size.height

    withTransform({
        translate(top = bobOffset)
        scale(scaleX = if (facingLeft) -1f else 1f, scaleY = 1f, pivot = Offset(w * 0.5f, h * 0.5f))
        rotate(degrees = bankDegrees.coerceIn(-28f, 28f), pivot = Offset(w * 0.5f, h * 0.5f))
    }) {
        // Neon-green aerial aura behind Marwan
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (tintWash ?: Color(0xFF39FF6E)).copy(alpha = auraAlpha),
                    Color.Transparent
                ),
                center = Offset(w * 0.52f, h * 0.45f),
                radius = w * 0.56f
            ),
            radius = w * 0.56f,
            center = Offset(w * 0.52f, h * 0.45f)
        )

        // Kinetic motion-blur speed streaks scaled by flight speed
        if (streakIntensity > 0.05f) {
            val reach = 0.14f + 0.16f * streakIntensity
            drawLine(
                color = Color(0xFFCEFFDA).copy(alpha = (0.72f * streakIntensity).coerceIn(0f, 0.85f)),
                start = Offset(w * (0.14f - reach), h * 0.31f),
                end = Offset(w * 0.24f, h * 0.35f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF39FF6E).copy(alpha = (0.85f * streakIntensity).coerceIn(0f, 0.90f)),
                start = Offset(w * (0.08f - reach), h * 0.44f),
                end = Offset(w * 0.25f, h * 0.49f),
                strokeWidth = w * 0.036f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF39FF6E).copy(alpha = (0.70f * streakIntensity).coerceIn(0f, 0.80f)),
                start = Offset(w * (0.12f - reach), h * 0.58f),
                end = Offset(w * 0.27f, h * 0.63f),
                strokeWidth = w * 0.030f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE5A93B).copy(alpha = (0.72f * streakIntensity).coerceIn(0f, 0.82f)),
                start = Offset(w * (0.15f - reach), h * 0.73f),
                end = Offset(w * 0.30f, h * 0.77f),
                strokeWidth = w * 0.026f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFF6C667).copy(alpha = (0.58f * streakIntensity).coerceIn(0f, 0.72f)),
                start = Offset(w * (0.19f - reach), h * 0.84f),
                end = Offset(w * 0.32f, h * 0.87f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
        }

        // Back leg (blue jeans) + Magenta sneaker
        drawLine(
            color = tintWash ?: Color(0xFF3B6FA8),
            start = Offset(w * 0.39f, h * 0.61f),
            end = Offset(w * 0.19f, h * 0.80f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = tintWash ?: Color(0xFFE619A0),
            topLeft = Offset(w * 0.09f, h * 0.75f),
            size = Size(w * 0.16f, h * 0.11f)
        )

        // Front leg (blue jeans) + Magenta sneaker
        drawLine(
            color = tintWash ?: Color(0xFF4C87C8),
            start = Offset(w * 0.47f, h * 0.62f),
            end = Offset(w * 0.31f, h * 0.86f),
            strokeWidth = w * 0.115f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = tintWash ?: Color(0xFFFF2BB8),
            topLeft = Offset(w * 0.22f, h * 0.81f),
            size = Size(w * 0.17f, h * 0.11f)
        )

        // Back outstretched arm (white glove)
        drawLine(
            color = tintWash ?: Color(0xFF19263F),
            start = Offset(w * 0.49f, h * 0.43f),
            end = Offset(w * 0.23f, h * 0.36f),
            strokeWidth = w * 0.085f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = tintWash ?: Color(0xFFF3F6FA),
            topLeft = Offset(w * 0.14f, h * 0.31f),
            size = Size(w * 0.12f, h * 0.09f)
        )

        // Torso (tilted Navy V-neck sweater)
        val torso = Path().apply {
            moveTo(w * 0.36f, h * 0.61f)
            lineTo(w * 0.47f, h * 0.39f)
            lineTo(w * 0.61f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.65f)
            close()
        }
        drawPath(torso, color = tintWash ?: Color(0xFF1A2844))

        // White V-neck trim
        if (tintWash == null) {
            drawLine(
                color = Color(0xFFE9EFF7),
                start = Offset(w * 0.48f, h * 0.40f),
                end = Offset(w * 0.56f, h * 0.47f),
                strokeWidth = w * 0.025f,
                cap = StrokeCap.Round
            )
        }

        // Forward leading flying arm + white glove
        drawLine(
            color = tintWash ?: Color(0xFF213356),
            start = Offset(w * 0.57f, h * 0.43f),
            end = Offset(w * 0.81f, h * 0.38f),
            strokeWidth = w * 0.088f,
            cap = StrokeCap.Round
        )
        drawOval(
            color = tintWash ?: Color(0xFFFFFFFF),
            topLeft = Offset(w * 0.78f, h * 0.33f),
            size = Size(w * 0.13f, h * 0.09f)
        )

        // Head (black mask)
        drawOval(
            color = tintWash ?: Color(0xFF191D21),
            topLeft = Offset(w * 0.44f, h * 0.19f),
            size = Size(w * 0.28f, h * 0.25f)
        )
        if (tintWash == null) {
            drawOval(
                color = Color(0xFF47535C),
                topLeft = Offset(w * 0.44f, h * 0.19f),
                size = Size(w * 0.28f, h * 0.25f),
                style = Stroke(width = w * 0.015f)
            )
        }

        // Grey knit beanie
        val beanie = Path().apply {
            moveTo(w * 0.43f, h * 0.26f)
            quadraticTo(w * 0.48f, h * 0.08f, w * 0.61f, h * 0.11f)
            quadraticTo(w * 0.72f, h * 0.14f, w * 0.72f, h * 0.26f)
            close()
        }
        drawPath(beanie, color = tintWash ?: Color(0xFF6E777E))
        drawRoundRect(
            color = tintWash ?: Color(0xFF8C959D),
            topLeft = Offset(w * 0.42f, h * 0.22f),
            size = Size(w * 0.31f, h * 0.065f),
            cornerRadius = CornerRadius(w * 0.03f)
        )

        // Glowing green alien-mask eyes
        drawOval(
            color = Color(0xFF39FF6E),
            topLeft = Offset(w * 0.50f, h * 0.30f),
            size = Size(w * 0.085f, h * 0.062f)
        )
        drawOval(
            color = Color(0xFF39FF6E),
            topLeft = Offset(w * 0.61f, h * 0.295f),
            size = Size(w * 0.085f, h * 0.062f)
        )
        if (tintWash == null) {
            drawCircle(
                color = Color(0xFFD8FFE2),
                radius = w * 0.013f,
                center = Offset(w * 0.535f, h * 0.32f)
            )
            drawCircle(
                color = Color(0xFFD8FFE2),
                radius = w * 0.013f,
                center = Offset(w * 0.645f, h * 0.315f)
            )
        }
    }
}
