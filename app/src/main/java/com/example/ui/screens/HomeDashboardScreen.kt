package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationHistoryEntity
import com.example.data.CalcyxSettings
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.navigation.CalcyxRoutes
import com.example.tools.SmartToolsCatalog
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxLogoEmblem
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import com.example.viewmodel.CalculatorUiState

private data class WorkspaceShortcut(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val tag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    calcState: CalculatorUiState,
    settings: CalcyxSettings,
    recentHistory: List<CalculationHistoryEntity>,
    onNavigate: (String) -> Unit,
    onQuickEvaluate: (String) -> Unit,
    onOpenHistoryItem: (CalculationHistoryEntity) -> Unit
) {
    val ext = LocalCalcyxColors.current
    var showNavSheet by remember { mutableStateOf(false) }
    var quickInput by remember { mutableStateOf(calcState.expression.ifBlank { "(25 * 8) + 9^2" }) }

    val quickEval = remember(quickInput, settings.angleMode, settings.decimalPrecision) {
        MathEngine.evaluate(quickInput, settings.angleMode, precision = settings.decimalPrecision)
    }

    val allNavItems = remember {
        listOf(
            WorkspaceShortcut("Standard Calculator", "Essential everyday math", Icons.Rounded.Calculate, CalcyxRoutes.STANDARD, "menu_standard"),
            WorkspaceShortcut("Scientific Calculator", "Trig, logs, powers & roots", Icons.Rounded.Science, CalcyxRoutes.SCIENTIFIC, "menu_scientific"),
            WorkspaceShortcut("Graphing Calculator", "Multi-function plotting & roots", Icons.Rounded.AutoGraph, CalcyxRoutes.GRAPHING, "menu_graphing"),
            WorkspaceShortcut("Smart Tools (20)", "Finance, math & lifestyle tools", Icons.Rounded.Build, CalcyxRoutes.SMART_TOOLS, "menu_smart_tools"),
            WorkspaceShortcut("Unit Converter", "12 unit categories", Icons.Rounded.CompareArrows, CalcyxRoutes.UNIT_CONVERTER, "menu_unit_converter"),
            WorkspaceShortcut("Currency Converter", "Offline editable exchange rates", Icons.Rounded.CurrencyExchange, CalcyxRoutes.CURRENCY_CONVERTER, "menu_currency"),
            WorkspaceShortcut("Calculation History", "Search, notes & favorites", Icons.Rounded.History, CalcyxRoutes.HISTORY, "menu_history"),
            WorkspaceShortcut("Multi-Calculate", "Parallel workspaces", Icons.Rounded.ViewModule, CalcyxRoutes.MULTI_CALCULATE, "menu_multi_calc"),
            WorkspaceShortcut("Formula Vault", "Custom formulas & variables", Icons.Rounded.Functions, CalcyxRoutes.FORMULA_VAULT, "menu_formula_vault"),
            WorkspaceShortcut("Calculation Timeline", "Linked step-by-step chains", Icons.Rounded.Timeline, CalcyxRoutes.TIMELINE, "menu_timeline"),
            WorkspaceShortcut("What-If Calculator", "Compare variable scenarios", Icons.Rounded.Tune, CalcyxRoutes.WHAT_IF, "menu_what_if"),
            WorkspaceShortcut("Camera Math Scanner", "On-device OCR math capture", Icons.Rounded.CameraAlt, CalcyxRoutes.CAMERA_SCANNER, "menu_scanner"),
            WorkspaceShortcut("Voice Calculator", "Spoken math recognition", Icons.Rounded.Mic, CalcyxRoutes.VOICE_CALCULATOR, "menu_voice"),
            WorkspaceShortcut("Theme Studio", "Customize Emerald Luxury UI", Icons.Rounded.Palette, CalcyxRoutes.THEME_STUDIO, "menu_theme_studio"),
            WorkspaceShortcut("Settings", "Precision, modes & backup", Icons.Rounded.Settings, CalcyxRoutes.SETTINGS, "menu_settings"),
            WorkspaceShortcut("About CALCYX", "Version & developer info", Icons.Rounded.Info, CalcyxRoutes.ABOUT, "menu_about")
        )
    }

    CalcyxBackdrop {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .testTag("home_dashboard"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header matching Reference Image
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showNavSheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dashboard_menu_button")
                                .clip(CircleShape)
                                .background(ext.glassSurface)
                                .border(1.dp, ext.glassBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = "Open navigation menu",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        CalcyxLogoEmblem(size = 38.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "CALCYX",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                letterSpacing = 2.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Calculate Beyond Limits",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.goldAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(CalcyxRoutes.THEME_STUDIO) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dashboard_theme_shortcut")
                            .clip(CircleShape)
                            .background(ext.glassSurface)
                            .border(1.dp, ext.goldBorder, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "Theme Studio",
                            tint = ext.goldAccent
                        )
                    }
                }
            }

            // Welcome Banner
            item {
                Column {
                    Text(
                        text = "Welcome back, Awais",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Let's calculate something extraordinary offline.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Hero Main Calculator Display + Quick Evaluation
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ext.goldBorder,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Quick Calculator",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Instant live expression engine",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(listOf(ext.keyAccentStart, ext.keyAccentEnd))
                                )
                                .clickable {
                                    onQuickEvaluate(quickInput)
                                    onNavigate(CalcyxRoutes.STANDARD)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("open_full_calculator")
                        ) {
                            Text(
                                text = "Open Pad",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = quickInput,
                        onValueChange = { quickInput = it },
                        singleLine = true,
                        label = { Text("Quick Expression") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_calc_input"),
                        trailingIcon = {
                            TextButton(
                                onClick = {
                                    onQuickEvaluate(quickInput)
                                }
                            ) {
                                Text("Save", color = ext.keyAccentStart)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (quickEval) {
                                is MathResult.Success -> "= ${quickEval.formatted}"
                                is MathResult.Error -> quickEval.message
                            },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = if (quickEval is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.error,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("+", "-", "*", "/", "^2", "sqrt(", "%").forEach { chip ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, RoundedCornerShape(10.dp))
                                    .clickable { quickInput += chip }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = chip,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = ext.keyAccentStart,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // 2x2 Primary Shortcuts matching Reference Image
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardTileCard(
                            title = "Scientific\nCalculator",
                            icon = Icons.Rounded.Science,
                            modifier = Modifier.weight(1f).testTag("shortcut_scientific"),
                            onClick = { onNavigate(CalcyxRoutes.SCIENTIFIC) }
                        )
                        DashboardTileCard(
                            title = "Graphing\nCalculator",
                            icon = Icons.Rounded.AutoGraph,
                            modifier = Modifier.weight(1f).testTag("shortcut_graphing"),
                            onClick = { onNavigate(CalcyxRoutes.GRAPHING) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardTileCard(
                            title = "Smart\nTools",
                            icon = Icons.Rounded.Build,
                            modifier = Modifier.weight(1f).testTag("shortcut_smart_tools"),
                            onClick = { onNavigate(CalcyxRoutes.SMART_TOOLS) }
                        )
                        DashboardTileCard(
                            title = "Unit\nConverters",
                            icon = Icons.Rounded.CompareArrows,
                            modifier = Modifier.weight(1f).testTag("shortcut_unit_converter"),
                            onClick = { onNavigate(CalcyxRoutes.UNIT_CONVERTER) }
                        )
                    }
                }
            }

            // Specialized Pro Suite
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Workspaces & Capture",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "All Modules",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.keyAccentStart,
                            modifier = Modifier.clickable { showNavSheet = true }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val quickModules = listOf(
                            Triple("Currency", Icons.Rounded.CurrencyExchange, CalcyxRoutes.CURRENCY_CONVERTER),
                            Triple("Multi-Calc", Icons.Rounded.ViewModule, CalcyxRoutes.MULTI_CALCULATE),
                            Triple("Formula Vault", Icons.Rounded.Functions, CalcyxRoutes.FORMULA_VAULT),
                            Triple("Timeline", Icons.Rounded.Timeline, CalcyxRoutes.TIMELINE),
                            Triple("What-If", Icons.Rounded.Tune, CalcyxRoutes.WHAT_IF),
                            Triple("Scan Math", Icons.Rounded.CameraAlt, CalcyxRoutes.CAMERA_SCANNER),
                            Triple("Voice Calc", Icons.Rounded.Mic, CalcyxRoutes.VOICE_CALCULATOR),
                            Triple("Theme Studio", Icons.Rounded.Palette, CalcyxRoutes.THEME_STUDIO)
                        )
                        quickModules.forEach { (label, icon, route) ->
                            GlassCard(
                                onClick = { onNavigate(route) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.testTag("chip_$route")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = ext.goldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favorite Tools
            item {
                val favTools = settings.favoriteTools.mapNotNull { SmartToolsCatalog.findById(it) }
                if (favTools.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Favorite Tools",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            favTools.forEach { tool ->
                                GlassCard(
                                    onClick = { onNavigate(CalcyxRoutes.smartToolDetail(tool.id)) },
                                    contentPadding = PaddingValues(14.dp),
                                    modifier = Modifier.width(156.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = tool.icon,
                                            contentDescription = tool.title,
                                            tint = ext.keyAccentStart,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Favorite",
                                            tint = ext.goldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = tool.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tool.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Calculations
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Calculations",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "See All >",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.keyAccentStart,
                        modifier = Modifier
                            .clickable { onNavigate(CalcyxRoutes.HISTORY) }
                            .padding(4.dp)
                    )
                }
            }

            if (recentHistory.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(CalcyxRoutes.STANDARD) }
                    ) {
                        Text(
                            text = "No saved calculations yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap here to open Standard Calculator. Every solved expression is saved locally.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(recentHistory.take(4).size) { index ->
                    val entry = recentHistory[index]
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        onClick = {
                            onOpenHistoryItem(entry)
                            onNavigate(
                                if (entry.mode == "Scientific") CalcyxRoutes.SCIENTIFIC else CalcyxRoutes.STANDARD
                            )
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.expression,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = entry.mode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.goldAccent
                                )
                            }
                            Text(
                                text = "= ${entry.result}",
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = ext.keyAccentStart
                            )
                        }
                    }
                }
            }
        }
    }

    if (showNavSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNavSheet = false },
            containerColor = ext.glassSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        tint = ext.goldAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CALCYX Navigation",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LazyColumn(
                    modifier = Modifier.height(440.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(allNavItems.size) { i ->
                        val item = allNavItems[i]
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(item.tag),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            onClick = {
                                showNavSheet = false
                                onNavigate(item.route)
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        tint = ext.keyAccentStart,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardTileCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    GlassCard(
        modifier = modifier.height(112.dp),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ext.keyOperatorFill)
                    .border(1.dp, ext.glassBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title.replace("\n", " "),
                    tint = ext.keyAccentStart,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 17.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
