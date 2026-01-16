package com.calmperson.api.gl

object Gl3 {

    init {
        System.loadLibrary("gl")
    }

    @JvmStatic
    public external fun glViewport(x: Int, y: Int, width: Float, height: Float)
    @JvmStatic
    public external fun getMaxTextureSize(): Int
    @JvmStatic
    public external fun checkCurrentContext()
    @JvmStatic
    public external fun glClear()
}