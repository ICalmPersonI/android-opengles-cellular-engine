package com.calmperson.impl.gl.coroutine_score

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope

object GlContextScopeFactoryImpl : GlContextScopeFactory {

    override fun createOnRenderGlContextScope(): OnRenderGlContextScope {
        return OnRenderGlContextScopeImpl()
    }

    override fun createOffRenderGlContextScope(): OffRenderGlContextScope {
        return OffRenderGlContextScopeImpl()
    }

}