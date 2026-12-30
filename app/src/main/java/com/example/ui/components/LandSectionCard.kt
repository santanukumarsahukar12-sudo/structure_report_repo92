package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AreaUnit
import com.example.model.IndianFormatter
import com.example.model.LandCalculation
import com.example.model.LandInput
import com.example.model.RateUnit
import com.example.ui.theme.JetBrainsMono

@Composable
fun LandSectionCard(
  input: LandInput,
  calc: LandCalculation,
  onAreaChange: (String) -> Unit,
  onAreaUnitChange: (AreaUnit) -> Unit,
  onRateChange: (String) -> Unit,
  onRateUnitChange: (RateUnit) -> Unit,
  onContinueToStep2: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isStep1Complete =
    calc.areaSqFt > 0.0 && calc.inputRate > 0.0 && !calc.hasInvalidArea && !calc.hasInvalidRate

  LedgerCard(modifier = modifier) {
    SectionHeader(
      indexCode = "1",
      title = "Land Value",
      subtitle = "Area & benchmark rate (BMV) · No depreciation on land",
    )

    // Land Area + Unit Dropdown
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      TouchNumericField(
        value = input.areaText,
        onValueChange = onAreaChange,
        label = "Land area",
        placeholder = "e.g. 5",
        isError = calc.hasInvalidArea,
        supportingText = if (calc.hasInvalidArea) "Enter a valid number" else null,
        imeAction = ImeAction.Next,
        modifier = Modifier.weight(1.2f),
        testTag = "land_area_input",
      )
      TouchDropdownField(
        label = "Unit",
        selectedLabel = input.areaUnit.label,
        options = AreaUnit.entries.map {
          DropdownOption(
            value = it,
            label = it.label,
            supportingLabel = when (it) {
              AreaUnit.SQ_FT -> "Base unit"
              AreaUnit.DECIMAL -> "435.6 sq ft"
              AreaUnit.ACRE -> "43,560 sq ft • 100 Decimal"
            },
          )
        },
        onSelect = onAreaUnitChange,
        modifier = Modifier.weight(1f),
        testTag = "land_area_unit_dropdown",
      )
    }

    // Flat hairline-ruled 3-unit conversion strip
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ConversionColumn(
          label = "Sq ft",
          value = IndianFormatter.formatAreaUnitValue(calc.areaSqFt, 2),
          active = input.areaUnit == AreaUnit.SQ_FT,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
        )
        ConversionColumn(
          label = "Decimal",
          value = IndianFormatter.formatAreaUnitValue(calc.areaDecimal, 4),
          active = input.areaUnit == AreaUnit.DECIMAL,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
        )
        ConversionColumn(
          label = "Acre",
          value = IndianFormatter.formatAreaUnitValue(calc.areaAcre, 4),
          active = input.areaUnit == AreaUnit.ACRE,
          modifier = Modifier.weight(1f),
        )
      }
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }

    Text(
      text = "1 Acre = 43,560 sq ft  ·  1 Decimal = 435.6 sq ft  ·  100 Decimal = 1 Acre",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Benchmark land rate (BMV) + Unit Dropdown
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      TouchNumericField(
        value = input.rateText,
        onValueChange = onRateChange,
        label = "Benchmark rate (BMV)",
        prefixText = "₹",
        placeholder = "e.g. 500000",
        isError = calc.hasInvalidRate,
        supportingText = if (calc.hasInvalidRate) "Enter a valid rate" else null,
        imeAction = if (isStep1Complete) ImeAction.Next else ImeAction.Done,
        onImeAction = {
          if (isStep1Complete) onContinueToStep2()
        },
        modifier = Modifier.weight(1.2f),
        testTag = "land_rate_input",
      )
      TouchDropdownField(
        label = "Rate unit",
        selectedLabel = input.rateUnit.label,
        options = RateUnit.entries.map {
          DropdownOption(value = it, label = it.label)
        },
        onSelect = onRateUnitChange,
        modifier = Modifier.weight(1f),
        testTag = "land_rate_unit_dropdown",
      )
    }

    LedgerSubtotalFooter(
      label = "Land value",
      amount = IndianFormatter.formatRupees(calc.landValue),
      formula = calc.formula,
    )

    StepContinueButton(
      label = if (isStep1Complete) "Next: Step 2 (Structure)" else "Go to Step 2 (Structure)",
      isReady = isStep1Complete,
      onClick = onContinueToStep2,
      testTag = "continue_to_step_2_button",
    )
  }
}

@Composable
private fun ConversionColumn(
  label: String,
  value: String,
  active: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.padding(horizontal = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
      color = if (active) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.onSurfaceVariant
      },
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = JetBrainsMono,
        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
        fontFeatureSettings = "tnum",
      ),
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
    Box(
      modifier = Modifier
        .width(26.dp)
        .height(2.dp)
        .background(
          if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
        ),
    )
  }
}
