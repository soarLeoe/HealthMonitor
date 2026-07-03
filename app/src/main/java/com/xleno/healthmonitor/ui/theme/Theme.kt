package com.xleno.healthmonitor.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/**
 * 强制深色仪表盘主题 — 不管系统设置。
 */
private val DashboardColorScheme = darkColorScheme(
    primary = HrColor,
    onPrimary = TextPrimary,
    secondary = Spo2Color,
    onSecondary = TextPrimary,
    tertiary = NoiseColor,
    onTertiary = TextPrimary,
    background = BgPrimary,
    onBackground = TextPrimary,
    surface = BgCard,
    onSurface = TextPrimary,
    surfaceVariant = BgSurface,
    onSurfaceVariant = TextMuted,
    outline = BorderLine,
    error = OfflineRed,
)

@Composable
fun HealthMonitorTheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            dynamicDarkColorScheme(LocalContext.current)
        else -> DashboardColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
