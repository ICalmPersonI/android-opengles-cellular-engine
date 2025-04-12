package com.calmperson.cellularautomaton.di

import com.calmperson.cellularautomaton.view.fragment.cellularfield.CellularFieldFragment
import com.calmperson.cellularautomaton.view.fragment.cellularfield.CellularFieldFragmentApplication
import dagger.Module
import dagger.android.ContributesAndroidInjector

@Module
abstract class InjectorModule {

    @ContributesAndroidInjector
    abstract fun contributeCellularFieldFragment(): CellularFieldFragment

    @ContributesAndroidInjector
    abstract fun contributeCellularFieldFragmentApplication(): CellularFieldFragmentApplication

}