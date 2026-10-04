package com.calmperson.api.gl.camera


interface OrthographicCamera {
    /**
     * Converts screen coordinates to world coordinates.
     *
     * Screen coordinates are expected in pixels relative to the viewport.
     * The conversion takes into account camera position and zoom.
     *
     * @param screenX x coordinate in screen space
     * @param screenY y coordinate in screen space
     * @return world coordinates as `Pair(x, y)`
     */
    fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>
    /**
     * Configures the camera to use an orthographic projection.
     *
     * @param viewportWidth width of the viewport in world units
     * @param viewportHeight height of the viewport in world units
     */
    fun setToOrtho(viewportWidth: Float, viewportHeight: Float)
    fun setBounds(minX: Float, minY: Float, maxX: Float, maxY: Float)
    fun setPosition(x: Float, y: Float)
    fun setMaxZoom(value: Float)
    fun setZoom(value: Float)
    fun zoom(scaleFactor: Float): Float
    fun move(deltaX: Float, deltaY: Float)
    /**
     * Calculates the bounds of tiles currently visible in the camera viewport.
     *
     * @param tileSize tile size in world units
     * @param buffer tile bounds in the following order:
     * `[minTileX, maxTileX, minTileY, maxTileY]`
     */
    fun getVisibleTiles(tileSize: Int, buffer: IntArray)
    fun getViewportWidth(): Float
    fun getViewportHeight(): Float
    fun getPositionX(): Float
    fun getPositionY(): Float
    fun getZoom(): Float
    fun getMinZoom(): Float
    fun getMaxZoom(): Float
    /**
     * Updates the internal camera matrices.
     *
     * Must be called after changing position, zoom, or viewport
     * before performing coordinate conversions or rendering.
     */
    fun update()
    fun destroy()
}