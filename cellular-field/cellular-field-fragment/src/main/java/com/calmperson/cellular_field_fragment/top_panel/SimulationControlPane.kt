package com.calmperson.cellular_field_fragment.top_panel

import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.TopPanelSimulationControlPaneBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SimulationControlPane(private val binding: TopPanelSimulationControlPaneBinding) {

    fun setSimulationName(name: String) {
        binding.simulationName = name
    }

    fun setupSimulationProcessorFrequencySlider(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
        cellularFieldController: CellularFieldController,
        cellularFieldFragmentLifecycle: Lifecycle
    ) {
        binding.simulationFrequencyScale = cellularFieldFragmentViewModel.simulationFrequencyScale

        with(binding.simulationProcessorFrequencySlider) {
            valueFrom = 1f
            valueTo = 10f
            stepSize = 1f
        }

        cellularFieldFragmentLifecycle.coroutineScope.launch {
            cellularFieldFragmentLifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                cellularFieldFragmentViewModel.simulationFrequencyScale.onEach { scaleFactor ->
                    cellularFieldController.scaleOffRenderProcessorFrequency(scaleFactor.toFloat())
                }.launchIn(this)
            }
        }
    }

    fun setupPlayPauseButton(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
        cellularFieldController: CellularFieldController,
        cellularFieldFragmentLifecycle: Lifecycle
    ) = with(binding.playPauseButton) {
        setOnClickListener {
            val simId = cellularFieldFragmentViewModel.selectedSimulation.value?.id
            val simulationRuntimeController = cellularFieldController.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnClickListener
            cellularFieldFragmentLifecycle.coroutineScope.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    updatePlayPauseIcon(play = true)
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    updatePlayPauseIcon(play = false)
                }
            }
        }
    }

    fun updatePlayPauseIcon(play: Boolean) = with(binding.playPauseButton) {
        icon = if (play) {
            ResourcesCompat.getDrawable(resources, R.drawable.play, null)
        } else {
            ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
        }
    }

    fun setupEnableDrawModeButton(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
    ) = with(binding.enableDrawModeButton) {
        setOnClickListener {
            if (cellularFieldFragmentViewModel.isDrawModeEnabled.value) {
                cellularFieldFragmentViewModel.disableDrawMode()
            } else {
                cellularFieldFragmentViewModel.enableDrawMode()
            }
        }
    }

    fun setupShowDetailStatisticsPaneButton(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
    ) = with(binding.showDetailStatisticsPaneButton) {
        setOnClickListener {
            if (cellularFieldFragmentViewModel.isDetailStatisticPaneOpen.value) {
                cellularFieldFragmentViewModel.closeDetailsStatisticsPane()
            } else {
                cellularFieldFragmentViewModel.openDetailsStatisticsPane()
            }
        }
    }

    fun setupSaveButton() { }

}