package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.math.AngleMode
import com.example.ui.theme.AccentOption
import com.example.ui.theme.BackgroundStyle
import com.example.ui.theme.ButtonShapeStyle
import com.example.ui.theme.CalcyxThemeState
import com.example.ui.theme.KeypadFinish
import com.example.ui.theme.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.calcyxDataStore: DataStore<Preferences> by preferencesDataStore(name = "calcyx_settings")

data class CalcyxSettings(
    val themeState: CalcyxThemeState = CalcyxThemeState(),
    val defaultCalculatorMode: String = "Standard",
    val decimalPrecision: Int = 8,
    val angleMode: AngleMode = AngleMode.DEG,
    val language: String = "English",
    val favoriteTools: List<String> = listOf("percentage", "discount", "loan_emi", "bmi")
)

class PreferencesStore(private val context: Context) {

    private object Keys {
        val PRESET = stringPreferencesKey("theme_preset")
        val ACCENT = stringPreferencesKey("theme_accent")
        val BG_STYLE = stringPreferencesKey("bg_style")
        val BTN_SHAPE = stringPreferencesKey("btn_shape")
        val KEYPAD_FINISH = stringPreferencesKey("keypad_finish")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ANIMATIONS = booleanPreferencesKey("animations")
        val SOUND = booleanPreferencesKey("sound")
        val HAPTICS = booleanPreferencesKey("haptics")
        val DEFAULT_MODE = stringPreferencesKey("default_mode")
        val PRECISION = intPreferencesKey("decimal_precision")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val FAVORITE_TOOLS = stringPreferencesKey("favorite_tools")
    }

    val settingsFlow: Flow<CalcyxSettings> = context.calcyxDataStore.data.map { prefs ->
        val preset = runCatching {
            ThemePreset.valueOf(prefs[Keys.PRESET] ?: ThemePreset.EMERALD_OBSIDIAN.name)
        }.getOrDefault(ThemePreset.EMERALD_OBSIDIAN)

        val accent = runCatching {
            AccentOption.valueOf(prefs[Keys.ACCENT] ?: AccentOption.EMERALD.name)
        }.getOrDefault(AccentOption.EMERALD)

        val bgStyle = runCatching {
            BackgroundStyle.valueOf(prefs[Keys.BG_STYLE] ?: BackgroundStyle.ATMOSPHERIC_MIST.name)
        }.getOrDefault(BackgroundStyle.ATMOSPHERIC_MIST)

        val btnShape = runCatching {
            ButtonShapeStyle.valueOf(prefs[Keys.BTN_SHAPE] ?: ButtonShapeStyle.SQUIRCLE.name)
        }.getOrDefault(ButtonShapeStyle.SQUIRCLE)

        val keypadFinish = runCatching {
            KeypadFinish.valueOf(prefs[Keys.KEYPAD_FINISH] ?: KeypadFinish.OBSIDIAN_GLASS.name)
        }.getOrDefault(KeypadFinish.OBSIDIAN_GLASS)

        val angleMode = runCatching {
            AngleMode.valueOf(prefs[Keys.ANGLE_MODE] ?: AngleMode.DEG.name)
        }.getOrDefault(AngleMode.DEG)

        val favRaw = prefs[Keys.FAVORITE_TOOLS] ?: "percentage,discount,loan_emi,bmi"
        val favList = favRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        CalcyxSettings(
            themeState = CalcyxThemeState(
                preset = preset,
                accent = accent,
                backgroundStyle = bgStyle,
                buttonShapeStyle = btnShape,
                keypadFinish = keypadFinish,
                isDarkTheme = prefs[Keys.DARK_THEME] ?: preset.isDark,
                animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
                soundEnabled = prefs[Keys.SOUND] ?: false,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true
            ),
            defaultCalculatorMode = prefs[Keys.DEFAULT_MODE] ?: "Standard",
            decimalPrecision = (prefs[Keys.PRECISION] ?: 8).coerceIn(2, 12),
            angleMode = angleMode,
            language = prefs[Keys.LANGUAGE] ?: "English",
            favoriteTools = favList
        )
    }

    suspend fun updateTheme(transform: (CalcyxThemeState) -> CalcyxThemeState) {
        context.calcyxDataStore.edit { prefs ->
            val current = CalcyxThemeState(
                preset = runCatching { ThemePreset.valueOf(prefs[Keys.PRESET] ?: "") }.getOrDefault(ThemePreset.EMERALD_OBSIDIAN),
                accent = runCatching { AccentOption.valueOf(prefs[Keys.ACCENT] ?: "") }.getOrDefault(AccentOption.EMERALD),
                backgroundStyle = runCatching { BackgroundStyle.valueOf(prefs[Keys.BG_STYLE] ?: "") }.getOrDefault(BackgroundStyle.ATMOSPHERIC_MIST),
                buttonShapeStyle = runCatching { ButtonShapeStyle.valueOf(prefs[Keys.BTN_SHAPE] ?: "") }.getOrDefault(ButtonShapeStyle.SQUIRCLE),
                keypadFinish = runCatching { KeypadFinish.valueOf(prefs[Keys.KEYPAD_FINISH] ?: "") }.getOrDefault(KeypadFinish.OBSIDIAN_GLASS),
                isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
                animationsEnabled = prefs[Keys.ANIMATIONS] ?: true,
                soundEnabled = prefs[Keys.SOUND] ?: false,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true
            )
            val next = transform(current)
            prefs[Keys.PRESET] = next.preset.name
            prefs[Keys.ACCENT] = next.accent.name
            prefs[Keys.BG_STYLE] = next.backgroundStyle.name
            prefs[Keys.BTN_SHAPE] = next.buttonShapeStyle.name
            prefs[Keys.KEYPAD_FINISH] = next.keypadFinish.name
            prefs[Keys.DARK_THEME] = next.isDarkTheme
            prefs[Keys.ANIMATIONS] = next.animationsEnabled
            prefs[Keys.SOUND] = next.soundEnabled
            prefs[Keys.HAPTICS] = next.hapticsEnabled
        }
    }

    suspend fun setDefaultMode(mode: String) {
        context.calcyxDataStore.edit { it[Keys.DEFAULT_MODE] = mode }
    }

    suspend fun setPrecision(precision: Int) {
        context.calcyxDataStore.edit { it[Keys.PRECISION] = precision.coerceIn(2, 12) }
    }

    suspend fun setAngleMode(mode: AngleMode) {
        context.calcyxDataStore.edit { it[Keys.ANGLE_MODE] = mode.name }
    }

    suspend fun setLanguage(language: String) {
        context.calcyxDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun toggleFavoriteTool(toolId: String) {
        context.calcyxDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_TOOLS] ?: "percentage,discount,loan_emi,bmi")
                .split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableList()
            if (toolId in current) {
                current.remove(toolId)
            } else {
                current.add(0, toolId)
            }
            prefs[Keys.FAVORITE_TOOLS] = current.take(8).joinToString(",")
        }
    }
}
