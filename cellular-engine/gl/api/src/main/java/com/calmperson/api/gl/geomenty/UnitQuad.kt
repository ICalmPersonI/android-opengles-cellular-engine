package com.calmperson.api.gl.geomenty

import com.calmperson.api.gl.GlObject


interface UnitQuad : GlObject {
    suspend fun draw()
}