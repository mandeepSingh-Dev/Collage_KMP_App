package com.oem.collagekmpapp.ui

import androidx.compose.ui.graphics.Color
import com.oem.collagekmpapp.NeuColors

/**
 * Theme-aware colours for the 4 editor screens (Collage, Freestyle, Single Photo, Remove Background).
 *
 * Every function takes the ORIGINAL hard-coded light colour and returns it unchanged in Light mode,
 * so Light mode looks exactly as before. In Dark mode it returns the matching NeuColors token.
 * Reading NeuColors.isDark here is a snapshot-state read -> the screens recompose when the theme changes.
 *
 * Only UI chrome (panels, tool bars, chips, labels, borders) uses these. Canvas content, user colour
 * palettes, drawing, photo frames and exported images keep their exact colours.
 */
internal object EditorColors {
    private val dark: Boolean get() = NeuColors.isDark

    /** Tool bar / photo strip / white cards in the bottom area (light: White). */
    fun toolbar(light: Color): Color = if (dark) NeuColors.Surface else light

    /** Tool sub-panel background (light: #F8FAFC). */
    fun panel(light: Color): Color = if (dark) NeuColors.Background else light

    /** Area around the canvas, dividers, placeholders (light: #E2E8F0). */
    fun canvas(light: Color): Color = if (dark) NeuColors.Background else light

    /** Unselected chip / pill (light: #F1F5F9). */
    fun chip(light: Color): Color = if (dark) Color.White.copy(alpha = 0.08f) else light

    /** Selected chip / pill fill (light: #0F172A, with white text). */
    fun chipSelected(light: Color): Color = if (dark) NeuColors.Accent else light

    /** Selected tool / tile highlight (light: #EFF6FF / #DBEAFE). */
    fun selected(light: Color): Color = if (dark) NeuColors.Accent.copy(alpha = 0.18f) else light

    /** Hairline borders and disabled tints (light: #CBD5E1). */
    fun border(light: Color): Color = if (dark) Color.White.copy(alpha = 0.14f) else light

    /** Headings / main labels (light: #0F172A, #1E293B). */
    fun primary(light: Color): Color = if (dark) NeuColors.TextPrimary else light

    /** Secondary labels and icons (light: #334155, #475569, #64748B, #94A3B8). */
    fun secondary(light: Color): Color = if (dark) NeuColors.TextSecondary else light
}