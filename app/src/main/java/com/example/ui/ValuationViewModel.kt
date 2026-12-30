package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.RatePreferencesStore
import com.example.data.ThemeMode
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
import com.example.model.ValuationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ValuationUiState(
  val land: LandInput = LandInput(),
  val structures: List<StructureInput> = listOf(StructureInput(id = 1)),
  val rates: RateConfig = RateConfig(),
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val isSettingsOpen: Boolean = false,
  val autoAdjustedFloorNotice: Map<Int, String> = emptyMap(),
  val nextStructureId: Int = 2,
) {
  val result: ValuationResult = ValuationEngine.calculate(land, structures, rates)
}

class ValuationViewModel(application: Application) : AndroidViewModel(application) {
  private val rateStore = RatePreferencesStore(application)

  private val _uiState = MutableStateFlow(
    ValuationUiState(
      rates = rateStore.loadRates(),
      themeMode = rateStore.loadThemeMode(),
    )
  )
  val uiState: StateFlow<ValuationUiState> = _uiState.asStateFlow()

  // --- Theme ---
  fun toggleTheme(currentlyDark: Boolean) {
    val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
    setThemeMode(next)
  }

  fun setThemeMode(mode: ThemeMode) {
    rateStore.saveThemeMode(mode)
    _uiState.update { it.copy(themeMode = mode) }
  }

  // --- Navigation ---
  fun openSettings() {
    _uiState.update { it.copy(isSettingsOpen = true) }
  }

  fun closeSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
  }

  // --- Land Updates ---
  fun updateLandArea(text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    _uiState.update { it.copy(land = it.land.copy(areaText = sanitized)) }
  }

  fun updateLandAreaUnit(unit: AreaUnit) {
    _uiState.update { it.copy(land = it.land.copy(areaUnit = unit)) }
  }

  fun updateLandRate(text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    _uiState.update { it.copy(land = it.land.copy(rateText = sanitized)) }
  }

  fun updateLandRateUnit(unit: RateUnit) {
    _uiState.update { it.copy(land = it.land.copy(rateUnit = unit)) }
  }

  // --- Structure List ---
  fun addStructure() {
    _uiState.update { state ->
      val newStructure = StructureInput(id = state.nextStructureId)
      state.copy(
        structures = state.structures + newStructure,
        nextStructureId = state.nextStructureId + 1,
      )
    }
  }

  fun removeStructure(id: Int) {
    _uiState.update { state ->
      if (state.structures.size <= 1) return@update state
      state.copy(
        structures = state.structures.filterNot { it.id == id },
        autoAdjustedFloorNotice = state.autoAdjustedFloorNotice - id,
      )
    }
  }

  private fun updateStructure(id: Int, transform: (StructureInput) -> StructureInput) {
    _uiState.update { state ->
      state.copy(
        structures = state.structures.map { s -> if (s.id == id) transform(s) else s }
      )
    }
  }

  fun updateStructureArea(id: Int, text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    updateStructure(id) { it.copy(builtUpAreaText = sanitized) }
  }

  fun updateStructureFrameType(id: Int, frameType: FrameType) {
    _uiState.update { state ->
      var notice: String? = null
      val updated = state.structures.map { s ->
        if (s.id != id) {
          s
        } else {
          val validFloor =
            if (state.rates.isFloorAvailable(frameType, s.usageType, s.floorStatus)) {
              s.floorStatus
            } else {
              val fallback = state.rates.firstAvailableFloor(frameType, s.usageType)
              notice = "${s.floorStatus.label} is unavailable for ${frameType.shortLabel}. Reset to ${fallback.label}."
              fallback
            }
          s.copy(frameType = frameType, floorStatus = validFloor)
        }
      }
      val newNotices =
        if (notice != null) state.autoAdjustedFloorNotice + (id to notice)
        else state.autoAdjustedFloorNotice - id
      state.copy(structures = updated, autoAdjustedFloorNotice = newNotices)
    }
  }

  fun updateStructureUsageType(id: Int, usageType: UsageType) {
    _uiState.update { state ->
      var notice: String? = null
      val updated = state.structures.map { s ->
        if (s.id != id) {
          s
        } else {
          val validFloor =
            if (state.rates.isFloorAvailable(s.frameType, usageType, s.floorStatus)) {
              s.floorStatus
            } else {
              val fallback = state.rates.firstAvailableFloor(s.frameType, usageType)
              notice = "${s.floorStatus.label} is unavailable for ${usageType.label}. Reset to ${fallback.label}."
              fallback
            }
          s.copy(usageType = usageType, floorStatus = validFloor)
        }
      }
      val newNotices =
        if (notice != null) state.autoAdjustedFloorNotice + (id to notice)
        else state.autoAdjustedFloorNotice - id
      state.copy(structures = updated, autoAdjustedFloorNotice = newNotices)
    }
  }

  fun updateStructureFloorStatus(id: Int, floorStatus: FloorStatus) {
    _uiState.update { state ->
      val updated = state.structures.map { s ->
        if (s.id == id && state.rates.isFloorAvailable(s.frameType, s.usageType, floorStatus)) {
          s.copy(floorStatus = floorStatus)
        } else {
          s
        }
      }
      state.copy(structures = updated, autoAdjustedFloorNotice = state.autoAdjustedFloorNotice - id)
    }
  }

  fun toggleSlopedRoof(id: Int, enabled: Boolean) {
    updateStructure(id) { s ->
      val suggestedDep =
        when {
          enabled && s.depreciationCategory == DepreciationCategory.RCC_ROOF ->
            DepreciationCategory.SLOPED_ROOF
          !enabled && s.depreciationCategory == DepreciationCategory.SLOPED_ROOF ->
            DepreciationCategory.RCC_ROOF
          else -> s.depreciationCategory
        }
      s.copy(hasSlopedRoof = enabled, depreciationCategory = suggestedDep)
    }
  }

  fun updateSlopedRoofType(id: Int, roofType: SlopedRoofType) {
    updateStructure(id) { it.copy(slopedRoofType = roofType) }
  }

  fun updateSlopedRoofArea(id: Int, text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    updateStructure(id) { it.copy(slopedRoofAreaText = sanitized) }
  }

  fun toggleExtrasExpanded(id: Int) {
    updateStructure(id) { it.copy(isExtrasExpanded = !it.isExtrasExpanded) }
  }

  fun toggleExtraItem(id: Int, itemType: ExtraItemType, enabled: Boolean) {
    updateStructure(id) { s ->
      val current = s.extraItems[itemType] ?: ExtraItemSelection()
      s.copy(extraItems = s.extraItems + (itemType to current.copy(enabled = enabled)))
    }
  }

  fun updateExtraItemQuantity(id: Int, itemType: ExtraItemType, text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    updateStructure(id) { s ->
      val current = s.extraItems[itemType] ?: ExtraItemSelection(enabled = true)
      val autoEnable = current.enabled || sanitized.isNotEmpty()
      s.copy(
        extraItems =
          s.extraItems + (itemType to current.copy(enabled = autoEnable, quantityText = sanitized))
      )
    }
  }

  fun toggleElectricity(id: Int, enabled: Boolean) {
    updateStructure(id) { it.copy(hasElectricity = enabled) }
  }

  fun toggleSanitary(id: Int, enabled: Boolean) {
    updateStructure(id) { it.copy(hasSanitary = enabled) }
  }

  fun toggleOverheadTank(id: Int, enabled: Boolean) {
    updateStructure(id) { it.copy(hasOverheadTank = enabled) }
  }

  fun toggleTubeWell(id: Int, enabled: Boolean) {
    updateStructure(id) { it.copy(hasTubeWell = enabled) }
  }

  fun toggleOrdinaryWell(id: Int, enabled: Boolean) {
    updateStructure(id) { it.copy(hasOrdinaryWell = enabled) }
  }

  fun updateStructureAge(id: Int, text: String) {
    val sanitized = IndianFormatter.sanitizeDecimalInput(text)
    updateStructure(id) { it.copy(ageYearsText = sanitized) }
  }

  fun updateDepreciationCategory(id: Int, category: DepreciationCategory) {
    updateStructure(id) { it.copy(depreciationCategory = category) }
  }

  // --- Reset & Share ---
  fun resetAllInputs() {
    _uiState.update { state ->
      ValuationUiState(
        land = LandInput(),
        structures = listOf(StructureInput(id = 1)),
        rates = state.rates,
        themeMode = state.themeMode,
        isSettingsOpen = false,
        autoAdjustedFloorNotice = emptyMap(),
        nextStructureId = 2,
      )
    }
  }

  fun buildShareText(): String = ValuationEngine.buildShareText(_uiState.value.result)

  // --- Settings Updates ---
  fun saveRateConfig(newRates: RateConfig) {
    rateStore.saveRates(newRates)
    _uiState.update { state ->
      // Ensure every structure still points to an enabled floor status after editing rates
      val adjustedNotices = mutableMapOf<Int, String>()
      val adjustedStructures = state.structures.map { s ->
        if (newRates.isFloorAvailable(s.frameType, s.usageType, s.floorStatus)) {
          s
        } else {
          val fallback = newRates.firstAvailableFloor(s.frameType, s.usageType)
          adjustedNotices[s.id] = "${s.floorStatus.label} is now disabled (0). Switched to ${fallback.label}."
          s.copy(floorStatus = fallback)
        }
      }
      state.copy(
        rates = newRates,
        structures = adjustedStructures,
        autoAdjustedFloorNotice = adjustedNotices,
        isSettingsOpen = false,
      )
    }
  }

  fun restoreDefaultRates(): RateConfig {
    val defaults = RateConfig()
    rateStore.clearCustomRates()
    _uiState.update { state ->
      state.copy(rates = defaults, autoAdjustedFloorNotice = emptyMap())
    }
    return defaults
  }
}
