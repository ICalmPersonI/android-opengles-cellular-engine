package com.calmperson.di

import com.calmperson.api.spatial_grid.MutableSpatialGrid
import com.calmperson.api.spatial_grid.MutableSpatialGridFactory
import com.calmperson.api.spatial_grid.SpatialGridProcessor
import com.calmperson.api.SpatialGridProcessorFactory
import com.calmperson.api.scene.SimulationBoundsManager
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.core.scene.aabbtree.AABBTreeTripleBuffer
import com.calmperson.core.scene.simulation.bounds.SimulationBoundsManagerImpl
import com.calmperson.core.simulation.SimulationManagerImpl
import com.calmperson.impl.SimulationBoundsDeserializer
import com.calmperson.impl.SimulationBoundsSerializer
import com.calmperson.impl.SimulationDeserializer
import com.calmperson.impl.SimulationSerializer
import com.calmperson.impl.repository.SimulationBoundsRepositoryImpl
import com.calmperson.impl.repository.SimulationRepositoryImpl
import com.calmperson.impl.spatial_grid.SpatialGridImpl
import com.calmperson.impl.spatial_grid.SpatialGridProcessorImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import java.util.concurrent.ExecutorService
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public class CellularEngineModule {

    @Singleton
    @Provides
    public fun provideSimulationManager(): SimulationManager {
        return SimulationManagerImpl(
            repository = SimulationRepositoryImpl(
                serializer = SimulationSerializer(),
                deserializer = SimulationDeserializer(),
            ),
            spatialGridFactory = object : MutableSpatialGridFactory {
                override fun create(widthInChunks: Int, heightInChunks: Int): MutableSpatialGrid {
                    return SpatialGridImpl(widthInChunks, heightInChunks)
                }
            },
            spatialGridProcessorFactory = object : SpatialGridProcessorFactory {
                override fun create(
                    scope: CoroutineScope,
                    dispatcher: CoroutineDispatcher,
                    executor: ExecutorService,
                    job: Job
                ): SpatialGridProcessor {
                    return SpatialGridProcessorImpl(scope, dispatcher, executor, job)
                }
            }
        )
    }

    @Singleton
    @Provides
    public fun provideSimulationBoundsManager(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepositoryImpl(
                serializer = SimulationBoundsSerializer(),
                deserializer = SimulationBoundsDeserializer(),
            ),
            aabbTreeTripleBuffer = AABBTreeTripleBuffer()
        )
    }

}