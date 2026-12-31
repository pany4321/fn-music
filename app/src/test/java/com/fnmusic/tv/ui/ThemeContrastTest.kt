package com.fnmusic.tv.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.fnmusic.tv.core.model.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test fun `display text colors remain legible on the app background`() {
        assertTrue(contrastRatio(FnColors.Text, FnColors.Background) >= 7.0f)
        assertTrue(contrastRatio(FnColors.Muted, FnColors.Background) >= 4.5f)
        assertTrue(contrastRatio(FnColors.Warning, FnColors.Background) >= 4.5f)
        assertTrue(contrastRatio(FnColors.Text, FnColors.FocusFill) >= 4.5f)
    }

    @Test fun `all themes preserve legible onAccent contrast`() {
        try {
            AppTheme.entries.forEach { theme ->
                FnColors.applyTheme(themeColors(theme))
                val ratio = contrastRatio(FnColors.OnAccent, FnColors.Coral)
                assertTrue(
                    "Expected OnAccent contrast >= 4.5 for $theme, got $ratio",
                    ratio >= 4.5f,
                )
            }
        } finally {
            FnColors.applyTheme(themeColors(AppTheme.CoralNight))
        }
    }

    private fun contrastRatio(foreground: Color, background: Color): Float {
        val lighter = maxOf(foreground.luminance(), background.luminance())
        val darker = minOf(foreground.luminance(), background.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
