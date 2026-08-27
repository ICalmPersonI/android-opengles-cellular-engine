package com.calmperson.cellular_field_fragment.dialog.edit_create_simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item.FieldInitialContentSelectorItem
import com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item.HeightSelectorItem
import com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item.RuleSelectorItem
import com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.selector_item.WidthSelectorItem
import com.calmperson.resources.Text
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.spatial_grid.api.SpatialGridContent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi

@HiltViewModel
class EditCreateSimulationDialogFragmentViewModel @Inject constructor(
    private val simulationRepository: SimulationRepository,
    private val ruleRepository: RuleRepository,
    private val simulationFactory: SimulationFactory
) : ViewModel() {

    companion object {
        val AVAILABLE_SIMULATION_WIDTHS = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192, 16384).map { WidthSelectorItem(value = it, text = Text.String(it.toString())) }
        val AVAILABLE_SIMULATION_HEIGHTS = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192, 16384).map { HeightSelectorItem(value = it, text = Text.String(it.toString())) }
        val SPATIAL_GRID_FIELD_CONTENTS = SpatialGridContent.entries.map { entry -> FieldInitialContentSelectorItem(entry) }
    }

    private val _name: MutableStateFlow<String> = MutableStateFlow("")
    val name: StateFlow<String>
        get() = _name

    private val _widthSelectorItem: MutableStateFlow<WidthSelectorItem> = MutableStateFlow(AVAILABLE_SIMULATION_WIDTHS.first())
    val widthSelectorItem: StateFlow< WidthSelectorItem>
        get() = _widthSelectorItem

    private val _heightSelectorItem: MutableStateFlow<HeightSelectorItem> = MutableStateFlow(AVAILABLE_SIMULATION_HEIGHTS.first())
    val heightSelectorItem: StateFlow<HeightSelectorItem>
        get() = _heightSelectorItem

    private val _fieldInitialContentSelectorItem: MutableStateFlow<FieldInitialContentSelectorItem> = MutableStateFlow(SPATIAL_GRID_FIELD_CONTENTS.first())
    val fieldInitialContentSelectorItem: StateFlow<FieldInitialContentSelectorItem>
        get() = _fieldInitialContentSelectorItem

    @OptIn(ExperimentalUuidApi::class)
    private val _ruleSelectorCurrentItem: MutableStateFlow<RuleSelectorItem?> = MutableStateFlow(null)
    @OptIn(ExperimentalUuidApi::class)
    val ruleSelectorCurrentItem: StateFlow<RuleSelectorItem?>
        get() = _ruleSelectorCurrentItem

    @OptIn(ExperimentalUuidApi::class)
    val rules: StateFlow<List<RuleSelectorItem>> = ruleRepository.getAll()
        .map { list ->
            list.map { rule ->
                RuleSelectorItem(id = rule.id, text = Text.String(rule.name))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    @OptIn(ExperimentalUuidApi::class)
    suspend fun setAll(id: Long) {
        val simulation = withContext(Dispatchers.IO) {
            simulationRepository.get(id)
        } ?: throw IllegalStateException()
        val rule = withContext(Dispatchers.IO) {
            ruleRepository.get(simulation.ruleId)
        } ?: throw IllegalStateException()

        _name.value = simulation.name
        _widthSelectorItem.value = WidthSelectorItem(
            value = simulation.width,
            text = Text.String(simulation.width.toString())
        )
        _heightSelectorItem.value = HeightSelectorItem(
            value = simulation.height,
            text = Text.String(simulation.height.toString())
        )
        _fieldInitialContentSelectorItem.value = FieldInitialContentSelectorItem(
            entry = simulation.initialFieldContent
        )
        _ruleSelectorCurrentItem.value = RuleSelectorItem(
            id = rule.id,
                text = Text.String(rule.name)
        )
    }

    fun setName(name: String) {
        _name.value = name
    }

    fun setWidthSelectorItem(item: WidthSelectorItem) {
        _widthSelectorItem.value = item
    }

    fun setHeightSelectorItem(item: HeightSelectorItem) {
        _heightSelectorItem.value = item
    }

    fun setFieldInitialContentSelectorItem(item: FieldInitialContentSelectorItem) {
        _fieldInitialContentSelectorItem.value = item
    }

    @OptIn(ExperimentalUuidApi::class)
    fun setRuleSelectorItem(item: RuleSelectorItem) {
        _ruleSelectorCurrentItem.value = item
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun createSimulation(x: Int, y: Int) {
        val ruleId = _ruleSelectorCurrentItem.value?.id ?: throw IllegalStateException()
        val simulation = simulationFactory.create(
            name = _name.value,
            width = _widthSelectorItem.value.value, height = _heightSelectorItem.value.value,
            spatialGridContent = _fieldInitialContentSelectorItem.value.entry,
            ruleId = ruleId,
            initPositionX = x,
            initPositionY = y
        )
        withContext(Dispatchers.IO) {
            simulationRepository.put(simulation)
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun updateSimulation(id: Long) {
        val ruleId = _ruleSelectorCurrentItem.value?.id ?: throw IllegalStateException()
        withContext(Dispatchers.IO) {
            val simulation = simulationRepository.get(id) ?: throw IllegalStateException()
            simulationRepository.put(
                simulation.copy(
                    name = _name.value,
                    initialFieldContent = fieldInitialContentSelectorItem.value.entry,
                    ruleId = ruleId
                )
            )
        }
    }

}