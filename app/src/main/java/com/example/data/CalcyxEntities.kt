package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expression: String,
    val result: String,
    val mode: String = "Standard",
    val isFavorite: Boolean = false,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "conversion_history")
data class ConversionHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val fromUnit: String,
    val toUnit: String,
    val inputValue: String,
    val outputValue: String,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val code: String,
    val name: String,
    val symbol: String,
    val rateToUsd: Double,
    val isCustom: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "multi_workspaces")
data class MultiWorkspaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val panelsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "formulas")
data class FormulaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val description: String,
    val expression: String,
    val variablesCsv: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "timelines")
data class TimelineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val stepsJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "what_if_scenarios")
data class WhatIfScenarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val expression: String,
    val variablesCsv: String,
    val scenariosJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)
