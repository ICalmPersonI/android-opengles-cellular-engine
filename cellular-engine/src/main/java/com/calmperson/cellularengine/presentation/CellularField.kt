package com.calmperson.cellularengine.presentation

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.graphics.profiling.GLProfiler
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.BufferUtils
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import com.calmperson.cellularengine.presentation.renderer.CachedRenderer
import com.calmperson.cellularengine.presentation.renderer.DirectRenderer
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
import java.util.function.Consumer
import kotlin.math.max


public class CellularField(
    private val config: Config,
    private val simulationBoundsAABBTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>,
    private val simulationConnectionAABBTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>,
    private val simulationDataProvider: SimulationDataProvider,
) : ApplicationAdapter() {

    public companion object {
        private val TAG = CellularField::class.simpleName

        public const val CELL_SIZE: Int = 20

        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 300f

        private const val DEBUG_INFO_SCALE = 2f

        private val DEFAULT_BACKGROUND_COLOR = Color.BLACK

        public val DEFAULT_GRID_COLOR: Color = Color(255f, 255f, 255f, 0.3f)
        public val DEFAULT_CHUNK_BORDER_COLOR: Color = Color(255f, 255f, 255f, 0.5f)

        private val DEFAULT_SIMULATION_FRAME_COLOR = Color(211f, 211f, 211f, 0.5f)

        private val DEFAULT_SIMULATION_CONNECTION_LINE_COLOR = Color(200f, 200f, 200f, 0.5f)


        @JvmStatic
        private val glInfoBuffer = BufferUtils.newIntBuffer(16)

        @JvmStatic
        public fun getMaxTextureImageUnits(): Int {
            glInfoBuffer.clear()
            Gdx.gl.glGetIntegerv(GL20.GL_MAX_TEXTURE_IMAGE_UNITS, glInfoBuffer)
            return glInfoBuffer.get()
        }

        @JvmStatic
        public fun getTextureBindings(): Int {
            glInfoBuffer.clear()
            Gdx.gl.glGetIntegerv(GL20.GL_TEXTURE_BINDING_2D, glInfoBuffer)
            return glInfoBuffer.get()
        }

    }

    public class Config(
        public val gridColor: Color = DEFAULT_GRID_COLOR,
        public val backgroundColor: Color = DEFAULT_BACKGROUND_COLOR,
    )

    private lateinit var worldCamera: OrthographicCamera
    private lateinit var uiCamera: OrthographicCamera

    private lateinit var instancedRenderingShaderProgram: ShaderProgram
    private lateinit var pointShaderProgram: ShaderProgram
    private lateinit var shapeShaderProgram: ShaderProgram
    private lateinit var gridShaderProgram: ShaderProgram
    private lateinit var metaChunkShaderProgram: ShaderProgram

    private lateinit var directRenderer: DirectRenderer
    private lateinit var cachedRenderer: CachedRenderer

    private lateinit var profiler: GLProfiler

    private var height: Int = 0
    private var width: Int = 0

    private lateinit var debugInformationBatch: SpriteBatch
    private lateinit var debugInfoFont: BitmapFont

    private lateinit var currentSimulationBuffers: ObjectOpenHashSet<SpatialGridTripleBuffer>

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        height = Gdx.graphics.height
        width = Gdx.graphics.width

        worldCamera = OrthographicCamera()
        worldCamera.setToOrtho(false, width.toFloat(), height.toFloat())
        worldCamera.position.set(0f, 0f, 0f)

        uiCamera = OrthographicCamera()
        uiCamera.setToOrtho(false, height.toFloat(), width.toFloat())

        instancedRenderingShaderProgram = loadShaderProgram(
            vertexPath = "shaders/instanced_rendering_vertex.glsl",
            fragmentPath = "shaders/instanced_rendering_fragment.glsl"
        )
        pointShaderProgram = loadShaderProgram(
            vertexPath = "shaders/point_vertex.glsl",
            fragmentPath = "shaders/point_fragment.glsl"
        )
        shapeShaderProgram = loadShaderProgram(
            vertexPath = "shaders/shape_vertex.glsl",
            fragmentPath = "shaders/shape_fragment.glsl"
        )
        gridShaderProgram = loadShaderProgram(
            vertexPath = "shaders/grid_vertex.glsl",
            fragmentPath = "shaders/grid_fragment.glsl"
        )
        metaChunkShaderProgram = loadShaderProgram(
            vertexPath = "shaders/metaChunk_vertex.glsl",
            fragmentPath = when (getMaxTextureImageUnits()) {
                8 -> "shaders/metaChunk8_fragment.glsl"
                16 -> "shaders/metaChunk16_fragment.glsl"
                32 -> "shaders/metaChunk32_fragment.glsl"
                64 -> "shaders/metaChunk64_fragment.glsl"
                128 -> "shaders/metaChunk128_fragment.glsl"
                else -> throw IllegalArgumentException()
            }
        )

        currentSimulationBuffers = ObjectOpenHashSet<SpatialGridTripleBuffer>()

        directRenderer = DirectRenderer(
            currentSimulationBuffers,
            simulationBoundsAABBTreeTripleBuffer,
            simulationConnectionAABBTreeTripleBuffer,
            simulationDataProvider
        )
        cachedRenderer = CachedRenderer(
            currentSimulationBuffers,
            simulationBoundsAABBTreeTripleBuffer, simulationDataProvider
        )

        debugInformationBatch = SpriteBatch()
        debugInfoFont = BitmapFont()

        profiler = GLProfiler(Gdx.graphics)
        profiler.enable()

    }

    override fun render() {
        profiler.reset()
        renderBackground()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE)

        val cameraX = worldCamera.position.x
        val cameraY = worldCamera.position.y
        val cameraZoom = worldCamera.zoom
        val frameThickness: Int = if (doesCellEqualPixel()) (0.25 * cameraZoom).toInt() else 5
        val connectionLineThickness: Int = if (doesCellEqualPixel()) (0.25 * cameraZoom).toInt() else 5

        /*
        cachedRenderer.calculateVisibleBounds(cameraX, cameraY, cameraZoom)
        cachedRenderer.setCameraProjection(worldCamera.combined)

         */

        directRenderer.calculateVisibleBounds(cameraX, cameraY, cameraZoom)
        directRenderer.setCameraProjection(worldCamera.combined)

        if (doesCellEqualPixel()) {
            /*
            cachedRenderer.bindShader(pointShaderProgram)
            cachedRenderer.updateCache(pointShaderProgram)
            cachedRenderer.bindShader(metaChunkShaderProgram)
            cachedRenderer.renderCache(metaChunkShaderProgram)

             */
        } else {
            directRenderer.bindShader(instancedRenderingShaderProgram)
            directRenderer.renderSimulations(instancedRenderingShaderProgram)
        }

        directRenderer.bindShader(pointShaderProgram)
        directRenderer.renderSimulationFrames(shapeShaderProgram, DEFAULT_SIMULATION_FRAME_COLOR, frameThickness)
        directRenderer.renderSimulationConnections(shapeShaderProgram, DEFAULT_SIMULATION_CONNECTION_LINE_COLOR, connectionLineThickness)

        if (cameraZoom < 3f) {
            directRenderer.bindShader(gridShaderProgram)
            directRenderer.renderGrid(gridShaderProgram)
        } else if (cameraZoom < 15f) {
            directRenderer.bindShader(gridShaderProgram)
            directRenderer.renderChunkBorders(gridShaderProgram)
        }

        Gdx.gl.glDisable(GL20.GL_BLEND)

        uiCamera.update()
        renderDebugInformation()

        currentSimulationBuffers.forEach(Consumer(SpatialGridTripleBuffer::swap))
        currentSimulationBuffers.clear()

        simulationBoundsAABBTreeTripleBuffer.swap()
        simulationConnectionAABBTreeTripleBuffer.swap()
    }

    override fun resize(width: Int, height: Int) {
        this.width = width
        this.height = height
        worldCamera.viewportWidth = width.toFloat()
        worldCamera.viewportHeight = height.toFloat()
        worldCamera.update()

        uiCamera.viewportWidth = width.toFloat()
        uiCamera.viewportHeight = height.toFloat()
        uiCamera.update()
    }

    override fun dispose() {
        profiler.disable()
        directRenderer.dispose()
        cachedRenderer.dispose()
        debugInformationBatch.dispose()
        debugInfoFont.dispose()
        glInfoBuffer.clear()
    }

    public fun moveCamera(deltaX: Float, deltaY: Float) {
        worldCamera.position.x += deltaX * worldCamera.zoom
        worldCamera.position.y -= deltaY * worldCamera.zoom
        worldCamera.update()
    }

    public fun setZoom(scaleFactor: Float) {
        val zoom = (worldCamera.zoom * scaleFactor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        worldCamera.zoom = zoom
        worldCamera.update()
    }

    public fun screenToWorld(screenX: Float, screenY: Float): Pair<Int, Int> {
        val worldCoordinates = worldCamera.unproject(Vector3(screenX, screenY, 0f))
        val x = worldCoordinates.x / CELL_SIZE
        val y = worldCoordinates.y / CELL_SIZE
        return Pair(x.toInt(), y.toInt())
    }

    private fun renderBackground() {
        val color = config.backgroundColor
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT or GL20.GL_DEPTH_BUFFER_BIT)
        Gdx.gl.glClearColor(color.r, color.g, color.b, 1f)
    }

    private fun renderDebugInformation() {
        debugInfoFont.data.setScale(DEBUG_INFO_SCALE)
        val x = uiCamera.position.x - width * 0.5f + 25f
        val y = uiCamera.position.y + height * 0.5f - 25f

        debugInformationBatch.setProjectionMatrix(uiCamera.combined)
        debugInformationBatch.begin()
        with(debugInfoFont) {
            draw(debugInformationBatch, "FPS: " + Gdx.graphics.framesPerSecond, x, y)
            draw(debugInformationBatch, "Zoom: " + worldCamera.zoom, x, y - 30f)
            draw(debugInformationBatch, "Point render type: " + doesCellEqualPixel(), x, y - 60f)
            draw(debugInformationBatch, "x: " + worldCamera.position.x, x, y - 90f)
            draw(debugInformationBatch, "y: " + worldCamera.position.y, x, y - 120f)
            draw(debugInformationBatch, "Draw calls: " + profiler.drawCalls, x, y - 150f)
            draw(debugInformationBatch, "Max texture image unit: " + getMaxTextureImageUnits(), x, y - 180f)
        }
        debugInformationBatch.end()
    }

    private fun loadShaderProgram(vertexPath: String, fragmentPath: String): ShaderProgram = ShaderProgram(
        Gdx.files.classpath(vertexPath).readString(),
        Gdx.files.classpath(fragmentPath).readString()
    ).also {
        if (!it.isCompiled) {
            throw RuntimeException("Shader error: ${it.log}")
        }
    }

    private fun doesCellEqualPixel(): Boolean {
        val zoomX = (CELL_SIZE * width) / worldCamera.viewportWidth
        val zoomY = (CELL_SIZE * height) / worldCamera.viewportHeight
        return worldCamera.zoom >= max(zoomY, zoomX)
    }

}