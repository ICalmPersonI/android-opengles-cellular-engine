package com.calmperson.cellular_engine.dependencies

import com.calmperson.gl.session.api.GlSession
import com.calmperson.gl.session.api.GlSessionModule

interface GlSessionCreator {
    fun create(
        modules: List<GlSessionModule>
    ): GlSession
}