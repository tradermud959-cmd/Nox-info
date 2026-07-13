package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nox_settings")

class SettingsRepository(private val context: Context) {
    companion object {
        val BATTERY_THRESHOLD = intPreferencesKey("battery_threshold")
        val CPU_THRESHOLD = intPreferencesKey("cpu_threshold")
        val STORAGE_THRESHOLD = intPreferencesKey("storage_threshold")
        val PANEL_DURATION = intPreferencesKey("panel_duration")
    }

    val batteryThresholdFlow: Flow<Int> = context.dataStore.data.map { it[BATTERY_THRESHOLD] ?: 15 }
    val cpuThresholdFlow: Flow<Int> = context.dataStore.data.map { it[CPU_THRESHOLD] ?: 45 }
    val storageThresholdFlow: Flow<Int> = context.dataStore.data.map { it[STORAGE_THRESHOLD] ?: 90 } // 90%
    val panelDurationFlow: Flow<Int> = context.dataStore.data.map { it[PANEL_DURATION] ?: 5 } // seconds

    suspend fun updateBatteryThreshold(value: Int) {
        context.dataStore.edit { it[BATTERY_THRESHOLD] = value }
    }

    suspend fun updateCpuThreshold(value: Int) {
        context.dataStore.edit { it[CPU_THRESHOLD] = value }
    }

    suspend fun updateStorageThreshold(value: Int) {
        context.dataStore.edit { it[STORAGE_THRESHOLD] = value }
    }

    suspend fun updatePanelDuration(value: Int) {
        context.dataStore.edit { it[PANEL_DURATION] = value }
    }
}
