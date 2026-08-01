package com.calmperson.renderer

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.native_ops.api.TextBuilder
import com.calmperson.renderer.renderer.procedural_grid.ProceduralGridRenderer
import com.calmperson.renderer.renderer.spatial_grid.SpatialGridRenderer
import com.calmperson.renderer.renderer.spatial_grid_frame.SpatialGridFrameRenderer
import com.calmperson.renderer.renderer.spatial_grid_input_buffer.SpatialGridInputBufferRenderer
import com.calmperson.renderer.renderer.text.TextRenderer
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.tinylog.kotlin.Logger
import kotlin.system.measureTimeMillis

internal class CellularFieldRendererImpl(
    private val onRenderGlContext: OnRenderGlContext,
    private val onRenderGlContextScope: OnRenderGlContextScope,
    private val deferredDeletionQueue: DeferredDeletionQueue,
    private val glObjectFactory: GlObjectFactory,
    private val worldCamera: OrthographicCamera,
    private val debugCamera: OrthographicCamera,

    private val spatialGridInstanceProvider: SpatialGridInstanceProvider,
    private val spatialGridBoundsProvider: SpatialGridBoundsProvider,

    private val lookupColorTexture: LookupColorTexture,
    private val proceduralGridRenderer: ProceduralGridRenderer,
    private val spatialGridRenderer: SpatialGridRenderer,
    private val spatialGridFrameRenderer: SpatialGridFrameRenderer,
    private val spatialGridInputBufferRenderer: SpatialGridInputBufferRenderer,
    private val textRenderer: TextRenderer,

    private val tileSize: TileSize,

    private val contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
) : CellularFieldRenderer {

    private companion object {
        private const val DEBUG_INFO_TEXT_SCALE = 2f
    }

    private val gl3: Gl3 = glObjectFactory.getGl3Object()

    private var job: Job? = null

    private var frameTimeMs: Long = 0

    private var isSpatialGridFramesEnabled = true
    private var isGridEnabled = true
    private var isDebugInformationEnabled = true

    override fun start() {
        job = onRenderGlContextScope.launch {
            while (isActive) {

                frameTimeMs = measureTimeMillis {
                    gl3.glClear()

                    val visibleTilesBounds = worldCamera.getVisibleTiles(tileSize.size)
                    val visibleGrids = spatialGridBoundsProvider.get(visibleTilesBounds)

                    drawSpatialGrids(visibleGrids)
                    drawSpatialGridInputBuffers(visibleTilesBounds, visibleGrids)
                    if (isSpatialGridFramesEnabled) {
                        drawSpatialGridFrames(visibleGrids, Color.WHITE)
                    }
                    if (isGridEnabled) {
                        proceduralGridRenderer.draw(worldCamera, Color.WHITE, tileSize.size)
                    }
                    if (isDebugInformationEnabled) {
                        drawDebugInfo(Color.WHITE)
                    }

                    swapBuffers(visibleGrids)

                    if (!onRenderGlContext.eglSwapBuffers()) {
                        contextStatusSharedFlow.emit(GlContextStatus.Lost)
                    }

                    worldCamera.update()
                    debugCamera.update()

                    deferredDeletionQueue.flush()
                }

                yield()
            }
        }
    }

    override suspend fun stop() {
        job?.cancelAndJoin()
    }

    override suspend fun release() {
        job?.cancelAndJoin()

        worldCamera.destroy()
        debugCamera.destroy()

        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OnRender, *spatialGridRenderer.release())
        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OnRender, *spatialGridFrameRenderer.release())
        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OnRender, *proceduralGridRenderer.release())
        deferredDeletionQueue.enqueue(DeferredDeletionQueue.QueueType.OnRender, *textRenderer.release())

        Logger.info { "Has been released." }
    }

    override suspend fun resize(width: Int, height: Int): Unit = withContext(onRenderGlContextScope.coroutineContext) {
        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())

        worldCamera.setToOrtho(width.toFloat(), height.toFloat())
        worldCamera.setPosition(0f, 0f)
        worldCamera.update()

        debugCamera.setToOrtho(width.toFloat(), height.toFloat())
        debugCamera.setPosition(width / 2f, -(height / 2f))
        debugCamera.update()
    }

    override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(onRenderGlContextScope.coroutineContext) {
        return@withContext worldCamera.screenToWorld(screenX, screenY)
    }

    override suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(onRenderGlContextScope.coroutineContext) {
        worldCamera.move(deltaX, deltaY)
    }

    override suspend fun moveTo(x: Int, y: Int) = withContext(onRenderGlContextScope.coroutineContext) {
        worldCamera.setPosition(x.toFloat(), y.toFloat())
    }

    override suspend fun zoom(scaleFactor: Float): Unit = withContext(onRenderGlContextScope.coroutineContext) {
        worldCamera.zoom(scaleFactor)
    }

    override suspend fun enableSpatialGridFrames(enabled: Boolean) = withContext(onRenderGlContextScope.coroutineContext) {
        isSpatialGridFramesEnabled = enabled
    }

    override suspend fun enableGrid(enabled: Boolean) = withContext(onRenderGlContextScope.coroutineContext) {
        isGridEnabled = enabled
    }

    override suspend fun enableDebugInformation(enabled: Boolean) = withContext(onRenderGlContextScope.coroutineContext) {
        isDebugInformationEnabled = enabled
    }

    override suspend fun getZoom(): Float = withContext(onRenderGlContextScope.coroutineContext) {
        return@withContext worldCamera.getZoom()
    }

    private fun drawSpatialGrids(visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            val cellStateColorTable = spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val front = spatialGridInstance.spatialGridDoubleBufferView.getFrontBuffer()
            spatialGridRenderer.draw(bounds, front, worldCamera, lookupColorTexture, tileSize.size)
        }

    }

    private fun drawSpatialGridInputBuffers(visibleTileBounds: IntArray, visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            val cellStateColorTable = spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val front = spatialGridInstance.inputDoubleBufferView.getFrontBuffer()
            spatialGridInputBufferRenderer.draw(visibleTileBounds, bounds, worldCamera, front, lookupColorTexture, tileSize)
        }

    }

    private fun drawSpatialGridFrames(visibleGrids: List<SpatialGridBounds>, lineColor: Color) {
        for (bounds in visibleGrids) {
            spatialGridFrameRenderer.draw(bounds, worldCamera, lineColor, tileSize.size)
        }
    }

    private fun drawDebugInfo(color: Color) {
        val x = 10f
        val y = -TextBuilder.CHAR_HEIGHT.toFloat() - 40f

        textRenderer.bind()
        textRenderer.draw("FPS: ${1000 / frameTimeMs.coerceIn(1, 1000)}", x, y, DEBUG_INFO_TEXT_SCALE, debugCamera, color)
        textRenderer.draw("Frame time: ${frameTimeMs}ms", x, y - 40f, DEBUG_INFO_TEXT_SCALE, debugCamera, color)
        textRenderer.draw("Zoom: " + worldCamera.getZoom(), x, y - 80f, DEBUG_INFO_TEXT_SCALE, debugCamera, color)
        textRenderer.draw("x: " + worldCamera.getPositionX(), x, y - 120f, DEBUG_INFO_TEXT_SCALE, debugCamera, color)
        textRenderer.draw("y: " + worldCamera.getPositionY(), x, y - 160f, DEBUG_INFO_TEXT_SCALE, debugCamera, color)
    }

    private suspend fun swapBuffers(visibleGrids: List<SpatialGridBounds>) {
        for (bounds in visibleGrids) {
            val spatialGridInstance = spatialGridInstanceProvider.get(bounds.id) ?: continue

            spatialGridInstance.spatialGridDoubleBufferView.swap()
            spatialGridInstance.inputDoubleBufferView.swap()
        }
    }

}