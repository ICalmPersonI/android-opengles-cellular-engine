package com.calmperson.cellularautomaton

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.cellular_engine.dependencies.GlSessionCreator
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.gl.session.api.GlSession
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
    fun provideGlSession(
        glSessionCreator: GlSessionCreator,
        glContextFactory: GlContextFactory,
        glContextScopeFactory: GlContextScopeFactory,
        offRenderProcessorFactory: OffRenderProcessorFactory,
        cellularFieldGlSessionModule: CellularFieldGlSessionModule
    ): GlSession {
        return glSessionCreator.create(
            glContextFactory = glContextFactory,
            glContextScopeFactory = glContextScopeFactory,
            offRenderProcessorFactory = offRenderProcessorFactory,
            modules = listOf(cellularFieldGlSessionModule)
        )
    }

    @Singleton
    @Provides
    fun provideRuleViewFragmentLauncher(): RuleViewFragmentLauncher {
        return RuleViewFragmentLauncherImpl()
    }

}