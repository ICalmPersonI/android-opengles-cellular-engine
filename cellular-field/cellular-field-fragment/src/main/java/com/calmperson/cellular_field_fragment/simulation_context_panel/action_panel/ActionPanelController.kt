package com.calmperson.cellular_field_fragment.simulation_context_panel.action_panel

import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.ActionPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller.SimulationContextPanelPanelsController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ActionPanelController(
    private val binding: ActionPanelBinding,
    private val fragmentViewModel: CellularFieldFragmentViewModel,
    private val simulationContextPanelPanelsController: SimulationContextPanelPanelsController,
    private val cellularFieldController: CellularFieldController
) {

    init {
        binding.playPauseButton. setOnClickListener {
            val simId = fragmentViewModel.selectedSimulation.value?.id
            val simulationRuntimeController = cellularFieldController.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnClickListener
            cellularFieldController.coroutineScope?.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = true) }
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = false) }
                }
            }
        }

        binding.enableDrawModeButton.setOnClickListener {
            if (fragmentViewModel.isDrawModeEnabled.value) {
                fragmentViewModel.disableDrawMode()
            } else {
                fragmentViewModel.enableDrawMode()
            }
        }

        binding.drawModePanel.cellStateId.root.setOnClickListener {
            if (simulationContextPanelPanelsController.isCellStatePickerPanelOpen.value) {
                simulationContextPanelPanelsController.closeCellStatePickerPanel()
            } else {
                simulationContextPanelPanelsController.openCellStatePickerPanel()
            }
        }

        with(binding.drawModePanel) {
            cellBrushSize = fragmentViewModel.cellBrushSize
            cellBrushSizeSlider.valueFrom = 1f
            cellBrushSizeSlider.valueTo = 10f
            cellBrushSizeSlider.stepSize = 1f
        }

    }

    fun setSelectedStateId(id: Int, color: Int) {
        binding.drawModePanel.cellStateId.cellStateIdTextView.text = id.toString()
        binding.drawModePanel.cellStateId.root.setCardBackgroundColor(color)
    }

    fun updatePlayPauseIcon(play: Boolean) = with(binding.playPauseButton) {
        icon = if (play) {
            ResourcesCompat.getDrawable(resources, R.drawable.play, null)
        } else {
            ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
        }
    }
}