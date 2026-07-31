package com.calmperson.cellularautomaton

import android.content.Context
import androidx.room.Room
import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueueFactory
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.cellular_engine.dependencies.GlSessionCreator
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.gl.session.api.GlSession
import com.calmperson.rule_registry.rule_manager.api.RuleDao
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationDao
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTableFactory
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
        ruleBuilder: RuleBuilderFactory,
        simulationFactory: SimulationFactory,
        ruleRepository: RuleRepository,
        simulationRepository: SimulationRepository,
        cellStateColorTableFactory: CellStateColorTableFactory
    ): AppDatabaseInitializer {
        return AppDatabaseInitializer(
            ruleBuilder = ruleBuilder,
            simulationFactory = simulationFactory,
            ruleRepository = ruleRepository,
            simulationRepository = simulationRepository,
            cellStateColorTableFactory = cellStateColorTableFactory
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
        glContextFactory: GlContextFactory,
        glContextScopeFactory: GlContextScopeFactory,
        offRenderProcessorFactory: OffRenderProcessorFactory,
        deferredDeletionQueueFactory: DeferredDeletionQueueFactory,
        cellularFieldGlSessionModule: CellularFieldGlSessionModule
    ): GlSession {
        return glSessionCreator.create(
            glContextFactory = glContextFactory,
            glContextScopeFactory = glContextScopeFactory,
            offRenderProcessorFactory = offRenderProcessorFactory,
            deferredDeletionQueueFactory = deferredDeletionQueueFactory,
            modules = listOf(cellularFieldGlSessionModule)
        )
    }

    @Singleton
    @Provides
    fun provideRuleViewFragmentLauncher(): RuleViewFragmentLauncher {
        return RuleViewFragmentLauncherImpl()
    }

}