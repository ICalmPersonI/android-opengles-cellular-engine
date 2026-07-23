package com.calmperson.cellular_field_fragment.di

import com.calmperson.cellular_engine.dependencies.CellularFieldRendererCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridBoundsManagerCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridManagerCreator
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class CellularFieldFragmentModule {

    @Singleton
    @Provides
    fun provideCellularFieldGlSession(
        simulationStatisticsManager: SimulationStatisticsManager,
        simulationRepository: SimulationRepository,
        simulationStateStorage: SimulationStateStorage,
        spatialGridManagerFactory: SpatialGridManagerCreator,
        spatialGridBoundsManagerFactory: SpatialGridBoundsManagerCreator,
        cellularFieldRendererFactory: CellularFieldRendererCreator,
        ruleManager: RuleRepository
    ): CellularFieldGlSessionModule = CellularFieldGlSessionModule(
        spatialGridManagerFactory = spatialGridManagerFactory,
        spatialGridBoundsManagerFactory = spatialGridBoundsManagerFactory,
        cellularFieldRendererFactory = cellularFieldRendererFactory,
        simulationStatisticsManager = simulationStatisticsManager,
        simulationRepository = simulationRepository,
        simulationStateStorage = simulationStateStorage,
        ruleManager = ruleManager
    )

}