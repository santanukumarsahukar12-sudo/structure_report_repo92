package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.DepreciationCategory
import com.example.model.ExtraItemType
import com.example.model.FloorStatus
import com.example.model.FrameType
import com.example.model.PlinthKey
import com.example.model.RateConfig
import com.example.model.SlopedRoofType
import com.example.model.UsageType
import org.json.JSONObject

/**
 * Lightweight offline SharedPreferences store for editable valuation rates.
 * Uses no database, no login, and zero network access.
 */
class RatePreferencesStore(context: Context) {
  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadRates(): RateConfig {
    val jsonStr = prefs.getString(KEY_RATES_JSON, null) ?: return RateConfig()
    return try {
      val root = JSONObject(jsonStr)
      val defaults = RateConfig()

      val plinthJson = root.optJSONObject("plinth")
      val plinthRates = defaults.plinthRatesPerSqFt.toMutableMap()
      if (plinthJson != null) {
        for (frame in FrameType.entries) {
          for (usage in UsageType.entries) {
            for (floor in FloorStatus.entries) {
              val key = plinthKeyString(frame, usage, floor)
              if (plinthJson.has(key)) {
                val value = plinthJson.optDouble(key, Double.NaN)
                if (!value.isNaN() && !value.isInfinite() && value >= 0.0) {
                  plinthRates[PlinthKey(frame, usage, floor)] = value
                }
              }
            }
          }
        }
      }

      val roofJson = root.optJSONObject("roof")
      val roofRates = defaults.slopedRoofRatesPerSqFt.toMutableMap()
      if (roofJson != null) {
        for (roof in SlopedRoofType.entries) {
          if (roofJson.has(roof.name)) {
            val value = roofJson.optDouble(roof.name, Double.NaN)
            if (!value.isNaN() && !value.isInfinite() && value >= 0.0) {
              roofRates[roof] = value
            }
          }
        }
      }

      val extraJson = root.optJSONObject("extra")
      val extraRates = defaults.extraItemRates.toMutableMap()
      if (extraJson != null) {
        for (item in ExtraItemType.entries) {
          if (extraJson.has(item.name)) {
            val value = extraJson.optDouble(item.name, Double.NaN)
            if (!value.isNaN() && !value.isInfinite() && value >= 0.0) {
              extraRates[item] = value
            }
          }
        }
      }

      val depJson = root.optJSONObject("dep")
      val depRates = defaults.depreciationRatesPercent.toMutableMap()
      if (depJson != null) {
        for (cat in DepreciationCategory.entries) {
          if (depJson.has(cat.name)) {
            val value = depJson.optDouble(cat.name, Double.NaN)
            if (!value.isNaN() && !value.isInfinite() && value in 0.0..100.0) {
              depRates[cat] = value
            }
          }
        }
      }

      RateConfig(
        plinthRatesPerSqFt = plinthRates,
        slopedRoofRatesPerSqFt = roofRates,
        extraItemRates = extraRates,
        electricityPercent = root.optDouble("electricityPercent", defaults.electricityPercent).coerceAtLeast(0.0),
        sanitaryResidentialPercent =
          root.optDouble("sanitaryResPercent", defaults.sanitaryResidentialPercent).coerceAtLeast(0.0),
        sanitaryNonResidentialPercent =
          root.optDouble("sanitaryNonResPercent", defaults.sanitaryNonResidentialPercent).coerceAtLeast(0.0),
        overheadTankFixedCost = root.optDouble("overheadTankCost", defaults.overheadTankFixedCost).coerceAtLeast(0.0),
        tubeWellFixedCost = root.optDouble("tubeWellCost", defaults.tubeWellFixedCost).coerceAtLeast(0.0),
        ordinaryWellFixedCost = root.optDouble("ordinaryWellCost", defaults.ordinaryWellFixedCost).coerceAtLeast(0.0),
        depreciationRatesPercent = depRates,
      )
    } catch (_: Exception) {
      RateConfig()
    }
  }

  fun saveRates(rates: RateConfig) {
    val root = JSONObject()

    val plinthJson = JSONObject()
    for ((key, value) in rates.plinthRatesPerSqFt) {
      plinthJson.put(plinthKeyString(key.frameType, key.usageType, key.floorStatus), value)
    }
    root.put("plinth", plinthJson)

    val roofJson = JSONObject()
    for ((roof, value) in rates.slopedRoofRatesPerSqFt) {
      roofJson.put(roof.name, value)
    }
    root.put("roof", roofJson)

    val extraJson = JSONObject()
    for ((item, value) in rates.extraItemRates) {
      extraJson.put(item.name, value)
    }
    root.put("extra", extraJson)

    val depJson = JSONObject()
    for ((cat, value) in rates.depreciationRatesPercent) {
      depJson.put(cat.name, value)
    }
    root.put("dep", depJson)

    root.put("electricityPercent", rates.electricityPercent)
    root.put("sanitaryResPercent", rates.sanitaryResidentialPercent)
    root.put("sanitaryNonResPercent", rates.sanitaryNonResidentialPercent)
    root.put("overheadTankCost", rates.overheadTankFixedCost)
    root.put("tubeWellCost", rates.tubeWellFixedCost)
    root.put("ordinaryWellCost", rates.ordinaryWellFixedCost)

    prefs.edit().putString(KEY_RATES_JSON, root.toString()).apply()
  }

  fun clearCustomRates() {
    prefs.edit().remove(KEY_RATES_JSON).apply()
  }

  fun loadThemeMode(): ThemeMode {
    val stored = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
    return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
  }

  fun saveThemeMode(mode: ThemeMode) {
    prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
  }

  private fun plinthKeyString(frame: FrameType, usage: UsageType, floor: FloorStatus): String =
    "${frame.name}|${usage.name}|${floor.name}"

  companion object {
    private const val PREFS_NAME = "valuation_rate_settings"
    private const val KEY_RATES_JSON = "rates_json_v1"
    private const val KEY_THEME_MODE = "theme_mode_v1"
  }
}

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}
