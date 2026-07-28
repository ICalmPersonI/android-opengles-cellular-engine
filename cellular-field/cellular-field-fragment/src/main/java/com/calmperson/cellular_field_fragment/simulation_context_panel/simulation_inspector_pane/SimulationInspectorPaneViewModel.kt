package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class SimulationInspectorPaneViewModel : ViewModel() {

    companion object {
        private val TAG = SimulationInspectorPaneViewModel::class.simpleName!!
    }

    private val _min: MutableStateFlow<Float> = MutableStateFlow(0f)
    private val _max: MutableStateFlow<Float> = MutableStateFlow(1f)
    private val _actualData: MutableStateFlow<List<SimulationInspectorPaneBarChartData>> = MutableStateFlow(emptyList())
    private val _data: MutableStateFlow<List<SimulationInspectorPaneBarChartData>> = MutableStateFlow(emptyList())

    val min: StateFlow<Float>
        get() = _min.asStateFlow()
    val max: StateFlow<Float>
        get() = _max.asStateFlow()
    val actualData: StateFlow<List<SimulationInspectorPaneBarChartData>>
        get() = _actualData.asStateFlow()

    init {
        _min.onEach { min ->
            val max = max.value
            _actualData.value = filterActualData(min, max)
        }.launchIn(viewModelScope)

        _max.onEach { max ->
            val min = _min.value
            _actualData.value = filterActualData(min, max)
        }.launchIn(viewModelScope)

        _data.onEach {
            val min = _min.value
            val max = _max.value
            _actualData.value = filterActualData(min, max)
        }.launchIn(viewModelScope)
    }

    fun setMin(value: Float) {
        _min.value = value
    }

    fun setMax(value: Float) {
        _max.value = value
    }

    fun updateData(data: List<SimulationInspectorPaneBarChartData>) {
        _data.value = data
    }

    private fun filterActualData(min: Float, max: Float): List<SimulationInspectorPaneBarChartData> {
        return _data.value.filter { it.percentage * 100 in min..max }.toList()
    }


}