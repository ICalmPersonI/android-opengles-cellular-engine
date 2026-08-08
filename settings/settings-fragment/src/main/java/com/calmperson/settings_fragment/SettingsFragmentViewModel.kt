package com.calmperson.settings_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsFragmentViewModel @Inject constructor(
    private val settingStoreRepository: SettingsStoreRepository
) : ViewModel() {

    val isDebugInfoEnabled: StateFlow<Boolean> = settingStoreRepository.isDebugInfoEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val isGridEnabled: StateFlow<Boolean> = settingStoreRepository.isGridEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val isSimulationFramesEnabled: StateFlow<Boolean> = settingStoreRepository.isSimulationFramesEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val simulationProcessorFrequencyScaleFactor: StateFlow<Float> = settingStoreRepository.getSimulationProcessorFrequencyScaleFactor().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = 0f
    )

    fun setDebugInfo(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setDebugInfo(isEnabled)
    }

    fun setGrid(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setGrid(isEnabled)
    }

    fun setSimulationFrames(isEnabled: Boolean) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setSimulationFrames(isEnabled)
    }

    fun setSimulationProcessorFrequencyScaleFactor(scale: Float) = viewModelScope.launch(Dispatchers.IO) {
        settingStoreRepository.setSimulationProcessorFrequencyScaleFactor(scale)
    }


}