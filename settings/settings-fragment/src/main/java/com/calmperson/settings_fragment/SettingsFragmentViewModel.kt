package com.calmperson.settings_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.resources.Text
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsFragmentViewModel @Inject constructor(
    private val settingStoreRepository: SettingsStoreRepository
) : ViewModel() {

    companion object {
        val AVAILABLE_SPATIAL_GRID_SIZES = intArrayOf(
            16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192, 16384
        ).map { SpatialGridSizeSelectorItem(value = it, text = Text.String(it.toString())) }
    }

    val isDebugInfoEnabled: StateFlow<Boolean> = settingStoreRepository.isDebugInfoEnabledAsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val isGridEnabled: StateFlow<Boolean> = settingStoreRepository.isGridEnabledAsFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val spatialGridSize: StateFlow<SpatialGridSizeSelectorItem> = settingStoreRepository.getSpatialGridSizeAsFlow()
        .filterNotNull()
        .map { SpatialGridSizeSelectorItem(value = it, text = Text.String(it.toString())) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AVAILABLE_SPATIAL_GRID_SIZES.first()
        )

    fun setDebugInfo(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setDebugInfo(isEnabled)
    }

    fun setGrid(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setGrid(isEnabled)
    }

    fun setSpatialGridSizeSelectorItem(item: SpatialGridSizeSelectorItem) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setSpatialGridSize(item.value)
    }

}