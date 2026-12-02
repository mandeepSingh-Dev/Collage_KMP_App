package com.oem.collagekmpapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.oem.collagekmpapp.AppSettings
import com.oem.collagekmpapp.OverlayMetrics
import com.oem.collagekmpapp.UnifiedExportScreen
import com.oem.collagekmpapp.model.*
import com.oem.collagekmpapp.rememberImageSharer

data class QualityPreset(val title: String, val size: String)
data class ShareApp(val name: String, val color: Color, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportShareScreen(
    project: CollageProject? = null,
    layoutId: String = "2_grid",
    selectedPhotos: List<String>,
    slots: List<Slot> = emptyList(),
    spacingDp: Float = 8f,
    outerSpacingDp: Float = 12f,
    cornerRadiusDp: Float = 22f,
    filterPreset: String = "Original",
    filterIntensity: Float = 0f,
    backgroundPhoto: String? = null,
    backgroundFade: Float = 0f,
    backgroundColor: Color = Color.White,
    backgroundGradientColors: List<Color> = emptyList(),
    aspectRatioWidth: Float = 1f,
    aspectRatioHeight: Float = 1f,
    adjustValues: Map<String, Float> = emptyMap(),
    overlayItems: List<OverlayItem> = emptyList(),
    drawStrokes: List<DrawStroke> = emptyList(),
    collageText: String = "",
    textColor: Color = Color.White,
    selectedFont: String = "Modern",
    textOffset: androidx.compose.ui.geometry.Offset = androidx.compose.ui.geometry.Offset.Zero,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onCreateAnother: () -> Unit
) {
    com.oem.collagekmpapp.LogScreenFile("ExportShareScreen.kt")
    val sharer = rememberImageSharer()

    val resolvedProject = remember(
        project, layoutId, selectedPhotos, slots, spacingDp, outerSpacingDp, cornerRadiusDp,
        filterPreset, filterIntensity, backgroundPhoto, backgroundFade, backgroundColor,
        backgroundGradientColors, aspectRatioWidth, aspectRatioHeight, adjustValues,
        overlayItems, drawStrokes, collageText, textColor, selectedFont, textOffset
    ) {
        project ?: CollageProject(
            layoutId = layoutId,
            slots = slots,
            photos = selectedPhotos.map { PhotoTransform(uri = it) },
            aspectRatioWidth = aspectRatioWidth,
            aspectRatioHeight = aspectRatioHeight,
            outerSpacingRatio = outerSpacingDp / 320f,
            innerSpacingRatio = spacingDp / 320f,
            cornerRadiusRatio = cornerRadiusDp / 320f,
            backgroundColorLong = backgroundColor.toArgb().toLong(),
            backgroundGradientColors = backgroundGradientColors.map { it.toArgb().toLong() },
            backgroundPhotoUri = backgroundPhoto,
            backgroundFade = backgroundFade,
            filterPreset = filterPreset,
            filterIntensity = filterIntensity,
            adjustValues = adjustValues,
            overlays = overlayItems.map { item ->
                val nx = 0.5f + (item.offset.x / 320f)
                val ny = 0.5f + (item.offset.y / 320f)
                when (item) {
                    is OverlayItem.Emoji -> ProjectOverlayItem.Emoji(item.id, item.emoji, nx, ny, item.rotation, item.scale)
                    is OverlayItem.Photo -> ProjectOverlayItem.Photo(item.id, item.uri, nx, ny, item.rotation, item.scale)
                    is OverlayItem.Text -> ProjectOverlayItem.Emoji(item.id, item.text, nx, ny, item.rotation, item.scale)
                }
            },
            textLayers = if (collageText.isNotBlank()) listOf(
                ProjectTextLayer(
                    text = collageText,
                    x = 0.5f + (textOffset.x / 320f),
                    y = 0.5f + (textOffset.y / 320f),
                    fontName = selectedFont,
                    colorLong = textColor.toArgb().toLong()
                )
            ) else emptyList(),
            drawStrokes = drawStrokes.map { stroke ->
                NormalizedDrawStroke(
                    points = stroke.points.map { pt -> NormalizedPoint(pt.x / 320f, pt.y / 320f) },
                    colorLong = stroke.color.toArgb().toLong(),
                    strokeWidthRatio = stroke.strokeWidth / 320f,
                    isEraser = stroke.isEraser
                )
            }
        )
    }

    val previewCardWidthDp = 220.dp
    val previewCardHeightDp = previewCardWidthDp * (resolvedProject.aspectRatioHeight / resolvedProject.aspectRatioWidth)

    // The Export & Share UI now lives in the shared UnifiedExportScreen (same screen for every editor).
    UnifiedExportScreen(
        previewAspect = resolvedProject.aspectRatioWidth / resolvedProject.aspectRatioHeight,
        previewWidth = previewCardWidthDp,
        shareFallbackUri = selectedPhotos.firstOrNull() ?: "",
        onHome = onHome,
        onBack = onBack,
        onExport = { longSide, format, onResult ->
            sharer.saveProject(
                project = resolvedProject,
                quality = AppSettings.qualityLabelFor(longSide),
                format = format,
                onSuccess = { uri -> onResult(Result.success(uri)) },
                onError = { err -> onResult(Result.failure(err)) }
            )
        }
    ) {
        // Collage preview: the styled collage drawn like the editor canvas, re-laid out at the preview size.
        // Layer order = editor: background (gradient / colour) -> background photo -> fade -> collage grid
        // (outer spacing, inner spacing, corner radius, filter, adjustments, photo pan / zoom) -> doodles
        // -> stickers -> text. Sticker / text sizes use the same 360-unit reference as the editor and the
        // exporter (OverlayMetrics), so they match the saved image. Preview only - onExport is untouched.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val density = LocalDensity.current
            val pwPx = constraints.maxWidth.toFloat()
            val phPx = constraints.maxHeight.toFloat()
            val pwDp = maxWidth
            val refUnitPx = if (pwPx > 0f) pwPx / OverlayMetrics.REF_WIDTH else density.density
            fun refDp(v: Float) = with(density) { (v * refUnitPx).toDp() }
            fun refSp(v: Float) = with(density) { (v * refUnitPx).toSp() }

            // 1) background gradient / colour (full bleed)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (resolvedProject.backgroundGradientColors.isNotEmpty()) androidx.compose.ui.graphics.Brush.linearGradient(resolvedProject.backgroundGradientColors.map { Color(it.toInt()) })
                        else androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(resolvedProject.backgroundColorLong.toInt()), Color(resolvedProject.backgroundColorLong.toInt())))
                    )
            )
            // 2) background photo (full bleed, like the editor)
            if (resolvedProject.backgroundPhotoUri != null) {
                AsyncImage(
                    model = resolvedProject.backgroundPhotoUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            // 3) fade
            if (resolvedProject.backgroundFade > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = (resolvedProject.backgroundFade / 100f) * 0.7f))
                )
            }

            // 4) the collage grid inside the outer spacing (ratios are relative to the canvas width)
            Box(Modifier.fillMaxSize().padding(pwDp * resolvedProject.outerSpacingRatio)) {
                RenderCollageLayout(
                    layoutId = resolvedProject.layoutId,
                    photos = selectedPhotos,
                    spacing = pwDp * resolvedProject.innerSpacingRatio,
                    cornerRadius = pwDp * resolvedProject.cornerRadiusRatio,
                    filterPreset = resolvedProject.filterPreset,
                    filterIntensity = resolvedProject.filterIntensity,
                    glitterCard = "Glitz",
                    glitterDensity = 0f,
                    adjustValues = resolvedProject.adjustValues,     // colour adjustments were missing in the old preview
                    isDrawingMode = false,
                    slots = resolvedProject.slots,
                    canvasWidthPx = pwPx,
                    photoTransforms = resolvedProject.photos.mapIndexed { idx, p -> idx to p }.toMap(),
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 5) freehand doodles (normalized to the full canvas)
            if (resolvedProject.drawStrokes.isNotEmpty()) {
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val cw = size.width
                    val ch = size.height
                    resolvedProject.drawStrokes.forEach { stroke ->
                        if (stroke.points.size > 1 && !stroke.isEraser) {
                            val path = androidx.compose.ui.graphics.Path().apply {
                                val first = stroke.points.first()
                                moveTo(first.x * cw, first.y * ch)
                                for (i in 1 until stroke.points.size) {
                                    lineTo(stroke.points[i].x * cw, stroke.points[i].y * ch)
                                }
                            }
                            drawPath(
                                path = path,
                                color = Color(stroke.colorLong.toInt()),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = stroke.strokeWidthRatio * cw,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                    join = androidx.compose.ui.graphics.StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }

            // 6) stickers (emoji / photo) in the editor's pill, centred on their normalized position
            resolvedProject.overlays.forEach { item ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(((item.x - 0.5f) * pwPx).roundToInt(), ((item.y - 0.5f) * phPx).roundToInt()) }
                        .graphicsLayer(rotationZ = item.rotation, scaleX = item.scale, scaleY = item.scale)
                        .background(Color.Black.copy(alpha = OverlayMetrics.PILL_ALPHA), RoundedCornerShape(refDp(OverlayMetrics.PILL_RADIUS)))
                        .padding(refDp(OverlayMetrics.PILL_PAD))
                ) {
                    when (item) {
                        is ProjectOverlayItem.Emoji -> Text(text = item.emoji, fontSize = refSp(OverlayMetrics.EMOJI_FONT))
                        is ProjectOverlayItem.Photo -> AsyncImage(
                            model = item.uri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(refDp(OverlayMetrics.PHOTO_SIZE))
                                .clip(RoundedCornerShape(refDp(OverlayMetrics.PHOTO_RADIUS)))
                        )
                    }
                }
            }

            // 7) text layers with their real font, colour, size ratio, rotation and scale
            resolvedProject.textLayers.forEach { textLayer ->
                val col = Color(textLayer.colorLong.toInt())
                val size = with(density) { (textLayer.fontSizeRatio * pwPx).toSp() }
                val style = when (textLayer.fontName) {
                    "Script" -> TextStyle(fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold, fontSize = size, color = col)
                    "Bold" -> TextStyle(fontWeight = FontWeight.Bold, fontSize = size, color = col)
                    "Retro" -> TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = size, color = col)
                    "Serif" -> TextStyle(fontFamily = FontFamily.Serif, fontSize = size, color = col)
                    "Neon" -> TextStyle(fontWeight = FontWeight.Bold, fontSize = size, color = col,
                        shadow = Shadow(color = col, blurRadius = OverlayMetrics.NEON_BLUR * refUnitPx))
                    else -> TextStyle(fontWeight = FontWeight.Medium, fontSize = size, color = col)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset { IntOffset(((textLayer.x - 0.5f) * pwPx).roundToInt(), ((textLayer.y - 0.5f) * phPx).roundToInt()) }
                        .graphicsLayer(rotationZ = textLayer.rotation, scaleX = textLayer.scale, scaleY = textLayer.scale)
                        .background(Color.Black.copy(alpha = OverlayMetrics.PILL_ALPHA), RoundedCornerShape(refDp(OverlayMetrics.PILL_RADIUS)))
                        .padding(refDp(OverlayMetrics.PILL_PAD))
                ) {
                    Text(text = textLayer.text, style = style, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}