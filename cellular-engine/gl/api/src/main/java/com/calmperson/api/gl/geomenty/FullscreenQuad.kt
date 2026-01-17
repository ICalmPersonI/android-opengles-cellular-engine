package com.calmperson.api.gl.geomenty

import com.calmperson.api.gl.GlObject


interface FullscreenQuad : GlObject {
    suspend fun draw()
}