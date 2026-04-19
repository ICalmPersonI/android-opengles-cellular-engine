package com.calmperson.renderer.api

interface CellularFieldRenderer {
    fun start()
    suspend fun stop()
    suspend fun resize(width: Int, height: Int)
    suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    suspend fun move(deltaX: Float, deltaY: Float)
    suspend fun moveTo(x: Int, y: Int)
    suspend fun disableSpatialGridFrames()
    suspend fun enableSpatialGridFrames()
    suspend fun zoom(scaleFactor: Float)
    suspend fun getZoom(): Float
    suspend fun release()

}