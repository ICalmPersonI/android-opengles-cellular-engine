package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane

import android.content.Context
import android.content.res.Resources
import android.util.AttributeSet
import android.util.TypedValue
import androidx.annotation.DimenRes
import androidx.core.content.res.ResourcesCompat
import com.calmperson.resources.R
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet

class SimulationInspectorPaneBarChart @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BarChart(context, attrs)  {

    init {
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


        val font = ResourcesCompat.getFont(context, R.font.jost_medium)
        val fontSize = resources.asSp(R.dimen.text_label_small)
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

        setNoDataText(resources.getString(R.string.no_data))
        setNoDataTextTypeface(resources.getFont(R.font.jost_medium))
        setNoDataTextColor(fontColor.data)
    }

    fun setDataSet(values: List<BarEntry>, colors: List<Int>) {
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
        val fontSize = context.resources.asSp(R.dimen.text_label_small)
        data.setValueTypeface(font)
        data.setValueTextSize(fontSize)

        this.axisLeft.axisMaximum = data.yMax + (data.yMax * 0.15f)

        this.setData(data)
        this.data.notifyDataChanged()
        this.notifyDataSetChanged()
    }

    private fun Resources.asSp(@DimenRes id: Int): Float {
        val px = getDimension(id)
        return px / resources.displayMetrics.scaledDensity
    }
}