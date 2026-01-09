package com.calmperson.impl.render.open_gl

import com.calmperson.api.render.open_gl.OrthographicCamera

class OrthographicCameraImpl : OrthographicCamera {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> {
        val res: Long = screenToWorld(handle, screenX, screenY)

        val xBits = (res ushr 32).toInt()
        val yBits = res.toInt()

        val x: Float = Float.fromBits(xBits)
        val y: Float = Float.fromBits(yBits)

        return Pair(x, y)
    }

    override fun setToOrtho(viewportWidth: Float, viewportHeight: Float) {
        setToOrtho(handle, viewportWidth, viewportHeight)
    }

    override fun setPosition(x: Float, y: Float) {
        setPosition(handle, x, y)
    }

    override fun zoom(scaleFactor: Float) {
        zoom(handle, scaleFactor)
    }

    override fun move(deltaX: Float, deltaY: Float) {
        move(handle, deltaX, deltaY)
    }

    override fun setViewport(width: Float, height: Float) {
        setViewport(handle, width, height)
    }

    override fun getVisibleChunksBounds(): IntArray {
        return getVisibleChunkBounds(handle)
    }

    override fun getViewportWidth(): Float {
        return getViewportWidth(handle)
    }

    override fun getViewportHeight(): Float {
        return getViewportHeight(handle)
    }

    override fun getZoom(): Float {
        return getZoom(handle)
    }

    override fun update() {
        update(handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun screenToWorld(handle: Long, screenX: Float, screenY: Float): Long
    private external fun setToOrtho(handle: Long, viewportWidth: Float, viewportHeight: Float)
    private external fun setPosition(handle: Long, x: Float, y: Float)
    private external fun zoom(handle: Long, scaleFactor: Float)
    private external fun move(handle: Long, deltaX: Float, deltaY: Float)
    private external fun setViewport(handle: Long, width: Float, height: Float)
    private external fun getVisibleChunkBounds(handle: Long): IntArray
    private external fun getViewportWidth(handle: Long): Float
    private external fun getViewportHeight(handle: Long): Float
    private external fun getZoom(handle: Long): Float
    private external fun update(handle: Long)

    private external fun create(): Long
    private external fun destroy(handle: Long)

}