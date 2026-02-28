package com.calmperson.impl.gl.camera

import com.calmperson.impl.gl.NativeObjectImpl
import com.calmperson.api.gl.camera.OrthographicCamera

internal class OrthographicCameraImpl : NativeObjectImpl, OrthographicCamera {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        this.handle = create()
        assertCreation()
    }

    override fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> {
        assertUseAfterFree()
        val res: Long = screenToWorld(handle, screenX, screenY)

        val xBits = (res ushr 32).toInt()
        val yBits = res.toInt()

        val x: Float = Float.fromBits(xBits)
        val y: Float = Float.fromBits(yBits)

        return Pair(x, y)
    }

    override fun setToOrtho(viewportWidth: Float, viewportHeight: Float) {
        assertUseAfterFree()
        setToOrtho(handle, viewportWidth, viewportHeight)
    }

    override fun setPosition(x: Float, y: Float) {
        assertUseAfterFree()
        setPosition(handle, x, y)
    }

    override fun zoom(scaleFactor: Float) {
        assertUseAfterFree()
        zoom(handle, scaleFactor)
    }

    override fun move(deltaX: Float, deltaY: Float) {
        assertUseAfterFree()
        move(handle, deltaX, deltaY)
    }

    override fun setViewport(width: Float, height: Float) {
        assertUseAfterFree()
        setViewport(handle, width, height)
    }

    override fun getVisibleTiles(tileSize: Int): IntArray {
        assertUseAfterFree()
        return getVisibleTiles(handle, tileSize)
    }

    override fun getViewportWidth(): Float {
        assertUseAfterFree()
        return getViewportWidth(handle)
    }

    override fun getViewportHeight(): Float {
        assertUseAfterFree()
        return getViewportHeight(handle)
    }

    override fun getPositionX(): Float {
        assertUseAfterFree()
        return getPositionX(handle)
    }

    override fun getPositionY(): Float {
        assertUseAfterFree()
        return getPositionY(handle)
    }

    override fun getZoom(): Float {
        assertUseAfterFree()
        return getZoom(handle)
    }

    override fun update() {
        assertUseAfterFree()
        update(handle)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private external fun screenToWorld(handle: Long, screenX: Float, screenY: Float): Long
    private external fun setToOrtho(handle: Long, viewportWidth: Float, viewportHeight: Float)
    private external fun setPosition(handle: Long, x: Float, y: Float)
    private external fun zoom(handle: Long, scaleFactor: Float)
    private external fun move(handle: Long, deltaX: Float, deltaY: Float)
    private external fun setViewport(handle: Long, width: Float, height: Float)
    private external fun getVisibleTiles(handle: Long, tileSize: Int): IntArray
    private external fun getViewportWidth(handle: Long): Float
    private external fun getViewportHeight(handle: Long): Float
    private external fun getPositionX(handle: Long): Float
    private external fun getPositionY(handle: Long): Float
    private external fun getZoom(handle: Long): Float
    external override fun getMinZoom(): Float
    external override fun getMaxZoom(): Float
    private external fun update(handle: Long)

    private external fun create(): Long
    private external fun destroy(handle: Long)

}