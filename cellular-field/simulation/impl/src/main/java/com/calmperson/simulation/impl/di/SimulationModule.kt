package com.calmperson.simulation.impl.di

import android.content.Context
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.impl.state.SimulationStateStorageImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class SimulationModule {

    @Singleton
    @Provides
    fun provideSimulationStateStorage(
        @ApplicationContext applicationContext: Context
    ): SimulationStateStorage {
        return SimulationStateStorageImpl(
            context = applicationContext
        )
    }

}