package com.calmperson.cellularautomaton

import android.app.Application
import com.tencent.mmkv.kmp.MMKV
import com.tencent.mmkv.kmp.initialize
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CellularAutomatonApplication : Application() {
    @Inject
    lateinit var databaseInitializer: AppDatabaseInitializer

    override fun onCreate() {
        super.onCreate()

        MMKV.initialize(this)

        databaseInitializer.init()
    }

    override fun onTerminate() {
        super.onTerminate()
        databaseInitializer.cancel()
    }

}