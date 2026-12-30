package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FormulaTextStyle
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.MoneyTextStyle

@Composable
fun LedgerCard(
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      content = content,
    )
  }
}

/**
 * Architectural section header using a crisp typographic index mark ("A", "B1", "C")
 * rather than generic tinted icon boxes.
 */
@Composable
fun SectionHeader(
  indexCode: String,
  title: String,
  subtitle: String? = null,
  trailing: (@Composable () -> Unit)? = null,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = indexCode,
            style = MaterialTheme.typography.labelLarge.copy(
              fontFamily = JetBrainsMono,
              fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.surface,
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (trailing != null) {
        trailing()
      }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}

/**
 * Flat divider-anchored subtotal footer inside a LedgerCard (avoids nested card boxes).
 */
@Composable
fun LedgerSubtotalFooter(
  label: String,
  amount: String,
  formula: String,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    HorizontalDivider(
      thickness = 1.5.dp,
      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
    )
    Spacer(Modifier.size(4.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(12.dp))
      Text(
        text = amount,
        style = MoneyTextStyle,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Text(
      text = formula,
      style = FormulaTextStyle,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
fun TouchNumericField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String = "0",
  suffixText: String? = null,
  prefixText: String? = null,
  supportingText: String? = null,
  isError: Boolean = false,
  imeAction: ImeAction = ImeAction.Default,
  onImeAction: (() -> Unit)? = null,
  testTag: String? = null,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    placeholder = {
      Text(
        text = placeholder,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
      )
    },
    prefix = prefixText?.let { { Text(it, fontFamily = JetBrainsMono, fontWeight = FontWeight.Medium) } },
    suffix = suffixText?.let {
      {
        Text(
          text = it,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    supportingText = supportingText?.let {
      { Text(text = it, style = MaterialTheme.typography.bodySmall) }
    },
    isError = isError,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = imeAction),
    keyboardActions = KeyboardActions(
      onNext = { onImeAction?.invoke() },
      onDone = { onImeAction?.invoke() },
    ),
    textStyle = MaterialTheme.typography.bodyLarge.copy(
      fontFamily = JetBrainsMono,
      fontFeatureSettings = "tnum",
    ),
    shape = RoundedCornerShape(10.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = MaterialTheme.colorScheme.primary,
      unfocusedBorderColor = MaterialTheme.colorScheme.outline,
      focusedContainerColor = MaterialTheme.colorScheme.surface,
      unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    ),
    modifier = modifier
      .fillMaxWidth()
      .heightIn(min = 56.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  )
}

@Composable
fun StepContinueButton(
  label: String,
  isReady: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  Button(
    onClick = onClick,
    colors = ButtonDefaults.buttonColors(
      containerColor = if (isReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
      contentColor = if (isReady) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
    ),
    shape = RoundedCornerShape(10.dp),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    modifier = modifier
      .fillMaxWidth()
      .height(48.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.width(8.dp))
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
      contentDescription = null,
      modifier = Modifier.size(18.dp),
    )
  }
}

data class DropdownOption<T>(
  val value: T,
  val label: String,
  val supportingLabel: String? = null,
  val enabled: Boolean = true,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> TouchDropdownField(
  label: String,
  selectedLabel: String,
  options: List<DropdownOption<T>>,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = !expanded },
    modifier = modifier.fillMaxWidth(),
  ) {
    OutlinedTextField(
      value = selectedLabel,
      onValueChange = {},
      readOnly = true,
      singleLine = true,
      label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      shape = RoundedCornerShape(10.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
      ),
      modifier = Modifier
        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    )

    ExposedDropdownMenu(
      expanded = expanded,
      onDismissRequest = { expanded = false },
      modifier = Modifier.background(MaterialTheme.colorScheme.surface),
    ) {
      options.forEach { option ->
        DropdownMenuItem(
          enabled = option.enabled,
          text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = option.label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (option.enabled) FontWeight.Medium else FontWeight.Normal,
                color = if (option.enabled) {
                  MaterialTheme.colorScheme.onSurface
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
              )
              if (!option.supportingLabel.isNullOrBlank()) {
                Text(
                  text = option.supportingLabel,
                  style = MaterialTheme.typography.labelSmall,
                  fontFamily = JetBrainsMono,
                  color = if (option.enabled) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                  },
                )
              }
            }
          },
          onClick = {
            if (option.enabled) {
              onSelect(option.value)
              expanded = false
            }
          },
        )
      }
    }
  }
}

@Composable
fun <T> SegmentedChoiceRow(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  testTagPrefix: String? = null,
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(10.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant)
      .padding(3.dp),
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    options.forEachIndexed { idx, (value, label) ->
      val isSelected = value == selected
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 0.dp,
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .clip(RoundedCornerShape(8.dp))
          .clickable { onSelect(value) }
          .then(
            if (testTagPrefix != null) Modifier.testTag("${testTagPrefix}_$idx") else Modifier
          ),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) {
              MaterialTheme.colorScheme.surface
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

/**
 * Clean tabular key-value spec strip anchored by top & bottom hairlines (no tinted pill box).
 */
@Composable
fun SpecReadoutRow(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(10.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(
          fontFamily = JetBrainsMono,
          fontWeight = FontWeight.Bold,
          fontFeatureSettings = "tnum",
        ),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
  }
}
