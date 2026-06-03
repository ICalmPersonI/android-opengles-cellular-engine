package com.calmperson.cellularautomaton

import com.calmperson.api.gl.session.GlSession
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.factory.impl.CellularEngineFactoryImpl
import com.calmperson.rule_registry.rule_view_fragment.api.RuleViewFragmentLauncher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {

    @Singleton
    @Provides
    fun provideGlSession(cellularFieldGlSessionModule: CellularFieldGlSessionModule): GlSession {
        return GlSession(
            glContextFactory = CellularEngineFactoryImpl.glContextFactory,
            glContextScopeFactory = CellularEngineFactoryImpl.glContextScopeFactory,
            offRenderProcessorFactory = CellularEngineFactoryImpl.offRenderProcessorFactory,
            modules = listOf(cellularFieldGlSessionModule)
        )
    }

    @Singleton
    @Provides
    fun provideRuleViewFragmentLauncher(): RuleViewFragmentLauncher {
        return RuleViewFragmentLauncherImpl()
    }

}