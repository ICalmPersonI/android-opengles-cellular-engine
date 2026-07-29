package com.calmperson.cellular_field_fragment.simulation_context_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.resources.R
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimpleStatisticsPaneBinding
import com.calmperson.simulation.api.statistics.SimulationStatisticsData

class SimpleStatisticsPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelSimpleStatisticsPaneBinding.inflate(LayoutInflater.from(context), this)

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumber.text = context.resources.getString(R.string.generation_number, statistics.genNumber)
        binding.lastGenerationDuration.text = context.resources.getString(R.string.last_generation_duration, statistics.lastGenDuration)
        binding.avgGenDuration.text = context.resources.getString(R.string.average_generation_duration, statistics.averageGenDuration.toInt())
        binding.generationsPerSecond.text = context.resources.getString(R.string.generations_per_second, statistics.generationsPerSecond)
    }
}