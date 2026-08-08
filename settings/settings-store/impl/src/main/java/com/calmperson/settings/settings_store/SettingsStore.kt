package com.calmperson.settings.settings_store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

internal val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

internal val IS_DEBUG_INFO_ENABLED = booleanPreferencesKey("is_debug_info_enabled")
internal val IS_GRID_ENABLED = booleanPreferencesKey("is_grid_enabled")
internal val IS_SIMULATION_FRAMES_ENABLED = booleanPreferencesKey("is_simulation_frames_enabled")
internal val SIMULATION_PROCESSOR_FREQUENCY_SCALE_FACTOR = floatPreferencesKey("simulation_processor_frequency_scale_factor")