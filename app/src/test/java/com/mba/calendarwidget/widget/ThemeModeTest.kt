package com.mba.calendarwidget.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `resolves every stored value`() {
        assertEquals(ThemeMode.DARK, ThemeMode.resolve("dark", null))
        assertEquals(ThemeMode.LIGHT, ThemeMode.resolve("light", null))
        assertEquals(ThemeMode.GLASS_DARK, ThemeMode.resolve("glass_dark", null))
        assertEquals(ThemeMode.GLASS_LIGHT, ThemeMode.resolve("glass_light", null))
    }

    @Test
    fun `migrates the legacy boolean when nothing is stored`() {
        assertEquals(ThemeMode.DARK, ThemeMode.resolve(null, true))
        assertEquals(ThemeMode.LIGHT, ThemeMode.resolve(null, false))
    }

    @Test
    fun `defaults to dark with no stored value and no legacy value`() {
        assertEquals(ThemeMode.DARK, ThemeMode.resolve(null, null))
    }

    @Test
    fun `unknown stored value falls back to legacy then default`() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.resolve("sparkly", false))
        assertEquals(ThemeMode.DARK, ThemeMode.resolve("sparkly", null))
    }
}
