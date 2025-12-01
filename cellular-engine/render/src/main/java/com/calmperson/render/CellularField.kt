package com.calmperson.render

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.GL30
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.graphics.profiling.GLProfiler
import com.badlogic.gdx.math.Vector3
import com.badlogic.gdx.utils.BufferUtils
import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater
import com.calmperson.core.scene.aabbtree.AABBTree
import com.calmperson.core.scene.aabbtree.DynamicAABBTree
import com.calmperson.core.simulation.Simulation
import com.calmperson.core.simulation.SimulationDataProvider
import com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE
import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer
import com.calmperson.render.renderer.RenderManager
import com.calmperson.render.renderer.simulation.SimulationRegionLodManager.LOD_THRESHOLD_MAX_VALUE
import com.calmperson.render.renderer.simulation.SimulationRegionLodManager.LOD_THRESHOLD_MIN_VALUE
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
import kotlin.math.min


public class CellularField(
    private val config: Config,
    private val simulationBoundsAABBTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>,
    private val simulationDataProvider: SimulationDataProvider,
    private val colorIndicesTextureBufferUpdater: ColorIndicesTextureBufferUpdater,
) : ApplicationAdapter() {

    public companion object {
        private val TAG = CellularField::class.simpleName

        public const val CELL_SIZE: Int = 1
        public const val CELL_SIZE_LOG_2: Int = 0

        private const val MIN_ZOOM = 0.01f
        private const val MAX_ZOOM = 50f

        private const val DEBUG_INFO_SCALE = 2f

        private const val DEFAULT_LOD_THRESHOLD_VALUE = 0.5f

        private val DEFAULT_BACKGROUND_COLOR = Color.BLACK

        public val DEFAULT_GRID_COLOR: Color = Color(255f, 255f, 255f, 0.3f)
        public val DEFAULT_CHUNK_BORDER_COLOR: Color = Color(255f, 255f, 255f, 0.5f)

        private val DEFAULT_SIMULATION_FRAME_COLOR = Color(211f, 211f, 211f, 0.5f)



        @JvmStatic
        private val glInfoBuffer = BufferUtils.newIntBuffer(16)

        @JvmStatic
        public fun getMaxTextureSize(): Int {
            glInfoBuffer.clear()
            Gdx.gl.glGetIntegerv(GL20.GL_MAX_TEXTURE_SIZE, glInfoBuffer)
            return glInfoBuffer.get()
        }

    }

    public class Config(
        public val gridColor: Color = DEFAULT_GRID_COLOR,
        public val backgroundColor: Color = DEFAULT_BACKGROUND_COLOR,
    )

    private val worldCamera: OrthographicCamera by lazy {
        OrthographicCamera().apply {
            setToOrtho(false, width.toFloat(), height.toFloat())
            position.set(0f, 0f, 0f)
        }
    }
    private val uiCamera: OrthographicCamera by lazy {
        OrthographicCamera().apply {
            setToOrtho(false, height.toFloat(), width.toFloat())
        }
    }

    private val simulationRegionShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "shaders/simulation_region_vertex.glsl",
            fragmentPath = "shaders/simulation_region_fragment.glsl"
        )
    }
    private val simulationFrameShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "shaders/simulation_frame_vertex.glsl",
            fragmentPath = "shaders/simulation_frame_fragment.glsl"
        )
    }
    private val proceduralGridShaderProgram: ShaderProgram by lazy {
        loadShaderProgram(
            vertexPath = "shaders/procedural_grid_vertex.glsl",
            fragmentPath = "shaders/procedural_grid_fragment.glsl"
        )
    }

    private val renderManager: RenderManager by lazy {
        RenderManager(
            renderedSimulationsBuffer,
            simulationBoundsAABBTreeTripleBuffer,
            simulationDataProvider,
            colorIndicesTextureBufferUpdater
        )
    }

    private val profiler: GLProfiler by lazy {
        GLProfiler(Gdx.graphics).also { it.enable() }
    }

    private var height: Int = 0
    private var width: Int = 0

    private val debugInformationBatch: SpriteBatch by lazy { SpriteBatch() }
    private val debugInfoFont: BitmapFont by lazy { BitmapFont() }

    private val renderedSimulationsBuffer: ObjectOpenHashSet<Simulation> = ObjectOpenHashSet()

    private var lodThreshold = DEFAULT_LOD_THRESHOLD_VALUE

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        Gdx.app.log(TAG, "GL Version: " + Gdx.gl.glGetString(GL20.GL_VERSION))
        Gdx.app.log(TAG, "Max texture size: " + getMaxTextureSize())


        height = Gdx.graphics.height
        width = Gdx.graphics.width
        Color.BLACK
    }

    override fun render() {
        profiler.reset()
        renderBackground()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)

        val cameraX = worldCamera.position.x
        val cameraY = worldCamera.position.y
        val cameraZoom = worldCamera.zoom
        renderManager.setCameraProjection(worldCamera.combined)
        renderManager.calculateVisibleBounds(cameraX, cameraY, cameraZoom)

        renderManager.bindShader(simulationRegionShaderProgram)
        renderManager.renderSimulations(simulationRegionShaderProgram, cameraZoom, lodThreshold)

        val cellSize = if (cameraZoom <= 0.1) 1 else if (cameraZoom > 0.1 && cameraZoom < 0.8) CHUNK_SIZE else 0
        val lineThickness = if (cameraZoom <= 0.1) 0.1f else if (cameraZoom > 0.1 && cameraZoom < 0.8) 1f else 0f
        if (cellSize > 0) {
            renderManager.bindShader(proceduralGridShaderProgram)
            renderManager.renderGrid(proceduralGridShaderProgram, cellSize, lineThickness, cameraX, cameraY, cameraZoom)
        }

        val frameThickness: Float = min(cameraZoom / MAX_ZOOM, 0.1f)
        renderManager.bindShader(simulationFrameShaderProgram)
        renderManager.renderSimulationsFrames(simulationFrameShaderProgram, DEFAULT_SIMULATION_FRAME_COLOR, frameThickness)

        Gdx.gl.glDisable(GL20.GL_BLEND)

        uiCamera.update()
        renderDebugInformation()

        renderedSimulationsBuffer.forEach { simulation ->
            simulation.spatialGridTripleBuffer.swap()
            simulation.inputTripleBuffer.swap()
        }
        renderedSimulationsBuffer.clear()

        simulationBoundsAABBTreeTripleBuffer.swap()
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
        renderManager.dispose()
        debugInformationBatch.dispose()
        debugInfoFont.dispose()
        glInfoBuffer.clear()
    }

    public fun setLodThreshold(value: Float) {
        if (value < LOD_THRESHOLD_MIN_VALUE || value > LOD_THRESHOLD_MAX_VALUE) {
            Gdx.app.log(TAG, "Cannot set the lod threshold. The value is out of bounds ($LOD_THRESHOLD_MIN_VALUE..$LOD_THRESHOLD_MAX_VALUE).")
            return
        }
        this.lodThreshold = value
    }

    public fun setZoom(scaleFactor: Float) {
        val zoom = (worldCamera.zoom * scaleFactor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        worldCamera.zoom = zoom
        worldCamera.update()
    }

    public fun getZoom(): Float {
        return worldCamera.zoom
    }

    public fun moveCamera(deltaX: Float, deltaY: Float) {
        worldCamera.position.x += deltaX * worldCamera.zoom
        worldCamera.position.y -= deltaY * worldCamera.zoom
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
        Gdx.gl.glClearColor(color.r, color.g, color.b, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
    }

    private fun renderDebugInformation() {
        Gdx.gl30.glActiveTexture(GL30.GL_TEXTURE0)
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, 0)

        debugInfoFont.data.setScale(DEBUG_INFO_SCALE)
        val x = uiCamera.position.x - width * 0.5f + 25f
        val y = uiCamera.position.y + height * 0.5f - 25f

        debugInformationBatch.setProjectionMatrix(uiCamera.combined)
        debugInformationBatch.begin()
        with(debugInfoFont) {
            draw(debugInformationBatch, "FPS: " + Gdx.graphics.framesPerSecond, x, y)
            draw(debugInformationBatch, "Zoom: " + worldCamera.zoom, x, y - 30f)
            draw(debugInformationBatch, "x: " + worldCamera.position.x, x, y - 60f)
            draw(debugInformationBatch, "y: " + worldCamera.position.y, x, y - 90f)
            draw(debugInformationBatch, "Draw calls: " + profiler.drawCalls, x, y - 120f)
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

}