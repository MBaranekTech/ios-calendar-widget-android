package com.mba.calendarwidget.widget

/** Per-widget theme. Persisted as [storageValue] in the widget's Glance state. */
enum class ThemeMode(val storageValue: String) {
    DARK("dark"),
    LIGHT("light"),
    GLASS_DARK("glass_dark"),
    GLASS_LIGHT("glass_light");

    companion object {
        /**
         * The stored string wins; widgets configured before the glass themes existed
         * only have the legacy dark/light boolean, which maps 1:1; dark is the default.
         */
        fun resolve(stored: String?, legacyDark: Boolean?): ThemeMode =
            entries.firstOrNull { it.storageValue == stored }
                ?: when (legacyDark) {
                    true -> DARK
                    false -> LIGHT
                    null -> DARK
                }
    }
}
