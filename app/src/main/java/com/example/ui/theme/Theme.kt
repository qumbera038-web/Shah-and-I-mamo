package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalStudioPalette = compositionLocalOf { WorkspacePaletteCatalog.Default }

object StudioTheme {
    val palette: StudioAdaptivePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalStudioPalette.current
}

private val StudioShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
private fun animatedPalette(target: StudioAdaptivePalette): StudioAdaptivePalette {
    val spec = tween<Color>(durationMillis = 360)
    val canvasTop by animateColorAsState(target.canvasTop, spec, label = "pal_canvas_top")
    val canvasMid by animateColorAsState(target.canvasMid, spec, label = "pal_canvas_mid")
    val canvasBottom by animateColorAsState(target.canvasBottom, spec, label = "pal_canvas_bottom")
    val railNavy by animateColorAsState(target.railNavy, spec, label = "pal_rail_navy")
    val railHighlight by animateColorAsState(target.railHighlight, spec, label = "pal_rail_hl")
    val cardWhite by animateColorAsState(target.cardWhite, spec, label = "pal_card_white")
    val cardSoft by animateColorAsState(target.cardSoft, spec, label = "pal_card_soft")
    val border by animateColorAsState(target.border, spec, label = "pal_border")
    val primary by animateColorAsState(target.primary, spec, label = "pal_primary")
    val secondary by animateColorAsState(target.secondary, spec, label = "pal_secondary")
    val primaryTint by animateColorAsState(target.primaryTint, spec, label = "pal_primary_tint")
    val secondaryTint by animateColorAsState(target.secondaryTint, spec, label = "pal_secondary_tint")
    val ink by animateColorAsState(target.ink, spec, label = "pal_ink")
    val slate by animateColorAsState(target.slate, spec, label = "pal_slate")
    val muted by animateColorAsState(target.muted, spec, label = "pal_muted")

    val night by animateColorAsState(target.night, spec, label = "pal_night")
    val nightTop by animateColorAsState(target.nightTop, spec, label = "pal_night_top")
    val surface by animateColorAsState(target.surface, spec, label = "pal_surface")
    val card by animateColorAsState(target.card, spec, label = "pal_card")
    val cardElevated by animateColorAsState(target.cardElevated, spec, label = "pal_card_elevated")
    val darkBorder by animateColorAsState(target.darkBorder, spec, label = "pal_dark_border")
    val darkPrimary by animateColorAsState(target.darkPrimary, spec, label = "pal_dark_primary")
    val darkPrimaryDim by animateColorAsState(target.darkPrimaryDim, spec, label = "pal_dark_primary_dim")
    val darkSecondary by animateColorAsState(target.darkSecondary, spec, label = "pal_dark_secondary")
    val darkSecondaryDim by animateColorAsState(target.darkSecondaryDim, spec, label = "pal_dark_secondary_dim")
    val darkTertiary by animateColorAsState(target.darkTertiary, spec, label = "pal_dark_tertiary")
    val darkTextPrimary by animateColorAsState(target.darkTextPrimary, spec, label = "pal_dark_txt_p")
    val darkTextSecondary by animateColorAsState(target.darkTextSecondary, spec, label = "pal_dark_txt_s")
    val darkTextMuted by animateColorAsState(target.darkTextMuted, spec, label = "pal_dark_txt_m")

    return StudioAdaptivePalette(
        id = target.id,
        paletteName = target.paletteName,
        canvasTop = canvasTop,
        canvasMid = canvasMid,
        canvasBottom = canvasBottom,
        railNavy = railNavy,
        railHighlight = railHighlight,
        cardWhite = cardWhite,
        cardSoft = cardSoft,
        border = border,
        primary = primary,
        secondary = secondary,
        primaryTint = primaryTint,
        secondaryTint = secondaryTint,
        ink = ink,
        slate = slate,
        muted = muted,
        night = night,
        nightTop = nightTop,
        surface = surface,
        card = card,
        cardElevated = cardElevated,
        darkBorder = darkBorder,
        darkPrimary = darkPrimary,
        darkPrimaryDim = darkPrimaryDim,
        darkSecondary = darkSecondary,
        darkSecondaryDim = darkSecondaryDim,
        darkTertiary = darkTertiary,
        darkTextPrimary = darkTextPrimary,
        darkTextSecondary = darkTextSecondary,
        darkTextMuted = darkTextMuted
    )
}

@Composable
fun ALiRaZaStudioTheme(
    activeWorkspaceId: String? = null,
    dynamicPaletteEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val targetPalette = if (dynamicPaletteEnabled) {
        WorkspacePaletteCatalog.forWorkspace(activeWorkspaceId)
    } else {
        WorkspacePaletteCatalog.Default
    }
    val palette = animatedPalette(targetPalette)

    val dynamicColorScheme = darkColorScheme(
        primary = palette.darkPrimary,
        onPrimary = palette.night,
        primaryContainer = palette.darkPrimaryDim,
        onPrimaryContainer = palette.darkTextPrimary,
        secondary = palette.darkSecondary,
        onSecondary = palette.night,
        secondaryContainer = palette.darkSecondaryDim,
        onSecondaryContainer = palette.darkSecondary,
        tertiary = palette.darkTertiary,
        onTertiary = palette.night,
        background = palette.night,
        onBackground = palette.darkTextPrimary,
        surface = palette.surface,
        onSurface = palette.darkTextPrimary,
        surfaceVariant = palette.card,
        onSurfaceVariant = palette.darkTextSecondary,
        surfaceContainerHigh = palette.cardElevated,
        outline = palette.darkBorder,
        outlineVariant = palette.darkBorder.copy(alpha = 0.5f),
        error = StudioCoral,
        onError = palette.night
    )

    CompositionLocalProvider(LocalStudioPalette provides palette) {
        MaterialTheme(
            colorScheme = dynamicColorScheme,
            typography = StudioTypography,
            shapes = StudioShapes,
            content = content
        )
    }
}
