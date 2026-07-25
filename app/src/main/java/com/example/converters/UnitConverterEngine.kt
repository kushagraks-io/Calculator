package com.example.converters

import java.math.BigDecimal
import java.math.RoundingMode

enum class UnitCategory(val displayName: String) {
    LENGTH("Length"),
    WEIGHT("Weight & Mass"),
    VOLUME("Volume"),
    TEMPERATURE("Temperature"),
    AREA("Area"),
    SPEED("Speed"),
    TIME("Time"),
    DATA("Data Storage")
}

data class ConversionUnit(
    val name: String,
    val symbol: String,
    val factorToBase: Double // Factor to convert to category's base unit
)

object UnitConverterEngine {

    val unitsMap: Map<UnitCategory, List<ConversionUnit>> = mapOf(
        UnitCategory.LENGTH to listOf(
            ConversionUnit("Meter", "m", 1.0),
            ConversionUnit("Kilometer", "km", 1000.0),
            ConversionUnit("Centimeter", "cm", 0.01),
            ConversionUnit("Millimeter", "mm", 0.001),
            ConversionUnit("Micrometer", "µm", 1e-6),
            ConversionUnit("Mile", "mi", 1609.344),
            ConversionUnit("Yard", "yd", 0.9144),
            ConversionUnit("Foot", "ft", 0.3048),
            ConversionUnit("Inch", "in", 0.0254),
            ConversionUnit("Nautical Mile", "NM", 1852.0)
        ),
        UnitCategory.WEIGHT to listOf(
            ConversionUnit("Kilogram", "kg", 1.0),
            ConversionUnit("Gram", "g", 0.001),
            ConversionUnit("Milligram", "mg", 1e-6),
            ConversionUnit("Metric Ton", "t", 1000.0),
            ConversionUnit("Pound", "lb", 0.45359237),
            ConversionUnit("Ounce", "oz", 0.028349523125),
            ConversionUnit("Stone", "st", 6.35029318),
            ConversionUnit("Carat", "ct", 0.0002)
        ),
        UnitCategory.VOLUME to listOf(
            ConversionUnit("Liter", "L", 1.0),
            ConversionUnit("Milliliter", "mL", 0.001),
            ConversionUnit("Cubic Meter", "m³", 1000.0),
            ConversionUnit("US Gallon", "gal", 3.785411784),
            ConversionUnit("US Quart", "qt", 0.946352946),
            ConversionUnit("US Pint", "pt", 0.473176473),
            ConversionUnit("US Cup", "cup", 0.24),
            ConversionUnit("US Fluid Ounce", "fl oz", 0.0295735295625),
            ConversionUnit("Tablespoon", "tbsp", 0.0147867648)
        ),
        UnitCategory.TEMPERATURE to listOf(
            ConversionUnit("Celsius", "°C", 1.0),
            ConversionUnit("Fahrenheit", "°F", 1.0),
            ConversionUnit("Kelvin", "K", 1.0)
        ),
        UnitCategory.AREA to listOf(
            ConversionUnit("Square Meter", "m²", 1.0),
            ConversionUnit("Square Kilometer", "km²", 1e6),
            ConversionUnit("Square Foot", "ft²", 0.09290304),
            ConversionUnit("Square Yard", "yd²", 0.83612736),
            ConversionUnit("Square Mile", "mi²", 2589988.110336),
            ConversionUnit("Acre", "ac", 4046.8564224),
            ConversionUnit("Hectare", "ha", 10000.0)
        ),
        UnitCategory.SPEED to listOf(
            ConversionUnit("Meter / sec", "m/s", 1.0),
            ConversionUnit("Kilometer / hr", "km/h", 0.277777778),
            ConversionUnit("Mile / hr", "mph", 0.44704),
            ConversionUnit("Knot", "kn", 0.514444444),
            ConversionUnit("Foot / sec", "ft/s", 0.3048)
        ),
        UnitCategory.TIME to listOf(
            ConversionUnit("Second", "s", 1.0),
            ConversionUnit("Minute", "min", 60.0),
            ConversionUnit("Hour", "h", 3600.0),
            ConversionUnit("Day", "d", 86400.0),
            ConversionUnit("Week", "wk", 604800.0),
            ConversionUnit("Month (Avg)", "mo", 2629746.0),
            ConversionUnit("Year", "yr", 31556952.0)
        ),
        UnitCategory.DATA to listOf(
            ConversionUnit("Byte", "B", 1.0),
            ConversionUnit("Kilobyte", "KB", 1024.0),
            ConversionUnit("Megabyte", "MB", 1048576.0),
            ConversionUnit("Gigabyte", "GB", 1073741824.0),
            ConversionUnit("Terabyte", "TB", 1099511627776.0)
        )
    )

    fun convert(
        category: UnitCategory,
        fromUnit: ConversionUnit,
        toUnit: ConversionUnit,
        value: Double
    ): Double {
        if (value.isNaN() || value.isInfinite()) return 0.0

        if (category == UnitCategory.TEMPERATURE) {
            return convertTemperature(fromUnit, toUnit, value)
        }

        // Convert value to base unit, then to target unit
        val baseValue = value * fromUnit.factorToBase
        return baseValue / toUnit.factorToBase
    }

    private fun convertTemperature(
        fromUnit: ConversionUnit,
        toUnit: ConversionUnit,
        value: Double
    ): Double {
        if (fromUnit.symbol == toUnit.symbol) return value

        // Convert to Celsius first
        val celsius = when (fromUnit.symbol) {
            "°C" -> value
            "°F" -> (value - 32.0) * 5.0 / 9.0
            "K" -> value - 273.15
            else -> value
        }

        // Convert Celsius to target
        return when (toUnit.symbol) {
            "°C" -> celsius
            "°F" -> (celsius * 9.0 / 5.0) + 32.0
            "K" -> celsius + 273.15
            else -> celsius
        }
    }

    fun formatConvertedValue(value: Double): String {
        if (value.isNaN()) return "0"
        if (value == 0.0) return "0"
        
        val absVal = kotlin.math.abs(value)
        return if (absVal >= 1e10 || (absVal < 1e-5 && absVal > 0)) {
            String.format("%.6e", value)
        } else {
            BigDecimal(value)
                .setScale(6, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString()
        }
    }
}
