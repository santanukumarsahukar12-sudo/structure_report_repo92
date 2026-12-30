package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.IndianFormatter
import com.example.ui.ValuationUiState
import com.example.ui.ValuationViewModel
import com.example.ui.components.LandSectionCard
import com.example.ui.components.ResultCard
import com.example.ui.components.StepByStepBar
import com.example.ui.components.StructureExtrasCard
import com.example.ui.components.StructureSectionCard
import com.example.ui.components.ValuationStepInfo
import com.example.ui.theme.HeroLedgerAccent
import com.example.ui.theme.HeroLedgerDark
import com.example.ui.theme.HeroLedgerSubtle
import com.example.ui.theme.HeroLedgerText
import com.example.ui.theme.JetBrainsMono
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
  state: ValuationUiState,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  viewModel: ValuationViewModel,
) {
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()
  var showResetDialog by remember { mutableStateOf(false) }

  val shareSummary = {
    val summary = viewModel.buildShareText()
    val sendIntent = Intent().apply {
      action = Intent.ACTION_SEND
      putExtra(Intent.EXTRA_TEXT, summary)
      putExtra(Intent.EXTRA_SUBJECT, "Land & Structure Valuation Summary")
      type = "text/plain"
    }
    context.startActivity(Intent.createChooser(sendIntent, "Share Valuation Summary"))
  }

  // Exact LazyColumn indices:
  // 0: Step 1 (Land)
  // For each structure i (0..N-1):
  //   1 + (i * 2)     : Step 2 (Structure details)
  //   1 + (i * 2) + 1 : Step 3 (Roof, Extras, Fittings & Age)
  // 1 + (N * 2)       : Add another structure button
  // 1 + (N * 2) + 1   : Step 4 (Result Card)
  val structureCount = state.structures.size
  val step1Index = 0
  val step2Index = 1
  val step3Index = 2
  val step4Index = 1 + (structureCount * 2) + 1

  fun scrollToIndex(index: Int) {
    focusManager.clearFocus()
    scope.launch {
      listState.animateScrollToItem(index.coerceAtLeast(0))
    }
  }

  fun scrollToStep(step: Int) {
    when (step) {
      1 -> scrollToIndex(step1Index)
      2 -> scrollToIndex(step2Index)
      3 -> scrollToIndex(step3Index)
      4 -> scrollToIndex(step4Index)
    }
  }

  // Live step completion status
  val landCalc = state.result.land
  val step1Done =
    landCalc.areaSqFt > 0.0 && landCalc.inputRate > 0.0 && !landCalc.hasInvalidArea && !landCalc.hasInvalidRate
  val step2Done =
    state.result.structures.any { it.builtUpAreaSqFt > 0.0 && !it.isFloorRateDisabled && !it.hasInvalidArea }
  val step3Done =
    state.result.structures.any {
      !it.hasInvalidAge && (
        it.ageYears > 0.0 || it.hasSlopedRoof || it.extraItemBreakdowns.isNotEmpty() || it.fittingsTotal > 0.0
        )
    }
  val step4Done = step1Done || step2Done

  val steps = listOf(
    ValuationStepInfo(1, "Land", step1Done),
    ValuationStepInfo(2, "Struct", step2Done),
    ValuationStepInfo(3, "Extras", step3Done),
    ValuationStepInfo(4, "Result", step4Done),
  )

  // Track active step smoothly from scroll position
  val activeStep by remember(structureCount) {
    derivedStateOf {
      val firstIdx = listState.firstVisibleItemIndex
      when {
        firstIdx >= step4Index -> 4
        firstIdx == step1Index -> 1
        else -> {
          val offsetInStructures = firstIdx - 1
          if (offsetInStructures >= 0 && offsetInStructures < structureCount * 2) {
            if (offsetInStructures % 2 == 0) 2 else 3
          } else {
            4
          }
        }
      }
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
          title = {
            Column {
              Text(
                text = "Valuation",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val structLabel = if (structureCount == 1) "1 structure" else "$structureCount structures"
              Text(
                text = "Odisha 2026–28 · $structLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          },
          actions = {
            IconButton(
              onClick = onToggleTheme,
              modifier = Modifier.testTag("theme_toggle_button"),
            ) {
              Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
              )
            }
            IconButton(
              onClick = { showResetDialog = true },
              modifier = Modifier.testTag("reset_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = "Reset all inputs",
              )
            }
            IconButton(
              onClick = shareSummary,
              modifier = Modifier.testTag("top_share_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = "Share summary",
              )
            }
            IconButton(
              onClick = { viewModel.openSettings() },
              modifier = Modifier.testTag("settings_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Rate settings",
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.primary,
          ),
        )

        // Pinned top Step-by-Step Bar (1 -> 2 -> 3 -> 4 + smart Next button)
        StepByStepBar(
          steps = steps,
          activeStep = activeStep,
          onStepSelected = { scrollToStep(it) },
          onNextStepClick = {
            val target = if (activeStep < 4) activeStep + 1 else 1
            scrollToStep(target)
          },
        )
      }
    },
    bottomBar = {
      Surface(
        color = HeroLedgerDark,
        shadowElevation = 6.dp,
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding()
          .clickable { scrollToStep(4) }
          .testTag("bottom_total_bar"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CONSOLIDATED MARKET VALUE",
              style = MaterialTheme.typography.labelSmall,
              color = HeroLedgerAccent,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = IndianFormatter.formatRupees(state.result.consolidatedMarketValue),
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
              color = HeroLedgerText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Surface(
            shape = RoundedCornerShape(50),
            color = HeroLedgerAccent.copy(alpha = 0.18f),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = "Step 4",
                style = MaterialTheme.typography.labelMedium,
                color = HeroLedgerSubtle,
              )
              Icon(
                imageVector = Icons.Rounded.ArrowDownward,
                contentDescription = "Scroll to valuation summary",
                tint = HeroLedgerAccent,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 680.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        // STEP 1: Land Value
        item(key = "land_section") {
          LandSectionCard(
            input = state.land,
            calc = state.result.land,
            onAreaChange = viewModel::updateLandArea,
            onAreaUnitChange = viewModel::updateLandAreaUnit,
            onRateChange = viewModel::updateLandRate,
            onRateUnitChange = viewModel::updateLandRateUnit,
            onContinueToStep2 = { scrollToIndex(step2Index) },
          )
        }

        // STEP 2 & STEP 3: Each structure rendered as paired cards for exact step scrolling
        state.structures.forEachIndexed { index, structure ->
          val calc = state.result.structures.getOrNull(index)
          val thisStep3Index = 1 + (index * 2) + 1
          if (calc != null) {
            item(key = "structure_core_${structure.id}") {
              StructureSectionCard(
                input = structure,
                calc = calc,
                rates = state.rates,
                canRemove = state.structures.size > 1,
                showStepNumbers = state.structures.size == 1,
                floorAdjustedNotice = state.autoAdjustedFloorNotice[structure.id],
                onRemove = { viewModel.removeStructure(structure.id) },
                onAreaChange = { viewModel.updateStructureArea(structure.id, it) },
                onFrameTypeChange = { viewModel.updateStructureFrameType(structure.id, it) },
                onUsageTypeChange = { viewModel.updateStructureUsageType(structure.id, it) },
                onFloorStatusChange = { viewModel.updateStructureFloorStatus(structure.id, it) },
                onContinueToStep3 = { scrollToIndex(thisStep3Index) },
              )
            }

            item(key = "structure_extras_${structure.id}") {
              StructureExtrasCard(
                input = structure,
                calc = calc,
                rates = state.rates,
                showStepNumbers = state.structures.size == 1,
                onToggleSlopedRoof = { viewModel.toggleSlopedRoof(structure.id, it) },
                onSlopedRoofTypeChange = { viewModel.updateSlopedRoofType(structure.id, it) },
                onSlopedRoofAreaChange = { viewModel.updateSlopedRoofArea(structure.id, it) },
                onToggleExtrasExpanded = { viewModel.toggleExtrasExpanded(structure.id) },
                onToggleExtraItem = { type, checked -> viewModel.toggleExtraItem(structure.id, type, checked) },
                onExtraItemQtyChange = { type, qty -> viewModel.updateExtraItemQuantity(structure.id, type, qty) },
                onToggleElectricity = { viewModel.toggleElectricity(structure.id, it) },
                onToggleSanitary = { viewModel.toggleSanitary(structure.id, it) },
                onToggleOverheadTank = { viewModel.toggleOverheadTank(structure.id, it) },
                onToggleTubeWell = { viewModel.toggleTubeWell(structure.id, it) },
                onToggleOrdinaryWell = { viewModel.toggleOrdinaryWell(structure.id, it) },
                onAgeChange = { viewModel.updateStructureAge(structure.id, it) },
                onDepreciationCategoryChange = { viewModel.updateDepreciationCategory(structure.id, it) },
                onContinueToStep4 = { scrollToIndex(step4Index) },
              )
            }
          }
        }

        // Add another structure button
        item(key = "add_structure_btn") {
          OutlinedButton(
            onClick = {
              val newStructIndex = 1 + (state.structures.size * 2)
              viewModel.addStructure()
              scrollToIndex(newStructIndex)
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("add_structure_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AddBusiness,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Add another structure",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }

        // STEP 4: Final Result Card
        item(key = "result_card") {
          ResultCard(
            result = state.result,
            onShareClick = shareSummary,
          )
        }

        item(key = "footer_disclaimer") {
          Text(
            text = "All rates default to Odisha 2026–28 plinth area & flooring schedules plus district sloped roof, fittings, and depreciation sheet. Edit any value anytime in Rate Settings.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
          )
          Spacer(Modifier.height(12.dp))
        }
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset all entries?") },
      text = {
        Text("This clears land area, benchmark rate, and all structures. Your saved rates in Settings remain unchanged.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.resetAllInputs()
            showResetDialog = false
            scrollToStep(1)
          },
          modifier = Modifier.testTag("confirm_reset_button"),
        ) {
          Text("Reset", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}
