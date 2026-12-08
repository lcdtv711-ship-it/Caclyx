package com.example

import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.math.OcrMathNormalizer
import com.example.math.SpokenMathParser
import com.example.tools.UnitConverterCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MathEngineTest {

    @Test
    fun `standard arithmetic and precedence`() {
        val res = MathEngine.evaluate("(25 × 8) + 9^2", AngleMode.DEG)
        assertTrue(res is MathResult.Success)
        assertEquals(281.0, (res as MathResult.Success).value, 1e-9)
        assertEquals("281", res.formatted)
    }

    @Test
    fun `implicit multiplication and constants`() {
        val res = MathEngine.evaluate("2(3 + 4) + 2pi", AngleMode.RAD)
        assertTrue(res is MathResult.Success)
        assertEquals(14.0 + 2.0 * Math.PI, (res as MathResult.Success).value, 1e-9)
    }

    @Test
    fun `trigonometry in DEG and RAD modes`() {
        val deg = MathEngine.evaluate("sin(30) + cos(60)", AngleMode.DEG)
        assertTrue(deg is MathResult.Success)
        assertEquals(1.0, (deg as MathResult.Success).value, 1e-9)

        val rad = MathEngine.evaluate("sin(pi/2) + cos(0)", AngleMode.RAD)
        assertTrue(rad is MathResult.Success)
        assertEquals(2.0, (rad as MathResult.Success).value, 1e-9)
    }

    @Test
    fun `factorial logs and nth root`() {
        val fact = MathEngine.evaluate("5!", AngleMode.DEG) as MathResult.Success
        assertEquals(120.0, fact.value, 1e-9)

        val logs = MathEngine.evaluate("log(1000) + ln(e)", AngleMode.DEG) as MathResult.Success
        assertEquals(4.0, logs.value, 1e-9)

        val nth = MathEngine.evaluate("root(3; 27)", AngleMode.DEG) as MathResult.Success
        assertEquals(3.0, nth.value, 1e-9)
    }

    @Test
    fun `division by zero and domain errors handled safely`() {
        val divZero = MathEngine.evaluate("10 / (5 - 5)")
        assertTrue(divZero is MathResult.Error)

        val negSqrt = MathEngine.evaluate("sqrt(-9)")
        assertTrue(negSqrt is MathResult.Error)

        val badAsin = MathEngine.evaluate("asin(2)")
        assertTrue(badAsin is MathResult.Error)
    }

    @Test
    fun `graphing root finder finds quadratic roots`() {
        val roots = MathEngine.findRoots("x^2 - 4*x + 3", -2.0, 6.0, AngleMode.RAD)
        assertEquals(2, roots.size)
        assertEquals(1.0, roots[0], 1e-3)
        assertEquals(3.0, roots[1], 1e-3)
    }

    @Test
    fun `fraction formatting works for rational numbers`() {
        assertEquals("3/4", MathEngine.toFractionString(0.75))
        assertEquals("-1/3", MathEngine.toFractionString(-1.0 / 3.0))
    }

    @Test
    fun `unit conversions accurate across temperature and length`() {
        val c = UnitConverterCatalog.allUnits.first { it.id == "c" }
        val f = UnitConverterCatalog.allUnits.first { it.id == "f" }
        val k = UnitConverterCatalog.allUnits.first { it.id == "k" }
        assertEquals(212.0, UnitConverterCatalog.convert(100.0, c, f), 1e-6)
        assertEquals(273.15, UnitConverterCatalog.convert(32.0, f, k), 1e-6)

        val km = UnitConverterCatalog.allUnits.first { it.id == "km" }
        val m = UnitConverterCatalog.allUnits.first { it.id == "m" }
        assertEquals(2500.0, UnitConverterCatalog.convert(2.5, km, m), 1e-6)
    }

    @Test
    fun `spoken math and ocr normalizer produce valid expressions`() {
        val spokenExpr = SpokenMathParser.toMathExpression("twenty five plus sixteen times two")
        val spokenEval = MathEngine.evaluate(spokenExpr) as MathResult.Success
        assertEquals(57.0, spokenEval.value, 1e-9)

        val ocrExpr = OcrMathNormalizer.extractMathExpression("12 × (4 + 6) = 120")
        val ocrEval = MathEngine.evaluate(ocrExpr) as MathResult.Success
        assertEquals(120.0, ocrEval.value, 1e-9)
    }
}
