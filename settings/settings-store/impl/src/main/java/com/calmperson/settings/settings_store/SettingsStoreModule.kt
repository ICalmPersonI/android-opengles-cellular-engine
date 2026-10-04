package com.calmperson.settings.settings_store

import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class SettingsStoreModule {

    @Singleton
    @Provides
    fun providesSettingsStoreRepository(): SettingsStoreRepository = SettingsStoreRepositoryImpl()

}