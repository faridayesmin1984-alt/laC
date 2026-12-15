package com.example

import com.example.domain.BillSplitterEngine
import com.example.domain.CalculationResult
import com.example.domain.CalculatorEngine
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PocketKitDomainTest {

  @Test
  fun calculatorRespectsOrderOfOperationsAndParentheses() {
    val res1 = CalculatorEngine.evaluate("2+3×4") as CalculationResult.Success
    assertEquals("14", res1.formatted)

    val res2 = CalculatorEngine.evaluate("(2+3)×4") as CalculationResult.Success
    assertEquals("20", res2.formatted)

    val res3 = CalculatorEngine.evaluate("200×15%") as CalculationResult.Success
    assertEquals("30", res3.formatted)
  }

  @Test
  fun calculatorHandlesDivisionByZeroGracefully() {
    val res = CalculatorEngine.evaluate("10÷0")
    assertTrue(res is CalculationResult.Error)
  }

  @Test
  fun unitConverterConvertsTemperatureAndLengthAccurately() {
    val tempUnits = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE)
    val celsius = tempUnits.first { it.id == "c" }
    val fahrenheit = tempUnits.first { it.id == "f" }
    assertEquals(212.0, UnitConverterEngine.convert(100.0, celsius, fahrenheit), 0.001)
    assertEquals(0.0, UnitConverterEngine.convert(32.0, fahrenheit, celsius), 0.001)

    val lengthUnits = UnitConverterEngine.unitsFor(UnitCategory.LENGTH)
    val km = lengthUnits.first { it.id == "km" }
    val m = lengthUnits.first { it.id == "m" }
    assertEquals(2500.0, UnitConverterEngine.convert(2.5, km, m), 0.001)
  }

  @Test
  fun billSplitterCalculatesExactAndRoundedSplits() {
    val exact = BillSplitterEngine.calculate(
      billAmount = 100.0,
      tipPercent = 15,
      peopleCount = 4,
      roundUpPerPerson = false,
    )
    assertEquals(15.0, exact.tipAmount, 0.001)
    assertEquals(115.0, exact.totalAmount, 0.001)
    assertEquals(28.75, exact.perPersonAmount, 0.001)

    val rounded = BillSplitterEngine.calculate(
      billAmount = 100.0,
      tipPercent = 15,
      peopleCount = 4,
      roundUpPerPerson = true,
    )
    assertEquals(29.0, rounded.perPersonAmount, 0.001)
  }
}
