package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.domain.model.AppLanguage
import com.example.domain.model.ColorPalettePreset
import com.example.domain.model.ThemeMode

@Immutable
data class SemanticColors(
    val warningContent: Color,
    val warningContainer: Color,
    val successContent: Color,
    val successContainer: Color
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        warningContent = StatusWarningLight,
        warningContainer = StatusWarningBgLight,
        successContent = StatusSuccessLight,
        successContainer = StatusSuccessBgLight
    )
}

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }

private val EmeraldLightScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = EmeraldOnPrimaryLight,
    primaryContainer = EmeraldPrimaryContainerLight,
    onPrimaryContainer = EmeraldOnPrimaryContainerLight,
    secondary = EmeraldSecondaryLight,
    onSecondary = EmeraldOnSecondaryLight,
    secondaryContainer = EmeraldSecondaryContainerLight,
    onSecondaryContainer = EmeraldOnSecondaryContainerLight,
    tertiary = EmeraldTertiaryLight,
    onTertiary = EmeraldOnTertiaryLight,
    tertiaryContainer = EmeraldTertiaryContainerLight,
    onTertiaryContainer = EmeraldOnTertiaryContainerLight,
    background = EmeraldBgLight,
    onBackground = EmeraldOnSurfaceLight,
    surface = EmeraldSurfaceLight,
    onSurface = EmeraldOnSurfaceLight,
    surfaceVariant = EmeraldSurfaceVariantLight,
    onSurfaceVariant = EmeraldOnSurfaceVariantLight,
    outline = EmeraldOutlineLight,
    outlineVariant = EmeraldOutlineVariantLight
)

private val EmeraldDarkScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldPrimaryContainerDark,
    onPrimaryContainer = EmeraldOnPrimaryContainerDark,
    secondary = EmeraldSecondaryDark,
    onSecondary = EmeraldOnSecondaryDark,
    secondaryContainer = EmeraldSecondaryContainerDark,
    onSecondaryContainer = EmeraldOnSecondaryContainerDark,
    tertiary = EmeraldTertiaryDark,
    onTertiary = EmeraldOnTertiaryDark,
    tertiaryContainer = EmeraldTertiaryContainerDark,
    onTertiaryContainer = EmeraldOnTertiaryContainerDark,
    background = EmeraldBgDark,
    onBackground = EmeraldOnSurfaceDark,
    surface = EmeraldSurfaceDark,
    onSurface = EmeraldOnSurfaceDark,
    surfaceVariant = EmeraldSurfaceVariantDark,
    onSurfaceVariant = EmeraldOnSurfaceVariantDark,
    outline = EmeraldOutlineDark,
    outlineVariant = EmeraldOutlineVariantDark
)

private val CobaltLightScheme = lightColorScheme(
    primary = CobaltPrimaryLight,
    onPrimary = CobaltOnPrimaryLight,
    primaryContainer = CobaltPrimaryContainerLight,
    onPrimaryContainer = CobaltOnPrimaryContainerLight,
    secondary = CobaltSecondaryLight,
    onSecondary = CobaltOnSecondaryLight,
    secondaryContainer = CobaltSecondaryContainerLight,
    onSecondaryContainer = CobaltOnSecondaryContainerLight,
    background = CobaltBgLight,
    onBackground = CobaltOnSurfaceLight,
    surface = CobaltSurfaceLight,
    onSurface = CobaltOnSurfaceLight,
    surfaceVariant = CobaltSurfaceVariantLight,
    onSurfaceVariant = CobaltOnSurfaceVariantLight
)

private val CobaltDarkScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltPrimaryContainerDark,
    onPrimaryContainer = CobaltOnPrimaryContainerDark,
    secondary = CobaltSecondaryDark,
    onSecondary = CobaltOnSecondaryDark,
    secondaryContainer = CobaltSecondaryContainerDark,
    onSecondaryContainer = CobaltOnSecondaryContainerDark,
    background = CobaltBgDark,
    onBackground = CobaltOnSurfaceDark,
    surface = CobaltSurfaceDark,
    onSurface = CobaltOnSurfaceDark,
    surfaceVariant = CobaltSurfaceVariantDark,
    onSurfaceVariant = CobaltOnSurfaceVariantDark
)

private val AmberLightScheme = lightColorScheme(
    primary = AmberPrimaryLight,
    onPrimary = AmberOnPrimaryLight,
    primaryContainer = AmberPrimaryContainerLight,
    onPrimaryContainer = AmberOnPrimaryContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = AmberOnSecondaryLight,
    secondaryContainer = AmberSecondaryContainerLight,
    onSecondaryContainer = AmberOnSecondaryContainerLight,
    background = AmberBgLight,
    onBackground = AmberOnSurfaceLight,
    surface = AmberSurfaceLight,
    onSurface = AmberOnSurfaceLight,
    surfaceVariant = AmberSurfaceVariantLight,
    onSurfaceVariant = AmberOnSurfaceVariantLight
)

private val AmberDarkScheme = darkColorScheme(
    primary = AmberPrimaryDark,
    onPrimary = AmberOnPrimaryDark,
    primaryContainer = AmberPrimaryContainerDark,
    onPrimaryContainer = AmberOnPrimaryContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = AmberOnSecondaryDark,
    secondaryContainer = AmberSecondaryContainerDark,
    onSecondaryContainer = AmberOnSecondaryContainerDark,
    background = AmberBgDark,
    onBackground = AmberOnSurfaceDark,
    surface = AmberSurfaceDark,
    onSurface = AmberOnSurfaceDark,
    surfaceVariant = AmberSurfaceVariantDark,
    onSurfaceVariant = AmberOnSurfaceVariantDark
)

private fun resolveColorScheme(
    preset: ColorPalettePreset,
    darkTheme: Boolean,
    dynamicScheme: ColorScheme?
): ColorScheme = when (preset) {
    ColorPalettePreset.DYNAMIC -> dynamicScheme ?: if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
    ColorPalettePreset.BLUEPRINT_COBALT -> if (darkTheme) CobaltDarkScheme else CobaltLightScheme
    ColorPalettePreset.BENCH_AMBER -> if (darkTheme) AmberDarkScheme else AmberLightScheme
    ColorPalettePreset.PCB_EMERALD -> if (darkTheme) EmeraldDarkScheme else EmeraldLightScheme
}

@Composable
fun SmdToolkitTheme(
    language: AppLanguage = AppLanguage.ENGLISH,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    palettePreset: ColorPalettePreset = ColorPalettePreset.PCB_EMERALD,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val dynamicScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    val colorScheme = resolveColorScheme(palettePreset, darkTheme, dynamicScheme)
    val semantics = if (darkTheme) {
        SemanticColors(
            warningContent = StatusWarningDark,
            warningContainer = StatusWarningBgDark,
            successContent = StatusSuccessDark,
            successContainer = StatusSuccessBgDark
        )
    } else {
        SemanticColors(
            warningContent = StatusWarningLight,
            warningContainer = StatusWarningBgLight,
            successContent = StatusSuccessLight,
            successContainer = StatusSuccessBgLight
        )
    }

    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = buildAppTypography(language)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalSemanticColors provides semantics,
        LocalAppLanguage provides language
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content
        )
    }
}
