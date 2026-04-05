package com.calmperson.cellular_field_fragment.simulation_context_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimpleStatisticsPaneBinding
import com.calmperson.simulation.api.statistics.SimulationStatisticsData

class SimpleStatisticsPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelSimpleStatisticsPaneBinding.inflate(LayoutInflater.from(context), this)

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumberContainer.setSimpleStatisticsPaneItem_content(statistics.genNumber.toString())
        binding.lastGenerationDurationContainer.setSimpleStatisticsPaneItem_content("${statistics.lastGenDuration}ms")
        binding.avgGenDurationContainer.setSimpleStatisticsPaneItem_content("${statistics.averageGenDuration}ms")
        binding.generationsPerSecondContainer.setSimpleStatisticsPaneItem_content(statistics.generationsPerSecond.toString())
    }
}