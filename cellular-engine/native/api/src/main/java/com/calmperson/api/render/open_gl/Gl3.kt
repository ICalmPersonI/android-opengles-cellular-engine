package com.calmperson.api.render.open_gl

object Gl3 {
    @JvmStatic
    public external fun checkCurrentContext()
    @JvmStatic
    public external fun glViewport(width: Float, height: Float)
    @JvmStatic
    public external fun glClear()
}