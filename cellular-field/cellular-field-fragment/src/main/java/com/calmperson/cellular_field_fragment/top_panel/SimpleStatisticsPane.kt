package com.calmperson.cellular_field_fragment.top_panel

import com.calmperson.cellular_field_fragment.databinding.TopPanelSimpleStatisticsPaneBinding
import com.calmperson.simulation.api.statistics.SimulationStatisticsData

class SimpleStatisticsPane(private val binding: TopPanelSimpleStatisticsPaneBinding) {

    fun update(statistics: SimulationStatisticsData) {
        binding.generationNumber = statistics.genNumber.toString()
        binding.lastGenerationTime = "${statistics.lastGenDuration}ms"
        binding.averageGenerationTime = "${statistics.averageGenDuration}ms"
        binding.generationsPerSecond = statistics.generationsPerSecond.toString()
    }
}