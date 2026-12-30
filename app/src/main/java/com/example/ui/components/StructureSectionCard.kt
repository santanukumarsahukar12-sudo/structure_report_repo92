package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.FloorStatus
import com.example.model.FrameType
import com.example.model.IndianFormatter
import com.example.model.RateConfig
import com.example.model.StructureCalculation
import com.example.model.StructureInput
import com.example.model.UsageType

/**
 * Step 2: Core structure details (Built-up area, Frame type, Usage, Floor status & auto-filled plinth rate).
 * Paired with StructureExtrasCard (Step 3) for pixel-accurate step-by-step scrolling.
 */
@Composable
fun StructureSectionCard(
  input: StructureInput,
  calc: StructureCalculation,
  rates: RateConfig,
  canRemove: Boolean,
  showStepNumbers: Boolean,
  floorAdjustedNotice: String?,
  onRemove: () -> Unit,
  onAreaChange: (String) -> Unit,
  onFrameTypeChange: (FrameType) -> Unit,
  onUsageTypeChange: (UsageType) -> Unit,
  onFloorStatusChange: (FloorStatus) -> Unit,
  onContinueToStep3: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isStep2Ready = calc.builtUpAreaSqFt > 0.0 && !calc.isFloorRateDisabled && !calc.hasInvalidArea

  LedgerCard(modifier = modifier) {
    SectionHeader(
      indexCode = if (showStepNumbers) "2" else "2.${calc.indexNumber}",
      title = if (calc.indexNumber == 1) "Structure Details" else "Structure ${calc.indexNumber} Details",
      subtitle = "${input.frameType.shortLabel} · ${input.usageType.label}",
      trailing = if (canRemove) {
        {
          IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("remove_structure_${input.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Remove structure ${calc.indexNumber}",
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      } else {
        null
      },
    )

    // 1. Built-up area
    TouchNumericField(
      value = input.builtUpAreaText,
      onValueChange = onAreaChange,
      label = "Built-up plinth area",
      placeholder = "e.g. 1200",
      suffixText = "sq ft",
      isError = calc.hasInvalidArea,
      supportingText = if (calc.hasInvalidArea) "Enter a valid area" else null,
      imeAction = if (isStep2Ready) ImeAction.Next else ImeAction.Done,
      onImeAction = {
        if (isStep2Ready) onContinueToStep3()
      },
      testTag = "structure_area_input_${input.id}",
    )

    // 2. Frame & Usage selectors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Frame type",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      SegmentedChoiceRow(
        options = listOf(
          FrameType.RCC_FRAME to "RCC Frame",
          FrameType.LOAD_BEARING to "Load-bearing",
        ),
        selected = input.frameType,
        onSelect = onFrameTypeChange,
        testTagPrefix = "frame_type_${input.id}",
      )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Usage",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      SegmentedChoiceRow(
        options = listOf(
          UsageType.RESIDENTIAL to "Residential",
          UsageType.NON_RESIDENTIAL to "Non-Residential",
        ),
        selected = input.usageType,
        onSelect = onUsageTypeChange,
        testTagPrefix = "usage_type_${input.id}",
      )
    }

    // Floor status dropdown (disables 0 / "-" rows)
    TouchDropdownField(
      label = "Floor status (2026–28 plinth rate)",
      selectedLabel = input.floorStatus.label,
      options = FloorStatus.entries.map { floor ->
        val rate = rates.plinthRate(input.frameType, input.usageType, floor)
        val available = rate > 0.0
        DropdownOption(
          value = floor,
          label = "${floor.serialNo}. ${floor.label}",
          supportingLabel = if (available) {
            "${IndianFormatter.formatRupeesExact(rate)} / sq ft"
          } else {
            "Not applicable (0 / –)"
          },
          enabled = available,
        )
      },
      onSelect = onFloorStatusChange,
      testTag = "floor_status_dropdown_${input.id}",
    )

    if (!floorAdjustedNotice.isNullOrBlank()) {
      Text(
        text = floorAdjustedNotice,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.padding(horizontal = 2.dp),
      )
    }

    SpecReadoutRow(
      label = "Auto-filled plinth area rate",
      value = if (calc.isFloorRateDisabled) {
        "N/A"
      } else {
        "${IndianFormatter.formatRupeesExact(calc.plinthRatePerSqFt)} / sq ft"
      },
    )

    LedgerSubtotalFooter(
      label = "Base plinth value",
      amount = IndianFormatter.formatRupees(calc.baseValue),
      formula = calc.baseFormula,
    )

    StepContinueButton(
      label = if (isStep2Ready) "Next: Step 3 (Extras & Age)" else "Go to Step 3 (Extras & Age)",
      isReady = isStep2Ready,
      onClick = onContinueToStep3,
      testTag = "continue_to_step_3_${input.id}",
    )
  }
}
