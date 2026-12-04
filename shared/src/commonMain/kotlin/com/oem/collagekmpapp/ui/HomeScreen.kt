package com.oem.collagekmpapp.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.oem.collagekmpapp.AppSettings
import com.oem.collagekmpapp.NeuColors
import com.oem.collagekmpapp.SyncNeuSystemTheme
import com.oem.collagekmpapp.rememberGalleryPicker
import com.oem.collagekmpapp.model.Screen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TWO_PI = (2.0 * PI).toFloat()

/** How many times the shimmer sweeps after the screen opens. */
private const val SHIMMER_PASSES = 2
/** Duration of one shimmer pass (sweep + rest). */
private const val SHIMMER_PASS_MS = 4_200

/*
 * MINIMAL DESIGN SYSTEM
 * - Flat surfaces, 1dp hairline borders, no drop shadows, no gradients on content.
 * - One strong focal point (the primary "Choose from Gallery" card); everything else is quiet.
 * - Colour is used only as a small accent on icons.
 * - Motion is subtle and purposeful: short staggered fade-up, press scale, a 2-pass shimmer on
 *   the primary card only.
 *
 * PERFORMANCE
 * - All animated values are read only in draw / graphicsLayer lambdas -> 0 recompositions per frame.
 * - No infinite animations on this screen anymore -> zero idle frame cost once intro finishes.
 */

/** Theme-aware tokens for the minimal look. Computed once per theme change. */
@Immutable
private data class MinimalTokens(
    val surface: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val heroContainer: Color,
    val heroContent: Color,
    val heroContentSecondary: Color,
    val iconTileAlpha: Float
)

@Composable
private fun rememberMinimalTokens(isDark: Boolean): MinimalTokens = remember(isDark) {

    if (isDark) {
        MinimalTokens(
            surface = Color.White.copy(alpha = 0.05f),
            border = Color.White.copy(alpha = 0.08f),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFF9CA3AF),
            heroContainer = Color(0xFFF5F5F7),
            heroContent = Color(0xFF0B0F17),
            heroContentSecondary = Color(0xFF4B5563),
            iconTileAlpha = 0.18f
        )
    } else {
        MinimalTokens(
            surface = Color.White,
            border = Color(0xFFE6E8EC),
            textPrimary = Color(0xFF111827),
            textSecondary = Color(0xFF6B7280),
            heroContainer = Color(0xFF111827),
            heroContent = Color.White,
            heroContentSecondary = Color(0xFF9CA3AF),
            iconTileAlpha = 0.10f
        )
    }
}

@Composable
fun HomeScreen(
    onNavigate: (Screen) -> Unit,
    shortcutAction: String? = null,
    onShortcutActionConsumed: () -> Unit = {}
) {
    com.oem.collagekmpapp.LogScreenFile("HomeScreen.kt")
    val scrollState = rememberScrollState()
    var errorMessage by remember { mutableStateOf<String?>(null) }
    // Validation errors dismiss themselves after 2.5 s (the "Dismiss" button still closes them sooner).
    // Keyed on the message: a new error restarts the timer, Dismiss (-> null) cancels it.
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            delay(2500L)
            errorMessage = null
        }
    }

    // Theme: keeps "System" mode in sync with the OS, and recomposes when AppSettings.theme changes
    SyncNeuSystemTheme()
    val isDarkTheme = NeuColors.isDark
    val haptic = LocalHapticFeedback.current
    val tokens = rememberMinimalTokens(isDarkTheme)

    // Shimmer runs a finite number of passes (SHIMMER_PASSES), then stops for good.
    // Progress goes 0 -> SHIMMER_PASSES; each whole number = one pass.
    val shimmerState = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(600) // let the staggered entrance settle first
        shimmerState.animateTo(
            targetValue = SHIMMER_PASSES.toFloat(),
            animationSpec = tween(SHIMMER_PASS_MS * SHIMMER_PASSES, easing = LinearEasing)
        )
    }
    // Stable lambda provider: deferred read, never changes identity
    val shimmerPhase: () -> Float = remember(shimmerState) { { shimmerState.value } }

    val galleryPicker = rememberGalleryPicker { selectedUris ->
        if (selectedUris.isEmpty()) {
            errorMessage = "Validation Error: Please select at least 1 image."
        } else if (selectedUris.size == 1) {
            errorMessage = null
            onNavigate(Screen.Editor(layoutId = "l1_full", selectedPhotos = selectedUris))
        } else {
            errorMessage = null
            onNavigate(Screen.LayoutSelection(selectedUris))
        }
    }

    val freestyleGalleryPicker = rememberGalleryPicker { selectedUris ->
        if (selectedUris.isEmpty()) {
            errorMessage = "Validation Error: Please select at least 1 image for Freestyle editor."
        } else {
            errorMessage = null
            onNavigate(Screen.FreestyleEditor(selectedUris))
        }
    }

    val editPhotoPicker = rememberGalleryPicker { selectedUris ->
        val uri = selectedUris.firstOrNull()
        if (uri == null) {
            errorMessage = "Validation Error: Please select an image to edit."
        } else {
            errorMessage = null
            onNavigate(Screen.EditPhoto(uri))
        }
    }

    val removeBgPicker = rememberGalleryPicker { selectedUris ->
        val uri = selectedUris.firstOrNull()
        if (uri == null) {
            errorMessage = "Validation Error: Please select an image to remove its background."
        } else {
            errorMessage = null
            onNavigate(Screen.RemoveBackground(uri))
        }
    }

    // Templates: tap a template -> pick photos -> editor opens with the template applied
    var pendingTemplate by remember { mutableStateOf<com.oem.collagekmpapp.data.TemplateItem?>(null) }
    val templatePicker = rememberGalleryPicker { selectedUris ->
        val template = pendingTemplate
        if (template == null || selectedUris.isEmpty()) {
            errorMessage = "Validation Error: Please select at least 1 image to use a template."
        } else {
            errorMessage = null
            onNavigate(
                Screen.Editor(
                    layoutId = template.layoutIdFor(selectedUris.size),
                    // smart order: first picked photo -> the template's featured (largest) slot
                    selectedPhotos = template.orderPhotosForSlots(selectedUris),
                    templateId = template.id
                )
            )
        }
    }

    LaunchedEffect(shortcutAction) {
        when (shortcutAction) {
            "grid_collage" -> {
                galleryPicker.launch()
                onShortcutActionConsumed()
            }
            "freestyle" -> {
                freestyleGalleryPicker.launch()
                onShortcutActionConsumed()
            }
        }
    }

    Scaffold(
        containerColor = NeuColors.Background,   // light value is the original #F4F6F9
        bottomBar = {
            com.oem.collagekmpapp.ads.PlatformAdBanner(placement = com.oem.collagekmpapp.ads.AdPlacement.HOME)
        },
        snackbarHost = {
            // errorMessage is read only inside this lambda -> only the snackbar host recomposes.
            // Keep the last message so the exit animation still shows text.
            val lastMessage = remember { arrayOf("") }
            errorMessage?.let { lastMessage[0] = it }
            val shownMessage = errorMessage ?: lastMessage[0]

            AnimatedVisibility(
                visible = errorMessage != null,
                enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
                exit = slideOutVertically(tween(200)) { it } + fadeOut(tween(200))
            ) {
                Snackbar(
                    action = {
                        TextButton(onClick = { errorMessage = null }) {
                            Text("Dismiss", color = Color.White)
                        }
                    },
                    containerColor = Color(0xFFDC2626),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(shownMessage, color = Color.White)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NeuColors.Background)
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Bar header
            StaggeredItem(index = 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Collage Studio",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = tokens.textPrimary
                    )
                    // Theme toggle: observes AppSettings.theme (via NeuColors.isDark) and flips Light <-> Dark.
                    // Dark -> Sun icon (tap for light), Light -> Moon icon (tap for dark).
                    ThemeToggleButton(
                        isDarkTheme = isDarkTheme,
                        tokens = tokens,
                        onToggle = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            AppSettings.updateTheme(if (isDarkTheme) "Light" else "Dark")
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Card 1: Choose from Gallery — the single primary action
            StaggeredItem(index = 1) {
                MinimalHeroCard(
                    title = com.oem.collagekmpapp.AppStrings.get("card_choose_gallery_title"),
                    subtitle = com.oem.collagekmpapp.AppStrings.get("card_choose_gallery_subtitle"),
                    icon = Icons.Default.PhotoLibrary,
                    tokens = tokens,
                    shimmerPhase = shimmerPhase,
                    onClick = { galleryPicker.launch() }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            StaggeredItem(index = 2) { MinimalSectionLabel("Create", tokens) }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 2: Grid Collage
                StaggeredItem(index = 3, modifier = Modifier.weight(1f)) {
                    MinimalTile(
                        title = com.oem.collagekmpapp.AppStrings.get("card_grid_collage_title"),
                        subtitle = com.oem.collagekmpapp.AppStrings.get("card_grid_collage_subtitle"),
                        icon = Icons.Default.GridOn,
                        accent = Color(0xFF3B82F6),
                        tokens = tokens,
                        onClick = { galleryPicker.launch() }
                    )
                }
                // Card 3: Freestyle Collage
                StaggeredItem(index = 4, modifier = Modifier.weight(1f)) {
                    MinimalTile(
                        title = com.oem.collagekmpapp.AppStrings.get("card_freestyle_title"),
                        subtitle = com.oem.collagekmpapp.AppStrings.get("card_freestyle_subtitle"),
                        icon = Icons.Default.Brush,
                        accent = Color(0xFFA855F7),
                        tokens = tokens,
                        onClick = { freestyleGalleryPicker.launch() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Card 4: Edit Photo
                StaggeredItem(index = 5, modifier = Modifier.weight(1f)) {
                    MinimalTile(
                        title = com.oem.collagekmpapp.AppStrings.get("card_edit_photo_title"),
                        subtitle = com.oem.collagekmpapp.AppStrings.get("card_edit_photo_subtitle"),
                        icon = Icons.Default.Edit,
                        accent = Color(0xFF16A34A),
                        tokens = tokens,
                        onClick = { editPhotoPicker.launch() }
                    )
                }
                // Card 5: Remove Background
                StaggeredItem(index = 6, modifier = Modifier.weight(1f)) {
                    MinimalTile(
                        title = com.oem.collagekmpapp.AppStrings.get("card_remove_bg_title"),
                        subtitle = com.oem.collagekmpapp.AppStrings.get("card_remove_bg_subtitle"),
                        icon = Icons.Default.AutoFixHigh,
                        accent = Color(0xFF7C3AED),
                        tokens = tokens,
                        onClick = { removeBgPicker.launch() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Card 6: My Creations
            StaggeredItem(index = 7) {
                MinimalListRow(
                    title = com.oem.collagekmpapp.AppStrings.get("card_creations_title"),
                    subtitle = com.oem.collagekmpapp.AppStrings.get("card_creations_subtitle"),
                    subtitleColor = Color(0xFFE11D48),
                    icon = Icons.Default.Folder,
                    accent = Color(0xFFE11D48),
                    tokens = tokens,
                    onClick = { onNavigate(Screen.Creations) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Templates: themed collages (Christmas, New Year, Birthday, Love, Story, Polaroid)
            StaggeredItem(index = 8) {
                TemplatesSection(
                    onTemplateClick = { template ->
                        pendingTemplate = template
                        templatePicker.launch()
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Footer Branding
            StaggeredItem(index = 9) {
                BrandSignatureFooter()
            }
        }
    }
}

/* ------------------------------------------------------------------------------------------ */
/*  Minimal components                                                                         */
/* ------------------------------------------------------------------------------------------ */

/** Flat, bordered, press-scaling clickable container shared by all minimal components. */
@Composable
private fun MinimalPressable(
    modifier: Modifier,
    shape: Shape,
    container: Color,
    border: Color?,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.97f)
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale.value
                scaleY = pressScale.value
            }
            .clip(shape)
            .background(container)
            .then(if (border != null) Modifier.border(1.dp, border, shape) else Modifier)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        content = content
    )
}

@Composable
private fun MinimalSectionLabel(text: String, tokens: MinimalTokens) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.4.sp,
        color = tokens.textSecondary,
        modifier = Modifier.fillMaxWidth()
    )
}

/** Small rounded-square icon chip tinted with the accent colour. */
@Composable
private fun MinimalIconChip(icon: ImageVector, accent: Color, tokens: MinimalTokens) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = tokens.iconTileAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
    }
}

/** The single high-contrast primary action, with the finite shimmer. */
@Composable
private fun MinimalHeroCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tokens: MinimalTokens,
    shimmerPhase: () -> Float,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    MinimalPressable(
        modifier = Modifier.fillMaxWidth().height(132.dp),
        shape = shape,
        container = tokens.heroContainer,
        border = null,
        onClick = onClick
    ) {
        HeroShimmer(modifier = Modifier.matchParentSize(), shimmerPhase = shimmerPhase, shineColor = tokens.heroContent)

        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(tokens.heroContent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = tokens.heroContent, modifier = Modifier.size(20.dp))
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = tokens.heroContent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.heroContent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = tokens.heroContentSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Subtle diagonal sheen on the hero card; runs SHIMMER_PASSES times then draws nothing. */
@Composable
private fun HeroShimmer(modifier: Modifier, shimmerPhase: () -> Float, shineColor: Color) {
    Spacer(
        modifier = modifier
            .graphicsLayer { }   // isolates redraws to this layer
            .drawWithCache {
                val w = size.width
                val h = size.height
                val bandW = w * 0.35f
                val shine = Brush.linearGradient(
                    colors = listOf(Color.Transparent, shineColor.copy(alpha = 0.10f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(bandW, h * 0.6f)
                )
                onDrawBehind {
                    val local = shimmerPhase()
                    val s = local % 1f
                    val sweep = 0.38f
                    if (local >= 0f && local < SHIMMER_PASSES && s < sweep) {
                        val t = FastOutSlowInEasing.transform(s / sweep)
                        val x = -bandW * 1.5f + t * (w + bandW * 3f)
                        translate(left = x) {
                            drawRect(shine, topLeft = Offset(-x, 0f), size = size)
                        }
                    }
                }
            }
    )
}

/** Square-ish grid tile: icon chip on top, text at the bottom. */
@Composable
private fun MinimalTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tokens: MinimalTokens,
    onClick: () -> Unit
) {
    MinimalPressable(
        modifier = Modifier.fillMaxWidth().height(136.dp),
        shape = RoundedCornerShape(20.dp),
        container = tokens.surface,
        border = tokens.border,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            MinimalIconChip(icon, accent, tokens)
            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = tokens.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** Full-width list row: icon chip, text, chevron. */
@Composable
private fun MinimalListRow(
    title: String,
    subtitle: String,
    subtitleColor: Color,
    icon: ImageVector,
    accent: Color,
    tokens: MinimalTokens,
    onClick: () -> Unit
) {
    MinimalPressable(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        container = tokens.surface,
        border = tokens.border,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MinimalIconChip(icon, accent, tokens)
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = subtitleColor
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = tokens.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/* ------------------------------------------------------------------------------------------ */
/*  Earlier components (kept for compatibility / reuse elsewhere; not used by HomeScreen now)  */
/* ------------------------------------------------------------------------------------------ */

@Composable
fun NeumorphicFeatureCard(
    title: String,
    subtitle: String,
    // Unspecified -> theme-aware default (#64748B light / #94A3B8 dark). Explicit colors are respected.
    subtitleColor: Color = Color.Unspecified,
    backgroundColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = Color.Unspecified,
    index: Int = 0,
    ambientPhase: (() -> Float)? = null,   // null -> static glow, no animation
    shimmerPhase: (() -> Float)? = null,   // null -> no shimmer sweep
    onClick: () -> Unit
) {
    val isDark = NeuColors.isDark
    val shape = RoundedCornerShape(24.dp)

    val accent = if (accentColor.isSpecified) accentColor else lerp(backgroundColor, Color.Black, 0.45f)
    val topColor = if (isDark) lerp(backgroundColor, Color(0xFF1E293B), 0.88f) else backgroundColor
    val bottomColor = if (isDark) lerp(accent, Color(0xFF0F172A), 0.72f) else lerp(backgroundColor, accent, 0.20f)
    val titleColor = if (isDark) Color(0xFFF1F5F9) else Color(0xFF111827)
    val resolvedSubtitleColor = when {
        subtitleColor.isSpecified -> subtitleColor
        isDark -> Color(0xFF94A3B8)
        else -> Color(0xFF64748B)
    }
    val iconTint = if (isDark) lerp(accent, Color.White, 0.35f) else lerp(accent, Color.Black, 0.15f)
    val bubbleColor = if (isDark) Color(0xFF0F172A).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.85f)
    val borderBrush = remember(isDark) {
        Brush.verticalGradient(
            if (isDark) listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.02f))
            else listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.15f))
        )
    }

    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            // press scale read in layer lambda -> no recomposition while pressing
            .graphicsLayer {
                scaleX = pressScale.value
                scaleY = pressScale.value
            }
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = if (isDark) Color.Black else Color(0xFFCBD5E1),
                spotColor = if (isDark) Color.Black else accent.copy(alpha = 0.55f)
            )
            .clip(shape)
            .border(1.dp, borderBrush, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        // Animated gradient surface in its own layer (text/icon are not re-recorded every frame)
        CardAnimatedSurface(
            modifier = Modifier.matchParentSize(),
            topColor = topColor,
            bottomColor = bottomColor,
            accent = accent,
            isDark = isDark,
            index = index,
            ambientPhase = ambientPhase,
            shimmerPhase = shimmerPhase
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = resolvedSubtitleColor
                )
            }
            Surface(
                shape = CircleShape,
                color = bubbleColor,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(52.dp)
                    // gentle float + tilt, layer-property only (no redraw, no recomposition)
                    .graphicsLayer {
                        val p = ambientPhase?.invoke() ?: 0f
                        val a = (p * 3f + index * 0.21f) * TWO_PI
                        translationY = sin(a) * 3.dp.toPx()
                        rotationZ = cos(a) * 4f
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

/* ------------------------------------------------------------------------------------------ */
/*  Private building blocks                                                                    */
/* ------------------------------------------------------------------------------------------ */

/** Card background: base gradient + drifting accent glow + periodic diagonal shimmer sweep. */
@Composable
private fun CardAnimatedSurface(
    modifier: Modifier,
    topColor: Color,
    bottomColor: Color,
    accent: Color,
    isDark: Boolean,
    index: Int,
    ambientPhase: (() -> Float)?,
    shimmerPhase: (() -> Float)?
) {
    Spacer(
        modifier = modifier
            .graphicsLayer { }   // isolates per-frame redraws to this layer
            .drawWithCache {
                val w = size.width
                val h = size.height

                // Built once per size / color change
                val base = Brush.linearGradient(
                    colors = listOf(topColor, bottomColor),
                    start = Offset.Zero,
                    end = Offset(w, h)
                )
                val glowRadius = h * 1.25f
                val glow = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = if (isDark) 0.30f else 0.22f), Color.Transparent),
                    center = Offset.Zero,
                    radius = glowRadius
                )
                val bandW = w * 0.35f
                val shine = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = if (isDark) 0.10f else 0.45f),
                        Color.Transparent
                    ),
                    start = Offset.Zero,
                    end = Offset(bandW, h * 0.6f)
                )

                onDrawBehind {
                    drawRect(base)

                    // Drifting glow (loops seamlessly: integer frequencies)
                    val p = ambientPhase?.invoke() ?: 0f
                    val a = (p + index * 0.17f) * TWO_PI
                    val gx = w * 0.80f + cos(a) * w * 0.08f
                    val gy = h * 0.50f + sin(a * 2f) * h * 0.30f
                    translate(gx, gy) { drawCircle(glow, radius = glowRadius, center = Offset.Zero) }

                    // Shimmer: cascades top -> bottom, sweeps then rests; finite passes only
                    if (shimmerPhase != null) {
                        val local = shimmerPhase() - index * 0.06f
                        val s = local % 1f
                        val sweep = 0.38f
                        if (local >= 0f && local < SHIMMER_PASSES && s < sweep) {
                            val t = FastOutSlowInEasing.transform(s / sweep)
                            val x = -bandW * 1.5f + t * (w + bandW * 3f)
                            translate(left = x) {
                                drawRect(shine, topLeft = Offset(-x, 0f), size = size)
                            }
                        }
                    }
                }
            }
    )
}

/** Soft, slowly moving aurora blobs behind the whole screen. */
@Composable
private fun AnimatedHomeBackground(isDark: Boolean, phase: () -> Float) {
    val base = NeuColors.Background
    Spacer(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { }
            .drawWithCache {
                val r = size.maxDimension * 0.55f
                val blobColors = if (isDark) {
                    listOf(
                        Color(0xFF6366F1).copy(alpha = 0.22f),
                        Color(0xFFEC4899).copy(alpha = 0.14f),
                        Color(0xFF06B6D4).copy(alpha = 0.14f)
                    )
                } else {
                    listOf(
                        Color(0xFF93C5FD).copy(alpha = 0.45f),
                        Color(0xFFF9A8D4).copy(alpha = 0.32f),
                        Color(0xFFC4B5FD).copy(alpha = 0.40f)
                    )
                }
                val blobs = blobColors.map { c ->
                    Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), center = Offset.Zero, radius = r)
                }

                onDrawBehind {
                    drawRect(base)
                    val t = phase() * TWO_PI
                    val w = size.width
                    val h = size.height
                    translate(w * (0.15f + 0.12f * sin(t)), h * (0.12f + 0.06f * cos(t))) {
                        drawCircle(blobs[0], radius = r, center = Offset.Zero)
                    }
                    translate(w * (0.92f + 0.08f * cos(t * 2f)), h * (0.45f + 0.10f * sin(t))) {
                        drawCircle(blobs[1], radius = r, center = Offset.Zero)
                    }
                    translate(w * (0.25f + 0.15f * cos(t)), h * (0.88f + 0.05f * sin(t * 2f))) {
                        drawCircle(blobs[2], radius = r, center = Offset.Zero)
                    }
                }
            }
    )
}

/** Title with a flowing gradient fill, applied in the draw phase via SrcIn (no recomposition). */
@Composable
private fun AnimatedGradientTitle(text: String, isDark: Boolean, phase: () -> Float) {
    val colors = remember(isDark) {
        if (isDark) listOf(Color(0xFFF1F5F9), Color(0xFFA5B4FC), Color(0xFFF9A8D4), Color(0xFFF1F5F9))
        else listOf(Color(0xFF1E293B), Color(0xFF4F46E5), Color(0xFFDB2777), Color(0xFF1E293B))
    }
    Text(
        text = text,
        fontSize = 26.sp,
        fontWeight = FontWeight.ExtraBold,
        color = NeuColors.TextPrimary,   // light value is the original #1E293B (masked by gradient)
        modifier = Modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithCache {
                val span = size.width.coerceAtLeast(1f)
                val brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset.Zero,
                    end = Offset(span, 0f),
                    tileMode = TileMode.Repeated
                )
                onDrawWithContent {
                    drawContent()
                    val x = phase() * 2f * span   // seamless: first color == last color
                    translate(left = x) {
                        drawRect(brush, topLeft = Offset(-x, 0f), size = size, blendMode = BlendMode.SrcIn)
                    }
                }
            }
    )
}

/** Theme toggle with spring press, rotating icon swap and animated container color. */
@Composable
private fun ThemeToggleButton(
    isDarkTheme: Boolean,
    tokens: MinimalTokens,
    onToggle: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.9f)
    val rotation = animateFloatAsState(
        targetValue = if (isDarkTheme) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "themeIconRotation"
    )
    val container by animateColorAsState(tokens.surface, tween(300), label = "themeContainer")
    val borderColor by animateColorAsState(tokens.border, tween(300), label = "themeBorder")
    val tint by animateColorAsState(tokens.textPrimary, tween(300), label = "themeTint")

    Box(
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                scaleX = pressScale.value
                scaleY = pressScale.value
            }
            .clip(CircleShape)
            .background(container)
            .border(1.dp, borderColor, CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = isDarkTheme, animationSpec = tween(250), label = "themeIcon") { dark ->
            Icon(
                imageVector = if (dark) Icons.Default.WbSunny else Icons.Default.NightsStay,
                contentDescription = if (dark) "Switch to light theme" else "Switch to dark theme",
                tint = tint,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = rotation.value }
            )
        }
    }
}

/** Subtle staggered entrance (fade + short rise), layer-only. Minimal: no bounce, no scale. */
@Composable
private fun StaggeredItem(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(index * 50L)
        progress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = (1f - p) * 14.dp.toPx()
        }
    ) {
        content()
    }
}

/**
 * Press-to-shrink with a bouncy release. Collects interactions in a coroutine instead of
 * collectIsPressedAsState(), so pressing never triggers recomposition.
 */
@Composable
private fun rememberPressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.965f
): Animatable<Float, AnimationVector1D> {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> launch {
                    scale.animateTo(pressedScale, spring(stiffness = Spring.StiffnessMedium))
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> launch {
                    scale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 380f))
                }
            }
        }
    }
    return scale
}