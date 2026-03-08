package com.calmperson.render

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.render.api.RenderThread
import com.calmperson.render.lookup_color_texture.LookupColorTexture
import com.calmperson.render.native_ops.api.TextBuilder
import com.calmperson.render.renderer.procedural_grid.ProceduralGridRenderer
import com.calmperson.render.renderer.spatial_grid.SpatialGridRenderer
import com.calmperson.render.renderer.spatial_grid_frame.SpatialGridFrameRenderer
import com.calmperson.render.renderer.spatial_grid_input_buffer.SpatialGridInputBufferRenderer
import com.calmperson.render.renderer.text.TextRenderer
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.tinylog.kotlin.Logger
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

internal class RenderThreadImpl(
    private val onRenderGlContextExecutor: OnRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator,
    private val orthographicCamera: OrthographicCamera,
    private val debugInfoCamera: OrthographicCamera,

    private val spatialGridInstanceProvider: SpatialGridInstanceProvider,
    private val spatialGridBoundsProvider: SpatialGridBoundsProvider,

    private val lookupColorTexture: LookupColorTexture,
    private val proceduralGridRenderer: ProceduralGridRenderer,
    private val spatialGridRenderer: SpatialGridRenderer,
    private val spatialGridFrameRenderer: SpatialGridFrameRenderer,
    private val spatialGridInputBufferRenderer: SpatialGridInputBufferRenderer,
    private val textRenderer: TextRenderer,
    
    private val tileSize: TileSize
) : RenderThread {

    private companion object {
        private const val DEBUG_INFO_SCALE = 2f
    }

    private val gl3: Gl3 = glObjectAllocator.getGl3Object()

    private val isRunning = AtomicBoolean(false)
    private var job: Job? = null

    private var frameTimeMs: Long = 0

    private var isSpatialGridFramesEnabled = true

    override fun start() {
        isRunning.set(true)
        job = onRenderGlContextExecutor.run {

            while (isRunning.get()) {

                frameTimeMs = measureTimeMillis {
                    gl3.glClear()

                    val visibleTilesBounds = orthographicCamera.getVisibleTiles(tileSize.size)
                    val visibleGrids = spatialGridBoundsProvider.get(visibleTilesBounds)

                    drawSpatialGrid(visibleGrids)
                    drawSpatialGridInputBuffers(visibleTilesBounds, visibleGrids)
                    if (isSpatialGridFramesEnabled) {
                        drawSpatialGridFrames(visibleGrids, Color.WHITE)
                    }
                    proceduralGridRenderer.draw(orthographicCamera, Color.WHITE, tileSize.size)
                    drawDebugInfo(Color.WHITE)

                    swapBuffers(visibleGrids)

                    orthographicCamera.update()
                    debugInfoCamera.update()
                }

                yield()
            }
        }
    }

    override suspend fun release() {
        isRunning.set(false)
        job?.cancelAndJoin()

        orthographicCamera.destroy()
        debugInfoCamera.destroy()

        spatialGridRenderer.release()
        spatialGridFrameRenderer.release()
        proceduralGridRenderer.release()
        textRenderer.release()

        Logger.info { "Has been released." }
    }

    override suspend fun resize(width: Int, height: Int): Unit = withContext(onRenderGlContextExecutor.dispatcher) {
        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())

        orthographicCamera.setToOrtho(width.toFloat(), height.toFloat())
        orthographicCamera.setPosition(0f, 0f)
        orthographicCamera.update()

        debugInfoCamera.setToOrtho(width.toFloat(), height.toFloat())
        debugInfoCamera.setPosition(width / 2f, -(height / 2f))
        debugInfoCamera.update()
    }

    override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(onRenderGlContextExecutor.dispatcher) {
        return@withContext orthographicCamera.screenToWorld(screenX, screenY)
    }

    override suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(onRenderGlContextExecutor.dispatcher) {
        orthographicCamera.move(deltaX, deltaY)
    }

    override suspend fun moveTo(x: Int, y: Int) = withContext(onRenderGlContextExecutor.dispatcher) {
        orthographicCamera.setPosition(x.toFloat(), y.toFloat())
    }

    override suspend fun disableSpatialGridFrames() = withContext(onRenderGlContextExecutor.dispatcher) {
        isSpatialGridFramesEnabled = false
    }

    override suspend fun enableSpatialGridFrames() = withContext(onRenderGlContextExecutor.dispatcher) {
        isSpatialGridFramesEnabled = true
    }

    override suspend fun zoom(scaleFactor: Float): Unit = withContext(onRenderGlContextExecutor.dispatcher) {
        orthographicCamera.zoom(scaleFactor)
    }

    override suspend fun getZoom(): Float = withContext(onRenderGlContextExecutor.dispatcher) {
        return@withContext orthographicCamera.getZoom()
    }

    private fun drawSpatialGrid(visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            val cellStateColorTable = spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val tripleBuffer = spatialGridInstance.tripleBuffer
            val active = tripleBuffer.getActiveBuffer()
            spatialGridRenderer.draw(bounds, active, orthographicCamera, lookupColorTexture, tileSize.size)
        }

    }

    private fun drawSpatialGridInputBuffers(visibleTileBounds: IntArray, visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            val cellStateColorTable = spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val tripleBuffer = spatialGridInstance.inputTripleBuffer
            val active = tripleBuffer.getActiveBuffer()
            spatialGridInputBufferRenderer.draw(visibleTileBounds, bounds, orthographicCamera, active, lookupColorTexture, tileSize)
        }

    }

    private fun drawSpatialGridFrames(visibleGrids: List<SpatialGridBounds>, lineColor: Color) {
        for (bounds in visibleGrids) {
            spatialGridFrameRenderer.draw(bounds, orthographicCamera, lineColor, tileSize.size)
        }
    }

    private fun drawDebugInfo(color: Color) {
        val x = 10f
        val y = -TextBuilder.CHAR_HEIGHT.toFloat() - 40f

        textRenderer.bind()
        textRenderer.draw("FPS: ${1000 / frameTimeMs.coerceIn(1, 1000)}", x, y, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("Frame time: ${frameTimeMs}ms", x, y - 40f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("Zoom: " + orthographicCamera.getZoom(), x, y - 80f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("x: " + orthographicCamera.getPositionX(), x, y - 120f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("y: " + orthographicCamera.getPositionY(), x, y - 160f, DEBUG_INFO_SCALE, debugInfoCamera, color)
    }

    private suspend fun swapBuffers(visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            spatialGridInstance.tripleBuffer.swap()
            spatialGridInstance.inputTripleBuffer.swap()
        }
        onRenderGlContextExecutor.eglSwapBuffers()
    }

}