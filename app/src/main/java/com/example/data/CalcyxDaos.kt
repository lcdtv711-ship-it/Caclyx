package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationHistoryDao {
    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<CalculationHistoryEntity>>

    @Query("SELECT * FROM calculation_history ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<CalculationHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CalculationHistoryEntity): Long

    @Update
    suspend fun update(item: CalculationHistoryEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}

@Dao
interface ConversionHistoryDao {
    @Query("SELECT * FROM conversion_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ConversionHistoryEntity>>

    @Query("SELECT * FROM conversion_history ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<ConversionHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ConversionHistoryEntity): Long

    @Update
    suspend fun update(item: ConversionHistoryEntity)

    @Query("DELETE FROM conversion_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM conversion_history")
    suspend fun clearAll()
}

@Dao
interface CurrencyRateDao {
    @Query("SELECT * FROM currency_rates ORDER BY code ASC")
    fun observeAll(): Flow<List<CurrencyRateEntity>>

    @Query("SELECT * FROM currency_rates ORDER BY code ASC")
    suspend fun getAllOnce(): List<CurrencyRateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(rates: List<CurrencyRateEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rate: CurrencyRateEntity)
}

@Dao
interface MultiWorkspaceDao {
    @Query("SELECT * FROM multi_workspaces ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<MultiWorkspaceEntity>>

    @Query("SELECT * FROM multi_workspaces ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<MultiWorkspaceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(workspace: MultiWorkspaceEntity): Long

    @Query("DELETE FROM multi_workspaces WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<FormulaEntity>>

    @Query("SELECT * FROM formulas ORDER BY isFavorite DESC, createdAt DESC")
    suspend fun getAllOnce(): List<FormulaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(formula: FormulaEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(formulas: List<FormulaEntity>)

    @Query("DELETE FROM formulas WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TimelineDao {
    @Query("SELECT * FROM timelines ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<TimelineEntity>>

    @Query("SELECT * FROM timelines ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<TimelineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(timeline: TimelineEntity): Long

    @Query("DELETE FROM timelines WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface WhatIfScenarioDao {
    @Query("SELECT * FROM what_if_scenarios ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<WhatIfScenarioEntity>>

    @Query("SELECT * FROM what_if_scenarios ORDER BY updatedAt DESC")
    suspend fun getAllOnce(): List<WhatIfScenarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(scenario: WhatIfScenarioEntity): Long

    @Query("DELETE FROM what_if_scenarios WHERE id = :id")
    suspend fun deleteById(id: Long)
}
