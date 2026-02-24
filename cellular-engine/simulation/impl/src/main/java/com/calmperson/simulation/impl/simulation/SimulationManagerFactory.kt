package com.calmperson.simulation.impl.simulation

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.statistics_broadcast.api.SimulationStatisticsBroadcastFactory
import com.calmperson.spatial_grid.api.SpatialGridManager

object SimulationManagerFactory {

    fun create(
        spatialGridManager: SpatialGridManager,
        simulationBoundsManager: SimulationBoundsManager,
        simulationStatisticsBroadcastFactory: SimulationStatisticsBroadcastFactory
    ): SimulationManager {
      return SimulationManagerImpl(
          spatialGridManager = spatialGridManager,
          simulationBoundsManager = simulationBoundsManager,
          simulationStatisticsBroadcastFactory = simulationStatisticsBroadcastFactory
      )
    }

}