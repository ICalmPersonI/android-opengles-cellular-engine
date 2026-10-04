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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ActivityScoped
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
        ruleRepository: RuleRepository,
        ruleFactory: RuleFactory,
        ruleCompiler: RuleCompiler
    ): AppDatabaseInitializer {
        return AppDatabaseInitializer(
            ruleRepository = ruleRepository,
            ruleFactory = ruleFactory,
            ruleCompiler = ruleCompiler,
        )
    }

    @Singleton
    @Provides
    fun provideRuleDao(appDb: AppDatabase): RuleDao = appDb.ruleDao()

    @Singleton
    @Provides
    fun provideRuleViewFragmentLauncher(): RuleViewFragmentLauncher {
        return RuleViewFragmentLauncherImpl()
    }

}