package com.calmperson.cellular_field_fragment.simulation_context_panel.detail_statistics_pane

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDetailStatisticsPaneBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.detail_statistics_pane.BarChartInitializer.setDataSet
import com.calmperson.cellular_field_fragment.simulation_context_panel.detail_statistics_pane.BarChartInitializer.setup
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class DetailSimulationStatisticsPane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelDetailStatisticsPaneBinding.inflate(LayoutInflater.from(context), this)

    init {
        binding.barChart.setup()
    }

    fun setOnRefreshChartButton(listener: OnClickListener) {
        binding.refreshButton.setOnClickListener(listener)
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

}