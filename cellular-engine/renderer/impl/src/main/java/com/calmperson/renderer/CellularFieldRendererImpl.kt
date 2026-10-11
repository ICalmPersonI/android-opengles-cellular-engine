package com.calmperson.renderer

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.coroutine_scope.GlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.renderer.renderer.procedural_grid.ProceduralGridRenderer
import com.calmperson.renderer.renderer.spatial_grid.SpatialGridRenderer
import com.calmperson.renderer.renderer.spatial_grid_frame.SpatialGridFrameRenderer
import com.calmperson.renderer.renderer.spatial_grid_input_buffer.SpatialGridInputBufferRenderer
import com.calmperson.renderer.renderer.text.Font16x16.FONT_16x16_HEIGHT
import com.calmperson.renderer.renderer.text.TextRenderer
import com.calmperson.spatial_grid.api.SpatialGridContext
import com.calmperson.spatial_grid.api.SpatialGridProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import org.tinylog.kotlin.Logger
import kotlin.math.max

internal class CellularFieldRendererImpl(
    private val onRenderGlContext: OnRenderGlContext,
    private val onRenderGlContextScope: OnRenderGlContextScope,
    private val glObjectFactory: GlObjectFactory,
    private val worldCamera: OrthographicCamera,
    private val debugCamera: OrthographicCamera,

    private val spatialGridProvider: SpatialGridProvider,

    private val lookupColorTexture: LookupColorTexture,
    private val proceduralGridRenderer: ProceduralGridRenderer,
    private val spatialGridRenderer: SpatialGridRenderer,
    private val spatialGridFrameRenderer: SpatialGridFrameRenderer,
    private val spatialGridInputBufferRenderer: SpatialGridInputBufferRenderer,
    private val textRenderer: TextRenderer,

    private val contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
) : CellularFieldRenderer {

    private companion object {
        private const val DEBUG_INFO_TEXT_SCALE = 2f
    }

    private val gl3: Gl3 = glObjectFactory.getGl3()

    private var frameTimeMs: Long = 0

    private var isCameraGridEnabled = true
    private var isDebugInformationEnabled = true
    private val visibleTilesBoundsBuffer = intArrayOf(0, 0, 0, 0)

    override fun start() = onRenderGlContextScope.startMainLoop {
        val startTime = System.currentTimeMillis()

        gl3.glClear()

        val context = spatialGridProvider.get()
        worldCamera.getVisibleTiles(context.size.tileSize, visibleTilesBoundsBuffer)

        drawSpatialGrid(context)
        drawSpatialGridInputBuffer(context)
        drawSpatialGridFrame(context, Color.LIGHT_GRAY)
        if (isCameraGridEnabled) {
            proceduralGridRenderer.draw(worldCamera, Color.LIGHT_GRAY, context.size.tileSize)
        }
        if (isDebugInformationEnabled) {
            drawDebugInfo(Color.WHITE)
        }

        swapBuffers(context)

        val maxZoom = calculateMaxZoom(context)
        worldCamera.setMaxZoom(maxZoom)

        val bounds = context.bounds
        val minX = (bounds.minTileX * context.size.tileSize).toFloat()
        val minY = (bounds.minTileY * context.size.tileSize).toFloat()
        val maxX = ((bounds.maxTileX + 1) * context.size.tileSize).toFloat()
        val maxY = ((bounds.maxTileY + 1) * context.size.tileSize).toFloat()
        worldCamera.setBounds(minX, minY, maxX, maxY)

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

    override suspend fun moveCamera(deltaX: Float, deltaY: Float): Unit = onRenderGlContextScope.execute {
        worldCamera.move(deltaX, deltaY)
    }

    override suspend fun moveTo(x: Int, y: Int): Unit = onRenderGlContextScope.execute {
        worldCamera.setPosition(x.toFloat(), y.toFloat())
    }

    override suspend fun setZoom(value: Float) = onRenderGlContextScope.execute {
        worldCamera.setZoom(value)
    }

    override suspend fun zoom(scaleFactor: Float): Float = onRenderGlContextScope.execute {
        return@execute worldCamera.zoom(scaleFactor)
    }

    override suspend fun enableCameraGrid(enabled: Boolean): Unit = onRenderGlContextScope.execute {
        isCameraGridEnabled = enabled
    }

    override suspend fun enableDebugInformation(enabled: Boolean): Unit = onRenderGlContextScope.execute {
        isDebugInformationEnabled = enabled
    }

    override suspend fun getZoom(): Float = onRenderGlContextScope.execute {
        return@execute worldCamera.getZoom()
    }

    private fun drawSpatialGrid(context: SpatialGridContext) {
        val colors = context.colors
        lookupColorTexture.update(colors)

        val front = context.spatialGridTripleBufferView.getFrontBuffer()
        spatialGridRenderer.draw(
            bounds = context.bounds,
            spatialGrid = front,
            orthographicCamera = worldCamera,
            lookupColorTexture = lookupColorTexture,
            tileSize = context.size.tileSize
        )
    }

    private fun drawSpatialGridInputBuffer(context: SpatialGridContext) {
        val colors = context.colors
        lookupColorTexture.update(colors)

        val front = context.inputDoubleBufferView.getFrontBuffer()
        spatialGridInputBufferRenderer.draw(
            visibleTileBounds = visibleTilesBoundsBuffer,
            bounds = context.bounds,
            orthographicCamera = worldCamera,
            inputBuffer = front,
            lookupColorTexture = lookupColorTexture,
            tileSize = context.size.tileSize
        )
    }

    private fun drawSpatialGridFrame(context: SpatialGridContext, lineColor: Color) {
        spatialGridFrameRenderer.draw(
            bounds = context.bounds,
            orthographicCamera = worldCamera,
            lineColor = lineColor,
            tileSize = context.size.tileSize
        )
    }

    private val debugText = StringBuilder()

    private fun drawDebugInfo(color: Color) {
        val x = 10f
        val y = -FONT_16x16_HEIGHT.toFloat() - 40f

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

    private fun swapBuffers(instance: SpatialGridContext) {
        instance.spatialGridTripleBufferView.swap()
        instance.inputDoubleBufferView.swap()
    }

    private fun calculateMaxZoom(spatialGridContext: SpatialGridContext): Float {
        val spatialGridSize = spatialGridContext.size.length

        val viewportWidth = worldCamera.getViewportWidth()
        val viewportHeight = worldCamera.getViewportHeight()

        val maxZoomX = spatialGridSize / viewportWidth
        val maxZoomY = spatialGridSize / viewportHeight

        return max(maxZoomX, maxZoomY) * 1.1f
    }

}