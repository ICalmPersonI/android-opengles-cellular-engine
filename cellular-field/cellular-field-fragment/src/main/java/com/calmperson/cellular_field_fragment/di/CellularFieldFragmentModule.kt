package com.calmperson.cellular_field_fragment.di

import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.factory.impl.CellularEngineFactoryImpl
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
    fun provideCellularFieldGlSession(simulationManager: SimulationManager): CellularFieldGlSessionModule = CellularFieldGlSessionModule(
        cellularEngineFactory = CellularEngineFactoryImpl,
        simulationManager = simulationManager
    )

}