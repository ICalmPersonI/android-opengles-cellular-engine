package com.calmperson.api.gl

interface Gl3 {
    public fun glViewport(x: Float, y: Float, width: Float, height: Float)
    public fun getMaxTextureSize(): Int
    public fun checkCurrentContext()
    public fun glClear()
    public fun glFinish()
}