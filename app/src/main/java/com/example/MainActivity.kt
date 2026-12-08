package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.navigation.CalcyxRoutes
import com.example.ui.screens.AboutCalcyxScreen
import com.example.ui.screens.CalculationTimelineScreen
import com.example.ui.screens.CameraMathScannerScreen
import com.example.ui.screens.CurrencyConverterScreen
import com.example.ui.screens.FormulaVaultScreen
import com.example.ui.screens.GraphingCalculatorScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MultiCalculateScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartToolDetailScreen
import com.example.ui.screens.SmartToolsHubScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StandardCalculatorScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.screens.VoiceCalculatorScreen
import com.example.ui.screens.WhatIfCalculatorScreen
import com.example.ui.theme.CalcyxTheme
import com.example.ui.theme.LocalCalcyxColors
import com.example.viewmodel.CalcyxViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalcyxApp()
        }
    }
}

private data class BottomNavTab(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val isCenterCalc: Boolean = false
)

@Composable
fun CalcyxApp(viewModel: CalcyxViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val history by viewModel.calculationHistory.collectAsStateWithLifecycle()
    val conversions by viewModel.conversionHistory.collectAsStateWithLifecycle()
    val currencyRates by viewModel.currencyRates.collectAsStateWithLifecycle()
    val workspaces by viewModel.multiWorkspaces.collectAsStateWithLifecycle()
    val formulas by viewModel.formulas.collectAsStateWithLifecycle()
    val timelines by viewModel.timelines.collectAsStateWithLifecycle()
    val whatIfScenarios by viewModel.whatIfScenarios.collectAsStateWithLifecycle()

    CalcyxTheme(themeState = settings.themeState) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: CalcyxRoutes.SPLASH

        val calcTargetRoute = if (settings.defaultCalculatorMode == "Scientific") {
            CalcyxRoutes.SCIENTIFIC
        } else {
            CalcyxRoutes.STANDARD
        }

        val tabs = listOf(
            BottomNavTab("Home", CalcyxRoutes.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
            BottomNavTab("Tools", CalcyxRoutes.SMART_TOOLS, Icons.Rounded.Build, Icons.Outlined.Build),
            BottomNavTab("Calc", calcTargetRoute, Icons.Rounded.Calculate, Icons.Rounded.Calculate, isCenterCalc = true),
            BottomNavTab("History", CalcyxRoutes.HISTORY, Icons.Rounded.History, Icons.Outlined.History),
            BottomNavTab("Settings", CalcyxRoutes.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )

        val showBottomNav = currentRoute != CalcyxRoutes.SPLASH

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(CalcyxRoutes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun navigateTo(route: String) {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp && showBottomNav

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showBottomNav && !useRail) {
                        CalcyxBottomBar(
                            tabs = tabs,
                            currentRoute = currentRoute,
                            onSelect = { tab ->
                                if (tab.route == CalcyxRoutes.HOME) {
                                    navController.popBackStack(CalcyxRoutes.HOME, inclusive = false)
                                } else {
                                    navigateTopLevel(tab.route)
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        val ext = LocalCalcyxColors.current
                        NavigationRail(
                            containerColor = ext.glassSurfaceElevated,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            tabs.forEach { tab ->
                                val selected = currentRoute == tab.route ||
                                    (tab.isCenterCalc && (currentRoute == CalcyxRoutes.STANDARD || currentRoute == CalcyxRoutes.SCIENTIFIC))
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = CalcyxRoutes.SPLASH,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(CalcyxRoutes.SPLASH) {
                            SplashScreen(
                                animationsEnabled = settings.themeState.animationsEnabled,
                                onFinished = {
                                    navController.navigate(CalcyxRoutes.HOME) {
                                        popUpTo(CalcyxRoutes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(CalcyxRoutes.HOME) {
                            HomeDashboardScreen(
                                calcState = calcState,
                                settings = settings,
                                recentHistory = history,
                                onNavigate = ::navigateTo,
                                onQuickEvaluate = { expr ->
                                    viewModel.setExpression(expr)
                                    viewModel.evaluateAndSave("Standard")
                                },
                                onOpenHistoryItem = { item ->
                                    viewModel.loadHistoryItemIntoCalculator(item)
                                }
                            )
                        }

                        composable(CalcyxRoutes.STANDARD) {
                            StandardCalculatorScreen(
                                calcState = calcState,
                                settings = settings,
                                onAppendToken = viewModel::appendToken,
                                onBackspace = viewModel::backspace,
                                onClear = viewModel::clearCalculator,
                                onToggleSign = viewModel::toggleSign,
                                onSmartParen = viewModel::insertSmartParenthesis,
                                onSquare = viewModel::applySquare,
                                onReciprocal = viewModel::applyReciprocal,
                                onEvaluate = { viewModel.evaluateAndSave("Standard") },
                                onToggleAngleMode = viewModel::toggleAngleMode,
                                onSwitchToScientific = { navigateTo(CalcyxRoutes.SCIENTIFIC) },
                                onOpenHistory = { navigateTo(CalcyxRoutes.HISTORY) }
                            )
                        }

                        composable(CalcyxRoutes.SCIENTIFIC) {
                            ScientificCalculatorScreen(
                                calcState = calcState,
                                settings = settings,
                                onAppendToken = viewModel::appendToken,
                                onBackspace = viewModel::backspace,
                                onClear = viewModel::clearCalculator,
                                onEvaluate = { viewModel.evaluateAndSave("Scientific") },
                                onToggleAngleMode = viewModel::toggleAngleMode,
                                onToggleInverse = viewModel::toggleInverseMode,
                                onToggleSciNotation = viewModel::toggleScientificNotation,
                                onToggleFraction = viewModel::toggleFractionDisplay,
                                onSwitchToStandard = { navigateTo(CalcyxRoutes.STANDARD) }
                            )
                        }

                        composable(CalcyxRoutes.GRAPHING) {
                            GraphingCalculatorScreen(onBack = { navController.popBackStack() })
                        }

                        composable(CalcyxRoutes.SMART_TOOLS) {
                            SmartToolsHubScreen(
                                favoriteToolIds = settings.favoriteTools,
                                onSelectTool = { id -> navigateTo(CalcyxRoutes.smartToolDetail(id)) },
                                onToggleFavorite = viewModel::toggleFavoriteTool,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = CalcyxRoutes.SMART_TOOL_DETAIL,
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                        ) { entry ->
                            val toolId = entry.arguments?.getString("toolId") ?: "percentage"
                            SmartToolDetailScreen(
                                toolId = toolId,
                                isFavorite = toolId in settings.favoriteTools,
                                onToggleFavorite = { viewModel.toggleFavoriteTool(toolId) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.UNIT_CONVERTER) {
                            UnitConverterScreen(
                                precision = settings.decimalPrecision,
                                conversionHistory = conversions,
                                onSaveConversion = viewModel::saveConversion,
                                onToggleFavorite = viewModel::toggleFavoriteConversion,
                                onClearConversions = viewModel::clearConversions,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.CURRENCY_CONVERTER) {
                            CurrencyConverterScreen(
                                rates = currencyRates,
                                precision = settings.decimalPrecision,
                                onUpsertRate = viewModel::upsertCurrencyRate,
                                onResetRates = viewModel::resetCurrencyRates,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.HISTORY) {
                            HistoryScreen(
                                history = history,
                                onToggleFavorite = viewModel::toggleFavoriteCalculation,
                                onUpdateNote = viewModel::updateCalculationNote,
                                onDeleteItem = viewModel::deleteCalculation,
                                onClearAll = viewModel::clearHistory,
                                onReopenItem = { item ->
                                    viewModel.loadHistoryItemIntoCalculator(item)
                                    navigateTo(if (item.mode == "Scientific") CalcyxRoutes.SCIENTIFIC else CalcyxRoutes.STANDARD)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.MULTI_CALCULATE) {
                            MultiCalculateScreen(
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                savedWorkspaces = workspaces,
                                onSaveWorkspace = viewModel::saveWorkspace,
                                onDeleteWorkspace = viewModel::deleteWorkspace,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.FORMULA_VAULT) {
                            FormulaVaultScreen(
                                formulas = formulas,
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                onSaveFormula = viewModel::saveFormula,
                                onDeleteFormula = viewModel::deleteFormula,
                                onSaveCalculationToHistory = viewModel::saveExternalCalculation,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.TIMELINE) {
                            CalculationTimelineScreen(
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                savedTimelines = timelines,
                                onSaveTimeline = viewModel::saveTimeline,
                                onDeleteTimeline = viewModel::deleteTimeline,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.WHAT_IF) {
                            WhatIfCalculatorScreen(
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                savedScenarios = whatIfScenarios,
                                onSaveScenario = viewModel::saveWhatIfScenario,
                                onDeleteScenario = viewModel::deleteWhatIfScenario,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.CAMERA_SCANNER) {
                            CameraMathScannerScreen(
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                onSaveCalculation = viewModel::saveExternalCalculation,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.VOICE_CALCULATOR) {
                            VoiceCalculatorScreen(
                                angleMode = settings.angleMode,
                                precision = settings.decimalPrecision,
                                onSaveCalculation = viewModel::saveExternalCalculation,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.THEME_STUDIO) {
                            ThemeStudioScreen(
                                themeState = settings.themeState,
                                onUpdateTheme = viewModel::updateTheme,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.SETTINGS) {
                            SettingsScreen(
                                settings = settings,
                                historyCount = history.size,
                                onToggleDarkTheme = { isDark ->
                                    viewModel.updateTheme { it.copy(isDarkTheme = isDark) }
                                },
                                onSetDefaultMode = viewModel::setDefaultMode,
                                onSetPrecision = viewModel::setPrecision,
                                onSetAngleMode = viewModel::setAngleMode,
                                onSetSound = { enabled ->
                                    viewModel.updateTheme { it.copy(soundEnabled = enabled) }
                                },
                                onSetHaptics = { enabled ->
                                    viewModel.updateTheme { it.copy(hapticsEnabled = enabled) }
                                },
                                onSetLanguage = viewModel::setLanguage,
                                onClearHistory = viewModel::clearHistory,
                                onExportBackupJson = { viewModel.repository.exportBackupJson() },
                                onImportBackupJson = { json -> viewModel.repository.importBackupJson(json) },
                                onOpenThemeStudio = { navigateTo(CalcyxRoutes.THEME_STUDIO) },
                                onOpenAbout = { navigateTo(CalcyxRoutes.ABOUT) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CalcyxRoutes.ABOUT) {
                            AboutCalcyxScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalcyxBottomBar(
    tabs: List<BottomNavTab>,
    currentRoute: String,
    onSelect: (BottomNavTab) -> Unit
) {
    val ext = LocalCalcyxColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(ext.glassSurfaceElevated.copy(alpha = 0.96f))
            .border(1.dp, ext.glassBorder)
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .testTag("bottom_nav_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route ||
                    (tab.isCenterCalc && (currentRoute == CalcyxRoutes.STANDARD || currentRoute == CalcyxRoutes.SCIENTIFIC))
                if (tab.isCenterCalc) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(listOf(ext.keyAccentStart, ext.keyAccentEnd))
                            )
                            .clickable { onSelect(tab) }
                            .testTag("nav_tab_${tab.label.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.selectedIcon,
                            contentDescription = tab.label,
                            tint = if (ext.isDark) Color(0xFF06150C) else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(tab) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("nav_tab_${tab.label.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = if (selected) ext.keyAccentStart else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            color = if (selected) ext.keyAccentStart else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
