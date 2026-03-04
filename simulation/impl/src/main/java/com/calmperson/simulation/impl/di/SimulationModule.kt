package com.calmperson.simulation.impl.di

import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.impl.SimulationManagerImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class SimulationModule {

    @Singleton
    @Provides
    fun provideSimulationManager(
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager
    ): SimulationManager {
        return SimulationManagerImpl(
            spatialGridManager = spatialGridManager,
            spatialGridBoundsManager = spatialGridBoundsManager
        )
    }

}