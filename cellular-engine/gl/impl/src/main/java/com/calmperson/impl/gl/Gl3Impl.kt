package com.calmperson.impl.gl

import com.calmperson.api.gl.Gl3

object Gl3Impl : Gl3 {

    init {
        System.loadLibrary("gl")
    }

    external override fun glViewport(x: Float, y: Float, width: Float, height: Float)
    external override fun getMaxTextureSize(): Int
    external override fun checkCurrentContext()
    external override fun glClear()
    external override fun glFinish()
}