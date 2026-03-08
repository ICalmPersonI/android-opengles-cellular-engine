package com.calmperson.cellular_field_fragment.di

import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.factory.impl.CellularEngineFactoryImpl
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
    fun provideCellularEngineFactory(): CellularEngineFactory {
        return CellularEngineFactoryImpl
    }

}