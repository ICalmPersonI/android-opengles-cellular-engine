package com.calmperson.render.api

interface RenderThread {
    fun start()
    suspend fun resize(width: Int, height: Int)
    suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    suspend fun move(deltaX: Float, deltaY: Float)
    suspend fun moveTo(x: Int, y: Int)
    suspend fun disableSimulationFrames()
    suspend fun enableSimulationFrames()
    suspend fun zoom(scaleFactor: Float)
    suspend fun getZoom(): Float
    fun destroy()

}