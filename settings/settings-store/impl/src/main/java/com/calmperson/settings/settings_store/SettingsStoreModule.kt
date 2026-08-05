package com.calmperson.settings.settings_store

import android.content.Context
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class SettingsStoreModule {

    @Singleton
    @Provides
    fun providesSettingsStoreRepository(
        @ApplicationContext context: Context
    ): SettingsStoreRepository = SettingsStoreRepositoryImpl(context)

}