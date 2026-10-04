package com.calmperson.impl.gl.camera


import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.impl.gl.NativeObject

internal class OrthographicCameraImpl : NativeObject, OrthographicCamera {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    constructor() {
        super.initialize(create())
    }

    override fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> {
        val res: Long = screenToWorld(getHandle(), screenX, screenY)

        val xBits = (res ushr 32).toInt()
        val yBits = res.toInt()

        val x: Float = Float.fromBits(xBits)
        val y: Float = Float.fromBits(yBits)

        return Pair(x, y)
    }

    override fun setToOrtho(viewportWidth: Float, viewportHeight: Float) {
        setToOrtho(getHandle(), viewportWidth, viewportHeight)
    }

    override fun setBounds(minX: Float, minY: Float, maxX: Float, maxY: Float) {
        setBounds(getHandle(), minX, minY, maxX, maxY)
    }

    override fun setPosition(x: Float, y: Float) {
        setPosition(getHandle(), x, y)
    }

    override fun setMaxZoom(value: Float) {
        return setMaxZoom(getHandle(), value)
    }

    override fun setZoom(value: Float) {
        setZoom(getHandle(), value)
    }

    override fun zoom(scaleFactor: Float): Float {
        return zoom(getHandle(), scaleFactor)
    }

    override fun move(deltaX: Float, deltaY: Float) {
        move(getHandle(), deltaX, deltaY)
    }

    override fun getVisibleTiles(tileSize: Int, buffer: IntArray) {
        return getVisibleTiles(getHandle(), tileSize, buffer)
    }

    override fun getViewportWidth(): Float {
        return getViewportWidth(getHandle())
    }

    override fun getViewportHeight(): Float {
        return getViewportHeight(getHandle())
    }

    override fun getPositionX(): Float {
        return getPositionX(getHandle())
    }

    override fun getPositionY(): Float {
        return getPositionY(getHandle())
    }

    override fun getZoom(): Float {
        return getZoom(getHandle())
    }

    override fun getMinZoom(): Float {
        return getMinZoom(getHandle())
    }

    override fun getMaxZoom(): Float {
        return getMaxZoom(getHandle())
    }

    override fun update() {
        update(getHandle())
    }

    override fun destroy() {
        onDestroy { handle ->
            destroy(handle)
        }
    }

    private external fun screenToWorld(handle: Long, screenX: Float, screenY: Float): Long
    private external fun setToOrtho(handle: Long, viewportWidth: Float, viewportHeight: Float)
    private external fun setBounds(handle: Long, minX: Float, minY: Float, maxX: Float, maxY: Float)
    private external fun setPosition(handle: Long, x: Float, y: Float)
    private external fun setMaxZoom(handle: Long, value: Float)
    private external fun setZoom(handle: Long, value: Float)
    private external fun zoom(handle: Long, scaleFactor: Float): Float
    private external fun move(handle: Long, deltaX: Float, deltaY: Float)
    private external fun getVisibleTiles(handle: Long, tileSize: Int, buffer: IntArray)
    private external fun getViewportWidth(handle: Long): Float
    private external fun getViewportHeight(handle: Long): Float
    private external fun getPositionX(handle: Long): Float
    private external fun getPositionY(handle: Long): Float
    private external fun getZoom(handle: Long): Float
    private external fun getMinZoom(handle: Long): Float
    private external fun getMaxZoom(handle: Long): Float
    private external fun update(handle: Long)

    private external fun create(): Long
    private external fun destroy(handle: Long)

}