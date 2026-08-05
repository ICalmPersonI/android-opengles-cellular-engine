package com.calmperson.cellular_field_fragment.dialog_fragment.simulation_list

import androidx.lifecycle.ViewModel
import com.calmperson.simulation.api.data.SimulationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class SimulationListSideSheetDialogViewModel @Inject constructor(
    simulationRepository: SimulationRepository
) : ViewModel() {

    val simulationsList = simulationRepository.getAll().map { list ->
        list.map { simulation ->
            SimulationListSideSheetDialogRecyclerViewItem(
                simulationId = simulation.id,
                title = simulation.name,
                content = "${simulation.width} x ${simulation.height}"
            )
        }
    }

}