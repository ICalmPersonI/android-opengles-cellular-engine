package com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_panel

import android.graphics.Color
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.StatisticsPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_panel.BarChartInitializer.setDataSet
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_panel.BarChartInitializer.setup
import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatisticsPanelController(
    private val binding: StatisticsPanelBinding,
    viewModel: CellularFieldFragmentViewModel,
    controller: CellularFieldController
) {

    init {
        binding.barChartContainer.setOnRefreshListener {
            controller.coroutineScope?.launch {
                viewModel.selectedSimulation.value?.id?.let { id ->
                    val count = IntArray(256)
                    controller.requestByteBuffer(id)?.forEach {
                        count[it.toUByte().toInt()]++
                    }
                    val colors = controller.getCellStateColorTable(id) ?: return@launch
                    val data = count.mapIndexed { index, value -> Pair(value, colors[index]) }
                    withContext(Dispatchers.Main) { updateChartData(data) }
                }
                binding.barChartContainer.isRefreshing = false
            }
        }

        binding.barChart.setup()
    }

    fun updateSimpleStatistics(statistics: SimulationStatisticsData) {
        binding.generationNumber = statistics.genNumber.toString()
        binding.lastGenerationTime = "${statistics.lastGenDuration}ms"
        binding.averageGenerationTime = "${statistics.averageGenDuration}ms"
        binding.generationsPerSecond = statistics.generationsPerSecond.toString()
    }

    fun updateChartData(data: List<Pair<Int, Color>>) = with(binding.barChart)  {
        val labels = mutableListOf<String>()
        val colors = mutableListOf<Int>()
        val entries = mutableListOf<BarEntry>()
        data.filter { it.first != 0 }.forEachIndexed { index, value ->
            labels.add(index.toString())
            colors.add(value.second.toArgb())
            entries.add(BarEntry(entries.size.toFloat(), value.first.toFloat()))
        }

        xAxis.valueFormatter = IndexAxisValueFormatter(labels)

        setDataSet(entries, colors)
        animateY(1000)
        invalidate()
    }

}