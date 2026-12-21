package com.foodloop.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import foodloop.shared.generated.resources.Res
import foodloop.shared.generated.resources.poppins_bold
import foodloop.shared.generated.resources.poppins_light
import foodloop.shared.generated.resources.poppins_medium
import foodloop.shared.generated.resources.poppins_regular
import org.jetbrains.compose.resources.Font

object FL {
    val Navy = Color(0xFF0F2A44)
    val Ink = Color(0xFF111827)
    val Muted = Color(0xFF6B7280)
    val Line = Color(0xFFE5E7EB)
    val Soft = Color(0xFFF5F6F8)
    val Page = Color(0xFFF1F4F8)
    val OnNavyMuted = Color(0xFFB8C4D6)
    val White = Color(0xFFFFFFFF)
    val Red = Color(0xFFDC2626)
    val Amber = Color(0xFFD97706)
    val Yellow = Color(0xFFCA8A04)
    val Green = Color(0xFF16A34A)
}

@Composable
private fun poppins(): FontFamily = FontFamily(
    Font(Res.font.poppins_light, FontWeight.Light),
    Font(Res.font.poppins_regular, FontWeight.Normal),
    Font(Res.font.poppins_medium, FontWeight.Medium),
    Font(Res.font.poppins_medium, FontWeight.SemiBold),
    Font(Res.font.poppins_bold, FontWeight.Bold),
)

@Composable
fun FoodLoopTheme(content: @Composable () -> Unit) {
    val family = poppins()
    val base = Typography()
    fun TextStyle.p() = copy(fontFamily = family)

    val typography = Typography(
        displayLarge = base.displayLarge.p(),
        displayMedium = base.displayMedium.p(),
        displaySmall = base.displaySmall.p(),
        headlineLarge = base.headlineLarge.p(),
        headlineMedium = base.headlineMedium.p(),
        headlineSmall = base.headlineSmall.p(),
        titleLarge = base.titleLarge.p().copy(fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.p().copy(fontWeight = FontWeight.Medium),
        titleSmall = base.titleSmall.p(),
        bodyLarge = base.bodyLarge.p(),
        bodyMedium = base.bodyMedium.p(),
        bodySmall = base.bodySmall.p(),
        labelLarge = base.labelLarge.p(),
        labelMedium = base.labelMedium.p(),
        labelSmall = base.labelSmall.p(),
    )

    val colors = lightColorScheme(
        primary = FL.Navy,
        onPrimary = FL.White,
        primaryContainer = FL.Soft,
        onPrimaryContainer = FL.Ink,
        secondary = FL.Navy,
        onSecondary = FL.White,
        secondaryContainer = FL.Soft,
        onSecondaryContainer = FL.Ink,
        tertiary = FL.Navy,
        onTertiary = FL.White,
        background = FL.White,
        onBackground = FL.Ink,
        surface = FL.White,
        onSurface = FL.Ink,
        surfaceVariant = FL.Soft,
        onSurfaceVariant = FL.Muted,
        surfaceTint = FL.White,
        outline = FL.Line,
        outlineVariant = FL.Line,
        error = FL.Red,
        surfaceContainerLowest = FL.White,
        surfaceContainerLow = FL.White,
        surfaceContainer = FL.White,
        surfaceContainerHigh = FL.White,
        surfaceContainerHighest = FL.Soft,
    )

    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
