package com.calmperson.settings.settings_store.api

import kotlinx.coroutines.flow.Flow

interface SettingsStoreRepository {
    fun isDebugInfoEnabledAsFlow(): Flow<Boolean>
    fun isGridEnabledAsFlow(): Flow<Boolean>
    fun getSpatialGridSizeAsFlow(): Flow<Int>

    fun isDebugInfoEnabled(): Boolean
    fun isGridEnabled(): Boolean
    fun getSpatialGridSize(): Int

    fun setSpatialGridSize(size: Int)
    fun setDebugInfo(isEnabled: Boolean)
    fun setGrid(isEnabled: Boolean)
}