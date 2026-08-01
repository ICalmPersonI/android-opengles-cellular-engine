package com.calmperson.api.gl.gl_object.context

sealed interface GlContextStatus {
    object Alive : GlContextStatus
    object Lost : GlContextStatus
}