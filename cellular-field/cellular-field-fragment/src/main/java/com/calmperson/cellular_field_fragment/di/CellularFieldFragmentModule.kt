package com.calmperson.cellular_field_fragment.di

import com.calmperson.cellular_engine.dependencies.CellularFieldRendererCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridBoundsManagerCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridManagerCreator
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.simulation.api.SimulationManager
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
        simulationManager: SimulationManager,
        spatialGridManagerFactory: SpatialGridManagerCreator,
        spatialGridBoundsManagerFactory: SpatialGridBoundsManagerCreator,
        cellularFieldRendererFactory: CellularFieldRendererCreator,
        ruleManager: RuleManager
    ): CellularFieldGlSessionModule = CellularFieldGlSessionModule(
        spatialGridManagerFactory = spatialGridManagerFactory,
        spatialGridBoundsManagerFactory = spatialGridBoundsManagerFactory,
        cellularFieldRendererFactory = cellularFieldRendererFactory,
        simulationManager = simulationManager,
        ruleManager = ruleManager
    )

}