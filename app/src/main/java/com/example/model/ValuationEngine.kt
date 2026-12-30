package com.example.model

import kotlin.math.pow

object ValuationEngine {
  const val SQ_FT_PER_DECIMAL = 435.6
  const val SQ_FT_PER_ACRE = 43560.0

  fun calculate(
    landInput: LandInput,
    structures: List<StructureInput>,
    rates: RateConfig,
  ): ValuationResult {
    val landCalc = calculateLand(landInput)
    val structureCalcs = structures.mapIndexed { index, s ->
      calculateStructure(s, index + 1, rates)
    }
    val totalGross = structureCalcs.sumOf { it.grossStructureTotal }
    val totalDepAmt = structureCalcs.sumOf { it.depreciationAmount }
    val totalDepVal = structureCalcs.sumOf { it.depreciatedValue }
    val consolidated = landCalc.landValue + totalDepVal

    return ValuationResult(
      land = landCalc,
      structures = structureCalcs,
      totalGrossStructureValue = totalGross,
      totalDepreciationAmount = totalDepAmt,
      totalDepreciatedStructureValue = totalDepVal,
      consolidatedMarketValue = consolidated,
    )
  }

  fun calculateLand(input: LandInput): LandCalculation {
    val parsedArea = IndianFormatter.parseNonNegativeOrNull(input.areaText)
    val parsedRate = IndianFormatter.parseNonNegativeOrNull(input.rateText)
    val area = parsedArea ?: 0.0
    val rate = parsedRate ?: 0.0

    val areaSqFt = area * input.areaUnit.sqFtPerUnit
    val areaDecimal = areaSqFt / SQ_FT_PER_DECIMAL
    val areaAcre = areaSqFt / SQ_FT_PER_ACRE

    // If units match directly, multiply without division round-trip to avoid floating-point drift.
    val landValue =
      if (input.areaUnit == input.rateUnit.areaUnit) {
        area * rate
      } else {
        val ratePerSqFt = rate / input.rateUnit.areaUnit.sqFtPerUnit
        areaSqFt * ratePerSqFt
      }

    val formula =
      if (area > 0.0 && rate > 0.0) {
        if (input.areaUnit == input.rateUnit.areaUnit) {
          "${IndianFormatter.formatNumber(area, 4)} ${input.areaUnit.shortLabel} × " +
            "${IndianFormatter.formatRupeesExact(rate)}/${input.rateUnit.shortLabel} (no depreciation)"
        } else {
          val ratePerSqFt = rate / input.rateUnit.areaUnit.sqFtPerUnit
          "${IndianFormatter.formatNumber(areaSqFt, 2)} sq ft × " +
            "${IndianFormatter.formatRupeesExact(ratePerSqFt)}/sq ft " +
            "(${IndianFormatter.formatRupeesExact(rate)}/${input.rateUnit.shortLabel}, no depreciation)"
        }
      } else {
        "Area × Benchmark Rate (no depreciation on land)"
      }

    return LandCalculation(
      areaSqFt = areaSqFt,
      areaDecimal = areaDecimal,
      areaAcre = areaAcre,
      inputArea = area,
      areaUnit = input.areaUnit,
      inputRate = rate,
      rateUnit = input.rateUnit,
      landValue = landValue,
      formula = formula,
      hasInvalidArea = parsedArea == null,
      hasInvalidRate = parsedRate == null,
    )
  }

  fun calculateStructure(
    input: StructureInput,
    indexNumber: Int,
    rates: RateConfig,
  ): StructureCalculation {
    val parsedArea = IndianFormatter.parseNonNegativeOrNull(input.builtUpAreaText)
    val builtUpArea = parsedArea ?: 0.0

    val plinthRate = rates.plinthRate(input.frameType, input.usageType, input.floorStatus)
    val isFloorDisabled = plinthRate <= 0.0

    // Step (1): Plinth area × rate
    val baseValue = if (isFloorDisabled) 0.0 else builtUpArea * plinthRate
    val baseFormula =
      if (isFloorDisabled) {
        "Selected floor option is unavailable (0) for this structure type"
      } else {
        "${IndianFormatter.formatNumber(builtUpArea, 2)} sq ft × ${IndianFormatter.formatRupeesExact(plinthRate)}/sq ft"
      }

    // Step (2): Add sloped roof and extra items
    val effectiveRoofArea =
      if (!input.hasSlopedRoof) {
        0.0
      } else if (input.slopedRoofAreaText.isBlank()) {
        builtUpArea
      } else {
        IndianFormatter.parseNonNegativeOrNull(input.slopedRoofAreaText) ?: 0.0
      }
    val roofRate = rates.slopedRoofRatesPerSqFt[input.slopedRoofType] ?: 0.0
    val roofValue = if (input.hasSlopedRoof) effectiveRoofArea * roofRate else 0.0
    val roofFormula =
      if (input.hasSlopedRoof) {
        val defaultNote = if (input.slopedRoofAreaText.isBlank()) " (built-up area)" else ""
        "${input.slopedRoofType.label}: ${IndianFormatter.formatNumber(effectiveRoofArea, 2)} sq ft$defaultNote × " +
          "${IndianFormatter.formatRupeesExact(roofRate)}/sq ft"
      } else {
        null
      }

    val extraBreakdowns = buildList {
      for (itemType in ExtraItemType.entries) {
        val selection = input.extraItems[itemType] ?: continue
        if (!selection.enabled) continue
        val qty = IndianFormatter.parseNonNegativeOrNull(selection.quantityText) ?: 0.0
        val rate = rates.extraItemRates[itemType] ?: 0.0
        val amt = qty * rate
        if (qty > 0.0 || selection.quantityText.isNotBlank()) {
          add(
            ExtraItemBreakdown(
              type = itemType,
              quantity = qty,
              rate = rate,
              amount = amt,
              formula = "${IndianFormatter.formatNumber(qty, 2)} ${itemType.unitLabel} × ${IndianFormatter.formatRupeesExact(rate)}/${itemType.unitLabel}",
            )
          )
        }
      }
    }
    val extraItemsTotal = extraBreakdowns.sumOf { it.amount }
    val extrasAndRoofTotal = roofValue + extraItemsTotal
    val subtotalBeforeFittings = baseValue + extrasAndRoofTotal

    // Step (3): Fittings (percentages on subtotalBeforeFittings, plus fixed water costs)
    val elecPct = rates.electricityPercent.coerceAtLeast(0.0)
    val elecCost = if (input.hasElectricity) subtotalBeforeFittings * (elecPct / 100.0) else 0.0
    val elecFormula =
      if (input.hasElectricity) {
        "${IndianFormatter.formatNumber(elecPct, 2)}% of ${IndianFormatter.formatRupees(subtotalBeforeFittings)}"
      } else {
        null
      }

    val sanPct = rates.sanitaryPercent(input.usageType).coerceAtLeast(0.0)
    val sanCost = if (input.hasSanitary) subtotalBeforeFittings * (sanPct / 100.0) else 0.0
    val sanFormula =
      if (input.hasSanitary) {
        "${IndianFormatter.formatNumber(sanPct, 2)}% (${input.usageType.label}) of ${IndianFormatter.formatRupees(subtotalBeforeFittings)}"
      } else {
        null
      }

    val tankCost = if (input.hasOverheadTank) rates.overheadTankFixedCost.coerceAtLeast(0.0) else 0.0
    val tubeCost = if (input.hasTubeWell) rates.tubeWellFixedCost.coerceAtLeast(0.0) else 0.0
    val wellCost = if (input.hasOrdinaryWell) rates.ordinaryWellFixedCost.coerceAtLeast(0.0) else 0.0
    val waterTotal = tankCost + tubeCost + wellCost

    val fittingsTotal = elecCost + sanCost + waterTotal
    val grossTotal = subtotalBeforeFittings + fittingsTotal

    // Step (4): Compound depreciation on this structure total only
    val parsedAge = IndianFormatter.parseNonNegativeOrNull(input.ageYearsText)
    val ageYears = (parsedAge ?: 0.0).coerceAtMost(200.0)
    val depRate = (rates.depreciationRatesPercent[input.depreciationCategory] ?: 0.0).coerceIn(0.0, 100.0)
    val factor = (1.0 - depRate / 100.0).pow(ageYears)
    val depreciatedValue = if (grossTotal <= 0.0) 0.0 else grossTotal * factor
    val depreciationAmount = grossTotal - depreciatedValue

    val depRateStr = IndianFormatter.formatNumber(depRate, 2)
    val ageStr = IndianFormatter.formatNumber(ageYears, 2)
    val depreciatedFormula =
      "${IndianFormatter.formatRupees(grossTotal)} × (1 − $depRateStr/100)^$ageStr"
    val depreciationFormula =
      "${IndianFormatter.formatRupees(grossTotal)} − ${IndianFormatter.formatRupees(depreciatedValue)} " +
        "($depRateStr%/yr for $ageStr yrs)"

    return StructureCalculation(
      id = input.id,
      indexNumber = indexNumber,
      builtUpAreaSqFt = builtUpArea,
      frameType = input.frameType,
      usageType = input.usageType,
      floorStatus = input.floorStatus,
      plinthRatePerSqFt = plinthRate,
      baseValue = baseValue,
      baseFormula = baseFormula,
      hasSlopedRoof = input.hasSlopedRoof,
      slopedRoofType = input.slopedRoofType,
      roofAreaSqFt = effectiveRoofArea,
      slopedRoofRate = roofRate,
      slopedRoofValue = roofValue,
      slopedRoofFormula = roofFormula,
      extraItemBreakdowns = extraBreakdowns,
      extraItemsTotal = extraItemsTotal,
      extrasAndRoofTotal = extrasAndRoofTotal,
      subtotalBeforeFittings = subtotalBeforeFittings,
      hasElectricity = input.hasElectricity,
      electricityPercent = elecPct,
      electricityCost = elecCost,
      electricityFormula = elecFormula,
      hasSanitary = input.hasSanitary,
      sanitaryPercent = sanPct,
      sanitaryCost = sanCost,
      sanitaryFormula = sanFormula,
      hasOverheadTank = input.hasOverheadTank,
      overheadTankCost = tankCost,
      hasTubeWell = input.hasTubeWell,
      tubeWellCost = tubeCost,
      hasOrdinaryWell = input.hasOrdinaryWell,
      ordinaryWellCost = wellCost,
      waterFixedTotal = waterTotal,
      fittingsTotal = fittingsTotal,
      grossStructureTotal = grossTotal,
      ageYears = ageYears,
      depreciationCategory = input.depreciationCategory,
      depreciationRatePercent = depRate,
      depreciationAmount = depreciationAmount,
      depreciationFormula = depreciationFormula,
      depreciatedValue = depreciatedValue,
      depreciatedFormula = depreciatedFormula,
      isFloorRateDisabled = isFloorDisabled,
      hasInvalidArea = parsedArea == null,
      hasInvalidAge = parsedAge == null,
    )
  }

  fun buildShareText(result: ValuationResult): String = buildString {
    appendLine("LAND & STRUCTURE VALUATION SUMMARY")
    appendLine("Odisha 2026–28 Plinth Area Rates (Offline Estimate)")
    appendLine("----------------------------------------")
    appendLine()
    appendLine("PART A: LAND VALUE")
    appendLine(
      "Area: ${IndianFormatter.formatAreaUnitValue(result.land.areaSqFt, 2)} sq ft | " +
        "${IndianFormatter.formatAreaUnitValue(result.land.areaDecimal, 4)} Decimal | " +
        "${IndianFormatter.formatAreaUnitValue(result.land.areaAcre, 4)} Acre"
    )
    appendLine("Land Value: ${IndianFormatter.formatRupees(result.land.landValue)}")
    appendLine("  (${result.land.formula})")
    appendLine()

    if (result.structures.isNotEmpty()) {
      appendLine("PART B: STRUCTURE VALUE")
      for (s in result.structures) {
        appendLine()
        appendLine("Structure ${s.indexNumber}: ${s.frameType.shortLabel}, ${s.usageType.label}, ${s.floorStatus.label}")
        appendLine("  1. Base plinth value: ${IndianFormatter.formatRupees(s.baseValue)}")
        appendLine("     (${s.baseFormula})")
        if (s.hasSlopedRoof) {
          appendLine("  2a. Sloped roof: ${IndianFormatter.formatRupees(s.slopedRoofValue)}")
          s.slopedRoofFormula?.let { appendLine("     ($it)") }
        }
        if (s.extraItemBreakdowns.isNotEmpty()) {
          appendLine("  2b. Extra items: ${IndianFormatter.formatRupees(s.extraItemsTotal)}")
          for (ex in s.extraItemBreakdowns) {
            appendLine("     - ${ex.type.label}: ${IndianFormatter.formatRupees(ex.amount)} (${ex.formula})")
          }
        }
        if (s.fittingsTotal > 0.0) {
          appendLine("  3. Fittings: ${IndianFormatter.formatRupees(s.fittingsTotal)}")
          if (s.hasElectricity) {
            appendLine("     - Electricity: ${IndianFormatter.formatRupees(s.electricityCost)} (${s.electricityFormula})")
          }
          if (s.hasSanitary) {
            appendLine("     - Sanitary: ${IndianFormatter.formatRupees(s.sanitaryCost)} (${s.sanitaryFormula})")
          }
          if (s.hasOverheadTank) {
            appendLine("     - Overhead tank: ${IndianFormatter.formatRupees(s.overheadTankCost)}")
          }
          if (s.hasTubeWell) {
            appendLine("     - Tube well: ${IndianFormatter.formatRupees(s.tubeWellCost)}")
          }
          if (s.hasOrdinaryWell) {
            appendLine("     - Ordinary well: ${IndianFormatter.formatRupees(s.ordinaryWellCost)}")
          }
        }
        appendLine("  Gross Total (before depreciation): ${IndianFormatter.formatRupees(s.grossStructureTotal)}")
        appendLine("  4. Less Depreciation (${s.depreciationCategory.shortLabel}): -${IndianFormatter.formatRupees(s.depreciationAmount)}")
        appendLine("     (${s.depreciationFormula})")
        appendLine("  Depreciated Value: ${IndianFormatter.formatRupees(s.depreciatedValue)}")
        appendLine("     (${s.depreciatedFormula})")
      }
      appendLine()
      appendLine("Total Depreciated Structure Value: ${IndianFormatter.formatRupees(result.totalDepreciatedStructureValue)}")
      appendLine()
    }

    appendLine("----------------------------------------")
    appendLine("PART C: CONSOLIDATED MARKET VALUE")
    appendLine(
      "${IndianFormatter.formatRupees(result.land.landValue)} (Land) + " +
        "${IndianFormatter.formatRupees(result.totalDepreciatedStructureValue)} (Structures)"
    )
    appendLine("FINAL TOTAL: ${IndianFormatter.formatRupees(result.consolidatedMarketValue)}")
  }
}
