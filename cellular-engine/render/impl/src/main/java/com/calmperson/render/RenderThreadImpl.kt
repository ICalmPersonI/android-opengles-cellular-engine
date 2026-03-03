package com.calmperson.render

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.render.api.RenderThread
import com.calmperson.render.native_ops.api.TextBuilder
import com.calmperson.simulation.api.simulation.SimulationProvider
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

class RenderThreadImpl(
    private val glContextExecutor: OnRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator,
    private val orthographicCamera: OrthographicCamera,
    private val debugInfoCamera: OrthographicCamera,

    private val textBuilder: TextBuilder,

    private val simulationProvider: SimulationProvider
) : RenderThread {

    private companion object {
        private val TILE_SIZE: TileSize = TileSize(256)
        private const val COLOR_LUT_TEXTURE_WIDTH = 256
        private const val COLOR_LUT_TEXTURE_HEIGHT = 1

        private const val MAX_TEXT_LENGTH = 1024

        private const val DEBUG_INFO_SCALE = 2f
    }

    private val gl3: Gl3 = glObjectAllocator.getGl3Object()

    private val lookupColorTexture = LookupColorTexture(
        texture = glObjectAllocator.createTexture(
            COLOR_LUT_TEXTURE_WIDTH, COLOR_LUT_TEXTURE_HEIGHT,
            Texture.InternalFormat.GL_RGBA8UI, Texture.Format.GL_RGBA_INTEGER
        )
    )

    private val simulationRenderer = SimulationRenderer(
        unitQuad = glObjectAllocator.createUnitQuad(),
        shaderProgram = loadShaderProgram(
            vertexPath = "/shaders/simulation_region_vertex.glsl",
            fragmentPath = "/shaders/simulation_region_fragment.glsl"
        )
    )

    private val simulationFrameRenderer = SimulationFrameRenderer(
        rectFrame = glObjectAllocator.createRectFrame(),
        shaderProgram = loadShaderProgram(
            vertexPath = "/shaders/simulation_frame_vertex.glsl",
            fragmentPath = "/shaders/simulation_frame_fragment.glsl"
        )
    )

    private val proceduralGridRenderer = ProceduralGridRenderer(
        fullScreenQuad = glObjectAllocator.createFullScreenQuad(),
        shaderProgram = loadShaderProgram(
            vertexPath = "/shaders/procedural_grid_vertex.glsl",
            fragmentPath = "/shaders/procedural_grid_fragment.glsl"
        )
    )

    private val simulationInputBufferRenderer = SimulationInputBufferRenderer(
        unitQuad = glObjectAllocator.createUnitQuad(),
        shaderProgram = loadShaderProgram(
            vertexPath = "/shaders/simulation_region_vertex.glsl",
            fragmentPath = "/shaders/simulation_region_fragment.glsl"
        ),
        texture = glObjectAllocator.createTexture(
            TILE_SIZE.size, TILE_SIZE.size,
            Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
        )
    )

    private val textRenderer = TextRenderer(
        unitQuad = glObjectAllocator.createUnitQuad(),
        shaderProgram = loadShaderProgram(
            vertexPath = "/shaders/text_vertex.glsl",
            fragmentPath = "/shaders/text_fragment.glsl"
        ),
        textBuilder = textBuilder,
        texture = glObjectAllocator.createTexture(
            width = MAX_TEXT_LENGTH,
            height = TextBuilder.CHAR_HEIGHT,
            internalFormat = Texture.InternalFormat.GL_R8UI,
            format = Texture.Format.GL_RED_INTEGER
        )
    )

    private val isRunning = AtomicBoolean(false)
    private var job: Job? = null

    private var frameTimeMs: Long = 0

    private var isSimulationFramesEnabled = true

    override fun start() {
        isRunning.set(true)
        job = glContextExecutor.run {

            while (isRunning.get()) {

                frameTimeMs = measureTimeMillis {
                    gl3.glClear()

                    val visibleTilesBounds = orthographicCamera.getVisibleTiles(TILE_SIZE.size)
                    val visibleSimulations = simulationProvider.simulationBoundsProvider.get(visibleTilesBounds)

                    drawSimulations(visibleSimulations)
                    drawSimulationInputBuffers(visibleTilesBounds, visibleSimulations)
                    if (isSimulationFramesEnabled) {
                        drawSimulationFrames(visibleSimulations, Color.WHITE)
                    }
                    proceduralGridRenderer.draw(orthographicCamera, Color.WHITE, TILE_SIZE.size)

                    drawDebugInfo(Color.WHITE)

                    swapBuffers(visibleSimulations)

                    orthographicCamera.update()
                    debugInfoCamera.update()

                    glContextExecutor.eglSwapBuffers()
                }

                yield()
            }
        }
    }

    override fun destroy() {
        isRunning.set(false)
        runBlocking {
            job?.cancelAndJoin()
        }

        glContextExecutor.runBlocking {
            orthographicCamera.destroy()
            debugInfoCamera.destroy()

            simulationRenderer.dispose()
            simulationFrameRenderer.dispose()
            proceduralGridRenderer.dispose()
            textRenderer.dispose()
        }

        glContextExecutor.destroy()
    }

    override suspend fun resize(width: Int, height: Int): Unit = withContext(glContextExecutor.dispatcher) {
        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())

        orthographicCamera.setToOrtho(width.toFloat(), height.toFloat())
        orthographicCamera.setPosition(0f, 0f)
        orthographicCamera.update()

        debugInfoCamera.setToOrtho(width.toFloat(), height.toFloat())
        debugInfoCamera.setPosition(width / 2f, -(height / 2f))
        debugInfoCamera.update()
    }

    override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(glContextExecutor.dispatcher) {
        return@withContext orthographicCamera.screenToWorld(screenX, screenY)
    }

    override suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(glContextExecutor.dispatcher) {
        orthographicCamera.move(deltaX, deltaY)
    }

    override suspend fun moveTo(x: Int, y: Int) = withContext(glContextExecutor.dispatcher) {
        orthographicCamera.setPosition(x.toFloat(), y.toFloat())
    }

    override suspend fun disableSimulationFrames() = withContext(glContextExecutor.dispatcher) {
        isSimulationFramesEnabled = false
    }

    override suspend fun enableSimulationFrames() = withContext(glContextExecutor.dispatcher) {
        isSimulationFramesEnabled = true
    }

    override suspend fun zoom(scaleFactor: Float): Unit = withContext(glContextExecutor.dispatcher) {
        orthographicCamera.zoom(scaleFactor)
    }

    override suspend fun getZoom(): Float = withContext(glContextExecutor.dispatcher) {
        return@withContext orthographicCamera.getZoom()
    }

    private suspend fun drawSimulations(visibleSimulations: List<SimulationBounds>) {
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.id) ?: continue

            val cellStateColorTable = simulation.spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.updateColorLookupTexture(colors)

            val tripleBuffer = simulation.spatialGridInstance.tripleBuffer
            val active = tripleBuffer.getActiveBuffer()
            simulationRenderer.draw(bounds, active, orthographicCamera, lookupColorTexture, TILE_SIZE.size)
        }

    }

    private suspend fun drawSimulationInputBuffers(visibleTileBounds: IntArray, visibleSimulations: List<SimulationBounds>) {
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.id) ?: continue

            val cellStateColorTable = simulation.spatialGridInstance.cellStateColorTable
            val colors = cellStateColorTable.getColors()
            lookupColorTexture.updateColorLookupTexture(colors)

            val tripleBuffer = simulation.spatialGridInstance.inputTripleBuffer
            val active = tripleBuffer.getActiveBuffer()
            simulationInputBufferRenderer.draw(visibleTileBounds, bounds, orthographicCamera, active, lookupColorTexture, TILE_SIZE)
        }

    }

    private suspend fun drawSimulationFrames(visibleSimulations: List<SimulationBounds>, lineColor: Color) {
        for (bounds in visibleSimulations) {
            simulationFrameRenderer.draw(bounds, orthographicCamera, lineColor, TILE_SIZE.size)
        }
    }

    private suspend fun drawDebugInfo(color: Color) {
        val x = 10f
        val y = -TextBuilder.CHAR_HEIGHT.toFloat() - 40f

        textRenderer.bind()
        textRenderer.draw("FPS: ${1000 / frameTimeMs.coerceIn(1, 1000)}", x, y, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("Frame time: ${frameTimeMs}ms", x, y - 40f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("Zoom: " + orthographicCamera.getZoom(), x, y - 80f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("x: " + orthographicCamera.getPositionX(), x, y - 120f, DEBUG_INFO_SCALE, debugInfoCamera, color)
        textRenderer.draw("y: " + orthographicCamera.getPositionY(), x, y - 160f, DEBUG_INFO_SCALE, debugInfoCamera, color)
    }

    private suspend fun swapBuffers(visibleSimulations: List<SimulationBounds>) {
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.id) ?: continue

            simulation.spatialGridInstance.tripleBuffer.swap()
            simulation.spatialGridInstance.inputTripleBuffer.swap()
        }
    }

    private fun loadShaderProgram(vertexPath: String, fragmentPath: String): ShaderProgram {
        val vertexCode = readResourceFile(vertexPath)
        val fragmentCode = readResourceFile(fragmentPath)
        return glObjectAllocator.createShaderProgram(vertexCode, fragmentCode)
    }

    private fun readResourceFile(path: String): String {
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        return resource.readText()
    }
}