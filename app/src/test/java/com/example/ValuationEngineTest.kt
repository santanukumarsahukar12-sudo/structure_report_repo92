package com.example

import com.example.model.AreaUnit
import com.example.model.DepreciationCategory
import com.example.model.ExtraItemSelection
import com.example.model.ExtraItemType
import com.example.model.FloorStatus
import com.example.model.FrameType
import com.example.model.IndianFormatter
import com.example.model.LandInput
import com.example.model.RateConfig
import com.example.model.RateUnit
import com.example.model.SlopedRoofType
import com.example.model.StructureInput
import com.example.model.UsageType
import com.example.model.ValuationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class ValuationEngineTest {

  @Test
  fun indianFormatter_formatsExactIndianGrouping() {
    assertEquals("₹0", IndianFormatter.formatRupees(0.0))
    assertEquals("₹999", IndianFormatter.formatRupees(999.0))
    assertEquals("₹12,345", IndianFormatter.formatRupees(12345.0))
    assertEquals("₹12,34,567", IndianFormatter.formatRupees(1234567.0))
    assertEquals("₹1,23,45,678", IndianFormatter.formatRupees(12345678.0))
    assertEquals("₹1,543.39", IndianFormatter.formatRupeesExact(1543.39))
    assertEquals("₹12,000", IndianFormatter.formatRupeesExact(12000.0))
  }

  @Test
  fun landConversions_matchExactFixedFactors() {
    val land = LandInput(
      areaText = "1",
      areaUnit = AreaUnit.ACRE,
      rateText = "10000",
      rateUnit = RateUnit.PER_DECIMAL,
    )
    val result = ValuationEngine.calculateLand(land)
    assertEquals(43560.0, result.areaSqFt, 0.001)
    assertEquals(100.0, result.areaDecimal, 0.001)
    assertEquals(1.0, result.areaAcre, 0.001)
    assertEquals(1_000_000.0, result.landValue, 0.01)
  }

  @Test
  fun disabledLoadBearingFloors_matchPdfZeros() {
    val rates = RateConfig()
    assertFalse(rates.isFloorAvailable(FrameType.LOAD_BEARING, UsageType.RESIDENTIAL, FloorStatus.SINGLE_WITH_THREE_FOUNDATION))
    assertFalse(rates.isFloorAvailable(FrameType.LOAD_BEARING, UsageType.NON_RESIDENTIAL, FloorStatus.SINGLE_WITH_THREE_FOUNDATION))
    assertFalse(rates.isFloorAvailable(FrameType.LOAD_BEARING, UsageType.RESIDENTIAL, FloorStatus.FOURTH_FLOOR))
    assertFalse(rates.isFloorAvailable(FrameType.LOAD_BEARING, UsageType.NON_RESIDENTIAL, FloorStatus.SEVENTH_FLOOR))
    assertTrue(rates.isFloorAvailable(FrameType.LOAD_BEARING, UsageType.RESIDENTIAL, FloorStatus.THIRD_FLOOR))
    assertTrue(rates.isFloorAvailable(FrameType.RCC_FRAME, UsageType.NON_RESIDENTIAL, FloorStatus.SEVENTH_FLOOR))
    assertEquals(2591.04, rates.plinthRate(FrameType.RCC_FRAME, UsageType.NON_RESIDENTIAL, FloorStatus.SEVENTH_FLOOR), 0.001)
    assertEquals(1543.39, rates.plinthRate(FrameType.RCC_FRAME, UsageType.RESIDENTIAL, FloorStatus.SINGLE_STOREY), 0.001)
  }

  @Test
  fun structureCalculation_followsExactOrderAndCompoundDepreciation() {
    val rates = RateConfig()
    val structure = StructureInput(
      id = 1,
      builtUpAreaText = "1000",
      frameType = FrameType.RCC_FRAME,
      usageType = UsageType.RESIDENTIAL,
      floorStatus = FloorStatus.SINGLE_STOREY,
      hasSlopedRoof = false,
      extraItems = mapOf(
        ExtraItemType.MARBLE_FLOORING to ExtraItemSelection(enabled = true, quantityText = "100"),
        ExtraItemType.COMPOUND_WALL_025M to ExtraItemSelection(enabled = true, quantityText = "10"),
      ),
      hasElectricity = true,
      hasSanitary = true,
      hasOverheadTank = true,
      hasTubeWell = false,
      hasOrdinaryWell = true,
      ageYearsText = "10",
      depreciationCategory = DepreciationCategory.RCC_ROOF,
    )

    val calc = ValuationEngine.calculateStructure(structure, 1, rates)
    val expectedBase = 1000 * 1543.39 // 1,543,390
    val expectedExtras = (100 * 103.96) + (10 * 16362.0) // 10,396 + 163,620 = 174,016
    val expectedSubtotal = expectedBase + expectedExtras // 1,717,406
    val expectedElec = expectedSubtotal * 0.10
    val expectedSan = expectedSubtotal * 0.15 // Residential 15%
    val expectedWater = 12000.0 + 15000.0 // 27,000
    val expectedGross = expectedSubtotal + expectedElec + expectedSan + expectedWater
    val expectedDepreciated = expectedGross * (1.0 - 1.5 / 100.0).pow(10.0)

    assertEquals(expectedBase, calc.baseValue, 0.01)
    assertEquals(expectedExtras, calc.extraItemsTotal, 0.01)
    assertEquals(expectedSubtotal, calc.subtotalBeforeFittings, 0.01)
    assertEquals(expectedElec, calc.electricityCost, 0.01)
    assertEquals(expectedSan, calc.sanitaryCost, 0.01)
    assertEquals(expectedWater, calc.waterFixedTotal, 0.01)
    assertEquals(expectedGross, calc.grossStructureTotal, 0.01)
    assertEquals(expectedDepreciated, calc.depreciatedValue, 0.01)
    assertEquals(expectedGross - expectedDepreciated, calc.depreciationAmount, 0.01)
  }

  @Test
  fun emptyAndMalformedInputs_neverCrash() {
    val result = ValuationEngine.calculate(
      landInput = LandInput(areaText = ".", rateText = "abc"),
      structures = listOf(
        StructureInput(id = 1, builtUpAreaText = "", ageYearsText = "..", hasSlopedRoof = true, slopedRoofType = SlopedRoofType.MUD_ROOF)
      ),
      rates = RateConfig(),
    )
    assertEquals(0.0, result.consolidatedMarketValue, 0.0)
    assertTrue(result.land.hasInvalidRate)
    assertTrue(result.structures.first().hasInvalidAge)
  }

  @Test
  fun multipleStructures_sumCorrectlyWithNoDepreciationOnLand() {
    val land = LandInput(areaText = "5", areaUnit = AreaUnit.DECIMAL, rateText = "200000", rateUnit = RateUnit.PER_DECIMAL)
    val s1 = StructureInput(id = 1, builtUpAreaText = "1000", ageYearsText = "0")
    val s2 = StructureInput(id = 2, builtUpAreaText = "500", ageYearsText = "0")
    val result = ValuationEngine.calculate(land, listOf(s1, s2), RateConfig())

    assertEquals(1_000_000.0, result.land.landValue, 0.01)
    assertEquals(1500 * 1543.39, result.totalDepreciatedStructureValue, 0.01)
    assertEquals(1_000_000.0 + 1500 * 1543.39, result.consolidatedMarketValue, 0.01)
  }
}
