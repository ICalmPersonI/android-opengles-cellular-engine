package com.calmperson.cellular_field_fragment.simulation_context_panel

import com.calmperson.cellular_field_fragment.databinding.SimulationNamePanelBinding

class SimulationNamePanel(private val binding: SimulationNamePanelBinding) {

    fun setSimulationName(name: String) {
        binding.simulationName = name
    }

}