package com.calmperson.cellularautomaton.di

import android.app.Application
import dagger.BindsInstance
import dagger.Component
import dagger.android.AndroidInjector
import dagger.android.support.AndroidSupportInjectionModule
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        AndroidSupportInjectionModule::class, ApplicationModule::class,
        ApplicationModuleBinds::class, InjectorModule::class
    ]
)
interface ApplicationComponent : AndroidInjector<CellularAutomatonApplication> {

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun application(applicationContext: Application): Builder
        fun build(): ApplicationComponent
    }

}