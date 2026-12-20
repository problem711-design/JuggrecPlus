package app.juggrecplus.data.local

import android.content.Context

enum class AppThemeMode(val prefValue: String) {
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromPref(value: String?): AppThemeMode =
            entries.firstOrNull { it.prefValue == value } ?: DARK
    }
}

class ThemePreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadThemeMode(): AppThemeMode =
        AppThemeMode.fromPref(prefs.getString(KEY_THEME_MODE, AppThemeMode.DARK.prefValue))

    fun saveThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.prefValue).apply()
    }

    companion object {
        private const val PREFS_NAME = "juggrec_prefs"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
