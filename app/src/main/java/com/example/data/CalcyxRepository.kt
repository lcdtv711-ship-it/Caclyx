package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class CalcyxRepository(
    private val db: CalcyxDatabase,
    val preferences: PreferencesStore
) {
    val calculationHistory: Flow<List<CalculationHistoryEntity>> = db.calculationHistoryDao().observeAll()
    val conversionHistory: Flow<List<ConversionHistoryEntity>> = db.conversionHistoryDao().observeAll()
    val currencyRates: Flow<List<CurrencyRateEntity>> = db.currencyRateDao().observeAll()
    val multiWorkspaces: Flow<List<MultiWorkspaceEntity>> = db.multiWorkspaceDao().observeAll()
    val formulas: Flow<List<FormulaEntity>> = db.formulaDao().observeAll()
    val timelines: Flow<List<TimelineEntity>> = db.timelineDao().observeAll()
    val whatIfScenarios: Flow<List<WhatIfScenarioEntity>> = db.whatIfScenarioDao().observeAll()

    suspend fun saveCalculation(expression: String, result: String, mode: String) {
        if (expression.isBlank() || result.isBlank()) return
        db.calculationHistoryDao().insert(
            CalculationHistoryEntity(
                expression = expression,
                result = result,
                mode = mode
            )
        )
    }

    suspend fun updateCalculation(item: CalculationHistoryEntity) =
        db.calculationHistoryDao().update(item)

    suspend fun deleteCalculation(id: Long) =
        db.calculationHistoryDao().deleteById(id)

    suspend fun clearAllCalculations() =
        db.calculationHistoryDao().clearAll()

    suspend fun saveConversion(
        category: String,
        fromUnit: String,
        toUnit: String,
        inputValue: String,
        outputValue: String
    ) {
        db.conversionHistoryDao().insert(
            ConversionHistoryEntity(
                category = category,
                fromUnit = fromUnit,
                toUnit = toUnit,
                inputValue = inputValue,
                outputValue = outputValue
            )
        )
    }

    suspend fun toggleFavoriteConversion(item: ConversionHistoryEntity) =
        db.conversionHistoryDao().update(item.copy(isFavorite = !item.isFavorite))

    suspend fun clearConversions() =
        db.conversionHistoryDao().clearAll()

    suspend fun ensureCurrenciesSeeded() {
        if (db.currencyRateDao().getAllOnce().isEmpty()) {
            db.currencyRateDao().upsertAll(CalcyxDatabase.defaultCurrencies)
        }
    }

    suspend fun upsertCurrencyRate(rate: CurrencyRateEntity) =
        db.currencyRateDao().upsert(rate)

    suspend fun resetCurrencyRates() =
        db.currencyRateDao().upsertAll(CalcyxDatabase.defaultCurrencies)

    suspend fun saveWorkspace(workspace: MultiWorkspaceEntity): Long =
        db.multiWorkspaceDao().upsert(workspace)

    suspend fun deleteWorkspace(id: Long) =
        db.multiWorkspaceDao().deleteById(id)

    suspend fun ensureFormulasSeeded() {
        if (db.formulaDao().getAllOnce().isEmpty()) {
            db.formulaDao().upsertAll(CalcyxDatabase.starterFormulas)
        }
    }

    suspend fun saveFormula(formula: FormulaEntity): Long =
        db.formulaDao().upsert(formula)

    suspend fun deleteFormula(id: Long) =
        db.formulaDao().deleteById(id)

    suspend fun saveTimeline(timeline: TimelineEntity): Long =
        db.timelineDao().upsert(timeline)

    suspend fun deleteTimeline(id: Long) =
        db.timelineDao().deleteById(id)

    suspend fun saveWhatIfScenario(scenario: WhatIfScenarioEntity): Long =
        db.whatIfScenarioDao().upsert(scenario)

    suspend fun deleteWhatIfScenario(id: Long) =
        db.whatIfScenarioDao().deleteById(id)

    suspend fun exportBackupJson(): String {
        val root = JSONObject()
        root.put("app", "CALCYX")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val histArray = JSONArray()
        db.calculationHistoryDao().getAllOnce().forEach { h ->
            histArray.put(JSONObject().apply {
                put("expression", h.expression)
                put("result", h.result)
                put("mode", h.mode)
                put("isFavorite", h.isFavorite)
                put("note", h.note)
                put("timestamp", h.timestamp)
            })
        }
        root.put("calculationHistory", histArray)

        val formulaArray = JSONArray()
        db.formulaDao().getAllOnce().forEach { f ->
            formulaArray.put(JSONObject().apply {
                put("name", f.name)
                put("category", f.category)
                put("description", f.description)
                put("expression", f.expression)
                put("variablesCsv", f.variablesCsv)
                put("isFavorite", f.isFavorite)
            })
        }
        root.put("formulas", formulaArray)

        val rateArray = JSONArray()
        db.currencyRateDao().getAllOnce().forEach { c ->
            rateArray.put(JSONObject().apply {
                put("code", c.code)
                put("name", c.name)
                put("symbol", c.symbol)
                put("rateToUsd", c.rateToUsd)
                put("isCustom", c.isCustom)
            })
        }
        root.put("currencyRates", rateArray)

        val wsArray = JSONArray()
        db.multiWorkspaceDao().getAllOnce().forEach { w ->
            wsArray.put(JSONObject().apply {
                put("title", w.title)
                put("panelsJson", w.panelsJson)
            })
        }
        root.put("workspaces", wsArray)

        val tlArray = JSONArray()
        db.timelineDao().getAllOnce().forEach { t ->
            tlArray.put(JSONObject().apply {
                put("title", t.title)
                put("stepsJson", t.stepsJson)
            })
        }
        root.put("timelines", tlArray)

        val wiArray = JSONArray()
        db.whatIfScenarioDao().getAllOnce().forEach { s ->
            wiArray.put(JSONObject().apply {
                put("title", s.title)
                put("expression", s.expression)
                put("variablesCsv", s.variablesCsv)
                put("scenariosJson", s.scenariosJson)
            })
        }
        root.put("whatIfScenarios", wiArray)

        return root.toString(2)
    }

    suspend fun importBackupJson(json: String): Result<Int> {
        return runCatching {
            val root = JSONObject(json)
            require(root.optString("app") == "CALCYX") { "Invalid CALCYX backup format" }
            var importedCount = 0

            root.optJSONArray("calculationHistory")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.calculationHistoryDao().insert(
                        CalculationHistoryEntity(
                            expression = o.getString("expression"),
                            result = o.getString("result"),
                            mode = o.optString("mode", "Standard"),
                            isFavorite = o.optBoolean("isFavorite", false),
                            note = o.optString("note", ""),
                            timestamp = o.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("formulas")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.formulaDao().upsert(
                        FormulaEntity(
                            name = o.getString("name"),
                            category = o.optString("category", "General"),
                            description = o.optString("description", ""),
                            expression = o.getString("expression"),
                            variablesCsv = o.optString("variablesCsv", ""),
                            isFavorite = o.optBoolean("isFavorite", false)
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("currencyRates")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.currencyRateDao().upsert(
                        CurrencyRateEntity(
                            code = o.getString("code"),
                            name = o.getString("name"),
                            symbol = o.getString("symbol"),
                            rateToUsd = o.getDouble("rateToUsd"),
                            isCustom = o.optBoolean("isCustom", false)
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("workspaces")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.multiWorkspaceDao().upsert(
                        MultiWorkspaceEntity(
                            title = o.getString("title"),
                            panelsJson = o.getString("panelsJson")
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("timelines")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.timelineDao().upsert(
                        TimelineEntity(
                            title = o.getString("title"),
                            stepsJson = o.getString("stepsJson")
                        )
                    )
                    importedCount++
                }
            }

            root.optJSONArray("whatIfScenarios")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    db.whatIfScenarioDao().upsert(
                        WhatIfScenarioEntity(
                            title = o.getString("title"),
                            expression = o.getString("expression"),
                            variablesCsv = o.getString("variablesCsv"),
                            scenariosJson = o.getString("scenariosJson")
                        )
                    )
                    importedCount++
                }
            }
            importedCount
        }
    }
}
