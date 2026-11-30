package com.oem.collagekmpapp

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oem.collagekmpapp.components.AnimatedLottieIcon
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated splash screen:
 * - Central 3D photo card pops in with elastic spring.
 * - Back left (-14°) & back right (+12°) cards fan out smoothly.
 * - Glowing ring sweeps 360° around the icon.
 * - Top-right sparkling star scales & continuously rotates.
 * - Title and subtitle slide up and fade in smoothly.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LogScreenFile("SplashScreen.kt")
    val scale = remember { Animatable(0.2f) }
    val fanProgress = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textShift = remember { Animatable(18f) }
    val finish by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                alpha.animateTo(1f, tween(350))
            }
            launch {
                delay(120)
                fanProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                ring.animateTo(1f, tween(1400, easing = FastOutSlowInEasing))
            }
            launch {
                delay(350)
                textAlpha.animateTo(1f, tween(500))
                textShift.animateTo(0f, spring(dampingRatio = Spring.DampingRatioLowBouncy))
            }
        }
        delay(550)
        finish()
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.linearGradient(listOf(Color(0xFF0B1220), Color(0xFF1E3A8A), Color(0xFF4C1D95)))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(180.dp).graphicsLayer { scaleX = scale.value; scaleY = scale.value; this.alpha = alpha.value },
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color.White.copy(alpha = 0.35f),
                        startAngle = -90f, sweepAngle = 360f * ring.value, useCenter = false,
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width - 8.dp.toPx(), size.height - 8.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // Lottie app-icon intro (plays once, holds the final frame). The off-white placeholder matches the
                // animation's first frame, so nothing flashes while it loads; if the file is missing the
                // original code-drawn icon is shown instead.
                AnimatedLottieIcon(
                    resourcePath = "files/collage_icon_animation.json",
                    modifier = Modifier.size(135.dp).clip(RoundedCornerShape(30.dp)),
                    iterations = 1,
                    placeholder = { Box(Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) },
                    fallback = {
                        AnimatedCollageIcon(
                            sizeDp = 135,
                            scaleProgress = scale.value,
                            fanProgress = fanProgress.value
                        )
                    }
                )
            }
            Spacer(Modifier.height(28.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { this.alpha = textAlpha.value; translationY = textShift.value.dp.toPx() }
            ) {
                Text("Collage Studio", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp)
                Spacer(Modifier.height(6.dp))
                Text("Create. Edit. Share.", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, letterSpacing = 1.sp)
            }
        }
    }
}

/**
 * Animated Vector Collage Icon:
 * - Back left card rotates -14°
 * - Back right card rotates +12°
 * - Main photo card with gradient, sun circle and mountain range
 * - Sparkling star accent with pulse & continuous rotation
 */
@Composable
fun AnimatedCollageIcon(
    sizeDp: Int = 135,
    scaleProgress: Float = 1f,
    fanProgress: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "starSparkle")
    val starPulse by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starPulse"
    )

    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "starRotation"
    )

    val backLeftRot = -14f * fanProgress
    val backRightRot = 12f * fanProgress
    val backLeftX = -(sizeDp * 0.16f * fanProgress)
    val backRightX = (sizeDp * 0.16f * fanProgress)

    Box(
        modifier = Modifier.size(sizeDp.dp),
        contentAlignment = Alignment.Center
    ) {
        // 1. Back Left Translucent Card (-14°)
        Box(
            modifier = Modifier
                .size((sizeDp * 0.62f).dp, (sizeDp * 0.78f).dp)
                .graphicsLayer {
                    rotationZ = backLeftRot
                    translationX = backLeftX.dp.toPx()
                    translationY = -(sizeDp * 0.04f * fanProgress).dp.toPx()
                    alpha = 0.65f * scaleProgress
                }
                .clip(RoundedCornerShape((sizeDp * 0.14f).dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF2563EB), Color(0xFF60A5FA))
                    )
                )
        )

        // 2. Back Right Translucent Card (+12°)
        Box(
            modifier = Modifier
                .size((sizeDp * 0.62f).dp, (sizeDp * 0.78f).dp)
                .graphicsLayer {
                    rotationZ = backRightRot
                    translationX = backRightX.dp.toPx()
                    translationY = -(sizeDp * 0.06f * fanProgress).dp.toPx()
                    alpha = 0.80f * scaleProgress
                }
                .clip(RoundedCornerShape((sizeDp * 0.14f).dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF6366F1), Color(0xFF818CF8))
                    )
                )
        )

        // 3. Front Main Photo Card (Blue Gradient + Sun + Mountains)
        Box(
            modifier = Modifier
                .size((sizeDp * 0.70f).dp)
                .graphicsLayer {
                    scaleX = scaleProgress
                    scaleY = scaleProgress
                    alpha = scaleProgress
                }
                .clip(RoundedCornerShape((sizeDp * 0.16f).dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF0284C7))
                    )
                )
                .border(
                    width = 1.5.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape((sizeDp * 0.16f).dp)
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Sun Circle
                drawCircle(
                    color = Color.White,
                    radius = w * 0.12f,
                    center = Offset(w * 0.28f, h * 0.28f)
                )

                // Mountain Range Path
                val mPath = Path().apply {
                    moveTo(0f, h * 0.85f)
                    lineTo(w * 0.32f, h * 0.55f)
                    lineTo(w * 0.54f, h * 0.76f)
                    lineTo(w * 0.70f, h * 0.62f)
                    lineTo(w, h * 0.86f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = mPath, color = Color.White.copy(alpha = 0.95f))
            }
        }

        // 4. Sparkling Star Accent (Top Right)
        Box(
            modifier = Modifier
                .size((sizeDp * 0.28f).dp)
                .align(Alignment.TopEnd)
                .graphicsLayer {
                    scaleX = starPulse * fanProgress
                    scaleY = starPulse * fanProgress
                    rotationZ = starRotation
                    alpha = fanProgress
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cw = size.width
                val ch = size.height
                val starPath = Path().apply {
                    moveTo(cw * 0.5f, 0f)
                    quadraticTo(cw * 0.5f, ch * 0.5f, cw, ch * 0.5f)
                    quadraticTo(cw * 0.5f, ch * 0.5f, cw * 0.5f, ch)
                    quadraticTo(cw * 0.5f, ch * 0.5f, 0f, ch * 0.5f)
                    quadraticTo(cw * 0.5f, ch * 0.5f, cw * 0.5f, 0f)
                    close()
                }
                drawPath(path = starPath, color = Color(0xFF818CF8))
            }
        }
    }
}

/** App mark drawn in code (legacy helper retained for compatibility). */
@Composable
internal fun CollageMark(size: Int) {
    val gap = (size * 0.08f).dp
    val tile = ((size - size * 0.08f) / 2f).dp
    val r = RoundedCornerShape((size * 0.16f).dp)
    Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(tile).clip(r).background(Color.White))
            Box(Modifier.size(tile).clip(r).background(Color(0xFFC4B5B5)))
        }
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            Box(Modifier.size(tile).clip(r).background(Color(0xFF93C5FD)))
            Box(Modifier.size(tile).clip(r).background(Color(0xFFFDA4AF)))
        }
    }
}