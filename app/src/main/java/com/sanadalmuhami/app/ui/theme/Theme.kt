package com.sanadalmuhami.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sanadalmuhami.app.R

val DeepEspresso = Color(0xFF2B2118)
val WarmGold = Color(0xFFC59B27)
val CreamBackground = Color(0xFFFBF8F2)
val CardSurface = Color(0xFFFFFFFF)
val SoftGoldContainer = Color(0xFFF6EED4)
val VerifiedGreen = Color(0xFF2E7D32)
val MutedText = Color(0xFF6B5F53)
val BorderColor = Color(0xFFE6DDD0)

val DarkBackground = Color(0xFF16110D)
val DarkSurface = Color(0xFF221A14)
val DarkGoldContainer = Color(0xFF3A2E1A)

val IBMPlexSansArabic = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

private val BaseTypography = Typography()

val SanadTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = IBMPlexSansArabic),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = IBMPlexSansArabic),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = IBMPlexSansArabic),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = IBMPlexSansArabic),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = IBMPlexSansArabic),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = IBMPlexSansArabic),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = IBMPlexSansArabic, fontWeight = FontWeight.Bold),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = IBMPlexSansArabic, fontWeight = FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = IBMPlexSansArabic, fontWeight = FontWeight.Medium),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = IBMPlexSansArabic),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = IBMPlexSansArabic),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = IBMPlexSansArabic),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = IBMPlexSansArabic, fontWeight = FontWeight.SemiBold),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = IBMPlexSansArabic, fontWeight = FontWeight.Medium),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = IBMPlexSansArabic)
)

private val SanadLightColorScheme = lightColorScheme(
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

private val SanadDarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = DarkBackground,
    primaryContainer = DarkGoldContainer,
    onPrimaryContainer = CreamBackground,
    secondary = WarmGold,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = CreamBackground,
    surface = DarkSurface,
    onSurface = CreamBackground,
    outline = Color(0xFF3E3126)
)

@Composable
fun SanadAlMuhamiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SanadDarkColorScheme else SanadLightColorScheme
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SanadTypography,
            content = content
        )
    }
}

@Composable
fun ProBadge(label: String = "برو") {
    val goldGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFB8860B),
            Color(0xFFF3D27A),
            Color(0xFFC59B27)
        )
    )
    Row(
        modifier = Modifier
            .background(brush = goldGradient, shape = RoundedCornerShape(50))
            .border(width = 0.8.dp, color = Color(0xFFFFF0B8), shape = RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.WorkspacePremium,
            contentDescription = label,
            tint = DeepEspresso,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            color = DeepEspresso,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
fun FounderBadge(label: String = "مؤسس") {
    Row(
        modifier = Modifier
            .background(Color(0xFF3E2723), shape = RoundedCornerShape(50))
            .border(width = 0.8.dp, color = WarmGold, shape = RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "★",
            color = WarmGold,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            color = Color(0xFFFFF8E1),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
