package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.IndianFormatter
import com.example.model.StructureCalculation
import com.example.model.ValuationResult
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.HeroLedgerAccent
import com.example.ui.theme.HeroLedgerDark
import com.example.ui.theme.HeroLedgerSubtle
import com.example.ui.theme.HeroLedgerText
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MoneyLargeTextStyle
import com.example.ui.theme.MoneyTextStyle

/**
 * Printed architectural valuation ledger — zero nested card boxes, ruled purely by
 * hairline dividers, tabular JetBrains Mono figures, and one deep-teal settlement band.
 */
@Composable
fun ResultCard(
  result: ValuationResult,
  onShareClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth().testTag("result_card"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        SectionHeader(
          indexCode = "4",
          title = "Valuation Statement",
          subtitle = "Live calculation · No solatium or interest added",
        )

        // Part A: Land Value row
        LedgerLineItem(
          label = "Land value (Part A)",
          amount = IndianFormatter.formatRupees(result.land.landValue),
          formula = result.land.formula,
          emphasize = true,
        )

        // Part B: Each structure separated by crisp ledger rules (no nested boxes)
        result.structures.forEach { s ->
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          StructureLedgerBlock(structure = s)
        }

        // Combined depreciated structure total
        HorizontalDivider(
          thickness = 1.5.dp,
          color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
        )
        LedgerLineItem(
          label = if (result.structures.size > 1) {
            "Total structure value (${result.structures.size} structures)"
          } else {
            "Total depreciated structure value"
          },
          amount = IndianFormatter.formatRupees(result.totalDepreciatedStructureValue),
          formula = if (result.structures.size > 1) {
            result.structures.joinToString(" + ") {
              IndianFormatter.formatRupees(it.depreciatedValue)
            }
          } else {
            "Gross ${IndianFormatter.formatRupees(result.totalGrossStructureValue)} − " +
              "Depreciation ${IndianFormatter.formatRupees(result.totalDepreciationAmount)}"
          },
          emphasize = true,
        )
      }

      // Single decisive settlement band
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(HeroLedgerDark)
          .padding(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = "CONSOLIDATED MARKET VALUE",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = HeroLedgerAccent,
        )
        Text(
          text = IndianFormatter.formatRupees(result.consolidatedMarketValue),
          style = MoneyLargeTextStyle,
          color = HeroLedgerText,
          modifier = Modifier.testTag("consolidated_value_text"),
        )
        Text(
          text = "${IndianFormatter.formatRupees(result.land.landValue)} (Land) + " +
            "${IndianFormatter.formatRupees(result.totalDepreciatedStructureValue)} (Structures)",
          style = FormulaTextStyle,
          color = HeroLedgerSubtle,
        )
        Spacer(Modifier.height(6.dp))
        Button(
          onClick = onShareClick,
          colors = ButtonDefaults.buttonColors(
            containerColor = HeroLedgerAccent,
            contentColor = HeroLedgerDark,
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("share_summary_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Share valuation summary",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

@Composable
private fun StructureLedgerBlock(structure: StructureCalculation) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Structure ${structure.indexNumber}",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = "${structure.frameType.shortLabel} · ${structure.usageType.shortLabel}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    // 1. Base plinth value
    LedgerLineItem(
      label = "1. Base plinth value",
      amount = IndianFormatter.formatRupees(structure.baseValue),
      formula = structure.baseFormula,
    )

    // 2. Sloped roof & extra items
    if (structure.hasSlopedRoof) {
      LedgerLineItem(
        label = "2a. Sloped roof",
        amount = IndianFormatter.formatRupees(structure.slopedRoofValue),
        formula = structure.slopedRoofFormula ?: "",
      )
    }

    val extrasFormulaSummary =
      when {
        structure.extraItemBreakdowns.isEmpty() -> "No extra items selected"
        structure.extraItemBreakdowns.size == 1 -> {
          val ex = structure.extraItemBreakdowns.first()
          "${ex.type.label}: ${ex.formula}"
        }
        else -> "${structure.extraItemBreakdowns.size} extra items selected"
      }
    LedgerLineItem(
      label = if (structure.hasSlopedRoof) "2b. Extra items" else "2. Extra items",
      amount = IndianFormatter.formatRupees(structure.extraItemsTotal),
      formula = extrasFormulaSummary,
    )
    if (structure.extraItemBreakdowns.size > 1) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        structure.extraItemBreakdowns.forEach { ex ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "· ${ex.type.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = ex.formula,
                style = FormulaTextStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(8.dp))
            Text(
              text = IndianFormatter.formatRupees(ex.amount),
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMono,
                fontFeatureSettings = "tnum",
              ),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }

    // 3. Fittings
    val fittingsLines = buildList {
      if (structure.hasElectricity) {
        add("Elec: ${structure.electricityFormula} = ${IndianFormatter.formatRupees(structure.electricityCost)}")
      }
      if (structure.hasSanitary) {
        add("Sanitary: ${structure.sanitaryFormula} = ${IndianFormatter.formatRupees(structure.sanitaryCost)}")
      }
      if (structure.hasOverheadTank) {
        add("Overhead tank: ${IndianFormatter.formatRupees(structure.overheadTankCost)}")
      }
      if (structure.hasTubeWell) {
        add("Tube well: ${IndianFormatter.formatRupees(structure.tubeWellCost)}")
      }
      if (structure.hasOrdinaryWell) {
        add("Ordinary well: ${IndianFormatter.formatRupees(structure.ordinaryWellCost)}")
      }
    }
    LedgerLineItem(
      label = "3. Fittings (Elec, Sanitary, Water)",
      amount = IndianFormatter.formatRupees(structure.fittingsTotal),
      formula = if (fittingsLines.isEmpty()) {
        "No fittings selected"
      } else {
        fittingsLines.joinToString("\n")
      },
    )

    // Gross structure total
    LedgerLineItem(
      label = "Subtotal before depreciation",
      amount = IndianFormatter.formatRupees(structure.grossStructureTotal),
      formula = "${IndianFormatter.formatRupees(structure.baseValue)} + " +
        "${IndianFormatter.formatRupees(structure.extrasAndRoofTotal)} + " +
        "${IndianFormatter.formatRupees(structure.fittingsTotal)}",
    )

    // 4. Depreciation deduction
    LedgerLineItem(
      label = "4. Less depreciation (${structure.depreciationCategory.shortLabel})",
      amount = "−${IndianFormatter.formatRupees(structure.depreciationAmount)}",
      formula = structure.depreciationFormula,
      amountIsDeduction = true,
    )

    // Depreciated value
    LedgerLineItem(
      label = "Depreciated value (Structure ${structure.indexNumber})",
      amount = IndianFormatter.formatRupees(structure.depreciatedValue),
      formula = structure.depreciatedFormula,
      emphasize = true,
    )
  }
}

@Composable
private fun LedgerLineItem(
  label: String,
  amount: String,
  formula: String,
  emphasize: Boolean = false,
  amountIsDeduction: Boolean = false,
) {
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Top,
    ) {
      Text(
        text = label,
        style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
        fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(12.dp))
      Text(
        text = amount,
        style = if (emphasize) MoneyTextStyle else MaterialTheme.typography.bodyMedium.copy(
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.SemiBold,
          fontFeatureSettings = "tnum",
        ),
        color = when {
          amountIsDeduction -> MaterialTheme.colorScheme.error
          emphasize -> MaterialTheme.colorScheme.primary
          else -> MaterialTheme.colorScheme.onSurface
        },
      )
    }
    if (formula.isNotBlank()) {
      Text(
        text = formula,
        style = FormulaTextStyle,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
