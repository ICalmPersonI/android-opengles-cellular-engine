package com.calmperson.api.gl.geomenty

import com.calmperson.api.gl.NativeObject


interface FullscreenQuad : NativeObject {
    fun bind()
    fun draw()
}