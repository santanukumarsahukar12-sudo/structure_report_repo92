package com.example.model

enum class AreaUnit(val label: String, val shortLabel: String, val sqFtPerUnit: Double) {
  SQ_FT("Square Feet", "sq ft", 1.0),
  DECIMAL("Decimal", "Decimal", 435.6),
  ACRE("Acre", "Acre", 43560.0),
}

enum class RateUnit(val label: String, val shortLabel: String, val areaUnit: AreaUnit) {
  PER_SQ_FT("per Sq Ft", "sq ft", AreaUnit.SQ_FT),
  PER_DECIMAL("per Decimal", "Decimal", AreaUnit.DECIMAL),
  PER_ACRE("per Acre", "Acre", AreaUnit.ACRE),
}

enum class FrameType(val label: String, val shortLabel: String) {
  RCC_FRAME("RCC Frame Structure", "RCC Frame"),
  LOAD_BEARING("Load-bearing Wall Footing", "Load-bearing"),
}

enum class UsageType(val label: String, val shortLabel: String) {
  RESIDENTIAL("Residential", "Res."),
  NON_RESIDENTIAL("Non-Residential", "Non-Res."),
}

enum class FloorStatus(val serialNo: Int, val label: String) {
  SINGLE_STOREY(1, "Single storey"),
  SINGLE_WITH_DOUBLE_FOUNDATION(2, "Single storey with double storeyed foundation (GF)"),
  SINGLE_WITH_THREE_FOUNDATION(3, "Single storey with three storeyed foundation (GF)"),
  FIRST_FLOOR(4, "First floor"),
  SECOND_FLOOR(5, "Second floor"),
  THIRD_FLOOR(6, "Third floor"),
  FOURTH_FLOOR(7, "Fourth floor"),
  FIFTH_FLOOR(8, "Fifth floor"),
  SIXTH_FLOOR(9, "Sixth floor"),
  SEVENTH_FLOOR(10, "Seventh floor"),
}

enum class SlopedRoofType(val label: String) {
  AC_SHEETS("A.C. sheets"),
  RANIGUNJ_TILES("Ranigunj tiles"),
  TIN_SHEETS("Tin sheets"),
  ZINC_SHEET("Zinc sheet"),
  COUNTRY_TILES("Country tiles (Jhinkar)"),
  MUD_ROOF("Mud roof"),
  THATCHED_AND_OTHERS("Thatched house and others"),
}

enum class ExtraItemType(
  val serialNo: Int,
  val label: String,
  val unitLabel: String,
  val isRunningMetre: Boolean = false,
) {
  MARBLE_FLOORING(1, "Marble stone flooring", "sq ft"),
  MARBLE_DADO(2, "Marble stone dado", "sq ft"),
  CHEQUERED_TILE_FLOORING(3, "Chequered tile flooring", "sq ft"),
  KOTA_FLOORING(4, "Kota stone flooring", "sq ft"),
  KOTA_DADO(5, "Kota stone dado", "sq ft"),
  GRANITE_FLOORING(6, "Granite stone flooring", "sq ft"),
  CERAMIC_TILE_FLOORING(7, "Ceramic tile flooring", "sq ft"),
  GLAZED_TILE_DADO(8, "Glazed tile dado", "sq ft"),
  VITRIFIED_TILE_FLOORING(9, "Vitrified tile flooring", "sq ft"),
  VITRIFIED_TILE_DADO(10, "Vitrified tile dado", "sq ft"),
  PORTICO(11, "Portico", "sq ft"),
  COMPOUND_WALL_025M(12, "Compound wall (0.25 m / 10 in wide, 1.5 m high)", "Rmt", isRunningMetre = true),
  COMPOUND_WALL_0125M(13, "Compound wall (0.125 m / 5 in wide, 1.5 m high)", "Rmt", isRunningMetre = true),
}

enum class DepreciationCategory(val label: String, val shortLabel: String) {
  RCC_ROOF("RCC roof", "RCC roof"),
  SLOPED_ROOF("Sloped roof", "Sloped roof"),
  OTHER_ORDINARY("All other ordinary house", "Ordinary house"),
}

data class PlinthKey(
  val frameType: FrameType,
  val usageType: UsageType,
  val floorStatus: FloorStatus,
)

/**
 * Editable rate configuration populated verbatim from the verified 2026-28 PDFs and district photo.
 * All values can be updated in the Settings screen and persisted offline via SharedPreferences.
 */
data class RateConfig(
  val plinthRatesPerSqFt: Map<PlinthKey, Double> = defaultPlinthRatesPerSqFt(),
  val slopedRoofRatesPerSqFt: Map<SlopedRoofType, Double> = defaultSlopedRoofRates(),
  val extraItemRates: Map<ExtraItemType, Double> = defaultExtraItemRates(),
  val electricityPercent: Double = 10.0,
  val sanitaryResidentialPercent: Double = 15.0,
  val sanitaryNonResidentialPercent: Double = 10.0,
  val overheadTankFixedCost: Double = 12000.0,
  val tubeWellFixedCost: Double = 60000.0,
  val ordinaryWellFixedCost: Double = 15000.0,
  val depreciationRatesPercent: Map<DepreciationCategory, Double> = defaultDepreciationRates(),
) {
  fun plinthRate(frameType: FrameType, usageType: UsageType, floorStatus: FloorStatus): Double =
    plinthRatesPerSqFt[PlinthKey(frameType, usageType, floorStatus)] ?: 0.0

  fun isFloorAvailable(frameType: FrameType, usageType: UsageType, floorStatus: FloorStatus): Boolean =
    plinthRate(frameType, usageType, floorStatus) > 0.0

  fun firstAvailableFloor(frameType: FrameType, usageType: UsageType): FloorStatus =
    FloorStatus.entries.firstOrNull { isFloorAvailable(frameType, usageType, it) }
      ?: FloorStatus.SINGLE_STOREY

  fun sanitaryPercent(usageType: UsageType): Double =
    if (usageType == UsageType.RESIDENTIAL) sanitaryResidentialPercent else sanitaryNonResidentialPercent

  companion object {
    /**
     * Source: NEW BUILDING RATE IN SQ FT.pdf (cross-verified with REGN_BUILDING_2256...pdf page 8,
     * Government of Odisha biennial period 2026-2028).
     * 0.0 indicates unavailable ("0" or "-") and disables that floor option in the dropdown.
     */
    fun defaultPlinthRatesPerSqFt(): Map<PlinthKey, Double> = buildMap {
      fun putRow(
        floor: FloorStatus,
        rccNonRes: Double,
        rccRes: Double,
        lbNonRes: Double,
        lbRes: Double,
      ) {
        put(PlinthKey(FrameType.RCC_FRAME, UsageType.NON_RESIDENTIAL, floor), rccNonRes)
        put(PlinthKey(FrameType.RCC_FRAME, UsageType.RESIDENTIAL, floor), rccRes)
        put(PlinthKey(FrameType.LOAD_BEARING, UsageType.NON_RESIDENTIAL, floor), lbNonRes)
        put(PlinthKey(FrameType.LOAD_BEARING, UsageType.RESIDENTIAL, floor), lbRes)
      }

      putRow(FloorStatus.SINGLE_STOREY, 1655.43, 1543.39, 1501.49, 1410.44)
      putRow(FloorStatus.SINGLE_WITH_DOUBLE_FOUNDATION, 1805.37, 1676.42, 1655.43, 1501.49)
      putRow(FloorStatus.SINGLE_WITH_THREE_FOUNDATION, 1940.26, 1806.30, 0.0, 0.0)
      putRow(FloorStatus.FIRST_FLOOR, 1551.47, 1445.47, 1410.44, 1360.46)
      putRow(FloorStatus.SECOND_FLOOR, 1797.29, 1676.42, 1654.40, 1501.49)
      putRow(FloorStatus.THIRD_FLOOR, 2027.22, 1891.30, 1797.29, 1655.43)
      putRow(FloorStatus.FOURTH_FLOOR, 2105.26, 1963.30, 0.0, 0.0)
      putRow(FloorStatus.FIFTH_FLOOR, 2220.18, 2069.21, 0.0, 0.0)
      putRow(FloorStatus.SIXTH_FLOOR, 2398.09, 2237.18, 0.0, 0.0)
      putRow(FloorStatus.SEVENTH_FLOOR, 2591.04, 2418.06, 0.0, 0.0)
    }

    /**
     * Source: District Level Valuation Committee, Rayagada photo (WhatsApp_Image_2026-09-11).
     */
    fun defaultSlopedRoofRates(): Map<SlopedRoofType, Double> = mapOf(
      SlopedRoofType.AC_SHEETS to 740.0,
      SlopedRoofType.RANIGUNJ_TILES to 740.0,
      SlopedRoofType.TIN_SHEETS to 740.0,
      SlopedRoofType.ZINC_SHEET to 740.0,
      SlopedRoofType.COUNTRY_TILES to 740.0,
      SlopedRoofType.MUD_ROOF to 235.0,
      SlopedRoofType.THATCHED_AND_OTHERS to 365.0,
    )

    /**
     * Items 1-11: Rate per Sq.ft from NEW FLOORING RATE IN SQ FT.pdf (matches REGN_BUILDING_2256 page 8).
     * Items 12-13: Official Per Rmt. (running metre) rate from REGN_BUILDING_2256 page 8.
     * Note: NEW FLOORING RATE IN SQ FT.pdf showed 1520.07 and 900.04 by dividing Rmt rates by 10.764;
     * using official Rmt rates (16362.00 and 9688.00) keeps compound wall accurately per running metre.
     */
    fun defaultExtraItemRates(): Map<ExtraItemType, Double> = mapOf(
      ExtraItemType.MARBLE_FLOORING to 103.96,
      ExtraItemType.MARBLE_DADO to 131.92,
      ExtraItemType.CHEQUERED_TILE_FLOORING to 27.96,
      ExtraItemType.KOTA_FLOORING to 79.99,
      ExtraItemType.KOTA_DADO to 105.91,
      ExtraItemType.GRANITE_FLOORING to 244.89,
      ExtraItemType.CERAMIC_TILE_FLOORING to 56.95,
      ExtraItemType.GLAZED_TILE_DADO to 72.93,
      ExtraItemType.VITRIFIED_TILE_FLOORING to 98.94,
      ExtraItemType.VITRIFIED_TILE_DADO to 114.92,
      ExtraItemType.PORTICO to 994.61,
      ExtraItemType.COMPOUND_WALL_025M to 16362.00,
      ExtraItemType.COMPOUND_WALL_0125M to 9688.00,
    )

    /**
     * Source: District Level Valuation Committee, Rayagada photo.
     */
    fun defaultDepreciationRates(): Map<DepreciationCategory, Double> = mapOf(
      DepreciationCategory.RCC_ROOF to 1.50,
      DepreciationCategory.SLOPED_ROOF to 2.00,
      DepreciationCategory.OTHER_ORDINARY to 5.00,
    )
  }
}

data class ExtraItemSelection(
  val enabled: Boolean = false,
  val quantityText: String = "",
)

data class LandInput(
  val areaText: String = "",
  val areaUnit: AreaUnit = AreaUnit.DECIMAL,
  val rateText: String = "",
  val rateUnit: RateUnit = RateUnit.PER_DECIMAL,
)

data class StructureInput(
  val id: Int,
  val builtUpAreaText: String = "",
  val frameType: FrameType = FrameType.RCC_FRAME,
  val usageType: UsageType = UsageType.RESIDENTIAL,
  val floorStatus: FloorStatus = FloorStatus.SINGLE_STOREY,
  val hasSlopedRoof: Boolean = false,
  val slopedRoofType: SlopedRoofType = SlopedRoofType.AC_SHEETS,
  val slopedRoofAreaText: String = "",
  val extraItems: Map<ExtraItemType, ExtraItemSelection> = emptyMap(),
  val hasElectricity: Boolean = false,
  val hasSanitary: Boolean = false,
  val hasOverheadTank: Boolean = false,
  val hasTubeWell: Boolean = false,
  val hasOrdinaryWell: Boolean = false,
  val ageYearsText: String = "",
  val depreciationCategory: DepreciationCategory = DepreciationCategory.RCC_ROOF,
  val isExtrasExpanded: Boolean = false,
)

data class LandCalculation(
  val areaSqFt: Double,
  val areaDecimal: Double,
  val areaAcre: Double,
  val inputArea: Double,
  val areaUnit: AreaUnit,
  val inputRate: Double,
  val rateUnit: RateUnit,
  val landValue: Double,
  val formula: String,
  val hasInvalidArea: Boolean = false,
  val hasInvalidRate: Boolean = false,
)

data class ExtraItemBreakdown(
  val type: ExtraItemType,
  val quantity: Double,
  val rate: Double,
  val amount: Double,
  val formula: String,
)

data class StructureCalculation(
  val id: Int,
  val indexNumber: Int,
  val builtUpAreaSqFt: Double,
  val frameType: FrameType,
  val usageType: UsageType,
  val floorStatus: FloorStatus,
  val plinthRatePerSqFt: Double,
  val baseValue: Double,
  val baseFormula: String,
  val hasSlopedRoof: Boolean,
  val slopedRoofType: SlopedRoofType,
  val roofAreaSqFt: Double,
  val slopedRoofRate: Double,
  val slopedRoofValue: Double,
  val slopedRoofFormula: String?,
  val extraItemBreakdowns: List<ExtraItemBreakdown>,
  val extraItemsTotal: Double,
  val extrasAndRoofTotal: Double,
  val subtotalBeforeFittings: Double,
  val hasElectricity: Boolean,
  val electricityPercent: Double,
  val electricityCost: Double,
  val electricityFormula: String?,
  val hasSanitary: Boolean,
  val sanitaryPercent: Double,
  val sanitaryCost: Double,
  val sanitaryFormula: String?,
  val hasOverheadTank: Boolean,
  val overheadTankCost: Double,
  val hasTubeWell: Boolean,
  val tubeWellCost: Double,
  val hasOrdinaryWell: Boolean,
  val ordinaryWellCost: Double,
  val waterFixedTotal: Double,
  val fittingsTotal: Double,
  val grossStructureTotal: Double,
  val ageYears: Double,
  val depreciationCategory: DepreciationCategory,
  val depreciationRatePercent: Double,
  val depreciationAmount: Double,
  val depreciationFormula: String,
  val depreciatedValue: Double,
  val depreciatedFormula: String,
  val isFloorRateDisabled: Boolean = false,
  val hasInvalidArea: Boolean = false,
  val hasInvalidAge: Boolean = false,
)

data class ValuationResult(
  val land: LandCalculation,
  val structures: List<StructureCalculation>,
  val totalGrossStructureValue: Double,
  val totalDepreciationAmount: Double,
  val totalDepreciatedStructureValue: Double,
  val consolidatedMarketValue: Double,
)
