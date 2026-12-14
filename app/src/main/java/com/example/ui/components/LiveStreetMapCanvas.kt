package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ZoomInMap
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.TourLanguage
import com.example.data.model.TourStop
import com.example.ui.theme.CairoGold
import com.example.ui.theme.EdgelessGlassCircleButton
import com.example.ui.theme.EmeraldNight
import com.example.ui.theme.MarwanNeon
import com.example.ui.theme.liquidGlassSurface
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LiveStreetMapCanvas(
    stops: List<TourStop>,
    activeStopIndex: Int,
    visitedStopIds: Set<String>,
    language: TourLanguage,
    isFullMapOverview: Boolean,
    isSpeaking: Boolean,
    onToggleOverview: () -> Unit,
    onStopMarkerClicked: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isCinemaMode: Boolean = false,
    onFlightTransitionStart: () -> Unit = {}
) {
    val activeStop = stops.getOrNull(activeStopIndex)
    val density = LocalDensity.current
    val latestOnFlightTransitionStart by rememberUpdatedState(onFlightTransitionStart)

    // Flight state from previous landmark to target landmark along curved quadratic arc
    var fromPos by remember {
        mutableStateOf(
            Offset(
                (activeStop?.mapX ?: 0.52).toFloat(),
                (activeStop?.mapY ?: 0.18).toFloat()
            )
        )
    }
    var toPos by remember { mutableStateOf(fromPos) }
    val flightProgress = remember { Animatable(1f) }
    val landingBurst = remember { Animatable(1f) }
    var hasInitializedFlight by remember { mutableStateOf(false) }
    var lastStopId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(activeStop?.id, activeStop?.mapX, activeStop?.mapY) {
        if (activeStop != null) {
            val target = Offset(activeStop.mapX.toFloat(), activeStop.mapY.toFloat())
            if (!hasInitializedFlight) {
                hasInitializedFlight = true
                lastStopId = activeStop.id
                fromPos = target
                toPos = target
                flightProgress.snapTo(1f)
                landingBurst.snapTo(0f)
                landingBurst.animateTo(1f, tween(durationMillis = 520, easing = FastOutSlowInEasing))
            } else {
                val didChangeStop = lastStopId != null && lastStopId != activeStop.id
                lastStopId = activeStop.id
                if (didChangeStop) {
                    latestOnFlightTransitionStart()
                }
                val t = flightProgress.value
                val currentArc = currentQuadraticPoint(fromPos, toPos, t)
                fromPos = currentArc
                toPos = target
                landingBurst.snapTo(1f)
                flightProgress.snapTo(0f)
                flightProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
                )
                landingBurst.snapTo(0f)
                landingBurst.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val t = flightProgress.value
    val isFlying = t < 0.98f
    val arcPos = currentQuadraticPoint(fromPos, toPos, t)
    val arcLift = sin(t * PI).toFloat()
    val burstProgress = landingBurst.value

    // Calculate flight direction, velocity unit vector & banking angle
    val dx = toPos.x - fromPos.x
    val dy = toPos.y - fromPos.y
    val dist = hypot(dx, dy).coerceAtLeast(0.001f)
    val velX = if (isFlying) dx / dist else 0f
    val velY = if (isFlying) dy / dist else 0f
    val facingLeft = dx < -0.015f
    val bankDegrees = if (isFlying) {
        val rawAngle = Math.toDegrees(atan2(dy.toDouble(), kotlin.math.abs(dx).toDouble())).toFloat()
        (rawAngle * 0.45f).coerceIn(-24f, 24f)
    } else {
        0f
    }

    // Smooth cinematic camera: pulls back slightly mid-flight so you see Marwan soar!
    val baseTargetScale = when {
        isFullMapOverview || activeStop == null -> 1.0f
        isCinemaMode -> 1.56f
        else -> 1.48f
    }
    val flightZoomOut = if (isFullMapOverview) 0f else arcLift * 0.28f
    val targetScale = (baseTargetScale - flightZoomOut).coerceAtLeast(1.0f)

    val cameraScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(stiffness = 155f, dampingRatio = 0.85f),
        label = "mapZoom"
    )
    val targetFocusY = if (isFullMapOverview || activeStop == null) {
        0.5f
    } else {
        (arcPos.y + if (isCinemaMode) 0.08f else 0f).coerceIn(0.08f, 0.92f)
    }
    val focusX by animateFloatAsState(
        targetValue = if (isFullMapOverview || activeStop == null) 0.5f else arcPos.x,
        animationSpec = spring(stiffness = 135f, dampingRatio = 0.88f),
        label = "focusX"
    )
    val focusY by animateFloatAsState(
        targetValue = targetFocusY,
        animationSpec = spring(stiffness = 135f, dampingRatio = 0.88f),
        label = "focusY"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "mapPulse")
    val dashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -60f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dashPhase"
    )
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pinPulse"
    )

    val mapCornerShape = if (isCinemaMode) {
        RoundedCornerShape(0.dp)
    } else {
        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
    }

    BoxWithConstraints(
        modifier = modifier
            .clip(mapCornerShape)
            .background(EmeraldNight)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val safeScale = cameraScale.coerceAtLeast(1f)
        val maxTransX = ((widthPx * (safeScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxTransY = ((heightPx * (safeScale - 1f)) / 2f).coerceAtLeast(0f)
        val desiredTransX = if (maxTransX <= 0f) 0f else ((0.5f - focusX) * widthPx * safeScale).coerceIn(-maxTransX, maxTransX)
        val desiredTransY = if (maxTransY <= 0f) 0f else ((0.5f - focusY) * heightPx * safeScale).coerceIn(-maxTransY, maxTransY)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = safeScale
                    scaleY = safeScale
                    translationX = desiredTransX
                    translationY = desiredTransY
                }
        ) {
            // Clean El Ashraf Street Live Map artwork
            Image(
                painter = painterResource(id = R.drawable.map_el_ashraf_bg),
                contentDescription = "El Ashraf Street Live Map",
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle smoked atmospheric vignette for marker and HUD contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x4D051613),
                                Color.Transparent,
                                Color(0xFF051613).copy(alpha = if (isCinemaMode) 0.52f else 0.40f)
                            )
                        )
                    )
            )

            // Animated Bezier street flight path + live active flight trail + golden landing burst
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (stops.size >= 2) {
                    val fullPath = Path()
                    val traveledPath = Path()

                    stops.forEachIndexed { idx, stop ->
                        val pt = Offset(
                            (stop.mapX.toFloat().coerceIn(0.05f, 0.95f)) * size.width,
                            (stop.mapY.toFloat().coerceIn(0.06f, 0.94f)) * size.height
                        )
                        if (idx == 0) {
                            fullPath.moveTo(pt.x, pt.y)
                            traveledPath.moveTo(pt.x, pt.y)
                        } else {
                            val prevStop = stops[idx - 1]
                            val prevPt = Offset(
                                (prevStop.mapX.toFloat().coerceIn(0.05f, 0.95f)) * size.width,
                                (prevStop.mapY.toFloat().coerceIn(0.06f, 0.94f)) * size.height
                            )
                            val ctrl = Offset(
                                (prevPt.x + pt.x) / 2f,
                                minOf(prevPt.y, pt.y) - size.height * 0.035f
                            )
                            fullPath.quadraticTo(ctrl.x, ctrl.y, pt.x, pt.y)
                            if (idx <= activeStopIndex) {
                                traveledPath.quadraticTo(ctrl.x, ctrl.y, pt.x, pt.y)
                            }
                        }
                    }

                    // Golden dashed flight corridor across all 10 stops
                    drawPath(
                        path = fullPath,
                        color = CairoGold.copy(alpha = 0.58f),
                        style = Stroke(
                            width = 4.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), phase = dashPhase)
                        )
                    )

                    // Glowing Neon-Green completed journey path
                    if (activeStopIndex > 0) {
                        drawPath(
                            path = traveledPath,
                            color = MarwanNeon.copy(alpha = 0.88f),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                // Active parabolic flight wake & dual-tone stardust trail behind Marwan while flying
                if (isFlying) {
                    val wakePath = Path()
                    val steps = 12
                    val maxLiftPx = 56.dp.toPx()
                    for (s in 0..steps) {
                        val sampleT = (t - s * 0.04f).coerceIn(0f, 1f)
                        val pt = currentQuadraticPoint(fromPos, toPos, sampleT)
                        val lift = sin(sampleT * PI).toFloat()
                        val sx = pt.x * size.width
                        val sy = pt.y * size.height - lift * maxLiftPx
                        if (s == 0) wakePath.moveTo(sx, sy) else wakePath.lineTo(sx, sy)

                        if (s > 0) {
                            val progressFade = (1f - s.toFloat() / (steps + 1))
                            val jitter = sin(s * 1.9 + t * 12.0).toFloat() * 5.dp.toPx()
                            val particleColor = if (s % 2 == 0) CairoGold else MarwanNeon
                            drawCircle(
                                color = particleColor.copy(alpha = (progressFade * 0.78f).coerceIn(0.06f, 0.82f)),
                                radius = (7.5.dp.toPx() * progressFade).coerceAtLeast(2.dp.toPx()),
                                center = Offset(sx + jitter, sy - jitter * 0.5f)
                            )
                        }
                    }
                    drawPath(
                        path = wakePath,
                        color = CairoGold.copy(alpha = 0.42f),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        path = wakePath,
                        color = MarwanNeon.copy(alpha = 0.75f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Golden + Neon landing burst rings upon touchdown
                if (activeStop != null && burstProgress < 0.99f) {
                    val center = Offset(toPos.x * size.width, toPos.y * size.height)
                    val fade = (1f - burstProgress).coerceIn(0f, 1f)
                    val outerRadius = (16.dp.toPx() + burstProgress * 46.dp.toPx())
                    val innerRadius = (10.dp.toPx() + burstProgress * 28.dp.toPx())
                    drawCircle(
                        color = CairoGold.copy(alpha = fade * 0.8f),
                        radius = outerRadius,
                        center = center,
                        style = Stroke(width = (3.5.dp.toPx() * fade).coerceAtLeast(1f))
                    )
                    drawCircle(
                        color = MarwanNeon.copy(alpha = fade * 0.75f),
                        radius = innerRadius,
                        center = center,
                        style = Stroke(width = (2.5.dp.toPx() * fade).coerceAtLeast(1f))
                    )
                }

                // Ground drop-shadow beneath flying Marwan
                if (activeStop != null) {
                    val shadowScale = (1f - arcLift * 0.45f).coerceIn(0.45f, 1f)
                    val shadowAlpha = (0.48f - arcLift * 0.24f).coerceIn(0.18f, 0.5f)
                    val sw = 32.dp.toPx() * shadowScale
                    val sh = 11.dp.toPx() * shadowScale
                    drawOval(
                        color = Color.Black.copy(alpha = shadowAlpha),
                        topLeft = Offset(
                            arcPos.x * size.width - sw / 2f,
                            arcPos.y * size.height - sh / 2f + 4.dp.toPx()
                        ),
                        size = Size(sw, sh)
                    )
                }
            }

            // Interactive numbered stop markers
            stops.forEachIndexed { index, stop ->
                val isActive = index == activeStopIndex
                val isVisited = stop.id in visitedStopIds
                val pinSizeDp = 48.dp
                val halfPinPx = with(density) { (pinSizeDp / 2).toPx() }
                val xPx = (stop.mapX.toFloat().coerceIn(0.05f, 0.95f) * widthPx - halfPinPx).roundToInt()
                val yPx = (stop.mapY.toFloat().coerceIn(0.06f, 0.94f) * heightPx - halfPinPx).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .size(pinSizeDp)
                        .testTag("map_pin_${index + 1}")
                        .clickable { onStopMarkerClicked(index) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size((34 * pulseRadius).dp)
                                .clip(CircleShape)
                                .background(MarwanNeon.copy(alpha = 0.28f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(if (isActive) 32.dp else 26.dp)
                            .shadow(
                                elevation = if (isActive) 10.dp else 6.dp,
                                shape = CircleShape,
                                ambientColor = if (isActive) MarwanNeon else CairoGold,
                                spotColor = if (isActive) MarwanNeon else CairoGold
                            )
                            .clip(CircleShape)
                            .background(
                                brush = when {
                                    isActive -> Brush.radialGradient(listOf(Color(0xFF8CFFB0), MarwanNeon))
                                    isVisited -> Brush.radialGradient(listOf(Color(0xFFFFDE8F), CairoGold))
                                    else -> Brush.radialGradient(listOf(Color(0xD80D322B), Color(0xCC051613)))
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${stop.orderIndex}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive || isVisited) EmeraldNight else Color.White
                        )
                    }
                }
            }

            // Flying Marwan the Masked Tour Guide soaring across the street with directional motion blur!
            if (activeStop != null) {
                val marwanSizeDp = 76.dp
                val halfMarwanPx = with(density) { (marwanSizeDp / 2).toPx() }
                val jumpHeightPx = with(density) { 56.dp.toPx() }
                val mx = (arcPos.x * widthPx - halfMarwanPx).roundToInt()
                val my = (arcPos.y * heightPx - halfMarwanPx * 1.35f - arcLift * jumpHeightPx).roundToInt()

                Box(
                    modifier = Modifier
                        .offset { IntOffset(mx, my) }
                        .size(marwanSizeDp)
                        .graphicsLayer {
                            val jumpScale = 1f + arcLift * 0.26f
                            scaleX = jumpScale
                            scaleY = jumpScale
                        }
                        .testTag("marwan_guide_marker"),
                    contentAlignment = Alignment.Center
                ) {
                    FlyingMarwanSprite(
                        isFlying = isFlying,
                        isSpeaking = isSpeaking,
                        facingLeft = facingLeft,
                        bankDegrees = bankDegrees,
                        flightVelocityX = velX,
                        flightVelocityY = velY,
                        flightSpeed = if (isFlying) (0.30f + arcLift * 0.70f).coerceIn(0f, 1f) else 0f,
                        modifier = Modifier.size(68.dp)
                    )
                }
            }
        }

        // Bottom-start frosted Liquid Glass HUD status pill
        if (activeStop != null && !isCinemaMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .liquidGlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        highlighted = true,
                        elevation = 10.dp
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (activeStopIndex == 0 || activeStopIndex == stops.lastIndex) {
                            Icons.Filled.Flag
                        } else {
                            Icons.Filled.LocationOn
                        },
                        contentDescription = null,
                        tint = MarwanNeon,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = when {
                                activeStopIndex == 0 -> if (language == TourLanguage.AR) "١ • نقطة البداية" else "#1 • START POINT"
                                activeStopIndex == stops.lastIndex -> if (language == TourLanguage.AR) "${activeStop.orderIndex} • نقطة النهاية" else "#${activeStop.orderIndex} • END POINT"
                                else -> if (language == TourLanguage.AR) "محطة ${activeStop.orderIndex} من ${stops.size}" else "STOP ${activeStop.orderIndex} OF ${stops.size}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MarwanNeon,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeStop.title(language),
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Edgeless Zoom/Overview Toggle
        EdgelessGlassCircleButton(
            onClick = onToggleOverview,
            size = 48.dp,
            isActive = isFullMapOverview,
            activeColor = CairoGold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = 12.dp,
                    bottom = if (isCinemaMode) 280.dp else 12.dp
                )
                .testTag("map_zoom_toggle_button")
        ) {
            Icon(
                imageVector = if (isFullMapOverview) Icons.Filled.ZoomInMap else Icons.Filled.ZoomOutMap,
                contentDescription = if (isFullMapOverview) "Zoom in on Marwan" else "Full Street Map Overview",
                tint = if (isFullMapOverview) EmeraldNight else CairoGold
            )
        }
    }
}

private fun currentQuadraticPoint(from: Offset, to: Offset, t: Float): Offset {
    val ctrl = Offset(
        x = (from.x + to.x) / 2f,
        y = minOf(from.y, to.y) - 0.08f
    )
    val oneMinusT = 1f - t
    val x = oneMinusT * oneMinusT * from.x + 2f * oneMinusT * t * ctrl.x + t * t * to.x
    val y = oneMinusT * oneMinusT * from.y + 2f * oneMinusT * t * ctrl.y + t * t * to.y
    return Offset(x, y)
}
