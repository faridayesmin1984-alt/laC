package com.example.domain

enum class UnitCategory(val label: String) {
  LENGTH("Length"),
  WEIGHT("Weight"),
  TEMPERATURE("Temp"),
  AREA("Area"),
  VOLUME("Volume"),
  DATA("Data"),
}

data class MeasureUnit(
  val id: String,
  val name: String,
  val symbol: String,
  val category: UnitCategory,
  val toBaseFactor: Double, // Used for linear categories
)

object UnitConverterEngine {

  val allUnits: List<MeasureUnit> = listOf(
    // Length (base: meter)
    MeasureUnit("mm", "Millimeter", "mm", UnitCategory.LENGTH, 0.001),
    MeasureUnit("cm", "Centimeter", "cm", UnitCategory.LENGTH, 0.01),
    MeasureUnit("m", "Meter", "m", UnitCategory.LENGTH, 1.0),
    MeasureUnit("km", "Kilometer", "km", UnitCategory.LENGTH, 1000.0),
    MeasureUnit("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
    MeasureUnit("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
    MeasureUnit("yd", "Yard", "yd", UnitCategory.LENGTH, 0.9144),
    MeasureUnit("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),

    // Weight (base: gram)
    MeasureUnit("mg", "Milligram", "mg", UnitCategory.WEIGHT, 0.001),
    MeasureUnit("g", "Gram", "g", UnitCategory.WEIGHT, 1.0),
    MeasureUnit("kg", "Kilogram", "kg", UnitCategory.WEIGHT, 1000.0),
    MeasureUnit("oz", "Ounce", "oz", UnitCategory.WEIGHT, 28.349523125),
    MeasureUnit("lb", "Pound", "lb", UnitCategory.WEIGHT, 453.59237),

    // Temperature (handled via custom formulas)
    MeasureUnit("c", "Celsius", "°C", UnitCategory.TEMPERATURE, 1.0),
    MeasureUnit("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE, 1.0),
    MeasureUnit("k", "Kelvin", "K", UnitCategory.TEMPERATURE, 1.0),

    // Area (base: sq meter)
    MeasureUnit("sqm", "Square Meter", "m²", UnitCategory.AREA, 1.0),
    MeasureUnit("sqkm", "Square Kilometer", "km²", UnitCategory.AREA, 1_000_000.0),
    MeasureUnit("sqft", "Square Foot", "ft²", UnitCategory.AREA, 0.09290304),
    MeasureUnit("sqyd", "Square Yard", "yd²", UnitCategory.AREA, 0.83612736),
    MeasureUnit("acre", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
    MeasureUnit("ha", "Hectare", "ha", UnitCategory.AREA, 10_000.0),

    // Volume (base: milliliter)
    MeasureUnit("ml", "Milliliter", "mL", UnitCategory.VOLUME, 1.0),
    MeasureUnit("l", "Liter", "L", UnitCategory.VOLUME, 1000.0),
    MeasureUnit("tsp", "Teaspoon", "tsp", UnitCategory.VOLUME, 4.92892159375),
    MeasureUnit("tbsp", "Tablespoon", "tbsp", UnitCategory.VOLUME, 14.78676478125),
    MeasureUnit("cup", "Cup (US)", "cup", UnitCategory.VOLUME, 236.5882365),
    MeasureUnit("floz", "Fluid Ounce", "fl oz", UnitCategory.VOLUME, 29.5735295625),
    MeasureUnit("gal", "Gallon (US)", "gal", UnitCategory.VOLUME, 3785.411784),

    // Data (base: Byte, binary 1024)
    MeasureUnit("b", "Byte", "B", UnitCategory.DATA, 1.0),
    MeasureUnit("kb", "Kilobyte", "KB", UnitCategory.DATA, 1024.0),
    MeasureUnit("mb", "Megabyte", "MB", UnitCategory.DATA, 1024.0 * 1024.0),
    MeasureUnit("gb", "Gigabyte", "GB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0),
    MeasureUnit("tb", "Terabyte", "TB", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0 * 1024.0),
  )

  fun unitsFor(category: UnitCategory): List<MeasureUnit> =
    allUnits.filter { it.category == category }

  fun convert(value: Double, from: MeasureUnit, to: MeasureUnit): Double {
    if (from.id == to.id) return value
    if (from.category != to.category) return value

    if (from.category == UnitCategory.TEMPERATURE) {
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

    val baseValue = value * from.toBaseFactor
    return baseValue / to.toBaseFactor
  }
}
