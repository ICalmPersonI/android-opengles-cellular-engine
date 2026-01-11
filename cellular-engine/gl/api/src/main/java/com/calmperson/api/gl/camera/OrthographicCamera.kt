package com.calmperson.api.gl.camera

import com.calmperson.api.gl.NativeObject

interface OrthographicCamera : NativeObject {
    fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    fun setToOrtho(viewportWidth: Float, viewportHeight: Float)
    fun setPosition(x: Float, y: Float)
    fun zoom(scaleFactor: Float)
    fun move(deltaX: Float, deltaY: Float)
    fun setViewport(width: Float, height: Float)
    fun getVisibleChunksBounds(): IntArray
    fun getViewportWidth(): Float
    fun getViewportHeight(): Float
    fun getZoom(): Float
    fun update()
}