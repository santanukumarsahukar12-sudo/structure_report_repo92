package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ThemeMode
import com.example.model.DepreciationCategory
import com.example.model.ExtraItemType
import com.example.model.FloorStatus
import com.example.model.FrameType
import com.example.model.IndianFormatter
import com.example.model.PlinthKey
import com.example.model.RateConfig
import com.example.model.SlopedRoofType
import com.example.model.UsageType
import com.example.ui.components.SegmentedChoiceRow
import com.example.ui.components.TouchNumericField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  currentRates: RateConfig,
  themeMode: ThemeMode,
  onThemeModeChange: (ThemeMode) -> Unit,
  onSaveRates: (RateConfig) -> Unit,
  onRestoreDefaults: () -> RateConfig,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  // Editable text state buffers initialized from currentRates
  val plinthDraft = remember(currentRates) {
    mutableStateMapOf<PlinthKey, String>().apply {
      currentRates.plinthRatesPerSqFt.forEach { (k, v) -> put(k, IndianFormatter.formatEditable(v)) }
    }
  }
  val roofDraft = remember(currentRates) {
    mutableStateMapOf<SlopedRoofType, String>().apply {
      SlopedRoofType.entries.forEach { r ->
        put(r, IndianFormatter.formatEditable(currentRates.slopedRoofRatesPerSqFt[r] ?: 0.0))
      }
    }
  }
  val extraDraft = remember(currentRates) {
    mutableStateMapOf<ExtraItemType, String>().apply {
      ExtraItemType.entries.forEach { e ->
        put(e, IndianFormatter.formatEditable(currentRates.extraItemRates[e] ?: 0.0))
      }
    }
  }
  val depDraft = remember(currentRates) {
    mutableStateMapOf<DepreciationCategory, String>().apply {
      DepreciationCategory.entries.forEach { c ->
        put(c, IndianFormatter.formatEditable(currentRates.depreciationRatesPercent[c] ?: 0.0))
      }
    }
  }

  var electricityText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.electricityPercent))
  }
  var sanitaryResText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.sanitaryResidentialPercent))
  }
  var sanitaryNonResText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.sanitaryNonResidentialPercent))
  }
  var tankText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.overheadTankFixedCost))
  }
  var tubeWellText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.tubeWellFixedCost))
  }
  var ordinaryWellText by remember(currentRates) {
    mutableStateOf(IndianFormatter.formatEditable(currentRates.ordinaryWellFixedCost))
  }

  var expandPlinthRccRes by remember { mutableStateOf(false) }
  var expandPlinthRccNonRes by remember { mutableStateOf(false) }
  var expandPlinthLbRes by remember { mutableStateOf(false) }
  var expandPlinthLbNonRes by remember { mutableStateOf(false) }
  var expandRoof by remember { mutableStateOf(false) }
  var expandExtra by remember { mutableStateOf(false) }
  var expandFittings by remember { mutableStateOf(true) }
  var expandDep by remember { mutableStateOf(true) }
  var showRestoreDialog by remember { mutableStateOf(false) }

  fun applyConfigToDraft(config: RateConfig) {
    config.plinthRatesPerSqFt.forEach { (k, v) -> plinthDraft[k] = IndianFormatter.formatEditable(v) }
    SlopedRoofType.entries.forEach { r ->
      roofDraft[r] = IndianFormatter.formatEditable(config.slopedRoofRatesPerSqFt[r] ?: 0.0)
    }
    ExtraItemType.entries.forEach { e ->
      extraDraft[e] = IndianFormatter.formatEditable(config.extraItemRates[e] ?: 0.0)
    }
    DepreciationCategory.entries.forEach { c ->
      depDraft[c] = IndianFormatter.formatEditable(config.depreciationRatesPercent[c] ?: 0.0)
    }
    electricityText = IndianFormatter.formatEditable(config.electricityPercent)
    sanitaryResText = IndianFormatter.formatEditable(config.sanitaryResidentialPercent)
    sanitaryNonResText = IndianFormatter.formatEditable(config.sanitaryNonResidentialPercent)
    tankText = IndianFormatter.formatEditable(config.overheadTankFixedCost)
    tubeWellText = IndianFormatter.formatEditable(config.tubeWellFixedCost)
    ordinaryWellText = IndianFormatter.formatEditable(config.ordinaryWellFixedCost)
  }

  fun buildConfigFromDraft(): RateConfig {
    val plinth = buildMap {
      for (frame in FrameType.entries) {
        for (usage in UsageType.entries) {
          for (floor in FloorStatus.entries) {
            val key = PlinthKey(frame, usage, floor)
            val fallback = currentRates.plinthRatesPerSqFt[key] ?: 0.0
            val parsed = IndianFormatter.parseNonNegativeOrNull(plinthDraft[key] ?: "") ?: fallback
            put(key, parsed)
          }
        }
      }
    }
    val roof = SlopedRoofType.entries.associateWith { r ->
      IndianFormatter.parseNonNegativeOrNull(roofDraft[r] ?: "") ?: (currentRates.slopedRoofRatesPerSqFt[r] ?: 0.0)
    }
    val extra = ExtraItemType.entries.associateWith { e ->
      IndianFormatter.parseNonNegativeOrNull(extraDraft[e] ?: "") ?: (currentRates.extraItemRates[e] ?: 0.0)
    }
    val dep = DepreciationCategory.entries.associateWith { c ->
      val raw = IndianFormatter.parseNonNegativeOrNull(depDraft[c] ?: "")
        ?: (currentRates.depreciationRatesPercent[c] ?: 0.0)
      raw.coerceIn(0.0, 100.0)
    }
    return RateConfig(
      plinthRatesPerSqFt = plinth,
      slopedRoofRatesPerSqFt = roof,
      extraItemRates = extra,
      electricityPercent = IndianFormatter.parseNonNegativeOrNull(electricityText) ?: currentRates.electricityPercent,
      sanitaryResidentialPercent = IndianFormatter.parseNonNegativeOrNull(sanitaryResText)
        ?: currentRates.sanitaryResidentialPercent,
      sanitaryNonResidentialPercent = IndianFormatter.parseNonNegativeOrNull(sanitaryNonResText)
        ?: currentRates.sanitaryNonResidentialPercent,
      overheadTankFixedCost = IndianFormatter.parseNonNegativeOrNull(tankText) ?: currentRates.overheadTankFixedCost,
      tubeWellFixedCost = IndianFormatter.parseNonNegativeOrNull(tubeWellText) ?: currentRates.tubeWellFixedCost,
      ordinaryWellFixedCost = IndianFormatter.parseNonNegativeOrNull(ordinaryWellText)
        ?: currentRates.ordinaryWellFixedCost,
      depreciationRatesPercent = dep,
    )
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text("Rate Settings", style = MaterialTheme.typography.titleLarge)
            Text(
              text = "Editable offline • Saved on device",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("settings_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back to calculator",
            )
          }
        },
        actions = {
          IconButton(
            onClick = { showRestoreDialog = true },
            modifier = Modifier.testTag("restore_defaults_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Restore,
              contentDescription = "Restore 2026-28 defaults",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
          titleContentColor = MaterialTheme.colorScheme.onSurface,
        ),
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Button(
            onClick = { onSaveRates(buildConfigFromDraft()) },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("save_rates_button"),
          ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save & Apply Rates", style = MaterialTheme.typography.titleSmall)
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Column {
                Text(
                  text = "Appearance",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Choose light, dark, or match device theme",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              SegmentedChoiceRow(
                options = ThemeMode.entries.map { it to it.label },
                selected = themeMode,
                onSelect = onThemeModeChange,
                testTagPrefix = "settings_theme_mode",
              )
            }
          }
        }

        item {
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Rates default to the 2026–28 Odisha biennial schedule and Rayagada district depreciation sheet. Enter 0 on any plinth area rate to disable that floor option in the calculator.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(14.dp),
            )
          }
        }

        // Depreciation Rates
        item {
          CollapsibleSettingsSection(
            title = "Depreciation Rates (% per year)",
            subtitle = "District Level Valuation Committee sheet",
            expanded = expandDep,
            onToggle = { expandDep = !expandDep },
          ) {
            DepreciationCategory.entries.forEach { cat ->
              TouchNumericField(
                value = depDraft[cat] ?: "",
                onValueChange = { depDraft[cat] = IndianFormatter.sanitizeDecimalInput(it) },
                label = cat.label,
                suffixText = "% / yr",
              )
            }
          }
        }

        // Fittings Percentages & Fixed Costs
        item {
          CollapsibleSettingsSection(
            title = "Fittings (% & Fixed Costs)",
            subtitle = "Electricity, sanitary & water connections",
            expanded = expandFittings,
            onToggle = { expandFittings = !expandFittings },
          ) {
            TouchNumericField(
              value = electricityText,
              onValueChange = { electricityText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Electricity (Res. & Non-Res.)",
              suffixText = "%",
            )
            TouchNumericField(
              value = sanitaryResText,
              onValueChange = { sanitaryResText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Sanitary installation — Residential",
              suffixText = "%",
            )
            TouchNumericField(
              value = sanitaryNonResText,
              onValueChange = { sanitaryNonResText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Sanitary installation — Non-Residential",
              suffixText = "%",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TouchNumericField(
              value = tankText,
              onValueChange = { tankText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Overhead tank with pipe wiring",
              prefixText = "₹",
            )
            TouchNumericField(
              value = tubeWellText,
              onValueChange = { tubeWellText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Tube well",
              prefixText = "₹",
            )
            TouchNumericField(
              value = ordinaryWellText,
              onValueChange = { ordinaryWellText = IndianFormatter.sanitizeDecimalInput(it) },
              label = "Ordinary well",
              prefixText = "₹",
            )
          }
        }

        // Sloped Roof Rates
        item {
          CollapsibleSettingsSection(
            title = "Sloped Roof Rates (₹ / sq ft)",
            subtitle = "7 categories from district photo",
            expanded = expandRoof,
            onToggle = { expandRoof = !expandRoof },
          ) {
            SlopedRoofType.entries.forEach { roof ->
              TouchNumericField(
                value = roofDraft[roof] ?: "",
                onValueChange = { roofDraft[roof] = IndianFormatter.sanitizeDecimalInput(it) },
                label = roof.label,
                prefixText = "₹",
                suffixText = "/ sq ft",
              )
            }
          }
        }

        // Extra Items
        item {
          CollapsibleSettingsSection(
            title = "Extra Item Rates (13 items)",
            subtitle = "Flooring, dado, portico (sq ft) & compound wall (Rmt)",
            expanded = expandExtra,
            onToggle = { expandExtra = !expandExtra },
          ) {
            ExtraItemType.entries.forEach { item ->
              TouchNumericField(
                value = extraDraft[item] ?: "",
                onValueChange = { extraDraft[item] = IndianFormatter.sanitizeDecimalInput(it) },
                label = "${item.serialNo}. ${item.label}",
                prefixText = "₹",
                suffixText = "/ ${item.unitLabel}",
              )
            }
          }
        }

        // Plinth Area Rates (4 groups × 10 floors = 40 rates)
        item {
          PlinthGroupSection(
            title = "Plinth: RCC Frame • Residential",
            frame = FrameType.RCC_FRAME,
            usage = UsageType.RESIDENTIAL,
            expanded = expandPlinthRccRes,
            onToggle = { expandPlinthRccRes = !expandPlinthRccRes },
            draft = plinthDraft,
          )
        }
        item {
          PlinthGroupSection(
            title = "Plinth: RCC Frame • Non-Residential",
            frame = FrameType.RCC_FRAME,
            usage = UsageType.NON_RESIDENTIAL,
            expanded = expandPlinthRccNonRes,
            onToggle = { expandPlinthRccNonRes = !expandPlinthRccNonRes },
            draft = plinthDraft,
          )
        }
        item {
          PlinthGroupSection(
            title = "Plinth: Load-bearing • Residential",
            frame = FrameType.LOAD_BEARING,
            usage = UsageType.RESIDENTIAL,
            expanded = expandPlinthLbRes,
            onToggle = { expandPlinthLbRes = !expandPlinthLbRes },
            draft = plinthDraft,
          )
        }
        item {
          PlinthGroupSection(
            title = "Plinth: Load-bearing • Non-Residential",
            frame = FrameType.LOAD_BEARING,
            usage = UsageType.NON_RESIDENTIAL,
            expanded = expandPlinthLbNonRes,
            onToggle = { expandPlinthLbNonRes = !expandPlinthLbNonRes },
            draft = plinthDraft,
          )
        }

        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }

  if (showRestoreDialog) {
    AlertDialog(
      onDismissRequest = { showRestoreDialog = false },
      title = { Text("Restore 2026–28 defaults?") },
      text = {
        Text("All custom rates, percentages, fixed costs, and depreciation rates will reset to the attached PDF and photo values.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            val defaults = onRestoreDefaults()
            applyConfigToDraft(defaults)
            showRestoreDialog = false
          },
          modifier = Modifier.testTag("confirm_restore_defaults_button"),
        ) {
          Text("Restore")
        }
      },
      dismissButton = {
        TextButton(onClick = { showRestoreDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun PlinthGroupSection(
  title: String,
  frame: FrameType,
  usage: UsageType,
  expanded: Boolean,
  onToggle: () -> Unit,
  draft: MutableMap<PlinthKey, String>,
) {
  CollapsibleSettingsSection(
    title = title,
    subtitle = "₹ / sq ft • Enter 0 to disable a floor option",
    expanded = expanded,
    onToggle = onToggle,
  ) {
    FloorStatus.entries.forEach { floor ->
      val key = PlinthKey(frame, usage, floor)
      TouchNumericField(
        value = draft[key] ?: "",
        onValueChange = { draft[key] = IndianFormatter.sanitizeDecimalInput(it) },
        label = "${floor.serialNo}. ${floor.label}",
        prefixText = "₹",
        suffixText = "/ sq ft",
      )
    }
  }
}

@Composable
private fun CollapsibleSettingsSection(
  title: String,
  subtitle: String,
  expanded: Boolean,
  onToggle: () -> Unit,
  content: @Composable () -> Unit,
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 60.dp)
          .clickable { onToggle() }
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Icon(
          imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = if (expanded) "Collapse" else "Expand",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(Modifier.height(2.dp))
          content()
        }
      }
    }
  }
}
