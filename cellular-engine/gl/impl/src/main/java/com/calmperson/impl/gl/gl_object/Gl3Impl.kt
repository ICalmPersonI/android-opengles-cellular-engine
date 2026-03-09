package com.calmperson.impl.gl.gl_object

import com.calmperson.api.gl.gl_object.Gl3

internal object Gl3Impl : Gl3 {

    init {
        System.loadLibrary("gl")
    }

    external override fun glViewport(x: Float, y: Float, width: Float, height: Float)
    external override fun getMaxTextureSize(): Int
    external override fun checkCurrentContext()
    external override fun glClear()
}