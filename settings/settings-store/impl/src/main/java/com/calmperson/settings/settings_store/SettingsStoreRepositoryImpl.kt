package com.calmperson.settings.settings_store

import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import com.tencent.mmkv.kmp.MMKV.Companion.defaultMMKV
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow


internal class SettingsStoreRepositoryImpl : SettingsStoreRepository {

    private var kv = defaultMMKV()

    private val isDebugInfoEnabled = MutableStateFlow(kv.decodeBool(IS_DEBUG_INFO_ENABLED, false))
    private val isGridEnabled = MutableStateFlow(kv.decodeBool(IS_GRID_ENABLED, false))
    private val spatialGridSize = MutableStateFlow(kv.decodeInt(SPATIAL_GRID_SIZE, 1024))


    override fun isDebugInfoEnabledAsFlow(): Flow<Boolean> = isDebugInfoEnabled.asStateFlow()

    override fun isGridEnabledAsFlow(): Flow<Boolean> = isGridEnabled.asStateFlow()

    override fun getSpatialGridSizeAsFlow(): Flow<Int> = spatialGridSize.asStateFlow()


    override fun isDebugInfoEnabled(): Boolean = isDebugInfoEnabled.value

    override fun isGridEnabled(): Boolean = isGridEnabled.value

    override fun getSpatialGridSize(): Int = spatialGridSize.value


    override fun setDebugInfo(isEnabled: Boolean) {
        kv.encodeBool(IS_DEBUG_INFO_ENABLED, isEnabled)
        isDebugInfoEnabled.value = isEnabled
    }

    override fun setGrid(isEnabled: Boolean) {
        kv.encodeBool(IS_GRID_ENABLED, isEnabled)
        isGridEnabled.value = isEnabled
    }

    override fun setSpatialGridSize(size: Int) {
        kv.encodeInt(SPATIAL_GRID_SIZE, size)
        spatialGridSize.value = size
    }

}