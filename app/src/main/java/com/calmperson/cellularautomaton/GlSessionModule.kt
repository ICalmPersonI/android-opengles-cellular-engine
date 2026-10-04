package com.calmperson.cellularautomaton

import com.calmperson.cellular_engine.dependencies.GlSessionCreator
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.gl.session.api.GlSession
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.scopes.ActivityScoped

@Module
@InstallIn(ActivityComponent::class)
class GlSessionModule {

    @ActivityScoped
    @Provides
    fun provideGlSession(
        glSessionCreator: GlSessionCreator,
        cellularFieldGlSessionModule: CellularFieldGlSessionModule
    ): GlSession {
        return glSessionCreator.create(
            modules = listOf(cellularFieldGlSessionModule)
        )
    }

}