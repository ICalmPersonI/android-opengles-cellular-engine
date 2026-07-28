package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelSimulationInspectorPaneBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.chart_data_list.BarChartDataListDialogBody
import com.calmperson.resources.R
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

class SimulationInspectorPane @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private const val DATA_CHANGE_ANIMATION_DURATION = 250
        private const val SLIDER_VALUE_FORMATTER = "%.2f%%"
        private const val Y_AXIS_VALUE_FORMATTER = "%.2f%%"

        private const val BASE = 200f

        private fun linearToLog(x: Float): Float {
            if (x <= 0f) return 0f
            if (x >= 1f) return 100f
            return (100f / (BASE - 1f)) * (BASE.pow(x) - 1f)
        }

        private fun logToLinear(y: Float): Float {
            if (y <= 0f) return 0f
            if (y >= 100f) return 1f
            return ln(y * (BASE - 1f) / 100f + 1f) / ln(BASE)
        }
    }

    private val binding = SimulationContextPanelSimulationInspectorPaneBinding.inflate(LayoutInflater.from(context), this)
    private val locale: Locale? = context.resources.configuration.locales.get(0)
    private var _viewModel: SimulationInspectorPaneViewModel? = null
    private val viewModel: SimulationInspectorPaneViewModel
        get() = _viewModel ?: throw IllegalStateException()

    init {
        binding.displayThresholdPercentageSlider.valueFrom = 0f
        binding.displayThresholdPercentageSlider.valueTo = 1f
        binding.displayThresholdPercentageSlider.setLabelFormatter { value: Float ->
            String.format(locale, SLIDER_VALUE_FORMATTER, linearToLog(value))
        }
        binding.displayThresholdPercentageSlider.addOnChangeListener { _, _, _ ->
            val (min, max) = binding.displayThresholdPercentageSlider.values
            _viewModel?.setMin(linearToLog(min))
            _viewModel?.setMax(linearToLog(max))
        }

        binding.showChartDataAsListButton.setOnClickListener {
            openChartDataListDialog()
        }

        @SuppressLint("ClickableViewAccessibility")
        binding.barChart.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                    view.parent.requestDisallowInterceptTouchEvent(true)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.parent.requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        _viewModel = ViewModelProvider(viewModelStoreOwner)[SimulationInspectorPaneViewModel::class.java]

        binding.displayThresholdPercentageSlider.setValues(
            logToLinear(viewModel.min.value),
            logToLinear(viewModel.max.value)
        )

        viewModel.actualData
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(::updateChartData)
            .onEach { data -> binding.showChartDataAsListButton.isEnabled = data.isNotEmpty() }
            .launchIn(lifecycleOwner.lifecycleScope)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        _viewModel = null
    }

    fun setOnRefreshChartButton(listener: OnClickListener) {
        binding.refreshButton.setOnClickListener(listener)
    }

    fun isDataUpdating(value: Boolean) {
        if (value) {
            binding.barChart.visibility = INVISIBLE
            binding.chartContainerProgressIndicator.show()
        } else {
            binding.barChart.visibility = VISIBLE
            binding.chartContainerProgressIndicator.hide()
        }
    }

    private val xAxis = mutableListOf<String>()
    private val colors = mutableListOf<Int>()
    private val entries = mutableListOf<BarEntry>()

    private fun updateChartData(data: List<SimulationInspectorPaneBarChartData>) {
        xAxis.clear()
        colors.clear()
        entries.clear()

        if (data.isEmpty()) {
            binding.barChart.clear()
            return
        }

        data.sortedBy(SimulationInspectorPaneBarChartData::state).forEach { data ->
            xAxis.add(data.state.toString())
            colors.add(data.color)
            entries.add(BarEntry(entries.size.toFloat(), data.percentage))
        }

        binding.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(xAxis)
        binding.barChart.axisLeft.valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                return String.format(locale, Y_AXIS_VALUE_FORMATTER, value * 100)
            }
        }

        binding.barChart.setDataSet(entries, colors)
        binding.barChart.animateY(DATA_CHANGE_ANIMATION_DURATION)
        binding.barChart.invalidate()
    }

    private fun openChartDataListDialog() {
        val dataTextView = BarChartDataListDialogBody(context)
        dataTextView.setData(viewModel.actualData.value)

        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.chart_data)
            .setView(dataTextView)
            .setNegativeButton(R.string.close) { _, _ -> }
            .show()
    }

}