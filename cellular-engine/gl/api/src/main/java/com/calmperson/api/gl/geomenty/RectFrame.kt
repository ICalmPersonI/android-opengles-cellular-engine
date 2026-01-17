package com.calmperson.api.gl.geomenty

import com.calmperson.api.gl.GlObject


interface RectFrame : GlObject {
    suspend fun draw()
}