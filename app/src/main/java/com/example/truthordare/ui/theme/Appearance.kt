package com.example.truthordare.ui.theme

import android.content.Context
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import com.example.truthordare.R
enum class AppThemeOption(
    val title: String,
    val subtitle: String,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val dareColor: Color,
    val onDare: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val onSurface: Color,
    val isDark: Boolean
) {
    EMERALD_GOLD(
        title = "Изумруд и Золото",
        subtitle = "В стиле вашей иконки",
        primary = Color(0xFFE6C27A),
        onPrimary = Color(0xFF1F1600),
        secondary = Color(0xFF6EE7B7),
        dareColor = Color(0xFF059669),
        onDare = Color(0xFFFFFFFF),
        bgTop = Color(0xFF073326),
        bgBottom = Color(0xFF031A13),
        surface = Color(0xFF0F4A38),
        onSurface = Color(0xFFF7F4EC),
        isDark = true
    ),
    CABERNET_ROSE(
        title = "Бархат и Роза",
        subtitle = "Глубокий вечерний стиль",
        primary = Color(0xFFF43F5E),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFFDA4AF),
        dareColor = Color(0xFFF59E0B),
        onDare = Color(0xFF241400),
        bgTop = Color(0xFF240B14),
        bgBottom = Color(0xFF0F0408),
        surface = Color(0xFF381320),
        onSurface = Color(0xFFFFF1F2),
        isDark = true
    ),
    OBSIDIAN_VIOLET(
        title = "Обсидиан и Неон",
        subtitle = "Современный кибер-стиль",
        primary = Color(0xFF8B5CF6),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFFC4B5FD),
        dareColor = Color(0xFFEC4899),
        onDare = Color(0xFFFFFFFF),
        bgTop = Color(0xFF0F1629),
        bgBottom = Color(0xFF060913),
        surface = Color(0xFF1B243B),
        onSurface = Color(0xFFF8FAFC),
        isDark = true
    ),
    MIDNIGHT_OCEAN(
        title = "Ночной Океан",
        subtitle = "Глубокий синий и бирюза",
        primary = Color(0xFF38BDF8),
        onPrimary = Color(0xFF031726),
        secondary = Color(0xFF7DD3FC),
        dareColor = Color(0xFFFF6B6B),
        onDare = Color(0xFFFFFFFF),
        bgTop = Color(0xFF0A1E38),
        bgBottom = Color(0xFF040D1A),
        surface = Color(0xFF132D4F),
        onSurface = Color(0xFFE2E8F0),
        isDark = true
    ),
    SYNTHWAVE(
        title = "Синтвейв Закат",
        subtitle = "Яркий неон 80-х",
        primary = Color(0xFFF472B6),
        onPrimary = Color(0xFF260516),
        secondary = Color(0xFFD8B4FE),
        dareColor = Color(0xFFFBBF24),
        onDare = Color(0xFF241600),
        bgTop = Color(0xFF2D1240),
        bgBottom = Color(0xFF14071F),
        surface = Color(0xFF411C59),
        onSurface = Color(0xFFFFF5F9),
        isDark = true
    ),
    QUIET_LUXURY(
        title = "Светлый Люкс",
        subtitle = "Тёплый пастельный день",
        primary = Color(0xFF6366F1),
        onPrimary = Color(0xFFFFFFFF),
        secondary = Color(0xFF64748B),
        dareColor = Color(0xFFEA580C),
        onDare = Color(0xFFFFFFFF),
        bgTop = Color(0xFFF8F5EF),
        bgBottom = Color(0xFFEBE4D8),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1C1917),
        isDark = false
    )
}

enum class AppFontOption(
    val title: String,
    val familyName: String,
    val family: FontFamily,
    val weight: FontWeight,
    val style: FontStyle,
    val letterSpacingSp: Float
) {
    CORMORANT(
        title = "Нежный",
        familyName = "Cormorant Garamond",
        family = FontFamily(
            Font(R.font.cormorantgaramond_regular, FontWeight.Normal),
            Font(R.font.cormorantgaramond_medium, FontWeight.Medium),
            Font(R.font.cormorantgaramond_semibold, FontWeight.SemiBold),
            Font(R.font.cormorantgaramond_bold, FontWeight.Bold)
        ),
        weight = FontWeight.Medium,
        style = FontStyle.Normal,
        letterSpacingSp = 0.2f
    ),
    CORMORANT_ITALIC(
        title = "Романтичный",
        familyName = "Cormorant Italic",
        family = FontFamily(
            Font(R.font.cormorantgaramond_mediumitalic, FontWeight.Normal),
            Font(R.font.cormorantgaramond_bolditalic, FontWeight.Bold)
        ),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.3f
    ),
    PLAYFAIR(
        title = "Элегантный",
        familyName = "Playfair Display",
        family = FontFamily(
            Font(R.font.playfairdisplay_regular, FontWeight.Normal),
            Font(R.font.playfairdisplay_semibold, FontWeight.SemiBold),
            Font(R.font.playfairdisplay_bold, FontWeight.Bold)
        ),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.2f
    ),
    LORA(
        title = "Тёплый",
        familyName = "Lora",
        family = FontFamily(
            Font(R.font.lora_regular, FontWeight.Normal),
            Font(R.font.lora_medium, FontWeight.Medium),
            Font(R.font.lora_bold, FontWeight.Bold)
        ),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.1f
    ),
    POIRET(
        title = "Воздушный",
        familyName = "Poiret One",
        family = FontFamily(Font(R.font.poiretone_regular)),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.5f
    ),
    COMFORTAA(
        title = "Мягкий",
        familyName = "Comfortaa",
        family = FontFamily(
            Font(R.font.comfortaa_regular, FontWeight.Normal),
            Font(R.font.comfortaa_medium, FontWeight.Medium),
            Font(R.font.comfortaa_bold, FontWeight.Bold)
        ),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.2f
    ),
    MARCK(
        title = "Рукописный",
        familyName = "Marck Script",
        family = FontFamily(Font(R.font.marckscript_regular)),
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0.3f
    ),
    SYSTEM(
        title = "Стандартный",
        familyName = "Roboto",
        family = FontFamily.SansSerif,
        weight = FontWeight.Normal,
        style = FontStyle.Normal,
        letterSpacingSp = 0f
    )
}

enum class AppEffectOption(val title: String, val icon: String) {
    STARS("Звёздочки", "✦"),
    BOKEH("Блики", "◌"),
    HEARTS("Сердечки", "♥"),
    AURORA("Сияние", "〰"),
    NONE("Без эффекта", "∅")
}

@Composable
fun TruthOrDareAppTheme(
    theme: AppThemeOption,
    font: AppFontOption,
    content: @Composable () -> Unit
) {
    val colorScheme = if (theme.isDark) {
        darkColorScheme(
            primary = theme.primary,
            onPrimary = theme.onPrimary,
            secondary = theme.secondary,
            onSecondary = theme.bgBottom,
            tertiary = theme.dareColor,
            onTertiary = theme.onDare,
            background = theme.bgBottom,
            onBackground = theme.onSurface,
            surface = theme.surface,
            onSurface = theme.onSurface,
            surfaceVariant = theme.surface,
            onSurfaceVariant = theme.onSurface.copy(alpha = 0.78f),
            outline = theme.onSurface.copy(alpha = 0.35f)
        )
    } else {
        lightColorScheme(
            primary = theme.primary,
            onPrimary = theme.onPrimary,
            secondary = theme.secondary,
            onSecondary = Color.White,
            tertiary = theme.dareColor,
            onTertiary = theme.onDare,
            background = theme.bgBottom,
            onBackground = theme.onSurface,
            surface = theme.surface,
            onSurface = theme.onSurface,
            surfaceVariant = theme.surface,
            onSurfaceVariant = theme.onSurface.copy(alpha = 0.72f),
            outline = theme.onSurface.copy(alpha = 0.30f)
        )
    }

    val typography = Typography(
        headlineMedium = TextStyle(
            fontFamily = font.family,
            fontWeight = FontWeight.Bold,
            fontStyle = font.style,
            fontSize = 23.sp,
            lineHeight = 30.sp,
            letterSpacing = font.letterSpacingSp.sp
        ),
        titleLarge = TextStyle(
            fontFamily = font.family,
            fontWeight = FontWeight.SemiBold,
            fontStyle = font.style,
            fontSize = 19.sp,
            lineHeight = 26.sp,
            letterSpacing = font.letterSpacingSp.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = font.family,
            fontWeight = font.weight,
            fontStyle = font.style,
            fontSize = 17.sp,
            lineHeight = 24.sp,
            letterSpacing = (font.letterSpacingSp * 0.5f).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = font.family,
            fontWeight = font.weight,
            fontStyle = font.style,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelLarge = TextStyle(
            fontFamily = font.family,
            fontWeight = FontWeight.SemiBold,
            fontStyle = font.style,
            fontSize = 14.sp,
            letterSpacing = (font.letterSpacingSp * 0.5f).sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography
    ) {
        CompositionLocalProvider(LocalContentColor provides theme.onSurface) {
            content()
        }
    }
}

object AppearancePrefs {
    private const val PREFS = "tod_appearance_prefs"
    private const val KEY_THEME = "selected_theme"
    private const val KEY_FONT = "selected_font"
    private const val KEY_EFFECT = "selected_effect"
    private const val KEY_USE_DEFAULT_PLAYERS = "use_default_players"
    private const val KEY_DEFAULT_PLAYERS = "default_players_json"

    fun saveTheme(context: Context, theme: AppThemeOption) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, theme.name).apply()
    }

    fun loadTheme(context: Context): AppThemeOption {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, AppThemeOption.EMERALD_GOLD.name)
        return AppThemeOption.entries.firstOrNull { it.name == saved } ?: AppThemeOption.EMERALD_GOLD
    }

    fun saveFont(context: Context, font: AppFontOption) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_FONT, font.name).apply()
    }

    fun loadFont(context: Context): AppFontOption {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_FONT, AppFontOption.LORA.name)
        return AppFontOption.entries.firstOrNull { it.name == saved } ?: AppFontOption.LORA
    }

    fun saveEffect(context: Context, effect: AppEffectOption) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_EFFECT, effect.name).apply()
    }

    fun loadEffect(context: Context): AppEffectOption {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_EFFECT, AppEffectOption.STARS.name)
        return AppEffectOption.entries.firstOrNull { it.name == saved } ?: AppEffectOption.STARS
    }

    fun saveUseDefaultPlayers(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_USE_DEFAULT_PLAYERS, enabled).apply()
    }

    fun loadUseDefaultPlayers(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_USE_DEFAULT_PLAYERS, false)
    }

    fun saveDefaultPlayers(context: Context, names: List<String>) {
        val arr = JSONArray()
        names.forEach { arr.put(it) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DEFAULT_PLAYERS, arr.toString()).apply()
    }

    fun loadDefaultPlayers(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DEFAULT_PLAYERS, null) ?: return listOf("Игрок 1", "Игрок 2")
        return try {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).map { arr.getString(it) }
            if (list.size >= 2) list else listOf("Игрок 1", "Игрок 2")
        } catch (e: Exception) {
            listOf("Игрок 1", "Игрок 2")
        }
    }
}