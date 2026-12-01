package com.krelinnbios.neodblite.ui.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppThemeSettingsTest {
    @Test
    fun legacySelectionsKeepTheirColorAndAppearance() {
        val previous = mapOf(
            "BLUE_BLACK" to (AppTheme.BLUE_BLACK to AppThemeMode.DARK),
            "TEAL_LIGHT" to (AppTheme.TEAL to AppThemeMode.LIGHT),
            "TEAL_DARK" to (AppTheme.TEAL to AppThemeMode.DARK),
            "SAKURA" to (AppTheme.SAKURA to AppThemeMode.LIGHT),
            "MIDNIGHT_PURPLE" to (AppTheme.MIDNIGHT_PURPLE to AppThemeMode.DARK),
            "MIST_BLUE" to (AppTheme.MIST_BLUE to AppThemeMode.LIGHT),
            "APRICOT" to (AppTheme.APRICOT to AppThemeMode.LIGHT),
            "WINE_RED" to (AppTheme.WINE_RED to AppThemeMode.DARK),
            "LAVENDER" to (AppTheme.LAVENDER to AppThemeMode.LIGHT),
            "MILK_TEA" to (AppTheme.MILK_TEA to AppThemeMode.LIGHT),
            "GRAPHITE" to (AppTheme.GRAPHITE to AppThemeMode.DARK)
        )
        for ((legacy, pair) in previous) {
            val (color, mode) = pair
            assertEquals(legacy, AppThemeSettings(color, mode), AppThemeSettings.fromStored(null, null, legacy))
        }
    }

    @Test
    fun explicitColorAndModeTakePrecedenceOverLegacyTheme() {
        assertEquals(
            AppThemeSettings(AppTheme.APRICOT, AppThemeMode.SYSTEM),
            AppThemeSettings.fromStored("APRICOT", "SYSTEM", "TEAL_DARK")
        )
        assertEquals(AppThemeSettings(), AppThemeSettings.fromStored(null, null, null))
    }

    @Test
    fun onlySystemModeFollowsSystemAppearance() {
        assertFalse(AppThemeMode.SYSTEM.isDark(false))
        assertTrue(AppThemeMode.SYSTEM.isDark(true))
        assertFalse(AppThemeMode.LIGHT.isDark(true))
        assertTrue(AppThemeMode.DARK.isDark(false))
    }

    @Test
    fun everyThemeColorOffersDistinctLightAndDarkPalettes() {
        for (theme in AppTheme.entries) {
            assertTrue(theme.name, theme.scheme(false).surface.luminance() > 0.8f)
            assertTrue(theme.name, theme.scheme(true).surface.luminance() < 0.08f)
        }
        assertEquals(AppTheme.entries.size, AppTheme.entries.map { it.scheme(false).primary }.distinct().size)
        assertEquals(AppTheme.entries.size, AppTheme.entries.map { it.scheme(true).primary }.distinct().size)
    }
}
