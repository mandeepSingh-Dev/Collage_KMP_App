package com.oem.collagekmpapp.firebase

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.oem.collagekmpapp.rememberKeyValueStore

@Composable
fun ForceUpdateCheck(
    currentVersionCode: Int = 1
) {
    val remoteConfigManager = rememberRemoteConfig()
    val keyValueStore = rememberKeyValueStore()
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    var isDismissedInSession by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    val onCloseApp = rememberAppCloser()

    // Increment and store app open count on every app launch
    val currentOpenCount = remember {
        val prevCount = keyValueStore.getString("app_open_count", "0").toIntOrNull() ?: 0
        val newCount = prevCount + 1
        keyValueStore.putString("app_open_count", newCount.toString())
        newCount
    }

    LaunchedEffect(Unit) {
        remoteConfigManager.fetchAndCheckUpdate(currentVersionCode) { info ->
            if (info.hasUpdate) {
                updateInfo = info
            }
        }
    }

    val info = updateInfo
    if (info != null && info.hasUpdate && !isDismissedInSession) {
        val lastDismissedVersion = keyValueStore.getString("opt_update_dismissed_version", "")
        val lastDismissedOpenCount = keyValueStore.getString("opt_update_dismissed_open_count", "0").toIntOrNull() ?: 0
        val opensSinceDismissal = currentOpenCount - lastDismissedOpenCount
        val interval = info.optionalUpdateOpenInterval.coerceAtLeast(1)

        // Skip optional update dialog if user tapped "Maybe Later" and less than `interval` app opens have passed
        val isOptionalDismissedRecently = !info.forceUpdate &&
                (info.latestVersion == lastDismissedVersion) &&
                (opensSinceDismissal < interval)

        if (!isOptionalDismissedRecently) {
            PremiumForceUpdateDialog(
                isForced = info.forceUpdate,
                message = info.updateMessage.ifBlank {
                    if (info.forceUpdate) {
                        "A newer, faster version of Collage Studio is ready with fresh grid layouts and export upgrades."
                    } else {
                        "A new update for Collage Studio is available with fresh features and performance improvements."
                    }
                },
                onUpdateClick = {
                    if (info.updateUrl.isNotBlank()) {
                        try {
                            uriHandler.openUri(info.updateUrl)
                        } catch (_: Exception) {
                        }
                    }
                },
                onCloseApp = {
                    if (info.forceUpdate) {
                        onCloseApp()
                    } else {
                        // Persist dismissal app open count & version so optional dialog doesn't spam user on every launch
                        keyValueStore.putString("opt_update_dismissed_version", info.latestVersion)
                        keyValueStore.putString("opt_update_dismissed_open_count", currentOpenCount.toString())
                        isDismissedInSession = true
                    }
                }
            )
        }
    }
}

@Composable
fun PremiumForceUpdateDialog(
    message: String,
    onUpdateClick: () -> Unit,
    onCloseApp: () -> Unit,
    isForced: Boolean = true
) {
    val haptics = LocalHapticFeedback.current
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // 1. Entrance spring pop & fade
    val cardScale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.84f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dialogScale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "dialogAlpha"
    )

    // 2. Infinite ambient animations (halo spin, rocket float, CTA shimmer)
    val infiniteTransition = rememberInfiniteTransition(label = "forceUpdateInfinite")

    val haloAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "haloAngle"
    )

    val rocketFloatY by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rocketFloat"
    )

    val shimmerProgress by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ctaShimmer"
    )

    // Press feedback states
    val updateInteraction = remember { MutableInteractionSource() }
    val isUpdatePressed by updateInteraction.collectIsPressedAsState()
    val updateScale by animateFloatAsState(
        targetValue = if (isUpdatePressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "updateScale"
    )

    val closeInteraction = remember { MutableInteractionSource() }
    val isClosePressed by closeInteraction.collectIsPressedAsState()
    val closeScale by animateFloatAsState(
        targetValue = if (isClosePressed) 0.90f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "closeScale"
    )

    Dialog(
        onDismissRequest = {
            if (!isForced) {
                onCloseApp()
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isForced,
            dismissOnClickOutside = !isForced,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            // Main White Card with Multi-Layered Outer Drop Shadows & Top Inner Specular Highlight
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cardScale
                        scaleY = cardScale
                        alpha = cardAlpha
                    }
                    // Layer 1: Deep ambient elevation shadow
                    .shadow(
                        elevation = 28.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = Color(0x260F172A),
                        spotColor = Color(0x332563EB)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFF8FAFC)
                            )
                        )
                    )
                    // Subtle inner top-edge highlight + bottom inner depth
                    .innerEdgeDepth(cornerRadius = 28.dp)
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White,
                                Color(0xFFE2E8F0)
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
            ) {
                // Soft pastel mesh glow at top of card
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF3B82F6).copy(alpha = 0.12f),
                                Color(0xFF06B6D4).copy(alpha = 0.05f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.38f),
                            radius = size.width * 0.55f
                        ),
                        radius = size.width * 0.55f,
                        center = Offset(size.width * 0.5f, size.height * 0.38f)
                    )
                }

                // Top-Right Close App Button (Exits the app completely)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(34.dp)
                        .graphicsLayer {
                            scaleX = closeScale
                            scaleY = closeScale
                        }
                        .shadow(
                            elevation = 4.dp,
                            shape = CircleShape,
                            ambientColor = Color(0x140F172A),
                            spotColor = Color(0x1F0F172A)
                        )
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                        .innerEdgeDepth(cornerRadius = 17.dp, darkAlpha = 0.08f)
                        .border(1.dp, Color(0xFFE2E8F0), CircleShape)
                        .clickable(
                            interactionSource = closeInteraction,
                            indication = null
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onCloseApp()
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close App",
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // Animated Hero Badge with Rotating Gradient Halo + Inner Shadow Well
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(96.dp)
                    ) {
                        // Rotating dashed gradient ring
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            rotate(haloAngle) {
                                drawCircle(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(
                                            Color(0xFF2563EB),
                                            Color(0xFF06B6D4),
                                            Color(0xFFA855F7).copy(alpha = 0.4f),
                                            Color.Transparent,
                                            Color(0xFF2563EB)
                                        )
                                    ),
                                    radius = size.minDimension / 2f - 2.dp.toPx(),
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                            }
                        }

                        // Outer recessed white ring with inner shadow
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF))
                                .innerEdgeDepth(cornerRadius = 40.dp, darkAlpha = 0.14f)
                        ) {
                            // Inner glowing gradient core
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(62.dp)
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = CircleShape,
                                        spotColor = Color(0x662563EB)
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF1D4ED8),
                                                Color(0xFF0284C7),
                                                Color(0xFF06B6D4)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
                                        ),
                                        shape = CircleShape
                                    )
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RocketLaunch,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .graphicsLayer {
                                            translationY = rocketFloatY.dp.toPx()
                                        }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Version / Required Pill Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isForced) Color(0xFFDBEAFE) else Color(0xFFD1FAE5))
                            .border(1.dp, if (isForced) Color(0xFFBFDBFE) else Color(0xFFA7F3D0), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isForced) Color(0xFF2563EB) else Color(0xFF059669),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isForced) com.oem.collagekmpapp.AppStrings.get("update_required") else com.oem.collagekmpapp.AppStrings.get("new_version_available"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = if (isForced) Color(0xFF1D4ED8) else Color(0xFF047857)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title
                    Text(
                        text = com.oem.collagekmpapp.AppStrings.get("new_version_available"),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Remote Config Update Message inside subtle inset panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF1F5F9).copy(alpha = 0.75f))
                            .innerEdgeDepth(cornerRadius = 16.dp, darkAlpha = 0.07f)
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = message,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Primary Gradient Update CTA with Drop Shadow, Inner Highlight & Shimmer Sweep
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .graphicsLayer {
                                scaleX = updateScale
                                scaleY = updateScale
                            }
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = Color(0x332563EB),
                                spotColor = Color(0x552563EB)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF1D4ED8),
                                        Color(0xFF2563EB),
                                        Color(0xFF06B6D4)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.5f), Color.Transparent)
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = updateInteraction,
                                indication = null
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateClick()
                            }
                    ) {
                        // Light shimmer sweep across CTA
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val startX = size.width * shimmerProgress
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.24f),
                                        Color.Transparent
                                    ),
                                    start = Offset(startX, 0f),
                                    end = Offset(startX + size.width * 0.45f, size.height)
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = com.oem.collagekmpapp.AppStrings.get("btn_update_now"),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Explicit Secondary Exit / Skip Text Action
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onCloseApp()
                            }
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isForced) com.oem.collagekmpapp.AppStrings.get("btn_exit_app") else com.oem.collagekmpapp.AppStrings.get("btn_maybe_later"),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws a subtle inner top light reflection and inner bottom depth shadow clipped to [cornerRadius].
 */
private fun Modifier.innerEdgeDepth(
    cornerRadius: Dp,
    darkAlpha: Float = 0.06f,
    lightAlpha: Float = 0.85f
): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val r = cornerRadius.toPx()
        val clipPath = Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = size.width,
                    bottom = size.height,
                    cornerRadius = CornerRadius(r, r)
                )
            )
        }
        // Top inner specular highlight
        drawPath(
            path = clipPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = lightAlpha), Color.Transparent),
                startY = 0f,
                endY = 10.dp.toPx()
            ),
            blendMode = BlendMode.SrcAtop
        )
        // Bottom inner inset shadow
        drawPath(
            path = clipPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color(0xFF0F172A).copy(alpha = darkAlpha)),
                startY = size.height - 10.dp.toPx(),
                endY = size.height
            ),
            blendMode = BlendMode.SrcAtop
        )
    }