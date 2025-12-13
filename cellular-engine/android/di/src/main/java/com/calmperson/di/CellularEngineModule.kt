package com.calmperson.di

import com.calmperson.color_indices_texture_buffer_updater.ColorIndicesTextureBufferUpdater
import com.calmperson.native_ops.SpatialGridUtilsJNI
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
import com.calmperson.native_ops.ColorIndicesTextureBufferUpdaterJNI
import com.calmperson.native_ops.SpatialGridProcessorInstance
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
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
            spatialGridProcessorFactory = { SpatialGridProcessorInstance() },
            spatialGridUtils = SpatialGridUtilsJNI()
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

    @Singleton
    @Provides
    public fun provideColorIndicesTextureBufferUpdater(): ColorIndicesTextureBufferUpdater {
        return ColorIndicesTextureBufferUpdaterJNI()
    }

}