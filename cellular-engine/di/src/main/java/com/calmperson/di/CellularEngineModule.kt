package com.calmperson.di

import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater
import com.calmperson.android_native_ops.ColorIndicesTextureBufferUpdaterJNI
import com.calmperson.android_native_ops.SpatialGridProcessorJNI
import com.calmperson.android_native_ops.SpatialGridUtilsJNI
import com.calmperson.api.simulation.SimulationBoundsManager
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.core.scene.aabbtree.AABBTreeTripleBuffer
import com.calmperson.core.scene.simulation.bounds.SimulationBoundsManagerImpl
import com.calmperson.core.simulation.SimulationManagerImpl
import com.calmperson.impl.SimulationRepositoryImpl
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
            simulationRepository = SimulationRepositoryImpl(),
            spatialGridProcessorFactory = { SpatialGridProcessorJNI() },
            spatialGridUtils = SpatialGridUtilsJNI()
        )
    }

    @Singleton
    @Provides
    public fun provideSimulationBoundsManager(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            aabbTreeTripleBuffer = AABBTreeTripleBuffer()
        )
    }

    @Singleton
    @Provides
    public fun provideColorIndicesTextureBufferUpdater(): ColorIndicesTextureBufferUpdater {
        return ColorIndicesTextureBufferUpdaterJNI()
    }

}