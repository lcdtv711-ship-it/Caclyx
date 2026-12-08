package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculationHistoryEntity
import com.example.data.CalcyxDatabase
import com.example.data.CalcyxRepository
import com.example.data.CalcyxSettings
import com.example.data.ConversionHistoryEntity
import com.example.data.CurrencyRateEntity
import com.example.data.FormulaEntity
import com.example.data.MultiWorkspaceEntity
import com.example.data.PreferencesStore
import com.example.data.TimelineEntity
import com.example.data.WhatIfScenarioEntity
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.ui.theme.CalcyxThemeState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val result: String = "0",
    val livePreview: String = "",
    val fractionPreview: String? = null,
    val errorMessage: String? = null,
    val lastAnswer: Double = 0.0,
    val scientificNotation: Boolean = false,
    val showFraction: Boolean = false,
    val inverseMode: Boolean = false
)

class CalcyxViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CalcyxDatabase.getInstance(application)
    private val preferencesStore = PreferencesStore(application)
    val repository = CalcyxRepository(database, preferencesStore)

    val settings: StateFlow<CalcyxSettings> = preferencesStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalcyxSettings()
    )

    val calculationHistory: StateFlow<List<CalculationHistoryEntity>> =
        repository.calculationHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val conversionHistory: StateFlow<List<ConversionHistoryEntity>> =
        repository.conversionHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currencyRates: StateFlow<List<CurrencyRateEntity>> =
        repository.currencyRates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val multiWorkspaces: StateFlow<List<MultiWorkspaceEntity>> =
        repository.multiWorkspaces.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val formulas: StateFlow<List<FormulaEntity>> =
        repository.formulas.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timelines: StateFlow<List<TimelineEntity>> =
        repository.timelines.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val whatIfScenarios: StateFlow<List<WhatIfScenarioEntity>> =
        repository.whatIfScenarios.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureCurrenciesSeeded()
            repository.ensureFormulasSeeded()
        }
    }

    fun appendToken(token: String) {
        _calcState.update { state ->
            val current = state.expression
            val next = if (current.isEmpty() && token in listOf("+", "*", "/", "×", "÷", "^")) {
                if (state.lastAnswer != 0.0) "${MathEngine.formatNumber(state.lastAnswer, settings.value.decimalPrecision)}$token" else current
            } else {
                current + token
            }
            recomputePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun setExpression(expr: String) {
        _calcState.update { state ->
            recomputePreview(state.copy(expression = expr, errorMessage = null))
        }
    }

    fun backspace() {
        _calcState.update { state ->
            if (state.expression.isEmpty()) return@update state
            val next = state.expression.dropLast(1)
            recomputePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun clearCalculator() {
        _calcState.update {
            it.copy(
                expression = "",
                result = "0",
                livePreview = "",
                fractionPreview = null,
                errorMessage = null
            )
        }
    }

    fun toggleSign() {
        _calcState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty()) {
                val res = state.result
                if (res != "0" && res != "Error") {
                    val toggled = if (res.startsWith("-")) res.drop(1) else "-$res"
                    return@update recomputePreview(state.copy(expression = toggled, errorMessage = null))
                }
                return@update state.copy(expression = "-")
            }
            val next = if (expr.startsWith("-(") && expr.endsWith(")")) {
                expr.substring(2, expr.length - 1)
            } else if (expr.startsWith("-")) {
                expr.drop(1)
            } else {
                "-($expr)"
            }
            recomputePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun insertSmartParenthesis() {
        _calcState.update { state ->
            val expr = state.expression
            val open = expr.count { it == '(' }
            val close = expr.count { it == ')' }
            val last = expr.lastOrNull()
            val token = if (open > close && last != null && (last.isDigit() || last == ')' || last == 'π' || last == 'e' || last == '!')) {
                ")"
            } else {
                "("
            }
            recomputePreview(state.copy(expression = expr + token, errorMessage = null))
        }
    }

    fun applyReciprocal() {
        _calcState.update { state ->
            val target = state.expression.ifBlank { state.result }
            val next = "1/($target)"
            recomputePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun applySquare() {
        _calcState.update { state ->
            val target = state.expression.ifBlank { state.result }
            val next = "($target)^2"
            recomputePreview(state.copy(expression = next, errorMessage = null))
        }
    }

    fun toggleScientificNotation() {
        _calcState.update { state ->
            val next = !state.scientificNotation
            val updated = state.copy(scientificNotation = next)
            if (updated.expression.isNotBlank()) recomputePreview(updated) else updated
        }
    }

    fun toggleFractionDisplay() {
        _calcState.update { it.copy(showFraction = !it.showFraction) }
    }

    fun toggleInverseMode() {
        _calcState.update { it.copy(inverseMode = !it.inverseMode) }
    }

    fun toggleAngleMode() {
        viewModelScope.launch {
            val next = if (settings.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
            preferencesStore.setAngleMode(next)
            _calcState.update { recomputePreview(it) }
        }
    }

    fun evaluateAndSave(mode: String) {
        val expr = _calcState.value.expression
        if (expr.isBlank()) return
        val cfg = settings.value
        val evalResult = MathEngine.evaluate(
            expression = expr,
            angleMode = cfg.angleMode,
            variables = mapOf("ans" to _calcState.value.lastAnswer),
            precision = cfg.decimalPrecision,
            scientificNotation = _calcState.value.scientificNotation
        )
        when (evalResult) {
            is MathResult.Success -> {
                val frac = MathEngine.toFractionString(evalResult.value)
                _calcState.update {
                    it.copy(
                        result = evalResult.formatted,
                        livePreview = "${expr} = ${evalResult.formatted}",
                        fractionPreview = frac,
                        lastAnswer = evalResult.value,
                        errorMessage = null
                    )
                }
                viewModelScope.launch {
                    repository.saveCalculation(expr, evalResult.formatted, mode)
                }
            }
            is MathResult.Error -> {
                _calcState.update {
                    it.copy(errorMessage = evalResult.message)
                }
            }
        }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(result = "0", livePreview = "", fractionPreview = null)
        }
        val cfg = settings.value
        val res = MathEngine.evaluate(
            expression = state.expression,
            angleMode = cfg.angleMode,
            variables = mapOf("ans" to state.lastAnswer),
            precision = cfg.decimalPrecision,
            scientificNotation = state.scientificNotation
        )
        return when (res) {
            is MathResult.Success -> state.copy(
                result = res.formatted,
                livePreview = res.formatted,
                fractionPreview = MathEngine.toFractionString(res.value)
            )
            is MathResult.Error -> state.copy(
                livePreview = ""
            )
        }
    }

    fun loadHistoryItemIntoCalculator(item: CalculationHistoryEntity) {
        _calcState.update {
            recomputePreview(
                it.copy(
                    expression = item.expression,
                    result = item.result,
                    errorMessage = null
                )
            )
        }
    }

    fun saveExternalCalculation(expression: String, result: String, mode: String) {
        viewModelScope.launch {
            repository.saveCalculation(expression, result, mode)
        }
    }

    fun toggleFavoriteCalculation(item: CalculationHistoryEntity) {
        viewModelScope.launch {
            repository.updateCalculation(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun updateCalculationNote(item: CalculationHistoryEntity, note: String) {
        viewModelScope.launch {
            repository.updateCalculation(item.copy(note = note))
        }
    }

    fun deleteCalculation(id: Long) {
        viewModelScope.launch { repository.deleteCalculation(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearAllCalculations() }
    }

    fun updateTheme(transform: (CalcyxThemeState) -> CalcyxThemeState) {
        viewModelScope.launch { preferencesStore.updateTheme(transform) }
    }

    fun setPrecision(precision: Int) {
        viewModelScope.launch { preferencesStore.setPrecision(precision) }
    }

    fun setDefaultMode(mode: String) {
        viewModelScope.launch { preferencesStore.setDefaultMode(mode) }
    }

    fun setAngleMode(mode: AngleMode) {
        viewModelScope.launch { preferencesStore.setAngleMode(mode) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { preferencesStore.setLanguage(language) }
    }

    fun toggleFavoriteTool(toolId: String) {
        viewModelScope.launch { preferencesStore.toggleFavoriteTool(toolId) }
    }

    fun saveConversion(category: String, from: String, to: String, input: String, output: String) {
        viewModelScope.launch { repository.saveConversion(category, from, to, input, output) }
    }

    fun toggleFavoriteConversion(item: ConversionHistoryEntity) {
        viewModelScope.launch { repository.toggleFavoriteConversion(item) }
    }

    fun clearConversions() {
        viewModelScope.launch { repository.clearConversions() }
    }

    fun upsertCurrencyRate(rate: CurrencyRateEntity) {
        viewModelScope.launch { repository.upsertCurrencyRate(rate) }
    }

    fun resetCurrencyRates() {
        viewModelScope.launch { repository.resetCurrencyRates() }
    }

    fun saveWorkspace(workspace: MultiWorkspaceEntity) {
        viewModelScope.launch { repository.saveWorkspace(workspace) }
    }

    fun deleteWorkspace(id: Long) {
        viewModelScope.launch { repository.deleteWorkspace(id) }
    }

    fun saveFormula(formula: FormulaEntity) {
        viewModelScope.launch { repository.saveFormula(formula) }
    }

    fun deleteFormula(id: Long) {
        viewModelScope.launch { repository.deleteFormula(id) }
    }

    fun saveTimeline(timeline: TimelineEntity) {
        viewModelScope.launch { repository.saveTimeline(timeline) }
    }

    fun deleteTimeline(id: Long) {
        viewModelScope.launch { repository.deleteTimeline(id) }
    }

    fun saveWhatIfScenario(scenario: WhatIfScenarioEntity) {
        viewModelScope.launch { repository.saveWhatIfScenario(scenario) }
    }

    fun deleteWhatIfScenario(id: Long) {
        viewModelScope.launch { repository.deleteWhatIfScenario(id) }
    }
}
