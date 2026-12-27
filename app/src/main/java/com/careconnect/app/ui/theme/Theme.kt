package com.careconnect.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val WarmCream = Color(0xFFFAF7F2)
val CardWhite = Color(0xFFFFFFFF)
val DeepNavy = Color(0xFF1E2A38)
val MutedSlate = Color(0xFF4E5D6C)
val SoftSage = Color(0xFF3F6350) // darkened for WCAG AA contrast on white/sage container
val SageContainer = Color(0xFFE3ECE6)
val MutedPeach = Color(0xFF9E5332) // darkened terracotta for WCAG AA text contrast
val PeachContainer = Color(0xFFFBECE4)
val SoftBorder = Color(0xFFE4DDD3)
val WarningAmberBg = Color(0xFFFFF4DC)
val WarningAmberText = Color(0xFF7A4E00)
val DangerRed = Color(0xFFB33A3A)

private val CareConnectColors = lightColorScheme(
    primary = SoftSage,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = DeepNavy,
    secondary = MutedPeach,
    onSecondary = Color.White,
    secondaryContainer = PeachContainer,
    onSecondaryContainer = DeepNavy,
    background = WarmCream,
    onBackground = DeepNavy,
    surface = CardWhite,
    onSurface = DeepNavy,
    surfaceVariant = Color(0xFFF2EDE4),
    onSurfaceVariant = MutedSlate,
    outline = SoftBorder,
    error = DangerRed
)

// Minimum 16sp body typography per report §8.2 for elderly readability
private val CareConnectTypography = Typography(
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = DeepNavy),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, color = DeepNavy),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, color = DeepNavy),
    titleSmall = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium, color = DeepNavy),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, color = DeepNavy),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, color = MutedSlate),
    bodySmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = MutedSlate),
    labelLarge = TextStyle(fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun CareConnectTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CareConnectColors,
        typography = CareConnectTypography,
        content = content
    )
}
