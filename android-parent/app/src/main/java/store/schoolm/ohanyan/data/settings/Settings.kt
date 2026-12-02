package store.schoolm.ohanyan.data.settings

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Language(val code: String) {
    English("en"),
    Armenian("hy"),
}

enum class AppTheme(val code: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
    Solarized("solarized"),
}

/** App preferences. Language defaults to Armenian, theme to following the system. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _language = MutableStateFlow(
        Language.entries.find { it.code == prefs.getString(KEY_LANGUAGE, null) } ?: Language.Armenian
    )
    val language: StateFlow<Language> = _language.asStateFlow()

    fun setLanguage(language: Language) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _language.value = language
    }

    private val _theme = MutableStateFlow(
        AppTheme.entries.find { it.code == prefs.getString(KEY_THEME, null) } ?: AppTheme.System
    )
    val theme: StateFlow<AppTheme> = _theme.asStateFlow()

    fun setTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.code).apply()
        _theme.value = theme
    }

    private companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
    }
}
