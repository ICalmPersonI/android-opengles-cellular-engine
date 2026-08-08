package com.calmperson.settings.settings_store.api

import kotlinx.coroutines.flow.Flow

interface SettingsStoreRepository {
    fun isDebugInfoEnabled(): Flow<Boolean>
    fun isGridEnabled(): Flow<Boolean>
    fun isSimulationFramesEnabled(): Flow<Boolean>
    fun getSimulationProcessorFrequencyScaleFactor(): Flow<Float>

    suspend fun setDebugInfo(isEnabled: Boolean)
    suspend fun setGrid(isEnabled: Boolean)
    suspend fun setSimulationFrames(isEnabled: Boolean)
    suspend fun setSimulationProcessorFrequencyScaleFactor(scale: Float)
}