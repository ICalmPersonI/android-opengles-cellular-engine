package com.calmperson.renderer

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.coroutine_scope.GlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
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
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.tile.TileSize
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.flow.MutableSharedFlow
import org.tinylog.kotlin.Logger

internal class CellularFieldRendererImpl(
    private val onRenderGlContext: OnRenderGlContext,
    private val onRenderGlContextScope: OnRenderGlContextScope,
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

    private val gl3: Gl3 = glObjectFactory.getGl3()

    private var frameTimeMs: Long = 0

    private var isSpatialGridFramesEnabled = true
    private var isGridEnabled = true
    private var isDebugInformationEnabled = true

    private val boundsBuffer = ObjectArrayList<SpatialGridBounds>()
    private val instancesBuffer = ObjectArrayList<SpatialGridInstance>()
    private val visibleTilesBoundsBuffer = intArrayOf(0, 0, 0, 0)

    override fun start() = onRenderGlContextScope.startMainLoop {
        val startTime = System.currentTimeMillis()

        gl3.glClear()

        boundsBuffer.clear()
        instancesBuffer.clear()

        worldCamera.getVisibleTiles(tileSize.size, visibleTilesBoundsBuffer)
        val (minX, maxX, minY, maxY) = visibleTilesBoundsBuffer
        spatialGridBoundsProvider.get(minX, minY, maxX, maxY, boundsBuffer)

        getSpatialGridInstances()

        drawSpatialGrids()
        drawSpatialGridInputBuffers(visibleTilesBoundsBuffer)
        if (isSpatialGridFramesEnabled) {
            drawSpatialGridFrames(Color.WHITE)
        }
        if (isGridEnabled) {
            proceduralGridRenderer.draw(worldCamera, Color.WHITE, tileSize.size)
        }
        if (isDebugInformationEnabled) {
            drawDebugInfo(Color.WHITE)
        }

        swapBuffers()

        worldCamera.update()
        debugCamera.update()

        val result = onRenderGlContext.eglSwapBuffers()

        val endTime = System.currentTimeMillis()

        frameTimeMs = endTime - startTime

        if (!result) {
            contextStatusSharedFlow.tryEmit(GlContextStatus.Lost)
        }

        val loopStatus = if (result) {
            GlContextScope.MainLoopStatus.Ok
        } else {
            GlContextScope.MainLoopStatus.Interrupt
        }

        return@startMainLoop loopStatus
    }

    override suspend fun stop() {
        onRenderGlContextScope.stopMainLoop()
    }

    override suspend fun release() {
        onRenderGlContextScope.stopMainLoop()

        boundsBuffer.clear()
        instancesBuffer.clear()

        worldCamera.destroy()
        debugCamera.destroy()

        onRenderGlContextScope.deferredDeletionQueue.enqueue(*spatialGridRenderer.release())
        onRenderGlContextScope.deferredDeletionQueue.enqueue(*spatialGridFrameRenderer.release())
        onRenderGlContextScope.deferredDeletionQueue.enqueue(*proceduralGridRenderer.release())
        onRenderGlContextScope.deferredDeletionQueue.enqueue(*textRenderer.release())

        Logger.info { "Has been released." }
    }

    override suspend fun resize(width: Int, height: Int): Unit = onRenderGlContextScope.execute {
        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())

        worldCamera.setToOrtho(width.toFloat(), height.toFloat())
        worldCamera.setPosition(0f, 0f)
        worldCamera.update()

        debugCamera.setToOrtho(width.toFloat(), height.toFloat())
        debugCamera.setPosition(width / 2f, -(height / 2f))
        debugCamera.update()
    }

    override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = onRenderGlContextScope.execute {
        return@execute worldCamera.screenToWorld(screenX, screenY)
    }

    override suspend fun move(deltaX: Float, deltaY: Float): Unit = onRenderGlContextScope.execute {
        worldCamera.move(deltaX, deltaY)
    }

    override suspend fun moveTo(x: Int, y: Int): Unit = onRenderGlContextScope.execute {
        worldCamera.setPosition(x.toFloat(), y.toFloat())
    }

    override suspend fun zoom(scaleFactor: Float): Float = onRenderGlContextScope.execute {
        return@execute worldCamera.zoom(scaleFactor)
    }

    override suspend fun enableSpatialGridFrames(enabled: Boolean): Unit = onRenderGlContextScope.execute {
        isSpatialGridFramesEnabled = enabled
    }

    override suspend fun enableGrid(enabled: Boolean): Unit = onRenderGlContextScope.execute {
        isGridEnabled = enabled
    }

    override suspend fun enableDebugInformation(enabled: Boolean): Unit = onRenderGlContextScope.execute {
        isDebugInformationEnabled = enabled
    }

    override suspend fun isInViewport(spatialGridBoundsId: Long): Boolean = onRenderGlContextScope.execute {
        val size = boundsBuffer.size

        var i = 0
        while (i < size) {
            val bounds = boundsBuffer[i++]
            if (bounds.id == spatialGridBoundsId) return@execute true
        }

        return@execute false
    }

    override suspend fun getZoom(): Float = onRenderGlContextScope.execute {
        return@execute worldCamera.getZoom()
    }

    private fun getSpatialGridInstances() {
        val m = boundsBuffer.size

        var readIndex = 0
        var writeIndex = 0

        while (readIndex < m) {
            val bounds = boundsBuffer[readIndex++]
            val instance = spatialGridInstanceProvider.get(bounds.id)

            if (instance != null) {
                instancesBuffer.add(instance)
                boundsBuffer[writeIndex++] = bounds
            }
        }

        boundsBuffer.size(writeIndex)
    }

    private fun drawSpatialGrids() {
        val size = instancesBuffer.size

        var i = 0
        while (i < size) {
            val instance = instancesBuffer[i]
            val bounds = boundsBuffer[i]

            val cellStateColorTable = instance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val front = instance.spatialGridTripleBufferView.getFrontBuffer()
            spatialGridRenderer.draw(bounds, front, worldCamera, lookupColorTexture, tileSize.size)

            i++
        }

    }

    private fun drawSpatialGridInputBuffers(visibleTileBounds: IntArray) {
        val size = instancesBuffer.size

        var i = 0
        while (i < size) {
            val instance = instancesBuffer[i]
            val bounds = boundsBuffer[i]

            val cellStateColorTable = instance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.update(colors)

            val front = instance.inputDoubleBufferView.getFrontBuffer()
            spatialGridInputBufferRenderer.draw(visibleTileBounds, bounds, worldCamera, front, lookupColorTexture, tileSize)

            i++
        }

    }

    private fun drawSpatialGridFrames(lineColor: Color) {
        val size = boundsBuffer.size

        var i = 0
        while (i < size) {
            val bounds = boundsBuffer[i++]
            spatialGridFrameRenderer.draw(bounds, worldCamera, lineColor, tileSize.size)
        }
    }

    private val debugText = StringBuilder()

    private fun drawDebugInfo(color: Color) {
        val x = 10f
        val y = -TextBuilder.CHAR_HEIGHT.toFloat() - 40f

        textRenderer.bind()

        debugText.setLength(0)
        textRenderer.draw(
            debugText
                .append("FPS: ")
                .append(1000 / frameTimeMs.coerceIn(1, 1000))
                .toString(),
            x, y, DEBUG_INFO_TEXT_SCALE, debugCamera, color
        )

        debugText.setLength(0)
        textRenderer.draw(
            debugText
                .append("Frame time: ")
                .append(frameTimeMs)
                .append("ms")
                .toString(),
            x, y - 40f, DEBUG_INFO_TEXT_SCALE, debugCamera, color
        )

        debugText.setLength(0)
        textRenderer.draw(
            debugText
                .append("Zoom: ")
                .append(worldCamera.getZoom())
                .toString(),
            x, y - 80f, DEBUG_INFO_TEXT_SCALE, debugCamera, color
        )

        debugText.setLength(0)
        textRenderer.draw(
            debugText
                .append("x: ")
                .append(worldCamera.getPositionX())
                .toString(),
            x, y - 120f, DEBUG_INFO_TEXT_SCALE, debugCamera, color
        )

        debugText.setLength(0)
        textRenderer.draw(
            debugText
                .append("y: ")
                .append(worldCamera.getPositionY())
                .toString(),
            x, y - 160f, DEBUG_INFO_TEXT_SCALE, debugCamera, color
        )
    }

    private fun swapBuffers() {
        val size = instancesBuffer.size

        var i = 0
        while (i < size) {
            val instance = instancesBuffer[i]
            instance.spatialGridTripleBufferView.swap()
            instance.inputDoubleBufferView.swap()

            i++
        }

    }

}