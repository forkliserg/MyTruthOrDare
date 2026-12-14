package com.example.truthordare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.truthordare.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class DareItem(val category: String, val text: String)

data class GameLevel(
    val level: Int,
    val name: String,
    val goal: String,
    val truths: List<String>,
    val dares: List<DareItem>
)

data class Player(
    val name: String,
    val completed: Int = 0,
    val skipped: Int = 0
)

data class EffectParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val swayAmplitude: Float,
    val phase: Float
)

sealed interface GameMode {
    data object AllMix : GameMode
    data object FriendsMix : GameMode
    data class SingleLevel(val levelIndex: Int) : GameMode
}

enum class ScreenState { HOME, SETUP, GAME }
enum class TurnPhase { CHOOSE, TASK }
enum class CardType { NONE, TRUTH, DARE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val jsonString = loadJsonFromAssets("tod_data.json")

        setContent {
            val context = LocalContext.current
            var currentTheme by remember { mutableStateOf(AppearancePrefs.loadTheme(context)) }
            var currentFont by remember { mutableStateOf(AppearancePrefs.loadFont(context)) }
            var currentEffect by remember { mutableStateOf(AppearancePrefs.loadEffect(context)) }
            var useDefaultPlayers by remember { mutableStateOf(AppearancePrefs.loadUseDefaultPlayers(context)) }
            var defaultPlayerNames by remember { mutableStateOf(AppearancePrefs.loadDefaultPlayers(context)) }

            val animatedBgTop by animateColorAsState(currentTheme.bgTop, tween(550), label = "bgTop")
            val animatedBgBottom by animateColorAsState(currentTheme.bgBottom, tween(550), label = "bgBottom")

            TruthOrDareAppTheme(theme = currentTheme, font = currentFont) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(animatedBgTop, animatedBgBottom)))
                        .systemBarsPadding()
                ) {
                    EffectManagerBackground(
                        effect = currentEffect,
                        theme = currentTheme
                    )

                    if (jsonString != null) {
                        TruthOrDareRoot(
                            jsonString = jsonString,
                            currentTheme = currentTheme,
                            currentFont = currentFont,
                            currentEffect = currentEffect,
                            useDefaultPlayers = useDefaultPlayers,
                            defaultPlayerNames = defaultPlayerNames,
                            onThemeChange = {
                                currentTheme = it
                                AppearancePrefs.saveTheme(context, it)
                            },
                            onFontChange = {
                                currentFont = it
                                AppearancePrefs.saveFont(context, it)
                            },
                            onEffectChange = {
                                currentEffect = it
                                AppearancePrefs.saveEffect(context, it)
                            },
                            onUseDefaultPlayersChange = {
                                useDefaultPlayers = it
                                AppearancePrefs.saveUseDefaultPlayers(context, it)
                            },
                            onDefaultPlayerNamesChange = {
                                defaultPlayerNames = it
                                AppearancePrefs.saveDefaultPlayers(context, it)
                            }
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Ошибка: Файл tod_data.json не найден в assets!",
                                color = MaterialTheme.colorScheme.error,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EffectManagerBackground(effect: AppEffectOption, theme: AppThemeOption) {
    if (effect == AppEffectOption.NONE) return

    val particles = remember {
        List(22) { i ->
            EffectParticle(
                xFraction = Random.nextFloat(),
                yOffset = Random.nextFloat(),
                speed = 0.06f + Random.nextFloat() * 0.11f,
                sizeDp = 4f + Random.nextFloat() * 6f,
                swayAmplitude = 10f + Random.nextFloat() * 24f,
                phase = i * 0.65f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "effects")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "effectProgress"
    )

    val maxAlpha = if (theme.isDark) 0.48f else 0.30f

    Canvas(modifier = Modifier.fillMaxSize()) {
        if (effect == AppEffectOption.AURORA) {
            val shiftX = sin(progress * 2 * PI).toFloat() * size.width * 0.18f
            val shiftY = cos(progress * 2 * PI).toFloat() * size.height * 0.10f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.primary.copy(alpha = maxAlpha * 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.3f + shiftX, size.height * 0.25f + shiftY),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.3f + shiftX, size.height * 0.25f + shiftY)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(theme.dareColor.copy(alpha = maxAlpha * 0.45f), Color.Transparent),
                    center = Offset(size.width * 0.7f - shiftX, size.height * 0.72f - shiftY),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.7f - shiftX, size.height * 0.72f - shiftY)
            )
            return@Canvas
        }

        particles.forEachIndexed { idx, p ->
            val rawY = p.yOffset - progress * p.speed * 5f
            val wrappedY = ((rawY % 1f) + 1f) % 1f
            val y = wrappedY * size.height

            val sway = sin((progress * 2 * PI + p.phase).toDouble()).toFloat() * p.swayAmplitude
            val x = (p.xFraction * size.width) + sway

            val twinkle = (sin((progress * 4 * PI + p.phase).toDouble()).toFloat() + 1f) / 2f
            val alpha = (0.14f + maxAlpha * twinkle).coerceIn(0f, 1f)
            val baseColor = when (idx % 3) {
                0 -> theme.primary
                1 -> theme.secondary
                else -> theme.dareColor
            }
            val r = p.sizeDp.dp.toPx()

            when (effect) {
                AppEffectOption.STARS -> {
                    val path = Path().apply {
                        moveTo(x, y - r)
                        lineTo(x + r * 0.28f, y - r * 0.28f)
                        lineTo(x + r, y)
                        lineTo(x + r * 0.28f, y + r * 0.28f)
                        lineTo(x, y + r)
                        lineTo(x - r * 0.28f, y + r * 0.28f)
                        lineTo(x - r, y)
                        lineTo(x - r * 0.28f, y - r * 0.28f)
                        close()
                    }
                    drawPath(path, color = baseColor.copy(alpha = alpha))
                }

                AppEffectOption.BOKEH -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(baseColor.copy(alpha = alpha * 0.7f), Color.Transparent),
                            center = Offset(x, y),
                            radius = r * 2.2f
                        ),
                        radius = r * 2.2f,
                        center = Offset(x, y)
                    )
                }

                AppEffectOption.HEARTS -> {
                    val h = r * 1.15f
                    val path = Path().apply {
                        moveTo(x, y + h * 0.65f)
                        cubicTo(x - h * 1.2f, y - h * 0.1f, x - h * 0.6f, y - h * 1.0f, x, y - h * 0.3f)
                        cubicTo(x + h * 0.6f, y - h * 1.0f, x + h * 1.2f, y - h * 0.1f, x, y + h * 0.65f)
                        close()
                    }
                    drawPath(path, color = baseColor.copy(alpha = alpha * 0.85f))
                }

                else -> Unit
            }
        }
    }
}

@Composable
fun TruthOrDareRoot(
    jsonString: String,
    currentTheme: AppThemeOption,
    currentFont: AppFontOption,
    currentEffect: AppEffectOption,
    useDefaultPlayers: Boolean,
    defaultPlayerNames: List<String>,
    onThemeChange: (AppThemeOption) -> Unit,
    onFontChange: (AppFontOption) -> Unit,
    onEffectChange: (AppEffectOption) -> Unit,
    onUseDefaultPlayersChange: (Boolean) -> Unit,
    onDefaultPlayerNamesChange: (List<String>) -> Unit
) {
    val levels = remember(jsonString) { parseLevels(jsonString) }

    var currentScreen by remember { mutableStateOf(ScreenState.HOME) }
    var selectedMode by remember { mutableStateOf<GameMode>(GameMode.AllMix) }
    var sessionPlayers by remember {
        mutableStateOf(defaultPlayerNames.map { Player(it) })
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            (fadeIn(tween(350)) + scaleIn(initialScale = 0.96f)) togetherWith
                    (fadeOut(tween(250)) + scaleOut(targetScale = 0.96f))
        },
        label = "screenSwitch"
    ) { screen ->
        when (screen) {
            ScreenState.HOME -> {
                HomeScreen(
                    currentTheme = currentTheme,
                    currentFont = currentFont,
                    currentEffect = currentEffect,
                    useDefaultPlayers = useDefaultPlayers,
                    defaultPlayerNames = defaultPlayerNames,
                    onThemeChange = onThemeChange,
                    onFontChange = onFontChange,
                    onEffectChange = onEffectChange,
                    onUseDefaultPlayersChange = onUseDefaultPlayersChange,
                    onDefaultPlayerNamesChange = onDefaultPlayerNamesChange,
                    onStartClick = {
                        if (useDefaultPlayers) {
                            sessionPlayers = defaultPlayerNames.mapIndexed { idx, n ->
                                Player(n.trim().ifEmpty { "Игрок ${idx + 1}" })
                            }
                        }
                        currentScreen = ScreenState.SETUP
                    }
                )
            }

            ScreenState.SETUP -> {
                SetupScreen(
                    levels = levels,
                    selectedMode = selectedMode,
                    useDefaultPlayers = useDefaultPlayers,
                    players = sessionPlayers,
                    onSelectMode = { selectedMode = it },
                    onPlayersChange = { sessionPlayers = it },
                    onBackToHome = { currentScreen = ScreenState.HOME },
                    onPlayClick = {
                        val activeNames = if (useDefaultPlayers) defaultPlayerNames else sessionPlayers.map { it.name }
                        sessionPlayers = activeNames.mapIndexed { idx, name ->
                            Player(
                                name = name.trim().ifEmpty { "Игрок ${idx + 1}" },
                                completed = 0,
                                skipped = 0
                            )
                        }
                        currentScreen = ScreenState.GAME
                    }
                )
            }

            ScreenState.GAME -> {
                GameScreen(
                    levels = levels,
                    selectedMode = selectedMode,
                    players = sessionPlayers,
                    onPlayersUpdate = { sessionPlayers = it },
                    onExitToSetup = { currentScreen = ScreenState.SETUP }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    currentTheme: AppThemeOption,
    currentFont: AppFontOption,
    currentEffect: AppEffectOption,
    useDefaultPlayers: Boolean,
    defaultPlayerNames: List<String>,
    onThemeChange: (AppThemeOption) -> Unit,
    onFontChange: (AppFontOption) -> Unit,
    onEffectChange: (AppEffectOption) -> Unit,
    onUseDefaultPlayersChange: (Boolean) -> Unit,
    onDefaultPlayerNamesChange: (List<String>) -> Unit,
    onStartClick: () -> Unit
) {
    val themes = AppThemeOption.entries
    val themePagerState = rememberPagerState(
        initialPage = themes.indexOf(currentTheme).coerceAtLeast(0),
        pageCount = { themes.size }
    )
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(vertical = 14.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = "Правда или Действие",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Оформление и настройки по умолчанию",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
            )
        }

        Spacer(Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Темы
            item {
                Column {
                    Text(
                        text = "Дизайн и тема",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    HorizontalPager(
                        state = themePagerState,
                        contentPadding = PaddingValues(horizontal = 32.dp),
                        pageSpacing = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val theme = themes[page]
                        ThemePreviewCard(
                            theme = theme,
                            isSelected = theme == currentTheme,
                            onClick = { onThemeChange(theme) }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        themes.forEachIndexed { idx, _ ->
                            val active = idx == themePagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (active) 9.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                    )
                                    .clickable { scope.launch { themePagerState.animateScrollToPage(idx) } }
                            )
                        }
                    }
                }
            }

            // 2. Шрифты
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Шрифт",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${currentFont.title} (${currentFont.familyName})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(AppFontOption.entries) { font ->
                            val selected = font == currentFont
                            Card(
                                onClick = { onFontChange(font) },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                                    }
                                ),
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier.width(164.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Аа Бб",
                                        fontFamily = font.family,
                                        fontWeight = font.weight,
                                        fontStyle = font.style,
                                        letterSpacing = font.letterSpacingSp.sp,
                                        fontSize = 22.sp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = font.title,
                                        fontFamily = font.family,
                                        fontWeight = FontWeight.SemiBold,
                                        fontStyle = font.style,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = font.familyName,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Менеджер эффектов
            item {
                Column {
                    Text(
                        text = "Менеджер эффектов",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(AppEffectOption.entries) { effect ->
                            val selected = effect == currentEffect
                            Surface(
                                onClick = { onEffectChange(effect) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                } else {
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                                },
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = effect.icon,
                                        fontSize = 18.sp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = effect.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Игроки по умолчанию
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(
                            1.dp,
                            if (useDefaultPlayers) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Игроки по умолчанию",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (useDefaultPlayers) "Список сохранён, выбор перед игрой скрыт"
                                        else "Ввод игроков перед каждой игрой",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        fontSize = 12.sp
                                    )
                                }
                                Switch(
                                    checked = useDefaultPlayers,
                                    onCheckedChange = onUseDefaultPlayersChange
                                )
                            }

                            AnimatedVisibility(visible = useDefaultPlayers) {
                                Column(
                                    modifier = Modifier.padding(top = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Участники (${defaultPlayerNames.size})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        TextButton(
                                            onClick = {
                                                onDefaultPlayerNamesChange(
                                                    defaultPlayerNames + nextDefaultPlayerName(defaultPlayerNames)
                                                )
                                            }
                                        ) {
                                            Text("+ Добавить", fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    defaultPlayerNames.forEachIndexed { index, name ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = name,
                                                onValueChange = { newName ->
                                                    onDefaultPlayerNamesChange(
                                                        defaultPlayerNames.mapIndexed { i, s ->
                                                            if (i == index) newName else s
                                                        }
                                                    )
                                                },
                                                label = { Text("Участник ${index + 1}") },
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )

                                            if (defaultPlayerNames.size > 2) {
                                                IconButton(
                                                    onClick = {
                                                        onDefaultPlayerNamesChange(
                                                            defaultPlayerNames.filterIndexed { i, _ -> i != index }
                                                        )
                                                    }
                                                ) {
                                                    Text("✕", fontSize = 16.sp, color = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(6.dp)) }
        }

        Button(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(58.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("НАЧАТЬ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ThemePreviewCard(
    theme: AppThemeOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) theme.primary else theme.onSurface.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = theme.title,
                            color = theme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = theme.subtitle,
                            color = theme.onSurface.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                    }
                    if (isSelected) {
                        Surface(shape = RoundedCornerShape(50), color = theme.primary) {
                            Text(
                                text = "✓ Выбрана",
                                color = theme.onPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.primary)
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Правда", color = theme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(theme.dareColor)
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Действие", color = theme.onDare, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SetupScreen(
    levels: List<GameLevel>,
    selectedMode: GameMode,
    useDefaultPlayers: Boolean,
    players: List<Player>,
    onSelectMode: (GameMode) -> Unit,
    onPlayersChange: (List<Player>) -> Unit,
    onBackToHome: () -> Unit,
    onPlayClick: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // 0 = Полная игра (1-6), 1 = Компания (1-2), 2..7 = Уровни 1..6
    val totalModes = levels.size + 2
    val initialModePage = when (selectedMode) {
        GameMode.AllMix -> 0
        GameMode.FriendsMix -> 1
        is GameMode.SingleLevel -> selectedMode.levelIndex + 2
    }
    val modePagerState = rememberPagerState(initialPage = initialModePage, pageCount = { totalModes })

    LaunchedEffect(modePagerState.currentPage) {
        val mode = when (val page = modePagerState.currentPage) {
            0 -> GameMode.AllMix
            1 -> GameMode.FriendsMix
            else -> GameMode.SingleLevel(page - 2)
        }
        onSelectMode(mode)
    }

    val totalTruths = remember(levels) { levels.sumOf { it.truths.size } }
    val totalDares = remember(levels) { levels.sumOf { it.dares.size } }

    val friendsLevels = remember(levels) { levels.filter { it.level == 1 || it.level == 2 } }
    val friendsTruths = remember(friendsLevels) { friendsLevels.sumOf { it.truths.size } }
    val friendsDares = remember(friendsLevels) { friendsLevels.sumOf { it.dares.size } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBackToHome) {
                Text("← Меню", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }

            if (!useDefaultPlayers) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isPlayersVisible by remember { derivedStateOf { listState.firstVisibleItemIndex >= 1 } }
                    FilterChip(
                        selected = !isPlayersVisible,
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        label = { Text("Режимы") }
                    )
                    FilterChip(
                        selected = isPlayersVisible,
                        onClick = { scope.launch { listState.animateScrollToItem(1) } },
                        label = { Text("Игроки (${players.size})") }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Выберите режим игры",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(12.dp))

                    HorizontalPager(
                        state = modePagerState,
                        contentPadding = PaddingValues(horizontal = 28.dp),
                        pageSpacing = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        when (page) {
                            0 -> BigModeCard(
                                badge = "МИКС • ВСЕ УРОВНИ",
                                imageRes = R.drawable.mode_mix,
                                title = "Полная игра",
                                description = "Случайные задания из всех ${levels.size} уровней — от весёлого старта до огня.",
                                stats = "$totalTruths уникальных правд • $totalDares действий",
                                selected = selectedMode is GameMode.AllMix,
                                onClick = { onSelectMode(GameMode.AllMix) }
                            )

                            1 -> BigModeCard(
                                badge = "КОМПАНИЯ • УРОВНИ 1–2",
                                imageRes = R.drawable.mode_friends_mix,
                                title = "Друзья и компания",
                                description = "Микс 1-го и 2-го уровней: смех, знакомство и смелые признания без перебора.",
                                stats = "$friendsTruths уникальных правд • $friendsDares действий",
                                selected = selectedMode is GameMode.FriendsMix,
                                onClick = { onSelectMode(GameMode.FriendsMix) }
                            )

                            else -> {
                                val lvl = levels[page - 2]
                                val imageRes = when (lvl.level) {
                                    1 -> R.drawable.mode_friends_1
                                    2 -> R.drawable.mode_friends_2
                                    3 -> R.drawable.mode_level_1
                                    4 -> R.drawable.mode_level_2
                                    5 -> R.drawable.mode_level_3
                                    else -> R.drawable.mode_level_4
                                }
                                BigModeCard(
                                    badge = "УРОВЕНЬ ${lvl.level}",
                                    imageRes = imageRes,
                                    title = lvl.name,
                                    description = lvl.goal,
                                    stats = "${lvl.truths.size} уникальных правд • ${lvl.dares.size} действий",
                                    selected = selectedMode == GameMode.SingleLevel(page - 2),
                                    onClick = { onSelectMode(GameMode.SingleLevel(page - 2)) }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(totalModes) { idx ->
                            val active = idx == modePagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (active) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                                    )
                                    .clickable { scope.launch { modePagerState.animateScrollToPage(idx) } }
                            )
                        }
                    }
                }
            }

            if (!useDefaultPlayers) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Участники (${players.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = {
                                onPlayersChange(
                                    players + Player(nextDefaultPlayerName(players.map { it.name }))
                                )
                            }
                        ) {
                            Text("+ Добавить", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                itemsIndexed(players) { index, player ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = player.name,
                            onValueChange = { newName ->
                                onPlayersChange(
                                    players.mapIndexed { i, p ->
                                        if (i == index) p.copy(name = newName) else p
                                    }
                                )
                            },
                            label = { Text("Участник ${index + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                focusedLabelColor = MaterialTheme.colorScheme.primary,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        if (players.size > 2) {
                            IconButton(
                                onClick = {
                                    onPlayersChange(players.filterIndexed { i, _ -> i != index })
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                            ) {
                                Text("✕", fontSize = 16.sp, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onPlayClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(58.dp),
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("ПОЕХАЛИ!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BigModeCard(
    badge: String,
    @DrawableRes imageRes: Int,
    title: String,
    description: String,
    stats: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
        label = "bigModeBorder"
    )
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(355.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (selected) {
                            listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                            )
                        } else {
                            listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
                            )
                        }
                    )
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    if (selected) {
                        Text(
                            text = "✓ Выбран",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.45f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = stats,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GameScreen(
    levels: List<GameLevel>,
    selectedMode: GameMode,
    players: List<Player>,
    onPlayersUpdate: (List<Player>) -> Unit,
    onExitToSetup: () -> Unit
) {
    var currentPlayerIndex by remember { mutableIntStateOf(0) }
    var turnPhase by remember { mutableStateOf(TurnPhase.CHOOSE) }
    var activeCardType by remember { mutableStateOf(CardType.NONE) }
    var currentQuestion by remember { mutableStateOf("") }
    var currentCategory by remember { mutableStateOf("") }
    var cardCounter by remember { mutableIntStateOf(0) }

    val usedTruths = remember { mutableSetOf<String>() }
    val usedDares = remember { mutableSetOf<String>() }

    var timerSeconds by remember { mutableIntStateOf(0) }
    var isTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, timerSeconds) {
        if (isTimerRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        } else if (timerSeconds == 0) {
            isTimerRunning = false
        }
    }

    val activeTruths = remember(levels, selectedMode) {
        when (selectedMode) {
            GameMode.AllMix -> levels.flatMap { it.truths }.distinct()
            GameMode.FriendsMix -> levels.filter { it.level == 1 || it.level == 2 }.flatMap { it.truths }.distinct()
            is GameMode.SingleLevel -> levels[selectedMode.levelIndex].truths
        }
    }
    val activeDares = remember(levels, selectedMode) {
        when (selectedMode) {
            GameMode.AllMix -> levels.flatMap { it.dares }.distinctBy { it.text }
            GameMode.FriendsMix -> levels.filter { it.level == 1 || it.level == 2 }.flatMap { it.dares }.distinctBy { it.text }
            is GameMode.SingleLevel -> levels[selectedMode.levelIndex].dares
        }
    }

    val modeLabel = when (selectedMode) {
        GameMode.AllMix -> "Все уровни (1–6)"
        GameMode.FriendsMix -> "Компания (1–2)"
        is GameMode.SingleLevel -> levels[selectedMode.levelIndex].name.substringBefore(" (")
    }

    val activePlayer = players[currentPlayerIndex]

    fun pickTask(type: CardType) {
        if (type == CardType.TRUTH) {
            var available = activeTruths.filter { it !in usedTruths }
            if (available.isEmpty()) {
                usedTruths.clear()
                available = activeTruths
            }
            val picked = available.randomOrNull() ?: "Нет вопросов"
            usedTruths.add(picked)
            currentQuestion = picked
            currentCategory = ""
        } else {
            var available = activeDares.filter { it.text !in usedDares }
            if (available.isEmpty()) {
                usedDares.clear()
                available = activeDares
            }
            val picked = available.randomOrNull()
            if (picked != null) {
                usedDares.add(picked.text)
                currentQuestion = picked.text
                currentCategory = picked.category
            } else {
                currentQuestion = "Нет заданий"
                currentCategory = ""
            }
        }
        activeCardType = type
        turnPhase = TurnPhase.TASK
        isTimerRunning = false
        timerSeconds = 0
        cardCounter++
    }

    fun nextTurn(completed: Boolean) {
        onPlayersUpdate(
            players.mapIndexed { idx, p ->
                if (idx == currentPlayerIndex) {
                    if (completed) p.copy(completed = p.completed + 1)
                    else p.copy(skipped = p.skipped + 1)
                } else p
            }
        )
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size
        activeCardType = CardType.NONE
        turnPhase = TurnPhase.CHOOSE
        isTimerRunning = false
        timerSeconds = 0
    }

    val accentColor by animateColorAsState(
        targetValue = when (activeCardType) {
            CardType.TRUTH -> MaterialTheme.colorScheme.primary
            CardType.DARE -> MaterialTheme.colorScheme.tertiary
            CardType.NONE -> MaterialTheme.colorScheme.secondary
        },
        animationSpec = tween(450),
        label = "accent"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onExitToSetup) {
                Text("← Режимы", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
            ) {
                Text(
                    text = modeLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
        ) {
            AnimatedContent(
                targetState = activePlayer.name,
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInVertically { -it / 2 }) togetherWith
                            (fadeOut(tween(200)) + slideOutVertically { it / 2 })
                },
                label = "activePlayer"
            ) { name ->
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Ход: $name",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "${activePlayer.completed}✓ / ${activePlayer.skipped}✕",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 14.dp, bottom = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = turnPhase,
                transitionSpec = {
                    (fadeIn(tween(350)) + scaleIn(
                        initialScale = 0.88f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    )) togetherWith (fadeOut(tween(220)) + scaleOut(targetScale = 0.92f))
                },
                label = "turnPhase"
            ) { phase ->
                if (phase == TurnPhase.CHOOSE) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CardIllustration(cardType = CardType.NONE, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "${activePlayer.name}, выбирай:",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(28.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Button(
                                onClick = { pickTask(CardType.TRUTH) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(120.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("ПРАВДА", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { pickTask(CardType.DARE) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(120.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.tertiary,
                                    contentColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                            ) {
                                Text("ДЕЙСТВИЕ", fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = cardCounter,
                        transitionSpec = {
                            (fadeIn(tween(320)) + scaleIn(
                                initialScale = 0.90f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            ) + slideInVertically { it / 10 }) togetherWith
                                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.94f))
                        },
                        label = "taskCard"
                    ) { currentCardId ->
                        val cardScrollState = rememberScrollState()
                        LaunchedEffect(currentCardId) {
                            cardScrollState.scrollTo(0)
                        }

                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                            ),
                            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.6f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                                    .verticalScroll(cardScrollState),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CardIllustration(cardType = activeCardType, tint = accentColor)
                                Spacer(Modifier.height(14.dp))

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accentColor.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = buildString {
                                            append(if (activeCardType == CardType.TRUTH) "ПРАВДА" else "ДЕЙСТВИЕ")
                                            if (currentCategory.isNotEmpty()) append(" • $currentCategory")
                                        },
                                        color = accentColor,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                Text(
                                    text = currentQuestion,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                if (activeCardType == CardType.DARE) {
                                    Spacer(Modifier.height(20.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AssistChip(
                                            onClick = {
                                                timerSeconds = 60
                                                isTimerRunning = true
                                            },
                                            label = { Text("1 мин", color = MaterialTheme.colorScheme.onSurface) },
                                            leadingIcon = { Text("▶", fontSize = 12.sp, color = accentColor) }
                                        )
                                        AssistChip(
                                            onClick = {
                                                timerSeconds = 120
                                                isTimerRunning = true
                                            },
                                            label = { Text("2 мин", color = MaterialTheme.colorScheme.onSurface) },
                                            leadingIcon = { Text("▶", fontSize = 12.sp, color = accentColor) }
                                        )
                                    }
                                    if (timerSeconds > 0) {
                                        Spacer(Modifier.height(8.dp))
                                        val mins = timerSeconds / 60
                                        val secs = timerSeconds % 60
                                        Text(
                                            text = String.format(Locale.getDefault(), "⏱ %02d:%02d", mins, secs),
                                            style = MaterialTheme.typography.titleLarge,
                                            color = accentColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = turnPhase == TurnPhase.TASK,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { nextTurn(completed = false) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text("✕ Пропуск", fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { nextTurn(completed = true) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A),
                            contentColor = Color.White
                        )
                    ) {
                        Text("✓ Выполнено", fontWeight = FontWeight.SemiBold)
                    }
                }

                Button(
                    onClick = { pickTask(activeCardType) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = accentColor
                    ),
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "↻  СМЕНИТЬ ЗАДАНИЕ",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CardIllustration(cardType: CardType, tint: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Canvas(modifier = Modifier.size(64.dp)) {
        val r = (size.minDimension / 2f) * pulse
        drawCircle(color = tint.copy(alpha = 0.14f), radius = r)
        drawCircle(
            color = tint.copy(alpha = 0.65f),
            radius = r * 0.72f,
            style = Stroke(width = 3.dp.toPx())
        )
        if (cardType == CardType.DARE) {
            val path = Path().apply {
                moveTo(center.x, center.y - r * 0.42f)
                lineTo(center.x + r * 0.25f, center.y + r * 0.12f)
                lineTo(center.x, center.y + r * 0.42f)
                lineTo(center.x - r * 0.25f, center.y + r * 0.12f)
                close()
            }
            drawPath(path, color = tint)
        } else {
            drawCircle(color = tint, radius = r * 0.24f)
        }
    }
}

fun nextDefaultPlayerName(existingNames: List<String>): String {
    var num = 1
    while (existingNames.any { it.trim().equals("Игрок $num", ignoreCase = true) }) {
        num++
    }
    return "Игрок $num"
}

fun parseLevels(jsonString: String): List<GameLevel> {
    val array = JSONObject(jsonString).getJSONArray("levels")
    val list = mutableListOf<GameLevel>()
    for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        val truthArr = obj.getJSONArray("truth")
        val truths = (0 until truthArr.length()).map { truthArr.getString(it) }.distinct()

        val dareArr = obj.getJSONArray("dare")
        val dares = (0 until dareArr.length()).map { idx ->
            val d = dareArr.getJSONObject(idx)
            DareItem(d.getString("category"), d.getString("text"))
        }.distinctBy { it.text }

        list.add(
            GameLevel(
                level = obj.getInt("level"),
                name = obj.getString("name").replace("РАЗГРЕВ", "РАЗОГРЕВ"),
                goal = obj.getString("goal"),
                truths = truths,
                dares = dares
            )
        )
    }
    return list
}

fun ComponentActivity.loadJsonFromAssets(fileName: String): String? {
    return try {
        assets.open(fileName).bufferedReader().use { it.readText() }
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}