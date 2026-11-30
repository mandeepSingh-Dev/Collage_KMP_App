package com.oem.collagekmpapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

/** KeyValueStore key: "1" once the onboarding has been completed or skipped (so it only shows on first launch). */
const val ONBOARDING_DONE_KEY = "onboarding_done_v1"

// ---- palette -----------------------------------------------------------------------------
private val OnbBlue = Color(0xFF2563EB)
private val OnbViolet = Color(0xFF7C3AED)
private val OnbRose = Color(0xFFEC4899)
private val OnbCyan = Color(0xFF06B6D4)
private val OnbAmber = Color(0xFFF59E0B)
private val OnbInk = Color(0xFF0F172A)
private val OnbInkSoft = Color(0xFF475569)

private data class OnbPage(
    val title: String,
    val body: String,
    val accent: Color,
    val accent2: Color,
    val chips: List<String>
)

/** Built inside composition (not a top-level val) so a language change is picked up. */
private fun buildOnbPages(): List<OnbPage> = listOf(
    OnbPage(
        AppStrings.get("onboarding_title_1"),
        AppStrings.get("onboarding_body_1"),
        OnbBlue, OnbViolet,
        listOf(AppStrings.get("onboarding_chip_1a"), AppStrings.get("onboarding_chip_1b"))
    ),
    OnbPage(
        AppStrings.get("onboarding_title_2"),
        AppStrings.get("onboarding_body_2"),
        OnbRose, OnbAmber,
        listOf(
            AppStrings.get("onboarding_chip_2a"), AppStrings.get("onboarding_chip_2b"),
            AppStrings.get("onboarding_chip_2c"), AppStrings.get("onboarding_chip_2d")
        )
    ),
    OnbPage(
        AppStrings.get("onboarding_title_3"),
        AppStrings.get("onboarding_body_3"),
        OnbCyan, OnbViolet,
        listOf(
            AppStrings.get("onboarding_chip_3a"), AppStrings.get("onboarding_chip_3b"),
            AppStrings.get("onboarding_chip_3c"), AppStrings.get("onboarding_chip_3d")
        )
    )
)

// =====================================================================================
// Screen
// =====================================================================================

@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    LogScreenFile("ONBOARDING_DONE_KEY.kt")
    val pages = buildOnbPages()
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.lastIndex
    val accent by animateColorAsState(pages[pager.currentPage].accent, tween(400))
    val accent2 by animateColorAsState(pages[pager.currentPage].accent2, tween(400))

    Box(Modifier.fillMaxSize()) {
        OnbMeshBackground(progress = { pager.currentPage + pager.currentPageOffsetFraction })

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            // header: Skip (hidden on the last page; the row keeps its height so nothing jumps)
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedVisibility(visible = !last, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        AppStrings.get("onboarding_skip"),
                        color = OnbInkSoft, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f))
                            .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                            .clickable(onClick = onFinished)
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth()) { page ->
                OnbPageContent(page, pages.size, pages[page], pager)
            }

            // animated pill indicator
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                pages.indices.forEach { i ->
                    val sel = pager.currentPage == i
                    val w by animateDpAsState(
                        if (sel) 30.dp else 8.dp,
                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                    )
                    Box(
                        Modifier.padding(horizontal = 3.dp).height(8.dp).width(w).clip(CircleShape)
                            .then(
                                if (sel) Modifier.background(Brush.horizontalGradient(listOf(accent, accent2)))
                                else Modifier.background(OnbInk.copy(alpha = 0.18f))
                            )
                    )
                }
            }

            OnbCtaButton(
                accent = accent,
                onClick = {
                    if (last) onFinished() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                }
            ) {
                Crossfade(targetState = last) { isLast ->
                    Text(
                        if (isLast) AppStrings.get("onboarding_get_started") else AppStrings.get("onboarding_continue"),
                        color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun OnbPageContent(page: Int, total: Int, p: OnbPage, pager: PagerState) {
    // 0 when this page is centred, +-1 when fully swiped away
    fun offset() = (pager.currentPage - page) + pager.currentPageOffsetFraction

    Column(
        Modifier.fillMaxSize().padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BoxWithConstraints(
            Modifier.weight(1f).fillMaxWidth().graphicsLayer {
                val o = abs(offset()).coerceIn(0f, 1f)
                alpha = 1f - o * 0.7f
                scaleX = 1f - o * 0.08f
                scaleY = 1f - o * 0.08f
                translationX = offset() * size.width * 0.3f   // parallax: hero trails the page a little
            },
            contentAlignment = Alignment.Center
        ) {
            val s = minOf(maxWidth * 0.86f, maxHeight * 0.94f)
            OnbHeroCard(page, s, p.accent, p.accent2)
        }

        Spacer(Modifier.height(18.dp))

        Column(
            Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - abs(offset()).coerceIn(0f, 1f) },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "0${page + 1} / 0$total",
                color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                p.title, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = OnbInk,
                textAlign = TextAlign.Center, lineHeight = 33.sp, letterSpacing = (-0.6).sp
            )
            Spacer(Modifier.height(10.dp))
            Text(
                p.body, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = OnbInkSoft,
                textAlign = TextAlign.Center, lineHeight = 22.sp
            )
            Spacer(Modifier.height(14.dp))
            OnbChips(p.chips, p.accent)
        }
        Spacer(Modifier.height(14.dp))
    }
}

// =====================================================================================
// Animated mesh-gradient background (pure Canvas + radial gradients)
// =====================================================================================

private data class OnbOrb(
    val color: Color,
    val x: Float, val y: Float,      // centre, as a fraction of width / height
    val r: Float,                    // radius, as a fraction of width
    val ax: Float, val ay: Float,    // drift amplitude (fraction of width / height)
    val k: Int,                      // whole-number speed multiplier -> the loop is seamless
    val phase: Float
)

private val OnbOrbs = listOf(
    OnbOrb(OnbBlue, 0.12f, 0.10f, 0.80f, 0.10f, 0.07f, 1, 0.0f),
    OnbOrb(OnbViolet, 0.92f, 0.24f, 0.72f, 0.08f, 0.10f, 2, 1.3f),
    OnbOrb(OnbRose, 0.08f, 0.62f, 0.70f, 0.09f, 0.08f, 1, 2.6f),
    OnbOrb(OnbCyan, 0.88f, 0.80f, 0.74f, 0.10f, 0.07f, 2, 3.9f),
    OnbOrb(OnbAmber, 0.50f, 0.98f, 0.62f, 0.12f, 0.05f, 1, 5.1f)
)

@Composable
private fun OnbMeshBackground(progress: () -> Float) {
    val t = rememberInfiniteTransition()
    val phase by t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(20000, easing = LinearEasing)))
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFFF8FAFF), Color(0xFFEEF2FF))))
        val w = size.width
        val h = size.height
        val shift = -progress() * 0.06f * w      // orbs slide slightly as the pages are swiped
        OnbOrbs.forEach { o ->
            val cx = (o.x + o.ax * sin(phase * o.k + o.phase)) * w + shift
            val cy = (o.y + o.ay * cos(phase * o.k + o.phase)) * h
            val rad = o.r * w * (1f + 0.10f * sin(phase * 2f + o.phase))   // gentle morph (breathing)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(o.color.copy(alpha = 0.52f), o.color.copy(alpha = 0f)),
                    center = Offset(cx, cy), radius = rad
                ),
                radius = rad, center = Offset(cx, cy)
            )
        }
        drawRect(Color.White.copy(alpha = 0.10f))   // soft veil keeps text readable
    }
}

// =====================================================================================
// Glass hero card + illustrations
// =====================================================================================

/** Frosted-glass surface: translucent white gradient, bright rim, soft coloured shadow and a glowing halo. */
@Composable
private fun GlassCard(
    accent: Color,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(36.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accent.copy(alpha = 0.40f), Color.Transparent),
                        center = center, radius = size.maxDimension * 0.85f
                    ),
                    radius = size.maxDimension * 0.85f, center = center
                )
            }
            .shadow(24.dp, shape, ambientColor = accent.copy(alpha = 0.25f), spotColor = accent.copy(alpha = 0.45f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.34f))))
            .border(
                1.2.dp,
                Brush.linearGradient(listOf(Color.White, Color.White.copy(alpha = 0.25f))),
                shape
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun OnbHeroCard(page: Int, s: Dp, a: Color, b: Color) {
    val t = rememberInfiniteTransition()
    val float by t.animateFloat(-7f, 7f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    val tilt by t.animateFloat(-3f, 3f, infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse))
    val pulse by t.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse))

    GlassCard(
        accent = a,
        modifier = Modifier.size(s).graphicsLayer {
            translationY = float.dp.toPx()
            rotationZ = tilt * 0.4f
        }
    ) {
        when (page) {
            0 -> GridHero(s, a, b, pulse, tilt)
            1 -> FreeHero(s, a, b, pulse, float, tilt)
            else -> CutHero(s, a, b, pulse, float)
        }
    }
}

@Composable
private fun HeroTile(w: Dp, h: Dp, c1: Color, c2: Color, scale: Float) {
    Box(
        Modifier.size(w, h)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(c1, c2)))
    ) {
        Box(
            Modifier.align(Alignment.TopStart).padding(10.dp).size(14.dp)
                .clip(CircleShape).background(Color.White.copy(alpha = 0.6f))
        )
    }
}

/** Page 1: grid collage – four gradient tiles that breathe out of phase, plus a "100+" badge. */
@Composable
private fun GridHero(s: Dp, a: Color, b: Color, pulse: Float, tilt: Float) {
    val inner = s * 0.66f
    val gap = 10.dp
    val w = (inner - gap) / 2
    val tall = inner * 0.56f
    val short = inner - tall - gap
    val up = 1f + 0.035f * pulse
    val down = 1f + 0.035f * (1f - pulse)
    Box(Modifier.size(inner)) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                HeroTile(w, tall, a, b, up)
                HeroTile(w, short, OnbCyan, a, down)
            }
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                HeroTile(w, short, OnbAmber, OnbRose, down)
                HeroTile(w, tall, b, OnbRose, up)
            }
        }
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 16.dp, y = (-16).dp)
                .graphicsLayer { rotationZ = 8f + tilt }
                .shadow(8.dp, CircleShape, ambientColor = OnbRose.copy(alpha = 0.3f), spotColor = OnbRose.copy(alpha = 0.5f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(OnbRose, OnbAmber)))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("100+", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

/** Page 2: freestyle – overlapping rotated cards, floating stickers and a freehand squiggle. */
@Composable
private fun FreeHero(s: Dp, a: Color, b: Color, pulse: Float, float: Float, tilt: Float) {
    val inner = s * 0.74f
    val cardW = inner * 0.46f
    val cardH = inner * 0.58f
    Box(Modifier.size(inner), contentAlignment = Alignment.Center) {
        Box(
            Modifier.offset(x = inner * -0.2f).size(cardW, cardH)
                .graphicsLayer { rotationZ = -14f + tilt }
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(a.copy(alpha = 0.55f), b.copy(alpha = 0.55f))))
        )
        Box(
            Modifier.offset(x = inner * 0.2f, y = inner * 0.03f).size(cardW, cardH)
                .graphicsLayer { rotationZ = 10f - tilt }
                .clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(b.copy(alpha = 0.7f), OnbViolet.copy(alpha = 0.6f))))
        )
        Box(
            Modifier.size(cardW * 1.08f, cardH * 1.08f)
                .graphicsLayer { rotationZ = -2f }
                .shadow(10.dp, RoundedCornerShape(22.dp), ambientColor = a.copy(alpha = 0.3f), spotColor = a.copy(alpha = 0.5f))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(a, b)))
                .border(2.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(22.dp)),
            contentAlignment = Alignment.Center
        ) { Text("✨", fontSize = 40.sp) }

        // stickers bounce at different speeds
        Text("🌈", fontSize = 30.sp, modifier = Modifier.offset(x = inner * 0.34f, y = inner * -0.36f + float.dp))
        Text("💖", fontSize = 28.sp, modifier = Modifier.offset(x = inner * -0.38f, y = inner * 0.30f - float.dp))
        Text("⭐", fontSize = 24.sp, modifier = Modifier.offset(x = inner * 0.40f, y = inner * 0.22f + (float * 0.6f).dp))

        // text chip
        Box(
            Modifier.align(Alignment.TopStart).offset(x = (-6).dp, y = (-6).dp)
                .graphicsLayer { rotationZ = -8f - tilt }
                .clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.9f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) { Text("Aa", color = OnbInk, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold) }

        // freehand squiggle
        Canvas(Modifier.size(inner)) {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w * 0.08f, h * 0.93f)
                cubicTo(w * 0.25f, h * 0.80f, w * 0.40f, h * 1.02f, w * 0.55f, h * 0.90f)
                cubicTo(w * 0.70f, h * 0.78f, w * 0.82f, h * 1.00f, w * 0.94f, h * 0.86f)
            }
            drawPath(
                path,
                brush = Brush.horizontalGradient(listOf(OnbRose, OnbAmber)),
                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round),
                alpha = 0.55f + 0.45f * pulse
            )
        }
    }
}

/** Page 3: AI cut-out – subject on a transparency checkerboard, sparkle badge and a "4K" pill. */
@Composable
private fun CutHero(s: Dp, a: Color, b: Color, pulse: Float, float: Float) {
    val d = s * 0.62f
    Box(Modifier.size(d), contentAlignment = Alignment.Center) {
        Box(Modifier.size(d).clip(CircleShape).background(Color.White)) {
            Canvas(Modifier.fillMaxSize()) {
                val cell = 16.dp.toPx()
                var row = 0
                var y = 0f
                while (y < size.height) {
                    var col = 0
                    var x = 0f
                    while (x < size.width) {
                        if ((row + col) % 2 == 1) drawRect(Color(0xFFE2E8F0), Offset(x, y), Size(cell, cell))
                        x += cell; col++
                    }
                    y += cell; row++
                }
            }
        }
        Box(
            Modifier.size(d * 0.56f)
                .graphicsLayer { val sc = 1f + 0.05f * pulse; scaleX = sc; scaleY = sc }
                .shadow(14.dp, CircleShape, ambientColor = a.copy(alpha = 0.3f), spotColor = a.copy(alpha = 0.55f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(a, b))),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.ContentCut, null, tint = Color.White, modifier = Modifier.size(d * 0.22f)) }

        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 12.dp, y = (-10).dp + float.dp)
                .size(44.dp)
                .shadow(8.dp, CircleShape, ambientColor = b.copy(alpha = 0.3f), spotColor = b.copy(alpha = 0.5f))
                .clip(CircleShape).background(Color.White),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Default.AutoAwesome, null, tint = b, modifier = Modifier.size(24.dp)) }

        Box(
            Modifier.align(Alignment.BottomStart).offset(x = (-12).dp, y = 8.dp - float.dp)
                .shadow(8.dp, CircleShape, ambientColor = a.copy(alpha = 0.3f), spotColor = a.copy(alpha = 0.5f))
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(OnbBlue, OnbViolet)))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) { Text("4K", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold) }
    }
}

// =====================================================================================
// Chips + CTA
// =====================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnbChips(chips: List<String>, accent: Color) {
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { text ->
            Row(
                Modifier.clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.65f))
                    .border(1.dp, Color.White, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                Spacer(Modifier.width(6.dp))
                Text(text, color = OnbInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** High-contrast primary button with a springy press (shrinks on touch, bounces back). */
@Composable
private fun OnbCtaButton(accent: Color, onClick: () -> Unit, content: @Composable () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (pressed) 0.95f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
    )
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 16.dp).height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(14.dp, shape, ambientColor = accent.copy(alpha = 0.3f), spotColor = accent.copy(alpha = 0.55f))
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(OnbInk, Color(0xFF1E293B))))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
        Spacer(Modifier.width(8.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}