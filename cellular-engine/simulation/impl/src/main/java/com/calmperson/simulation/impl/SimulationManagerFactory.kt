package com.calmperson.simulation.impl

import com.calmperson.metrics.api.CellStateCounter
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.spatial_grid.api.SpatialGridManager

object SimulationManagerFactory {

    fun create(
        spatialGridManager: SpatialGridManager,
        simulationBoundsManager: SimulationBoundsManager,
        cellStateCounter: CellStateCounter
    ): SimulationManager {
      return SimulationManagerImpl(
          spatialGridManager = spatialGridManager,
          simulationBoundsManager = simulationBoundsManager,
          cellStateCounter = cellStateCounter
      )
    }

}