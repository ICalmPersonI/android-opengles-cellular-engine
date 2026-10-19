package com.calmperson.cellular_field_fragment.interaction_mode_panel.simple_statistics_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.calmperson.cellular_field_fragment.databinding.InteractionModePanelSimpleStatisticsPaneBinding
import com.calmperson.resources.R
import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatisticsData

class SimpleStatisticsPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val binding = InteractionModePanelSimpleStatisticsPaneBinding.inflate(LayoutInflater.from(context), this)

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumber.setLabel(context.resources.getString(R.string.generation_number))
        binding.generationNumber.setValue(context.resources.getString(R.string.generation_number_value, statistics.genNumber))

        binding.lastGenerationDuration.setLabel(context.resources.getString(R.string.last_generation_duration))
        binding.lastGenerationDuration.setValue(context.resources.getString(R.string.last_generation_duration_value, statistics.lastGenDuration))

        binding.avgGenDuration.setLabel(context.resources.getString(R.string.average_generation_duration))
        binding.avgGenDuration.setValue(context.resources.getString(R.string.average_generation_duration_value, statistics.averageGenDuration.toInt()))

        binding.generationsPerSecond.setLabel(context.resources.getString(R.string.generations_per_second))
        binding.generationsPerSecond.setValue(context.resources.getString(R.string.generations_per_second_value, statistics.generationsPerSecond))
    }
}