package com.calmperson.simulation.impl.di

import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.impl.SimulationManagerImpl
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
    fun provideSimulationManager(): SimulationManager {
        return SimulationManagerImpl()
    }

}