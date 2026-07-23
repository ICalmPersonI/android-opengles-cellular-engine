package com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation

import android.animation.ArgbEvaluator
import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi

@HiltViewModel
class EditCreateSimulationDialogFragmentViewModel @Inject constructor(
    private val simulationRepository: SimulationRepository,
    private val ruleManager: RuleRepository,
    private val simulationFactory: SimulationFactory
) : ViewModel() {

    companion object {
        const val LINEAR_GRADIENT_VALUE_FROM = 0f
        const val LINEAR_GRADIENT_VALUE_TO = 1f
        const val LINEAR_GRADIENT_VALUE_STEP_SIZE = 0.01f

        val AVAILABLE_SIMULATION_WIDTHS = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192, 16384).map { it.toString() }
        val AVAILABLE_SIMULATION_HEIGHTS = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192, 16384).map { it.toString() }
    }

    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name

    private val _width: MutableStateFlow<Int> = MutableStateFlow(16)
    val width: StateFlow<Int>
        get() = _width

    private val _height: MutableStateFlow<Int> = MutableStateFlow(16)
    val height: StateFlow<Int>
        get() = _height

    private val _fieldSpatialGridContent: MutableStateFlow<SpatialGridContent> = MutableStateFlow(SpatialGridContent.RANDOM)
    val fieldSpatialGridContent: StateFlow<SpatialGridContent>
        get() = _fieldSpatialGridContent

    private val _rule: MutableStateFlow<String> = MutableStateFlow("Game of Life")
    val rule: StateFlow<String>
        get() = _rule

    val ruleList: Flow<List<String>> = ruleManager.getAll().map { list -> list.map { it.name } }


    private val _linearGradientRangeSliderFirstValue: MutableStateFlow<Float> = MutableStateFlow(LINEAR_GRADIENT_VALUE_FROM)
    val linearGradientRangeSliderFirstValue: StateFlow<Float>
        get() = _linearGradientRangeSliderFirstValue

    private val _linearGradientRangeSliderSecondValue: MutableStateFlow<Float> = MutableStateFlow(LINEAR_GRADIENT_VALUE_TO)
    val linearGradientRangeSliderSecondValue: StateFlow<Float>
        get() = _linearGradientRangeSliderSecondValue

    private val argbEval = ArgbEvaluator()
    private val _cellStateTable: MutableStateFlow<List<Pair<Int, Int>>> = run {
        val (startColor, endColor) = lerp(_linearGradientRangeSliderFirstValue.value, _linearGradientRangeSliderSecondValue.value)
        MutableStateFlow(
            List(STATES_NUMBER) { i ->
                val fraction = i.toFloat() / (STATES_NUMBER)
                val color = argbEval.evaluate(fraction, startColor, endColor) as Int
                Pair(i, color)
            }
        )
    }
    val cellStateTable: StateFlow<List<Pair<Int, Int>>>
        get() = _cellStateTable


    fun setName(name: String) {
        _name.value = name
    }

    fun setWidth(width: Int) {
        _width.value = width
    }

    fun setHeight(height: Int) {
        _height.value = height
    }

    fun setInitialContent(spatialGridContent: SpatialGridContent) {
        _fieldSpatialGridContent.value = spatialGridContent
    }

    fun setRule(rule: String) {
        _rule.value = rule
    }

    fun setLinearGradientRangeSliderFirstValue(value: Float) {
        _linearGradientRangeSliderFirstValue.value = value
    }

    fun setLinearGradientRangeSliderSecondValue(value: Float) {
        _linearGradientRangeSliderSecondValue.value = value
    }

    fun updateCellStateTableAt(id: Int, color: Int) {
        if (id !in 0..STATES_NUMBER) return

        val table = _cellStateTable.value.toMutableList()
        table[id] = table[id].copy(second = color)
        _cellStateTable.value = table
    }

    fun updateCellStateTable(startColor: Int, endColor: Int) {
        val table = _cellStateTable.value.toMutableList()
        for (i in 0 until STATES_NUMBER) {
            val fraction = i.toFloat() / (STATES_NUMBER)
            val color = argbEval.evaluate(fraction, startColor, endColor) as Int
            table[i] = table[i].copy(second = color)
        }
        _cellStateTable.value = table
    }

    fun lerp(startFraction: Float, endFraction: Float): Pair<Int, Int> {
        val startColor = Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))
        return Pair(startColor, endColor)
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun createSimulation(x: Int, y: Int) {
        val simulation = simulationFactory.create(
            name = _name.value,
            width = _width.value, height = _height.value,
            spatialGridContent = _fieldSpatialGridContent.value,
            ruleId = ruleManager.findByName(_rule.value)!!.id,
            initPosition = Pair(x, y)
        )
        simulationRepository.put(simulation)
    }

}