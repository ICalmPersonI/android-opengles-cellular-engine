package com.calmperson.simulation.impl

import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.statistics.api.SimulationStatisticsFactory
import com.calmperson.spatial_grid.api.SpatialGridManager

object SimulationManagerFactory {

    fun create(
        spatialGridManager: SpatialGridManager,
        simulationBoundsManager: SimulationBoundsManager,
        simulationStatisticsFactory: SimulationStatisticsFactory
    ): SimulationManager {
      return SimulationManagerImpl(
          spatialGridManager = spatialGridManager,
          simulationBoundsManager = simulationBoundsManager,
          simulationStatisticsFactory = simulationStatisticsFactory
      )
    }

}