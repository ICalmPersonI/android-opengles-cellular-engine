package com.calmperson.settings_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import com.calmperson.settings_fragment.selector_item.DebugInfoVisibilitySelectorItem
import com.calmperson.settings_fragment.selector_item.GridVisibilitySelectorItem
import com.calmperson.settings_fragment.selector_item.SpatialGridSizeSelectorItem
import com.calmperson.spatial_grid.api.SpatialGridManager.Companion.AVAILABLE_SPATIAL_GRID_SIZES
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

    private val _isGridVisibilitySelectorExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isGridVisibilitySelectorExpanded: StateFlow<Boolean>
        get() = _isGridVisibilitySelectorExpanded.asStateFlow()

    private val _isDebugInfoVisibilitySelectorExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDebugInfoVisibilitySelectorExpanded: StateFlow<Boolean>
        get() = _isDebugInfoVisibilitySelectorExpanded.asStateFlow()

    private val _isSpatialGridSizeSelectorExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isSpatialGridSizeSelectorExpanded: StateFlow<Boolean>
        get() = _isSpatialGridSizeSelectorExpanded.asStateFlow()

    val gridVisibilitySelectorItems: StateFlow<List<GridVisibilitySelectorItem>> = settingStoreRepository.isGridEnabledAsFlow().map { value ->
        listOf(
            GridVisibilitySelectorItem.Enabled(isChecked = value),
            GridVisibilitySelectorItem.Disabled(isChecked = !value)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val debugInfoVisibilitySelectorItems: StateFlow<List<DebugInfoVisibilitySelectorItem>> = settingStoreRepository.isDebugInfoEnabledAsFlow().map { value ->
        listOf(
            DebugInfoVisibilitySelectorItem.Enabled(isChecked = value),
            DebugInfoVisibilitySelectorItem.Disabled(isChecked = !value)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = emptyList()
    )

    val spatialGridSizeSelectorItems: StateFlow<List<SpatialGridSizeSelectorItem>> = settingStoreRepository.getSpatialGridSizeAsFlow()
        .filterNotNull()
        .map { value ->
            AVAILABLE_SPATIAL_GRID_SIZES.map { size ->
                SpatialGridSizeSelectorItem(
                    isChecked = value == size,
                    size = size
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    val isGridEnabled: StateFlow<Boolean> = settingStoreRepository.isGridEnabledAsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isDebugInfoEnabled: StateFlow<Boolean> = settingStoreRepository.isDebugInfoEnabledAsFlow()
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val spatialGridSize: StateFlow<Int?> = settingStoreRepository.getSpatialGridSizeAsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    fun setGrid(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setGrid(isEnabled)
    }

    fun setDebugInfo(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setDebugInfo(isEnabled)
    }

    fun setSpatialGridSize(size: Int) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setSpatialGridSize(size)
    }

    fun isGridVisibilitySelectorExpanded(isExpanded: Boolean) {
        _isGridVisibilitySelectorExpanded.value = isExpanded
    }

    fun isDebugInfoVisibilitySelectorExpanded(isExpanded: Boolean)  {
        _isDebugInfoVisibilitySelectorExpanded.value = isExpanded
    }

    fun isSpatialGridSizeSelectorExpanded(isExpanded: Boolean)  {
        _isSpatialGridSizeSelectorExpanded.value = isExpanded
    }

}