package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.content.res.Resources
import android.graphics.Color
import android.util.TypedValue
import androidx.annotation.DimenRes
import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.StatisticsPanelBinding
import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StatisticPanel(private val binding: StatisticsPanelBinding) {

    fun update(statistics: SimulationStatisticsData) {
        binding.generationNumber = statistics.genNumber.toString()
        binding.lastGenerationTime = "${statistics.lastGenDuration}ms"
        binding.averageGenerationTime = "${statistics.averageGenDuration}ms"
        binding.generationsPerSecond = statistics.generationsPerSecond.toString()
    }

    fun updateChartData(data: List<Pair<Int, Color>>) = with(binding.barChart) {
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

    fun setup(
        cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
        cellularFieldController: CellularFieldController
    ) = with(binding.barChartContainer) {
        setOnRefreshListener {
            cellularFieldController.coroutineScope?.launch {
                cellularFieldFragmentViewModel.selectedSimulation.value?.id?.let { id ->
                    val count = IntArray(256)
                    cellularFieldController.requestByteBuffer(id)?.forEach {
                        count[it.toUByte().toInt()]++
                    }
                    val colors = cellularFieldController.getCellStateColorTable(id) ?: return@launch
                    val data = count.mapIndexed { index, value -> Pair(value, colors[index]) }
                    withContext(Dispatchers.Main) { updateChartData(data) }
                }
                isRefreshing = false
            }
        }
    }

    fun setupBarChart() = with(binding.barChart) {
        this.setDrawBarShadow(false)
        this.setDrawValueAboveBar(true)

        this.description.isEnabled = false

        this.isHighlightPerTapEnabled = true
        this.isHighlightPerDragEnabled = false
        this.isHighlightFullBarEnabled = false

        this.setScaleEnabled(true)
        this.setDragEnabled(true)
        this.setPinchZoom(true)

        this.setDrawGridBackground(false)

        this.legend.isEnabled = false

        /*
        val offsetTop = resources.getDimension(R.dimen.)
        val offsetLeft = resources.getDimension(R.dimen.)
        val offsetRight = resources.getDimension(R.dimen.)
        val offsetBottom = resources.getDimension(R.dimen.)
        this.setExtraOffsets(offsetLeft, offsetTop, offsetRight, offsetBottom)
         */
        this.setExtraOffsets(10f, 10f, 10f, 10f)
        /*
        val roundedBarChartRenderer = RoundedBarChartRenderer(
            this, this.animator, this.viewPortHandler,
            resources.getDimension(R.dimen.material_card_view_corner_radius).toInt()
        )
        this.renderer = roundedBarChartRenderer

         */


    }

    fun configBarChart() = with(binding.barChart) {
        val font = ResourcesCompat.getFont(context, R.font.jost_medium)
        val fontSize = context.resources.asSp(R.dimen.text_label)
        val fontColor = TypedValue()
        val gridLineWidth = 1f
        val gridLineColor = TypedValue()

        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorSecondary,
            gridLineColor,
            true,
        )
        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorOnSurface,
            fontColor,
            true,
        )

        val xAxis: XAxis = this.xAxis
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
        xAxis.typeface = font
        xAxis.textSize = fontSize
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        //xAxis.setLabelCount(5)
        //xAxis.valueFormatter
        xAxis.axisLineWidth = gridLineWidth
        xAxis.axisLineColor = gridLineColor.data
        xAxis.spaceMin = 1f
        xAxis.spaceMax = 1f
        xAxis.textColor = fontColor.data

        val leftAxis: YAxis = this.axisLeft
        leftAxis.typeface = font
        leftAxis.textSize = fontSize
        //leftAxis.valueFormatter = leftAxisFormatter
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)
        leftAxis.axisMinimum = 0f
        leftAxis.gridLineWidth = gridLineWidth
        leftAxis.axisLineWidth = gridLineWidth
        leftAxis.axisLineColor = gridLineColor.data
        leftAxis.gridColor = gridLineColor.data
        leftAxis.textColor = fontColor.data


        this.axisRight.isEnabled = false

        setNoDataText("Drag to update.")
        setNoDataTextTypeface(resources.getFont(R.font.jost_medium))
        setNoDataTextColor(fontColor.data)
    }


    private fun BarChart.setDataSet(values: List<BarEntry>, colors: List<Int>) {
        val set = BarDataSet(values, null)
        set.setDrawIcons(false)
        set.colors = colors

        set.setDrawValues(false)
        //set.valueFormatter = BarDataValueFormatter()

        val borderColor = TypedValue()
        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorSecondary,
            borderColor,
            true,
        )
        set.barBorderColor = borderColor.data
        set.barBorderWidth = 0.1f

        val dataSets = ArrayList<IBarDataSet>()
        dataSets.add(set)

        val data = BarData(dataSets)

        val font = ResourcesCompat.getFont(context, R.font.jost_regular)
        val fontSize = context.resources.asSp(R.dimen.text_label)
        data.setValueTypeface(font)
        data.setValueTextSize(fontSize)

        this.axisLeft.axisMaximum = data.yMax + (data.yMax * 0.15f)

        this.setData(data)
        this.data.notifyDataChanged()
        this.notifyDataSetChanged()
    }

    private fun Resources.asSp(@DimenRes id: Int): Float {
        val px = getDimension(id)
        val scaledDensity = displayMetrics.scaledDensity
        return px / scaledDensity
    }


}