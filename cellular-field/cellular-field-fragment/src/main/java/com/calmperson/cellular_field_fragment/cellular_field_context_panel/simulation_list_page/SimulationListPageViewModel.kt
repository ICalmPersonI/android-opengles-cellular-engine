package com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page

import androidx.lifecycle.ViewModel
import com.calmperson.simulation.api.data.SimulationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@HiltViewModel
class SimulationListPageViewModel @Inject constructor(
    simulationRepository: SimulationRepository
) : ViewModel() {

    val simulationsList = simulationRepository.getAll().map { list ->
        list.map { simulation ->
            SimulationListPageRecyclerViewItem(
                simulationId = simulation.id,
                title = simulation.name,
                content = "${simulation.width} x ${simulation.height}"
            )
        }
    }

}