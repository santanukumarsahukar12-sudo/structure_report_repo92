package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DepreciationCategory
import com.example.model.ExtraItemSelection
import com.example.model.ExtraItemType
import com.example.model.IndianFormatter
import com.example.model.RateConfig
import com.example.model.SlopedRoofType
import com.example.model.StructureCalculation
import com.example.model.StructureInput
import com.example.ui.theme.JetBrainsMono

/**
 * Step 3: Sloped roof, 13 extra items, fittings (electricity, sanitary, water), and age/depreciation.
 */
@Composable
fun StructureExtrasCard(
  input: StructureInput,
  calc: StructureCalculation,
  rates: RateConfig,
  showStepNumbers: Boolean,
  onToggleSlopedRoof: (Boolean) -> Unit,
  onSlopedRoofTypeChange: (SlopedRoofType) -> Unit,
  onSlopedRoofAreaChange: (String) -> Unit,
  onToggleExtrasExpanded: () -> Unit,
  onToggleExtraItem: (ExtraItemType, Boolean) -> Unit,
  onExtraItemQtyChange: (ExtraItemType, String) -> Unit,
  onToggleElectricity: (Boolean) -> Unit,
  onToggleSanitary: (Boolean) -> Unit,
  onToggleOverheadTank: (Boolean) -> Unit,
  onToggleTubeWell: (Boolean) -> Unit,
  onToggleOrdinaryWell: (Boolean) -> Unit,
  onAgeChange: (String) -> Unit,
  onDepreciationCategoryChange: (DepreciationCategory) -> Unit,
  onContinueToStep4: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val selectedExtrasCount = input.extraItems.values.count { it.enabled }
  val isStep3Ready = !calc.hasInvalidAge && (
    calc.ageYears > 0.0 ||
      calc.hasSlopedRoof ||
      calc.extraItemBreakdowns.isNotEmpty() ||
      calc.fittingsTotal > 0.0
    )

  LedgerCard(modifier = modifier) {
    SectionHeader(
      indexCode = if (showStepNumbers) "3" else "3.${calc.indexNumber}",
      title = if (calc.indexNumber == 1) "Roof, Extras & Age" else "Structure ${calc.indexNumber} · Extras & Age",
      subtitle = "Sloped roof, flooring extras, fittings & depreciation",
    )

    // Optional Sloped Roof
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 52.dp)
        .clip(RoundedCornerShape(8.dp))
        .clickable { onToggleSlopedRoof(!input.hasSlopedRoof) },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Sloped roof",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "A.C., tiles, tin, zinc, mud, or thatched",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = input.hasSlopedRoof,
        onCheckedChange = onToggleSlopedRoof,
        modifier = Modifier.testTag("sloped_roof_switch_${input.id}"),
      )
    }

    AnimatedVisibility(
      visible = input.hasSlopedRoof,
      enter = expandVertically() + fadeIn(),
      exit = shrinkVertically() + fadeOut(),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TouchDropdownField(
          label = "Roof type",
          selectedLabel = input.slopedRoofType.label,
          options = SlopedRoofType.entries.map { roof ->
            val roofRate = rates.slopedRoofRatesPerSqFt[roof] ?: 0.0
            DropdownOption(
              value = roof,
              label = roof.label,
              supportingLabel = "${IndianFormatter.formatRupeesExact(roofRate)} / sq ft",
            )
          },
          onSelect = onSlopedRoofTypeChange,
          testTag = "sloped_roof_dropdown_${input.id}",
        )
        TouchNumericField(
          value = input.slopedRoofAreaText,
          onValueChange = onSlopedRoofAreaChange,
          label = "Roof area (optional)",
          placeholder = if (input.builtUpAreaText.isNotBlank()) input.builtUpAreaText else "Same as built-up area",
          suffixText = "sq ft",
          supportingText = "Blank uses built-up area (${IndianFormatter.formatNumber(calc.builtUpAreaSqFt, 2)} sq ft)",
          testTag = "sloped_roof_area_${input.id}",
        )
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Extra items accordion
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 52.dp)
          .clickable { onToggleExtrasExpanded() }
          .testTag("extras_toggle_${input.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = "Extra items",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (selectedExtrasCount > 0) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
              ) {
                Text(
                  text = "$selectedExtrasCount",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
          }
          Text(
            text = if (calc.extraItemsTotal > 0.0) {
              "Total added: ${IndianFormatter.formatRupees(calc.extraItemsTotal)}"
            } else {
              "Flooring, dado, portico & compound wall (13 items)"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (input.isExtrasExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (input.isExtrasExpanded) "Collapse extra items" else "Expand extra items",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(
        visible = input.isExtrasExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
          ExtraItemType.entries.forEachIndexed { idx, itemType ->
            val selection = input.extraItems[itemType] ?: ExtraItemSelection()
            val rate = rates.extraItemRates[itemType] ?: 0.0
            if (idx > 0) {
              HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                modifier = Modifier.padding(start = 48.dp),
              )
            }
            ExtraItemRow(
              itemType = itemType,
              selection = selection,
              rate = rate,
              onToggle = { checked -> onToggleExtraItem(itemType, checked) },
              onQuantityChange = { qty -> onExtraItemQtyChange(itemType, qty) },
              testTagSuffix = "${input.id}_${itemType.serialNo}",
            )
          }
          Text(
            text = "Compound wall uses official Running Metre (Rmt) rates from REGN_BUILDING_2256 (editable in Settings).",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, start = 4.dp),
          )
        }
      }
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Fittings
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = "Fittings",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "Percentages apply to plinth + roof + extra items",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 4.dp),
      )

      FittingCheckboxRow(
        checked = input.hasElectricity,
        onCheckedChange = onToggleElectricity,
        title = "Electricity",
        subtitle = "${IndianFormatter.formatNumber(rates.electricityPercent, 2)}% of value so far",
        trailingAmount = if (input.hasElectricity) IndianFormatter.formatRupees(calc.electricityCost) else null,
        testTag = "fitting_electricity_${input.id}",
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = 48.dp),
      )
      val sanPct = rates.sanitaryPercent(input.usageType)
      FittingCheckboxRow(
        checked = input.hasSanitary,
        onCheckedChange = onToggleSanitary,
        title = "Sanitary installation",
        subtitle = "${IndianFormatter.formatNumber(sanPct, 2)}% (${input.usageType.label}) of value so far",
        trailingAmount = if (input.hasSanitary) IndianFormatter.formatRupees(calc.sanitaryCost) else null,
        testTag = "fitting_sanitary_${input.id}",
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = 48.dp),
      )
      FittingCheckboxRow(
        checked = input.hasOverheadTank,
        onCheckedChange = onToggleOverheadTank,
        title = "Overhead tank with pipe wiring",
        subtitle = "Fixed ${IndianFormatter.formatRupeesExact(rates.overheadTankFixedCost)}",
        trailingAmount = if (input.hasOverheadTank) IndianFormatter.formatRupees(rates.overheadTankFixedCost) else null,
        testTag = "fitting_tank_${input.id}",
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = 48.dp),
      )
      FittingCheckboxRow(
        checked = input.hasTubeWell,
        onCheckedChange = onToggleTubeWell,
        title = "Tube well",
        subtitle = "Fixed ${IndianFormatter.formatRupeesExact(rates.tubeWellFixedCost)}",
        trailingAmount = if (input.hasTubeWell) IndianFormatter.formatRupees(rates.tubeWellFixedCost) else null,
        testTag = "fitting_tubewell_${input.id}",
      )
      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        modifier = Modifier.padding(start = 48.dp),
      )
      FittingCheckboxRow(
        checked = input.hasOrdinaryWell,
        onCheckedChange = onToggleOrdinaryWell,
        title = "Ordinary well",
        subtitle = "Fixed ${IndianFormatter.formatRupeesExact(rates.ordinaryWellFixedCost)}",
        trailingAmount = if (input.hasOrdinaryWell) IndianFormatter.formatRupees(rates.ordinaryWellFixedCost) else null,
        testTag = "fitting_well_${input.id}",
      )
    }

    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

    // Age & Depreciation
    Text(
      text = "Age & depreciation",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      TouchNumericField(
        value = input.ageYearsText,
        onValueChange = onAgeChange,
        label = "Age",
        placeholder = "0",
        suffixText = "yrs",
        isError = calc.hasInvalidAge,
        supportingText = if (calc.hasInvalidAge) "Enter valid years" else null,
        imeAction = ImeAction.Done,
        onImeAction = {
          if (!calc.hasInvalidAge) onContinueToStep4()
        },
        modifier = Modifier.weight(0.8f),
        testTag = "structure_age_input_${input.id}",
      )
      TouchDropdownField(
        label = "Category",
        selectedLabel = input.depreciationCategory.shortLabel,
        options = DepreciationCategory.entries.map { cat ->
          val r = rates.depreciationRatesPercent[cat] ?: 0.0
          DropdownOption(
            value = cat,
            label = cat.label,
            supportingLabel = "${IndianFormatter.formatNumber(r, 2)}% per year (compound)",
          )
        },
        onSelect = onDepreciationCategoryChange,
        modifier = Modifier.weight(1.35f),
        testTag = "depreciation_dropdown_${input.id}",
      )
    }

    LedgerSubtotalFooter(
      label = "Structure ${calc.indexNumber} depreciated value",
      amount = IndianFormatter.formatRupees(calc.depreciatedValue),
      formula = calc.depreciatedFormula,
    )

    StepContinueButton(
      label = "Next: Step 4 (Final Result)",
      isReady = isStep3Ready || calc.grossStructureTotal > 0.0,
      onClick = onContinueToStep4,
      testTag = "continue_to_step_4_${input.id}",
    )
  }
}

@Composable
private fun ExtraItemRow(
  itemType: ExtraItemType,
  selection: ExtraItemSelection,
  rate: Double,
  onToggle: (Boolean) -> Unit,
  onQuantityChange: (String) -> Unit,
  testTagSuffix: String,
) {
  Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clickable { onToggle(!selection.enabled) },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = selection.enabled,
        onCheckedChange = onToggle,
        modifier = Modifier.testTag("extra_check_$testTagSuffix"),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = itemType.label,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = if (selection.enabled) FontWeight.SemiBold else FontWeight.Normal,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${IndianFormatter.formatRupeesExact(rate)} / ${itemType.unitLabel}",
          style = MaterialTheme.typography.labelSmall,
          fontFamily = JetBrainsMono,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    if (selection.enabled) {
      val qty = IndianFormatter.parseNonNegativeOrNull(selection.quantityText) ?: 0.0
      val amt = qty * rate
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 48.dp, end = 4.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        TouchNumericField(
          value = selection.quantityText,
          onValueChange = onQuantityChange,
          label = if (itemType.isRunningMetre) "Length" else "Area",
          suffixText = itemType.unitLabel,
          modifier = Modifier.weight(1f),
          testTag = "extra_qty_$testTagSuffix",
        )
        if (qty > 0.0) {
          Text(
            text = IndianFormatter.formatRupees(amt),
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun FittingCheckboxRow(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  title: String,
  subtitle: String,
  trailingAmount: String?,
  testTag: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 50.dp)
      .clickable { onCheckedChange(!checked) },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Checkbox(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (trailingAmount != null) {
      Spacer(Modifier.width(8.dp))
      Text(
        text = trailingAmount,
        style = MaterialTheme.typography.bodyMedium.copy(
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.SemiBold,
          fontFeatureSettings = "tnum",
        ),
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
