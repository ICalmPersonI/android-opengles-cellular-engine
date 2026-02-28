package com.calmperson.api.gl.camera

import com.calmperson.api.gl.NativeObject


interface OrthographicCamera : NativeObject {
    fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    fun setToOrtho(viewportWidth: Float, viewportHeight: Float)
    fun setPosition(x: Float, y: Float)
    fun zoom(scaleFactor: Float)
    fun move(deltaX: Float, deltaY: Float)
    fun setViewport(width: Float, height: Float)
    fun getVisibleTiles(tileSize: Int): IntArray
    fun getViewportWidth(): Float
    fun getViewportHeight(): Float
    fun getPositionX(): Float
    fun getPositionY(): Float
    fun getZoom(): Float
    fun getMinZoom(): Float
    fun getMaxZoom(): Float
    fun update()
}