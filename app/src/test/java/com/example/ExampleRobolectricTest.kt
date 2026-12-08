package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CalcyxDatabase
import com.example.data.CalcyxRepository
import com.example.data.CalcyxSettings
import com.example.data.CurrencyRateEntity
import com.example.data.FormulaEntity
import com.example.data.PreferencesStore
import com.example.data.TimelineEntity
import com.example.data.WhatIfScenarioEntity
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.ui.screens.AboutCalcyxScreen
import com.example.ui.screens.CurrencyConverterScreen
import com.example.ui.screens.GraphingCalculatorScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.StandardCalculatorScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.theme.CalcyxTheme
import com.example.ui.theme.CalcyxThemeState
import com.example.viewmodel.CalculatorUiState
import com.example.viewmodel.CalcyxViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: CalcyxDatabase
    private lateinit var repo: CalcyxRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, CalcyxDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = CalcyxRepository(db, PreferencesStore(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app branding and credits match CALCYX spec`() {
        assertEquals("CALCYX", context.getString(R.string.app_name))
        assertEquals("Calculate Beyond Limits", context.getString(R.string.tagline))
        assertEquals("Developed by Awais", context.getString(R.string.developer_credit))
    }

    @Test
    fun `room persistence and backup restore roundtrip works offline`() = runBlocking {
        repo.saveCalculation("25 * 8", "200", "Standard")
        repo.saveFormula(
            FormulaEntity(
                name = "Density",
                category = "Physics",
                description = "Mass over volume",
                expression = "m / V",
                variablesCsv = "m,V"
            )
        )
        repo.upsertCurrencyRate(CurrencyRateEntity("USD", "US Dollar", "$", 1.0))
        repo.upsertCurrencyRate(CurrencyRateEntity("PKR", "Pakistani Rupee", "₨", 280.0, isCustom = true))
        repo.saveTimeline(TimelineEntity(title = "Chain 1", stepsJson = "[]"))
        repo.saveWhatIfScenario(
            WhatIfScenarioEntity(
                title = "Margin Test",
                expression = "a * b",
                variablesCsv = "a,b",
                scenariosJson = "[]"
            )
        )

        val backupJson = repo.exportBackupJson()
        assertTrue(backupJson.contains("25 * 8"))
        assertTrue(backupJson.contains("Density"))
        assertTrue(backupJson.contains("Chain 1"))
        assertTrue(backupJson.contains("Margin Test"))

        repo.clearAllCalculations()
        assertEquals(0, db.calculationHistoryDao().getAllOnce().size)

        val restoreResult = repo.importBackupJson(backupJson)
        assertTrue(restoreResult.isSuccess)
        assertEquals(1, db.calculationHistoryDao().getAllOnce().size)
    }

    @Test
    fun `standard calculator UI keypad computes expression accurately with ViewModel`() {
        val vm = CalcyxViewModel(context as Application)
        composeRule.setContent {
            val calcState by vm.calcState.collectAsStateWithLifecycle()
            val settings by vm.settings.collectAsStateWithLifecycle()
            CalcyxTheme(settings.themeState) {
                StandardCalculatorScreen(
                    calcState = calcState,
                    settings = settings,
                    onAppendToken = vm::appendToken,
                    onBackspace = vm::backspace,
                    onClear = vm::clearCalculator,
                    onToggleSign = vm::toggleSign,
                    onSmartParen = vm::insertSmartParenthesis,
                    onSquare = vm::applySquare,
                    onReciprocal = vm::applyReciprocal,
                    onEvaluate = { vm.evaluateAndSave("Standard") },
                    onToggleAngleMode = vm::toggleAngleMode,
                    onSwitchToScientific = {},
                    onOpenHistory = {}
                )
            }
        }

        composeRule.onNodeWithTag("key_7").performClick()
        composeRule.onNodeWithTag("key_mul").performClick()
        composeRule.onNodeWithTag("key_8").performClick()
        composeRule.onNodeWithTag("key_equals").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("std_result_text").assertTextContains("56")
    }

    @Test
    fun `scientific calculator computes sin and pi`() {
        composeRule.setContent {
            var state by remember { mutableStateOf(CalculatorUiState()) }
            CalcyxTheme {
                ScientificCalculatorScreen(
                    calcState = state,
                    settings = CalcyxSettings(angleMode = AngleMode.DEG),
                    onAppendToken = { tok -> state = state.copy(expression = state.expression + tok) },
                    onBackspace = {},
                    onClear = { state = CalculatorUiState() },
                    onEvaluate = {
                        val res = MathEngine.evaluate(state.expression, AngleMode.DEG)
                        if (res is MathResult.Success) {
                            state = state.copy(result = res.formatted)
                        }
                    },
                    onToggleAngleMode = {},
                    onToggleInverse = {},
                    onToggleSciNotation = {},
                    onToggleFraction = {},
                    onSwitchToStandard = {}
                )
            }
        }

        composeRule.onNodeWithTag("key_sin").performScrollTo().performClick()
        composeRule.onNode(hasClickAction() and hasText("3")).performScrollTo().performClick()
        composeRule.onNode(hasClickAction() and hasText("0")).performScrollTo().performClick()
        composeRule.onNode(hasClickAction() and hasText(")")).performScrollTo().performClick()
        composeRule.onNodeWithTag("sci_key_equals").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("sci_result_text").performScrollTo().assertTextContains("0.5")
    }

    @Test
    fun `about screen displays branding and developer credit`() {
        composeRule.setContent {
            CalcyxTheme(CalcyxThemeState()) {
                AboutCalcyxScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("CALCYX").assertIsDisplayed()
        composeRule.onNodeWithText("Calculate Beyond Limits").assertIsDisplayed()
        composeRule.onNodeWithText("Developed by Awais").assertIsDisplayed()
    }

    @Test
    fun `currency converter calculates manual rate accurately`() {
        composeRule.setContent {
            CalcyxTheme {
                CurrencyConverterScreen(
                    rates = CalcyxDatabase.defaultCurrencies,
                    precision = 4,
                    onUpsertRate = {},
                    onResetRates = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("currency_converted_output").assertTextContains("27850", substring = true)
    }

    @Test
    fun `unit converter swap button swaps units cleanly`() {
        composeRule.setContent {
            CalcyxTheme {
                UnitConverterScreen(
                    precision = 6,
                    conversionHistory = emptyList(),
                    onSaveConversion = { _, _, _, _, _ -> },
                    onToggleFavorite = {},
                    onClearConversions = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_output_result").assertTextContains("0.1", substring = true)
        composeRule.onNodeWithTag("unit_swap_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_output_result").assertTextContains("100000", substring = true)
    }

    @Test
    fun `graphing calculator renders and zooms cleanly`() {
        composeRule.setContent {
            CalcyxTheme {
                GraphingCalculatorScreen(onBack = {})
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("graph_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("graph_zoom_in").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `theme studio renders and switches preset cleanly`() {
        composeRule.setContent {
            var theme by remember { mutableStateOf(CalcyxThemeState()) }
            CalcyxTheme(theme) {
                ThemeStudioScreen(
                    themeState = theme,
                    onUpdateTheme = { fn -> theme = fn(theme) },
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("theme_studio_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("preset_MIDNIGHT_GOLD").performClick()
        composeRule.waitForIdle()
    }
}
