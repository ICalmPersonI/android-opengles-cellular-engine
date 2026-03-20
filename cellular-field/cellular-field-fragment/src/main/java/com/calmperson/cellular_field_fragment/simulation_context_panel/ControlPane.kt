package com.calmperson.cellular_field_fragment.simulation_context_panel

import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelControlPaneBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ControlPane(private val binding: SimulationContextPanelControlPaneBinding) {

    fun setupPlayPauseButton(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
        cellularFieldController: CellularFieldController
    ) = with(binding.playPauseButton) {
        setOnClickListener {
            val simId = cellularFieldFragmentViewModel.selectedSimulation.value?.id
            val simulationRuntimeController = cellularFieldController.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnClickListener
            cellularFieldController.coroutineScope?.launch {
                val isActive = simulationRuntimeController.isActive(simId) ?: return@launch
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = true) }
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = false) }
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
            if (cellularFieldFragmentViewModel.isStatisticPaneOpen.value) {
                cellularFieldFragmentViewModel.closeDetailsStatisticsPane()
            } else {
                cellularFieldFragmentViewModel.openStatisticsPane()
            }
        }
    }

    fun setupSaveButton() { }

}