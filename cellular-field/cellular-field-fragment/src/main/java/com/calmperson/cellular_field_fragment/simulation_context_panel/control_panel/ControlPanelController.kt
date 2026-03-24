package com.calmperson.cellular_field_fragment.simulation_context_panel.control_panel

import com.calmperson.cellular_field_fragment.databinding.ControlPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller.SimulationContextPanelPanelsController

class ControlPanelController(
    private val binding: ControlPanelBinding,
    private val simulationContextPanelPanelsController: SimulationContextPanelPanelsController
) {

    init {
        binding.showActionPanelButton.setOnClickListener {
            if (simulationContextPanelPanelsController.isActionPanelOpen.value) {
                simulationContextPanelPanelsController.closeActionPanel()
            } else {
                simulationContextPanelPanelsController.openActionPanel()
            }
        }

        binding.showStatisticsPanelButton.setOnClickListener {
            if (simulationContextPanelPanelsController.isStatisticsPanelOpen.value) {
                simulationContextPanelPanelsController.closeStatisticsPanel()
            } else {
                simulationContextPanelPanelsController.openStatisticsPanel()
            }
        }

        binding.editSimulationPropertiesButton.setOnClickListener {
            if (simulationContextPanelPanelsController.isEditPanelOpen.value) {
                simulationContextPanelPanelsController.closeEditPanel()
            } else {
                simulationContextPanelPanelsController.openEditPanel()
            }
        }

        binding.simulationInformationButton.setOnClickListener {
            if (simulationContextPanelPanelsController.isInfoPanelOpen.value) {
                simulationContextPanelPanelsController.closeInfoPanel()
            } else {
                simulationContextPanelPanelsController.openInfoPanel()
            }
        }

        binding.simulationInformationButton.setOnClickListener {
            if (simulationContextPanelPanelsController.isInfoPanelOpen.value) {
                simulationContextPanelPanelsController.closeInfoPanel()
            } else {
                simulationContextPanelPanelsController.openInfoPanel()
            }
        }
    }
}