package com.calmperson.api.gl

interface Gl3 {
    fun glViewport(x: Float, y: Float, width: Float, height: Float)
    fun getMaxTextureSize(): Int
    fun checkCurrentContext()
    fun glClear()
}