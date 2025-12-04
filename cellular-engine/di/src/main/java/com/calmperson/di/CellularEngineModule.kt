package com.calmperson.di

import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater
import com.calmperson.android_native_ops.ColorIndicesTextureBufferUpdaterJNI
import com.calmperson.android_native_ops.DataPersisterJNI
import com.calmperson.android_native_ops.SimulationBoundsDeserializerJNI
import com.calmperson.android_native_ops.SimulationBoundsSerializerJNI
import com.calmperson.android_native_ops.SimulationDeserializerJNI
import com.calmperson.android_native_ops.SimulationSerializerJNI
import com.calmperson.android_native_ops.SpatialGridProcessorJNI
import com.calmperson.android_native_ops.SpatialGridUtilsJNI
import com.calmperson.api.scene.SimulationBoundsManager
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.core.scene.aabbtree.AABBTreeTripleBuffer
import com.calmperson.core.scene.simulation.bounds.SimulationBoundsManagerImpl
import com.calmperson.core.simulation.SimulationManagerImpl
import com.calmperson.impl.repository.SimulationBoundsRepositoryImpl
import com.calmperson.impl.repository.SimulationRepositoryImpl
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
                serializer = SimulationSerializerJNI(),
                deserializer = SimulationDeserializerJNI(),
                dataPersister = DataPersisterJNI()
            ),
            spatialGridProcessorFactory = { SpatialGridProcessorJNI() },
            spatialGridUtils = SpatialGridUtilsJNI()
        )
    }

    @Singleton
    @Provides
    public fun provideSimulationBoundsManager(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepositoryImpl(
                serializer = SimulationBoundsSerializerJNI(),
                deserializer = SimulationBoundsDeserializerJNI(),
                dataPersister = DataPersisterJNI()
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