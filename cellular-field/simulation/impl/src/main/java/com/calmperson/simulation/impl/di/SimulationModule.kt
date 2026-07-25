package com.calmperson.simulation.impl.di

import android.content.Context
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationMapper
import com.calmperson.simulation.api.data.SimulationDao
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import com.calmperson.simulation.impl.SimulationFactoryImpl
import com.calmperson.simulation.impl.repository.SimulationMapperImpl
import com.calmperson.simulation.impl.repository.SimulationRepositoryImpl
import com.calmperson.simulation.impl.state.SimulationStateStorageImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsManagerImpl
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTableFactory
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
    fun provideSimulationFactory(): SimulationFactory = SimulationFactoryImpl()

    @Singleton
    @Provides
    fun provideSimulationConverter(
        cellStateColorTableFactory: CellStateColorTableFactory
    ): SimulationMapper {
        return SimulationMapperImpl(cellStateColorTableFactory)
    }

    @Singleton
    @Provides
    fun provideSimulationRepository(
        simulationDao: SimulationDao,
        simulationMapper: SimulationMapper
    ): SimulationRepository {
        return SimulationRepositoryImpl(simulationDao, simulationMapper)
    }

    @Singleton
    @Provides
    fun provideSimulationStateStorage(
        @ApplicationContext applicationContext: Context
    ): SimulationStateStorage {
        return SimulationStateStorageImpl(
            context = applicationContext
        )
    }

    @Singleton
    @Provides
    fun simulationStatisticsManager(): SimulationStatisticsManager {
        return SimulationStatisticsManagerImpl()
    }

}