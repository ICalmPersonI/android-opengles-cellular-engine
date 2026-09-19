package com.calmperson.cellularautomaton

import android.content.Context
import androidx.room.Room
import com.calmperson.cellular_engine.dependencies.GlSessionCreator
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.gl.session.api.GlSession
import com.calmperson.rule_registry.rule_manager.api.RuleDao
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationDao
import com.calmperson.simulation.api.data.SimulationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        val db = Room
            .databaseBuilder(context, AppDatabase::class.java, "app-db")
            .build()
        return db
    }

    @Singleton
    @Provides
    fun provideAppDataBaseInitializer(
        simulationFactory: SimulationFactory,
        ruleRepository: RuleRepository,
        simulationRepository: SimulationRepository,
        ruleFactory: RuleFactory,
        ruleCompiler: RuleCompiler
    ): AppDatabaseInitializer {
        return AppDatabaseInitializer(
            simulationFactory = simulationFactory,
            ruleRepository = ruleRepository,
            simulationRepository = simulationRepository,
            ruleFactory = ruleFactory,
            ruleCompiler = ruleCompiler,
        )
    }

    @Singleton
    @Provides
    fun provideSimulationDao(appDb: AppDatabase): SimulationDao = appDb.simulationDao()

    @Singleton
    @Provides
    fun provideRuleDao(appDb: AppDatabase): RuleDao = appDb.ruleDao()

    @Singleton
    @Provides
    fun provideGlSession(
        glSessionCreator: GlSessionCreator,
        cellularFieldGlSessionModule: CellularFieldGlSessionModule
    ): GlSession {
        return glSessionCreator.create(
            modules = listOf(cellularFieldGlSessionModule)
        )
    }

    @Singleton
    @Provides
    fun provideRuleViewFragmentLauncher(): RuleViewFragmentLauncher {
        return RuleViewFragmentLauncherImpl()
    }

}