package com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelStatisticsPageBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.BarChartInitializer.setDataSet
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.BarChartInitializer.setup
import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class SimulationStatisticsPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding: SimulationContextPanelStatisticsPageBinding = SimulationContextPanelStatisticsPageBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        binding.barChart.setup()
    }

    fun setCharOnRefreshListener(listener: () -> Unit)  {
        binding.barChartContainer.setOnRefreshListener(listener)
    }

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumber = statistics.genNumber.toString()
        binding.lastGenerationTime = "${statistics.lastGenDuration}ms"
        binding.averageGenerationTime = "${statistics.averageGenDuration}ms"
        binding.generationsPerSecond = statistics.generationsPerSecond.toString()
    }

    fun updateChartData(data: List<Pair<Int, Color>>) {
        val labels = mutableListOf<String>()
        val colors = mutableListOf<Int>()
        val entries = mutableListOf<BarEntry>()
        data.filter { it.first != 0 }.forEachIndexed { index, value ->
            labels.add(index.toString())
            colors.add(value.second.toArgb())
            entries.add(BarEntry(entries.size.toFloat(), value.first.toFloat()))
        }

        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)

        binding.barChart.setDataSet(entries, colors)
        binding.barChart.animateY(1000)
        binding.barChart.invalidate()
    }

    fun setChartContainerRefreshing(refreshing: Boolean) = binding?.let {
        it.barChartContainer.isRefreshing = refreshing
    }

}