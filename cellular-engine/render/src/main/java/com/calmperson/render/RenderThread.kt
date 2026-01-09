package com.calmperson.render

import com.calmperson.api.render.Color
import com.calmperson.api.render.open_gl.OpenGlContext
import com.calmperson.api.render.open_gl.OrthographicCamera
import com.calmperson.api.render.geomenty.FullscreenQuad
import com.calmperson.api.render.open_gl.ShaderProgram
import com.calmperson.api.render.geomenty.RectFrame
import com.calmperson.api.render.geomenty.UnitQuad
import com.calmperson.api.render.open_gl.Gl3
import com.calmperson.api.render.render_entry_point.ProceduralGridRenderer
import com.calmperson.api.render.render_entry_point.SimulationFrameRenderer
import com.calmperson.api.scene.SimulationBoundsProvider
import com.calmperson.api.simulation.SimulationProvider
import com.calmperson.api.render.render_entry_point.SimulationRenderer
import com.calmperson.api.scene.SimulationBounds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutorService
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlin.system.measureTimeMillis

public class RenderThread(
    private val threadContext: Context,

    private val openGlContext: OpenGlContext,
    private val orthographicCamera: OrthographicCamera,

    private val simulationRenderer: SimulationRenderer,
    private val simulationFrameRenderer: SimulationFrameRenderer,
    private val proceduralGridRenderer: ProceduralGridRenderer,

    private val fullscreenQuad: FullscreenQuad,
    private val unitQuad: UnitQuad,
    private val rectFrame: RectFrame,
    private val shaderCompiler: (vertexShaderStr: String, fragmentShaderStr: String) -> ShaderProgram,

    private val simulationProvider: SimulationProvider,
    private val simulationBoundsProvider: SimulationBoundsProvider,
) {

    private companion object {
        private const val BASE_FRAME_TIME = 10L
    }

    public class Context(
        public val dispatcher: CoroutineDispatcher,
        public val executor: ExecutorService,
        public val scope: CoroutineScope,
        public val job: Job
    )

    public val dispatcher: CoroutineDispatcher
        get() = threadContext.dispatcher

    private val simulationRegionShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "/shaders/simulation_region_vertex.glsl",
            fragmentPath = "/shaders/simulation_region_fragment.glsl"
        )
    }
    private val simulationFrameShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "/shaders/simulation_frame_vertex.glsl",
            fragmentPath = "/shaders/simulation_frame_fragment.glsl"
        )
    }
    private val proceduralGridShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "/shaders/procedural_grid_vertex.glsl",
            fragmentPath = "/shaders/procedural_grid_fragment.glsl"
        )
    }

    private var loopJob: Job? = null
    private val isRunning: AtomicBoolean = AtomicBoolean(true)

    public fun start() {
        loopJob = threadContext.scope.launch {

            while (isRunning.get()) {
                Gl3.checkCurrentContext()

                val millis = measureTimeMillis {
                    Gl3.glClear()

                    val visibleChunkBounds = orthographicCamera.getVisibleChunksBounds()
                    val visibleSimulations = simulationBoundsProvider.get(visibleChunkBounds)

                    unitQuad.bind()
                    simulationRegionShaderProgram.bind()
                    drawSimulations(visibleChunkBounds, visibleSimulations)

                    rectFrame.bind()
                    simulationFrameShaderProgram.bind()
                    drawSimulationFrames(visibleSimulations, Color.WHITE)

                    fullscreenQuad.bind()
                    proceduralGridShaderProgram.bind()
                    drawProceduralGrid(Color.WHITE)

                    swapBuffers(visibleSimulations)

                    orthographicCamera.update()
                }
                delay(BASE_FRAME_TIME)

                openGlContext.eglSwapBuffers()

            }

        }
    }

    public fun destroy() {
        isRunning.set(false)
        runBlocking {
            loopJob?.cancelAndJoin()
        }

        orthographicCamera.destroy()

        fullscreenQuad.destroy()
        unitQuad.destroy()
        rectFrame.destroy()

        simulationRegionShaderProgram.destroy()
        simulationFrameShaderProgram.destroy()
        proceduralGridShaderProgram.destroy()

        simulationRenderer.destroy()
        simulationFrameRenderer.destroy()
        proceduralGridRenderer.destroy()

        openGlContext.destroy()
        with(threadContext) {
            runBlocking { job.cancelAndJoin() }
            executor.shutdown()
        }
    }

    public suspend fun resize(width: Int, height: Int): Unit = withContext(dispatcher) {
        Gl3.glViewport(width.toFloat(), height.toFloat())
        orthographicCamera.setToOrtho(width.toFloat(), height.toFloat())
        orthographicCamera.setPosition(0f, 0f)
        orthographicCamera.update()
    }

    public suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(dispatcher) {
        return@withContext orthographicCamera.screenToWorld(screenX, screenY)
    }

    public suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(dispatcher) {
        orthographicCamera.move(deltaX, deltaY)
    }

    public suspend fun zoom(scaleFactor: Float): Unit = withContext(dispatcher) {
        orthographicCamera.zoom(scaleFactor)
    }

    public suspend fun getZoom(): Float = withContext(dispatcher) {
        return@withContext orthographicCamera.getZoom()
    }


    private fun drawSimulations(visibleChunkBounds: IntArray, visibleSimulations: List<SimulationBounds>) {
        val (minChunkX, maxChunkX, minChunkY, maxChunkY) = visibleChunkBounds
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.simulationId)
            if (simulation == null) continue

            val colors = simulation.cellStateRegistry.getRawColors()
            val tripleBuffer = simulation.spatialGridTripleBuffer
            val spatialGrid = tripleBuffer.getActiveBuffer()

            val widthInChunks = bounds.width
            val heightInChunks = bounds.height

            val minChunkX   = max(minChunkX - bounds.left, 0)
            val maxChunkX  = min(maxChunkX - bounds.left, widthInChunks - 1)
            val minChunkY = max(minChunkY - bounds.bottom, 0)
            val maxChunkY  = min(maxChunkY - bounds.bottom, heightInChunks - 1)
            simulationRenderer.draw(
                orthographicCamera, unitQuad, simulationRegionShaderProgram, spatialGrid,
                bounds.left, bounds.bottom,
                minChunkX, maxChunkX, minChunkY, maxChunkY,
                colors
            )
        }

    }

    private fun drawSimulationFrames(visibleSimulations: List<SimulationBounds>, lineColor: Color) {
        for (bounds in visibleSimulations) {
            simulationFrameRenderer.draw(
                orthographicCamera, rectFrame, simulationFrameShaderProgram,
                bounds.left, bounds.right, bounds.top, bounds.bottom,
                lineColor
            )
        }
    }

    private fun drawProceduralGrid(lineColor: Color) {
        proceduralGridRenderer.draw(
            orthographicCamera,
            fullscreenQuad, proceduralGridShaderProgram,
            lineColor
        )
    }

    private fun swapBuffers(visibleSimulations: List<SimulationBounds>) {
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.simulationId)
            if (simulation == null) continue
            simulation.spatialGridTripleBuffer.swap()
        }

        simulationBoundsProvider.swapTripleBuffer()
    }

    private fun loadShaderProgram(vertexPath: String, fragmentPath: String): ShaderProgram {
        val vertexCode = readResourceFile(vertexPath)
        val fragmentCode = readResourceFile(fragmentPath)
        return shaderCompiler(vertexCode, fragmentCode)
    }

    private fun readResourceFile(path: String): String {
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        return resource.readText()
    }
}