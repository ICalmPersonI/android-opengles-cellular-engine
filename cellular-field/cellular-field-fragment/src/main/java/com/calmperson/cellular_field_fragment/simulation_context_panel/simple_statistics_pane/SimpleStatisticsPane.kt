package com.calmperson.cellular_field_fragment.simulation_context_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimpleStatisticsPaneBinding
import com.calmperson.simulation.api.statistics.SimulationStatisticsData

class SimpleStatisticsPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelSimpleStatisticsPaneBinding.inflate(LayoutInflater.from(context), this, true)

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumber = statistics.genNumber.toString()
        binding.lastGenerationTime = "${statistics.lastGenDuration}ms"
        binding.averageGenerationTime = "${statistics.averageGenDuration}ms"
        binding.generationsPerSecond = statistics.generationsPerSecond.toString()
    }
}