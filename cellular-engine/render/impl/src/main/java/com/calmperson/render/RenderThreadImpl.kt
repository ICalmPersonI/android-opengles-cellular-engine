package com.calmperson.render

import com.calmperson.api.core.Constants.CHUNK_SIZE
import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.api.core.scene.SimulationBoundsProvider
import com.calmperson.api.core.simulation.SimulationProvider
import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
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
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlin.system.measureTimeMillis

public class RenderThreadImpl(
    private val glContextExecutor: OnRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator,
    private val orthographicCamera: OrthographicCamera,

    private val simulationRenderer: SimulationRenderer,
    private val simulationFrameRenderer: SimulationFrameRenderer,
    private val proceduralGridRenderer: ProceduralGridRenderer,

    private val simulationProvider: SimulationProvider,
    private val simulationBoundsProvider: SimulationBoundsProvider,
) : RenderThread {

    private companion object {

    }

    private val simulationRegionShaderProgram: ShaderProgram = loadShaderProgram(
        vertexPath = "/shaders/simulation_region_vertex.glsl",
        fragmentPath = "/shaders/simulation_region_fragment.glsl"
    )

    private val simulationFrameShaderProgram: ShaderProgram = loadShaderProgram(
        vertexPath = "/shaders/simulation_frame_vertex.glsl",
        fragmentPath = "/shaders/simulation_frame_fragment.glsl"
    )

    private val proceduralGridShaderProgram: ShaderProgram = loadShaderProgram(
        vertexPath = "/shaders/procedural_grid_vertex.glsl",
        fragmentPath = "/shaders/procedural_grid_fragment.glsl"
    )

    private val fullscreenQuad: FullscreenQuad = glObjectAllocator.createFullScreenQuad()
    private val unitQuad: UnitQuad = glObjectAllocator.createUnitQuad()
    private val rectFrame: RectFrame = glObjectAllocator.createRectFrame()
    private val gl3: Gl3 = glObjectAllocator.getGl3Object()

    private val isRunning = AtomicBoolean(false)
    private var job: Job? = null

    public override fun start() {
        isRunning.set(true)
        job = glContextExecutor.run {

            while (isRunning.get()) {

                val millis = measureTimeMillis {
                    gl3.glClear()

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
                    glContextExecutor.eglSwapBuffers()
                }
                yield()
            }
        }
    }

    public override fun destroy() {
        isRunning.set(false)
        runBlocking {
            job?.cancelAndJoin()
        }

        glContextExecutor.runBlocking {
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
        }

        glContextExecutor.destroy()
    }

    public override suspend fun resize(width: Int, height: Int): Unit = withContext(glContextExecutor.dispatcher) {
        gl3.glViewport(0f, 0f, width.toFloat(), height.toFloat())
        orthographicCamera.setToOrtho(width.toFloat(), height.toFloat())
        orthographicCamera.setPosition(0f, 0f)
        orthographicCamera.update()
    }

    public override suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float> = withContext(glContextExecutor.dispatcher) {
        return@withContext orthographicCamera.screenToWorld(screenX, screenY)
    }

    public override suspend fun move(deltaX: Float, deltaY: Float): Unit = withContext(glContextExecutor.dispatcher) {
        orthographicCamera.move(deltaX, deltaY)
    }

    public override suspend fun zoom(scaleFactor: Float): Unit = withContext(glContextExecutor.dispatcher) {
        orthographicCamera.zoom(scaleFactor)
    }

    public override suspend fun getZoom(): Float = withContext(glContextExecutor.dispatcher) {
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
            active.bind()

            val widthInChunks = bounds.width
            val heightInChunks = bounds.height

            val minChunkX  = max(minChunkX - bounds.left, 0)
            val maxChunkX  = min(maxChunkX - bounds.left, widthInChunks - 1)
            val minChunkY  = max(minChunkY - bounds.bottom, 0)
            val maxChunkY  = min(maxChunkY - bounds.bottom, heightInChunks - 1)

            simulationRenderer.draw(
                orthographicCamera, unitQuad, simulationRegionShaderProgram,
                active.getSrcTextureHandle(),
                bounds.left, bounds.top, bounds.right, bounds.bottom, CHUNK_SIZE,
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
        return glObjectAllocator.createShaderProgram(vertexCode, fragmentCode)
    }

    private fun readResourceFile(path: String): String {
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        return resource.readText()
    }
}