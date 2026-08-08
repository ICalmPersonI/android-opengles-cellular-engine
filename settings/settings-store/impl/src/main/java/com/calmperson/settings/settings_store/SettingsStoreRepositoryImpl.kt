package com.calmperson.settings.settings_store

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class SettingsStoreRepositoryImpl(
    private val context: Context
) : SettingsStoreRepository {

    override fun isDebugInfoEnabled(): Flow<Boolean> = getBoolean(IS_DEBUG_INFO_ENABLED)

    override fun isGridEnabled(): Flow<Boolean> = getBoolean(IS_GRID_ENABLED)

    override fun isSimulationFramesEnabled(): Flow<Boolean> = getBoolean(IS_SIMULATION_FRAMES_ENABLED)

    override fun getSimulationProcessorFrequencyScaleFactor(): Flow<Float> = getFloat(SIMULATION_PROCESSOR_FREQUENCY_SCALE_FACTOR)

    override suspend fun setDebugInfo(isEnabled: Boolean) {
        putBoolean(IS_DEBUG_INFO_ENABLED, isEnabled)
    }

    override suspend fun setGrid(isEnabled: Boolean) {
        putBoolean(IS_GRID_ENABLED, isEnabled)
    }

    override suspend fun setSimulationFrames(isEnabled: Boolean) {
        putBoolean(IS_SIMULATION_FRAMES_ENABLED, isEnabled)
    }

    override suspend fun setSimulationProcessorFrequencyScaleFactor(scale: Float) {
        putFloat(SIMULATION_PROCESSOR_FREQUENCY_SCALE_FACTOR, scale)
    }

    private fun getBoolean(key: Preferences.Key<Boolean>): Flow<Boolean> {
        return context.settingsDataStore.data.map { preferences ->
            preferences[key] ?: true
        }
    }

    private suspend fun putBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
        context.settingsDataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[key] = value
            }
        }
    }

    private fun getFloat(key: Preferences.Key<Float>): Flow<Float> {
        return context.settingsDataStore.data.map { preferences ->
            preferences[key] ?: 0f
        }
    }

    private suspend fun putFloat(key: Preferences.Key<Float>, value: Float) {
        context.settingsDataStore.updateData {
            it.toMutablePreferences().also { preferences ->
                preferences[key] = value
            }
        }
    }

}