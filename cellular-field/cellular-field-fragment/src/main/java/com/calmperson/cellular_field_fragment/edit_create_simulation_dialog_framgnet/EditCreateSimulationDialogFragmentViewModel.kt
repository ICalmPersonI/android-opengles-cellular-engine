package com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_field_fragment.event.CreateSimulationEvent
import com.calmperson.cellular_field_fragment.event.OpenEditCreateSimulationDialogEvent
import com.calmperson.rule.RuleBuilder
import com.calmperson.spatial_grid.api.InitialContent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

class EditCreateSimulationDialogFragmentViewModel : ViewModel() {

    private val _openEditCreateSimulationDialogEventSharedFlow: MutableSharedFlow<OpenEditCreateSimulationDialogEvent> = MutableSharedFlow(replay = 0)
    val openEditCreateSimulationDialogEventSharedFlow: SharedFlow<OpenEditCreateSimulationDialogEvent>
        get() = _openEditCreateSimulationDialogEventSharedFlow

    private val _createSimulationEventMutableSharedFlow: MutableSharedFlow<CreateSimulationEvent> = MutableSharedFlow(replay = 0)
    val createSimulationEventMutableSharedFlow: SharedFlow<CreateSimulationEvent>
        get() = _createSimulationEventMutableSharedFlow


    private var lastOpenDialogEvent: OpenEditCreateSimulationDialogEvent? = null

    fun submitCreateSimulationEvent(
        name: String,
        width: Int, height: Int,
        fieldInitialContent: InitialContent
    ) = viewModelScope.launch {

        val (x, y) = lastOpenDialogEvent ?: return@launch

        val rule = RuleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(0, 1, 2, 3, 5),
            thenBranch = RuleBuilder.withSelf().shl(1).or(0),
            elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                array = byteArrayOf(4, 6, 7, 8, 9),
                thenBranch = RuleBuilder.withSelf().shl(1).or(1),
                elseBranch = RuleBuilder.returns(1)
            )
        ).build()

        _createSimulationEventMutableSharedFlow.emit(
            CreateSimulationEvent(
                name = name,
                width = width, height = height,
                fieldInitialContent = fieldInitialContent,
                rule = rule,
                position = CreateSimulationEvent.Position(x, y)
            )
        )

        lastOpenDialogEvent = null
    }

    suspend fun openDialog(x: Int, y: Int) {
        val event = OpenEditCreateSimulationDialogEvent(x, y)
        _openEditCreateSimulationDialogEventSharedFlow.emit(event)
        lastOpenDialogEvent = event
    }

}