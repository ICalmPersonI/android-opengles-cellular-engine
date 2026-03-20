package com.calmperson.cellular_field_fragment.simulation_context_panel

import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimulationNamePaneBinding

class SimulationNamePane(private val binding: SimulationContextPanelSimulationNamePaneBinding) {

    fun setSimulationId(id: Long) {
        binding.simulationId = id.toString()
    }
    fun setSimulationName(name: String) {
        binding.simulationName = name
    }

}