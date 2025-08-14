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
import com.calmperson.cellularengine.domain.simulation.SimulationManagerValueProvider
import com.calmperson.cellularengine.presentation.renderer.WorldRenderer
import kotlin.math.max


public class CellularField(
    private val config: Config,
    private val simulationManagerValueProvider: SimulationManagerValueProvider
) : ApplicationAdapter() {

    public companion object {
        private val TAG = CellularField::class.simpleName

        public const val CELL_SIZE: Int = 20

        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 300f

        private val DEFAULT_BACKGROUND_COLOR = Color.BLACK


        public val DEFAULT_GRID_COLOR: Color = Color(255f, 255f, 255f, 0.3f)
        public val DEFAULT_CHUNK_BORDER_COLOR: Color = Color(255f, 255f, 255f, 0.5f)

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

    private lateinit var camera: OrthographicCamera
    private lateinit var uiCamera: OrthographicCamera

    private lateinit var pointShaderProgram: ShaderProgram
    private lateinit var shapeShaderProgram: ShaderProgram
    private lateinit var gridShaderProgram: ShaderProgram
    private lateinit var metaChunkShaderProgram: ShaderProgram

    private lateinit var worldRenderer: WorldRenderer

    private lateinit var profiler: GLProfiler

    private var height: Int = 0
    private var width: Int = 0

    private lateinit var debugInformationBatch: SpriteBatch
    private lateinit var debugInfoFont: BitmapFont

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        height = Gdx.graphics.height
        width = Gdx.graphics.width

        camera = OrthographicCamera()
        camera.setToOrtho(false, width.toFloat(), height.toFloat())
        camera.position.set(0f, 0f, 0f)

        uiCamera = OrthographicCamera()
        uiCamera.setToOrtho(false, height.toFloat(), width.toFloat())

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

        worldRenderer = WorldRenderer(simulationManagerValueProvider)

        debugInformationBatch = SpriteBatch()
        debugInfoFont = BitmapFont()

        profiler = GLProfiler(Gdx.graphics)
        profiler.enable()
    }

    override fun render() {
        profiler.reset()

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        renderBackground()

        if (doesCellEqualPixel()) {
            worldRenderer.updateCache(
                camera.position.x, camera.position.y, camera.zoom,
                config.backgroundColor, pointShaderProgram,
            )
            worldRenderer.renderCache(
                camera.position.x, camera.position.y, camera.zoom,
                metaChunkShaderProgram, camera.combined
            )
            worldRenderer.renderLineFrame(
                camera.position.x, camera.position.y, camera.zoom,
                pointShaderProgram, camera.combined
            )
        } else {
            worldRenderer.straightRender(
                camera.position.x, camera.position.y, camera.zoom,
                shapeShaderProgram, camera.combined,
            )
            worldRenderer.renderShapeFrame(
                camera.position.x, camera.position.y, camera.zoom,
                shapeShaderProgram, camera.combined
            )
        }

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
        if (camera.zoom < 3f) {
            worldRenderer.renderGrid(
                camera.position.x, camera.position.y, camera.zoom,
                gridShaderProgram, camera.combined
            )
        } else if (camera.zoom < 15f) {
            worldRenderer.renderChunkBorders(
                camera.position.x, camera.position.y, camera.zoom,
                gridShaderProgram, camera.combined
            )
        }
        Gdx.gl.glDisable(GL20.GL_BLEND)

        uiCamera.update()
        renderDebugInformation()
    }

    override fun resize(width: Int, height: Int) {
        this.width = width
        this.height = height
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()

        uiCamera.viewportWidth = width.toFloat()
        uiCamera.viewportHeight = height.toFloat()
        uiCamera.update()
    }

    override fun dispose() {
        profiler.disable()
        worldRenderer.dispose()
        debugInformationBatch.dispose()
        debugInfoFont.dispose()
        glInfoBuffer.clear()
    }

    public fun moveCamera(deltaX: Float, deltaY: Float) {
        camera.position.x += deltaX * camera.zoom
        camera.position.y -= deltaY * camera.zoom
        camera.update()
    }

    public fun setZoom(scaleFactor: Float) {
        val zoom = (camera.zoom * scaleFactor).coerceIn(MIN_ZOOM, MAX_ZOOM)
        camera.zoom = zoom
        camera.update()
    }

    public fun onClick(screenX: Float, screenY: Float, action: (x: Float, y: Float) -> Unit) {
        val worldCoordinates = camera.unproject(Vector3(screenX, screenY, 0f))
        val x = worldCoordinates.x / CELL_SIZE
        val y = worldCoordinates.y / CELL_SIZE
        action(x, y)
    }

    private fun renderBackground() {
        val color = config.backgroundColor
        Gdx.gl.glClearColor(color.r, color.g, color.b, 1f)
    }

    private fun renderDebugInformation() {
        debugInfoFont.data.setScale(2f)
        val x = uiCamera.position.x - width * 0.5f + 25f
        val y = uiCamera.position.y + height * 0.5f - 25f

        debugInformationBatch.setProjectionMatrix(uiCamera.combined)
        debugInformationBatch.begin()
        with(debugInfoFont) {
            draw(debugInformationBatch, "FPS: " + Gdx.graphics.framesPerSecond, x, y)
            draw(debugInformationBatch, "Zoom: " + camera.zoom, x, y - 30f)
            draw(debugInformationBatch, "Point render type: " + doesCellEqualPixel(), x, y - 60f)
            draw(debugInformationBatch, "x: " + camera.position.x, x, y - 90f)
            draw(debugInformationBatch, "y: " + camera.position.y, x, y - 120f)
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
        val zoomX = (CELL_SIZE * width) / camera.viewportWidth
        val zoomY = (CELL_SIZE * height) / camera.viewportHeight
        return camera.zoom >= max(zoomY, zoomX)
    }

}