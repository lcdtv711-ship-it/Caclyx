package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        CalculationHistoryEntity::class,
        ConversionHistoryEntity::class,
        CurrencyRateEntity::class,
        MultiWorkspaceEntity::class,
        FormulaEntity::class,
        TimelineEntity::class,
        WhatIfScenarioEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CalcyxDatabase : RoomDatabase() {
    abstract fun calculationHistoryDao(): CalculationHistoryDao
    abstract fun conversionHistoryDao(): ConversionHistoryDao
    abstract fun currencyRateDao(): CurrencyRateDao
    abstract fun multiWorkspaceDao(): MultiWorkspaceDao
    abstract fun formulaDao(): FormulaDao
    abstract fun timelineDao(): TimelineDao
    abstract fun whatIfScenarioDao(): WhatIfScenarioDao

    companion object {
        @Volatile
        private var INSTANCE: CalcyxDatabase? = null

        fun getInstance(context: Context): CalcyxDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CalcyxDatabase::class.java,
                    "calcyx_local.db"
                )
                    .addCallback(SeedCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        val defaultCurrencies: List<CurrencyRateEntity> = listOf(
            CurrencyRateEntity("USD", "US Dollar", "$", 1.0),
            CurrencyRateEntity("PKR", "Pakistani Rupee", "₨", 278.50),
            CurrencyRateEntity("EUR", "Euro", "€", 0.92),
            CurrencyRateEntity("GBP", "British Pound", "£", 0.79),
            CurrencyRateEntity("SAR", "Saudi Riyal", "﷼", 3.75),
            CurrencyRateEntity("AED", "UAE Dirham", "د.إ", 3.67),
            CurrencyRateEntity("INR", "Indian Rupee", "₹", 84.10),
            CurrencyRateEntity("CAD", "Canadian Dollar", "C$", 1.39),
            CurrencyRateEntity("AUD", "Australian Dollar", "A$", 1.53),
            CurrencyRateEntity("JPY", "Japanese Yen", "¥", 152.0),
            CurrencyRateEntity("CNY", "Chinese Yuan", "¥", 7.24),
            CurrencyRateEntity("CHF", "Swiss Franc", "CHF", 0.88),
            CurrencyRateEntity("TRY", "Turkish Lira", "₺", 34.20),
            CurrencyRateEntity("SGD", "Singapore Dollar", "S$", 1.34)
        )

        val starterFormulas: List<FormulaEntity> = listOf(
            FormulaEntity(
                name = "Compound Amount",
                category = "Finance",
                description = "Future value with periodic compounding: P * (1 + r/n)^(n*t)",
                expression = "P * (1 + r / n) ^ (n * t)",
                variablesCsv = "P,r,n,t",
                isFavorite = true
            ),
            FormulaEntity(
                name = "Kinetic Energy",
                category = "Physics",
                description = "Mechanical kinetic energy from mass (kg) and velocity (m/s)",
                expression = "0.5 * m * v ^ 2",
                variablesCsv = "m,v",
                isFavorite = false
            ),
            FormulaEntity(
                name = "Circle Area",
                category = "Geometry",
                description = "Area of a circle from radius r",
                expression = "pi * r ^ 2",
                variablesCsv = "r",
                isFavorite = true
            ),
            FormulaEntity(
                name = "Pythagorean Hypotenuse",
                category = "Geometry",
                description = "Right triangle hypotenuse from sides a and b",
                expression = "sqrt(a^2 + b^2)",
                variablesCsv = "a,b",
                isFavorite = false
            ),
            FormulaEntity(
                name = "Ohm's Law Voltage",
                category = "Engineering",
                description = "Electrical voltage V = I * R",
                expression = "I * R",
                variablesCsv = "I,R",
                isFavorite = false
            )
        )
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    database.currencyRateDao().upsertAll(defaultCurrencies)
                    database.formulaDao().upsertAll(starterFormulas)
                }
            }
        }
    }
}
