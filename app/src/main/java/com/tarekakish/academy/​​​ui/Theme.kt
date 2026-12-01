package com.tarekakish.academy.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/** ألوان المنصة (مطابقة لثيم المدونة الليلي). */
object AppColors {
    val Bg = Color(0xFF0B1120)
    val Card = Color(0xFF111C33)
    val Border = Color(0xFF1E293B)
    val Gold = Color(0xFFF59E0B)
    val GoldDark = Color(0xFFD97706)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextDim = Color(0xFF94A3B8)
}

private val AcademyColors = darkColorScheme(
    primary = AppColors.Gold,
    onPrimary = AppColors.Bg,
    primaryContainer = AppColors.GoldDark,
    onPrimaryContainer = AppColors.TextPrimary,
    secondary = AppColors.GoldDark,
    onSecondary = AppColors.Bg,
    background = AppColors.Bg,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.Card,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.Card,
    onSurfaceVariant = AppColors.TextDim,
    outline = AppColors.Border,
    outlineVariant = AppColors.Border,
    error = Color(0xFFF87171)
)

@Composable
fun TarekTheme(content: @Composable () -> Unit) {
    // واجهة عربية 100% من اليمين إلى اليسار بغض النظر عن لغة الجهاز
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(colorScheme = AcademyColors, content = content)
    }
}
