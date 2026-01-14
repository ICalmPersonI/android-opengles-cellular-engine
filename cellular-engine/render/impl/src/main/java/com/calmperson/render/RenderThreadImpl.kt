package com.calmperson.render

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.api.core.scene.SimulationBoundsProvider
import com.calmperson.api.core.simulation.SimulationProvider
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.geomenty.RectFrame
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.render_entry_point.ProceduralGridRenderer
import com.calmperson.api.gl.render_entry_point.SimulationFrameRenderer
import com.calmperson.api.gl.render_entry_point.SimulationRenderer
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.render.api.RenderThread
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlin.system.measureTimeMillis

public class RenderThreadImpl(
    private val openGlContextExecutor: OnRenderGlContextExecutor,
    private val orthographicCamera: OrthographicCamera,

    private val simulationRenderer: SimulationRenderer,
    private val simulationFrameRenderer: SimulationFrameRenderer,
    private val proceduralGridRenderer: ProceduralGridRenderer,

    private val fullscreenQuad: Lazy<FullscreenQuad>,
    private val unitQuad: Lazy<UnitQuad>,
    private val rectFrame: Lazy<RectFrame>,
    private val shaderCompiler: (vertexShaderStr: String, fragmentShaderStr: String) -> ShaderProgram,

    private val fenceFactory: () -> Fence,

    private val simulationProvider: SimulationProvider,
    private val simulationBoundsProvider: SimulationBoundsProvider,
) : RenderThread {

    private companion object {
        private const val BASE_FRAME_TIME = 10L
    }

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

    private val isRunning = AtomicBoolean(false)
    private var job: Job? = null

    public override fun start() {
        isRunning.set(true)
        job = openGlContextExecutor.run {

            while (isRunning.get()) {
                Gl3.checkCurrentContext()

                val millis = measureTimeMillis {
                    Gl3.glClear()

                    val visibleChunkBounds = orthographicCamera.getVisibleChunksBounds()
                    val visibleSimulations = simulationBoundsProvider.get(visibleChunkBounds)

                    unitQuad.value.bind()
                    simulationRegionShaderProgram.bind()
                    drawSimulations(visibleChunkBounds, visibleSimulations)

                    rectFrame.value.bind()
                    simulationFrameShaderProgram.bind()
                    drawSimulationFrames(visibleSimulations, Color.WHITE)

                    fullscreenQuad.value.bind()
                    proceduralGridShaderProgram.bind()
                    drawProceduralGrid(Color.WHITE)

                    swapBuffers(visibleSimulations)

                    orthographicCamera.update()
                }

                delay(BASE_FRAME_TIME)

                openGlContextExecutor.eglSwapBuffers()

                /*
                val fence = fenceFactory.invoke()
                fence.isComplete(BASE_FRAME_TIME)
                fence.destroy()

                 */
            }
        }
    }

    public override fun destroy() {
        isRunning.set(false)
        runBlocking {
            job?.cancelAndJoin()
        }

        orthographicCamera.destroy()

        fullscreenQuad.value.destroy()
        unitQuad.value.destroy()
        rectFrame.value.destroy()

        simulationRegionShaderProgram.destroy()
        simulationFrameShaderProgram.destroy()
        proceduralGridShaderProgram.destroy()

        simulationRenderer.destroy()
        simulationFrameRenderer.destroy()
        proceduralGridRenderer.destroy()

        openGlContextExecutor.destroy()
    }

    public override suspend fun resize(width: Int, height: Int): Unit = withContext(openGlContextExecutor.dispatcher) {
        Gl3.glViewport(width.toFloat(), height.toFloat())
        orthographicCamera.setToOrtho(width.toFloat(), height.toFloat())
        orthographicCamera.setPosition(0f, 0f)
        orthographicCamera.update()
    }

    public override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(openGlContextExecutor.dispatcher) {
        return@withContext orthographicCamera.screenToWorld(screenX, screenY)
    }

    public override suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(openGlContextExecutor.dispatcher) {
        orthographicCamera.move(deltaX, deltaY)
    }

    public override suspend fun zoom(scaleFactor: Float): Unit = withContext(openGlContextExecutor.dispatcher) {
        orthographicCamera.zoom(scaleFactor)
    }

    public override suspend fun getZoom(): Float = withContext(openGlContextExecutor.dispatcher) {
        return@withContext orthographicCamera.getZoom()
    }

    private suspend fun drawSimulations(visibleChunkBounds: IntArray, visibleSimulations: List<SimulationBounds>) {
        val (minChunkX, maxChunkX, minChunkY, maxChunkY) = visibleChunkBounds
        for (bounds in visibleSimulations) {
            val simulation = simulationProvider.get(bounds.simulationId)
            if (simulation == null) continue

            val colors = simulation.cellStateRegistry.getRawColors()
            val tripleBuffer = simulation.spatialGridTripleBuffer
            val active = tripleBuffer.getActiveBuffer()

            val widthInChunks = bounds.width
            val heightInChunks = bounds.height

            val minChunkX  = max(minChunkX - bounds.left, 0)
            val maxChunkX  = min(maxChunkX - bounds.left, widthInChunks - 1)
            val minChunkY  = max(minChunkY - bounds.bottom, 0)
            val maxChunkY  = min(maxChunkY - bounds.bottom, heightInChunks - 1)

            simulationRenderer.draw(
                orthographicCamera, unitQuad.value, simulationRegionShaderProgram,
                active.getSrcTextureHandle(),
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                active.totalWidth, active.totalHeight,
                colors
            )

        }

    }

    private fun drawSimulationFrames(visibleSimulations: List<SimulationBounds>, lineColor: Color) {
        for (bounds in visibleSimulations) {
            simulationFrameRenderer.draw(
                orthographicCamera, rectFrame.value, simulationFrameShaderProgram,
                bounds.left, bounds.right, bounds.top, bounds.bottom,
                lineColor
            )
        }
    }

    private fun drawProceduralGrid(lineColor: Color) {
        proceduralGridRenderer.draw(
            orthographicCamera,
            fullscreenQuad.value, proceduralGridShaderProgram,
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