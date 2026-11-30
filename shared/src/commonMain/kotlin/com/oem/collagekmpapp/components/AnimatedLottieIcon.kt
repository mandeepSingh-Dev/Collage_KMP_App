package com.oem.collagekmpapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import collagekmpapp.shared.generated.resources.Res
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.animateLottieCompositionAsState
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter

/**
 * Plays a Lottie JSON that lives in Compose Resources (commonMain/composeResources/files/...).
 *
 * States, so there is never a blank flash or a crash:
 *  - loading  -> [placeholder] (draw something that matches the animation's first frame)
 *  - ready    -> the animation
 *  - failed   -> [fallback] (file missing / unreadable)
 *
 * @param resourcePath path inside composeResources, e.g. "files/collage_icon_animation.json"
 * @param iterations   [Compottie.IterateForever] (default) or a number of plays; the last frame is held when it ends
 * @param isPlaying    pause / resume
 */
@Composable
fun AnimatedLottieIcon(
    resourcePath: String,
    modifier: Modifier = Modifier,
    iterations: Int = Compottie.IterateForever,
    isPlaying: Boolean = true,
    contentScale: ContentScale = ContentScale.Fit,
    alignment: Alignment = Alignment.Center,
    contentDescription: String? = null,
    placeholder: @Composable () -> Unit = {},
    fallback: @Composable () -> Unit = {}
) {
    // Read the file ourselves so a missing / unreadable resource becomes `failed` instead of an exception.
    var json by remember(resourcePath) { mutableStateOf<String?>(null) }
    var failed by remember(resourcePath) { mutableStateOf(false) }
    LaunchedEffect(resourcePath) {
        try {
            json = Res.readBytes(resourcePath).decodeToString()
        } catch (e: Exception) {
            failed = true
        }
    }

    Box(modifier, contentAlignment = Alignment.Center) {
        val text = json
        when {
            failed -> fallback()
            text == null -> placeholder()
            else -> key(text) {
                LottieBody(text, iterations, isPlaying, contentScale, alignment, contentDescription, placeholder)
            }
        }
    }
}

@Composable
private fun LottieBody(
    json: String,
    iterations: Int,
    isPlaying: Boolean,
    contentScale: ContentScale,
    alignment: Alignment,
    contentDescription: String?,
    placeholder: @Composable () -> Unit
) {
    val composition by rememberLottieComposition { LottieCompositionSpec.JsonString(json) }
    if (composition == null) {
        placeholder()   // parsing is async; keep the placeholder up until the first frame is ready
        return
    }
    val progress by animateLottieCompositionAsState(
        composition = composition,
        isPlaying = isPlaying,
        iterations = iterations
    )
    Image(
        painter = rememberLottiePainter(composition = composition, progress = { progress }),
        contentDescription = contentDescription,
        contentScale = contentScale,
        alignment = alignment,
        modifier = Modifier.fillMaxSize()
    )
}