package com.calmperson.renderer.api

interface CellularFieldRenderer {
    fun start()
    suspend fun stop()
    fun isRunning(): Boolean
    suspend fun resize(width: Int, height: Int)
    suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    suspend fun moveCamera(deltaX: Float, deltaY: Float)
    suspend fun moveTo(x: Int, y: Int)
    suspend fun zoom(scaleFactor: Float): Float
    suspend fun setZoom(value: Float)
    suspend fun getZoom(): Float
    suspend fun enableCameraGrid(enabled: Boolean)
    suspend fun enableDebugInformation(enabled: Boolean)
    suspend fun release()

}