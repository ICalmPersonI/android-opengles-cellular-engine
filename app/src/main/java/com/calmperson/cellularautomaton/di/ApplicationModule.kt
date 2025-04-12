package com.calmperson.cellularautomaton.di

import androidx.lifecycle.ViewModelProvider
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
object ApplicationModule {

    @Provides
    @Singleton
    fun provideViewModelFactory(
    ): ViewModelProvider.Factory {
        return ViewModelFactory()
    }

}