package com.example.tools

data class UnitDef(
    val id: String,
    val name: String,
    val symbol: String,
    val category: String,
    val factorToBase: Double
)

object UnitConverterCatalog {
    val categories = listOf(
        "Length", "Weight", "Temperature", "Area", "Volume",
        "Speed", "Time", "Data Storage", "Energy", "Power", "Pressure", "Frequency"
    )

    val allUnits: List<UnitDef> = listOf(
        // Length (base: meter)
        UnitDef("m", "Meter", "m", "Length", 1.0),
        UnitDef("km", "Kilometer", "km", "Length", 1000.0),
        UnitDef("cm", "Centimeter", "cm", "Length", 0.01),
        UnitDef("mm", "Millimeter", "mm", "Length", 0.001),
        UnitDef("in", "Inch", "in", "Length", 0.0254),
        UnitDef("ft", "Foot", "ft", "Length", 0.3048),
        UnitDef("yd", "Yard", "yd", "Length", 0.9144),
        UnitDef("mi", "Mile", "mi", "Length", 1609.344),
        UnitDef("nmi", "Nautical Mile", "nmi", "Length", 1852.0),

        // Weight (base: kilogram)
        UnitDef("kg", "Kilogram", "kg", "Weight", 1.0),
        UnitDef("g", "Gram", "g", "Weight", 0.001),
        UnitDef("mg", "Milligram", "mg", "Weight", 1e-6),
        UnitDef("t", "Metric Ton", "t", "Weight", 1000.0),
        UnitDef("lb", "Pound", "lb", "Weight", 0.45359237),
        UnitDef("oz", "Ounce", "oz", "Weight", 0.028349523125),
        UnitDef("st", "Stone", "st", "Weight", 6.35029318),

        // Temperature (special conversion)
        UnitDef("c", "Celsius", "°C", "Temperature", 1.0),
        UnitDef("f", "Fahrenheit", "°F", "Temperature", 1.0),
        UnitDef("k", "Kelvin", "K", "Temperature", 1.0),

        // Area (base: square meter)
        UnitDef("m2", "Square Meter", "m²", "Area", 1.0),
        UnitDef("km2", "Square Kilometer", "km²", "Area", 1e6),
        UnitDef("cm2", "Square Centimeter", "cm²", "Area", 1e-4),
        UnitDef("ha", "Hectare", "ha", "Area", 10000.0),
        UnitDef("ac", "Acre", "ac", "Area", 4046.8564224),
        UnitDef("ft2", "Square Foot", "ft²", "Area", 0.09290304),
        UnitDef("yd2", "Square Yard", "yd²", "Area", 0.83612736),

        // Volume (base: liter)
        UnitDef("l", "Liter", "L", "Volume", 1.0),
        UnitDef("ml", "Milliliter", "mL", "Volume", 0.001),
        UnitDef("m3", "Cubic Meter", "m³", "Volume", 1000.0),
        UnitDef("tsp", "Teaspoon", "tsp", "Volume", 0.00492892),
        UnitDef("tbsp", "Tablespoon", "tbsp", "Volume", 0.0147868),
        UnitDef("cup", "Cup (US)", "cup", "Volume", 0.236588),
        UnitDef("pt", "Pint (US)", "pt", "Volume", 0.473176),
        UnitDef("gal", "Gallon (US)", "gal", "Volume", 3.78541),

        // Speed (base: m/s)
        UnitDef("ms", "Meter/Second", "m/s", "Speed", 1.0),
        UnitDef("kmh", "Kilometer/Hour", "km/h", "Speed", 1.0 / 3.6),
        UnitDef("mph", "Mile/Hour", "mph", "Speed", 0.44704),
        UnitDef("knot", "Knot", "kn", "Speed", 0.514444),
        UnitDef("fts", "Foot/Second", "ft/s", "Speed", 0.3048),

        // Time (base: second)
        UnitDef("sec", "Second", "s", "Time", 1.0),
        UnitDef("msec", "Millisecond", "ms", "Time", 0.001),
        UnitDef("min", "Minute", "min", "Time", 60.0),
        UnitDef("hr", "Hour", "hr", "Time", 3600.0),
        UnitDef("day", "Day", "d", "Time", 86400.0),
        UnitDef("wk", "Week", "wk", "Time", 604800.0),
        UnitDef("yr", "Year (365d)", "yr", "Time", 31536000.0),

        // Data Storage (base: byte)
        UnitDef("b", "Byte", "B", "Data Storage", 1.0),
        UnitDef("kb", "Kilobyte", "KB", "Data Storage", 1000.0),
        UnitDef("mb", "Megabyte", "MB", "Data Storage", 1e6),
        UnitDef("gb", "Gigabyte", "GB", "Data Storage", 1e9),
        UnitDef("tb", "Terabyte", "TB", "Data Storage", 1e12),
        UnitDef("kib", "Kibibyte", "KiB", "Data Storage", 1024.0),
        UnitDef("mib", "Mebibyte", "MiB", "Data Storage", 1048576.0),
        UnitDef("gib", "Gibibyte", "GiB", "Data Storage", 1073741824.0),

        // Energy (base: Joule)
        UnitDef("j", "Joule", "J", "Energy", 1.0),
        UnitDef("kj", "Kilojoule", "kJ", "Energy", 1000.0),
        UnitDef("cal", "Calorie", "cal", "Energy", 4.184),
        UnitDef("kcal", "Kilocalorie", "kcal", "Energy", 4184.0),
        UnitDef("wh", "Watt-hour", "Wh", "Energy", 3600.0),
        UnitDef("kwh", "Kilowatt-hour", "kWh", "Energy", 3.6e6),
        UnitDef("btu", "BTU", "BTU", "Energy", 1055.06),

        // Power (base: Watt)
        UnitDef("w", "Watt", "W", "Power", 1.0),
        UnitDef("kw", "Kilowatt", "kW", "Power", 1000.0),
        UnitDef("mw", "Megawatt", "MW", "Power", 1e6),
        UnitDef("hp", "Horsepower", "hp", "Power", 745.699872),

        // Pressure (base: Pascal)
        UnitDef("pa", "Pascal", "Pa", "Pressure", 1.0),
        UnitDef("kpa", "Kilopascal", "kPa", "Pressure", 1000.0),
        UnitDef("bar", "Bar", "bar", "Pressure", 100000.0),
        UnitDef("atm", "Atmosphere", "atm", "Pressure", 101325.0),
        UnitDef("psi", "PSI", "psi", "Pressure", 6894.757),
        UnitDef("mmhg", "mmHg", "mmHg", "Pressure", 133.322),

        // Frequency (base: Hertz)
        UnitDef("hz", "Hertz", "Hz", "Frequency", 1.0),
        UnitDef("khz", "Kilohertz", "kHz", "Frequency", 1000.0),
        UnitDef("mhz", "Megahertz", "MHz", "Frequency", 1e6),
        UnitDef("ghz", "Gigahertz", "GHz", "Frequency", 1e9)
    )

    fun unitsForCategory(category: String): List<UnitDef> =
        allUnits.filter { it.category == category }

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double {
        if (from.category != to.category) return value
        if (from.category == "Temperature") {
            val celsius = when (from.id) {
                "c" -> value
                "f" -> (value - 32.0) * 5.0 / 9.0
                "k" -> value - 273.15
                else -> value
            }
            return when (to.id) {
                "c" -> celsius
                "f" -> celsius * 9.0 / 5.0 + 32.0
                "k" -> celsius + 273.15
                else -> celsius
            }
        }
        val base = value * from.factorToBase
        return base / to.factorToBase
    }
}
