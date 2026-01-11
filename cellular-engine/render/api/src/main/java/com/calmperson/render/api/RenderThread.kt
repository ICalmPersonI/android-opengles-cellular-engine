package com.calmperson.render.api

interface RenderThread {
    fun start()
    suspend fun resize(width: Int, height: Int): Unit
    suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    suspend fun move(deltaX: Float, deltaY: Float): Unit
    suspend fun zoom(scaleFactor: Float): Unit
    suspend fun getZoom(): Float
    fun destroy()

}