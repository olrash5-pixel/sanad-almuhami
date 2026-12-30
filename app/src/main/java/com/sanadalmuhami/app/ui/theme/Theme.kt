package com.sanadalmuhami.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val DeepEspresso = Color(0xFF2B2118)
val WarmGold = Color(0xFFC59B27)
val CreamBackground = Color(0xFFFBF8F2)
val CardSurface = Color(0xFFFFFFFF)
val SoftGoldContainer = Color(0xFFF6EED4)
val VerifiedGreen = Color(0xFF2E7D32)
val MutedText = Color(0xFF6B5F53)
val BorderColor = Color(0xFFE6DDD0)

private val SanadColorScheme = lightColorScheme(
    primary = DeepEspresso,
    onPrimary = Color.White,
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = DeepEspresso,
    secondary = WarmGold,
    onSecondary = Color.White,
    background = CreamBackground,
    onBackground = DeepEspresso,
    surface = CardSurface,
    onSurface = DeepEspresso,
    outline = BorderColor
)

@Composable
fun SanadAlMuhamiTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = SanadColorScheme,
            content = content
        )
    }
}
