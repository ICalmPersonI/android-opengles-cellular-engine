package com.calmperson.cellularengine.field

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.math.Vector3
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.field.chunk.dynamic.PointChunk
import com.calmperson.cellularengine.field.chunk.dynamic.SquareChunk
import com.calmperson.cellularengine.field.chunk.staticc.ChunkGrid
import com.calmperson.cellularengine.field.renderer.dynamic.DynamicChunkRenderer
import com.calmperson.cellularengine.field.renderer.dynamic.PointChunkRenderer
import com.calmperson.cellularengine.field.renderer.dynamic.SquareChunkRenderer
import com.calmperson.cellularengine.field.renderer.staticc.ChunkGridRenderer
import kotlin.math.max

public class CellularField(
    private val config: Config,
    private val spatialGrid: DoubleBufferValueProvider<SpatialGrid>,
    private val cellDataHolder: DoubleBufferValueProvider<CellDataHolder>,
) : ApplicationAdapter() {

    public companion object {
        private val TAG = CellularField::class.simpleName

        private const val MAX_CACHE_SIZE = 1024

        private const val CELL_SIZE = 20f

        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 100f

        private val DEFAULT_BACKGROUND_COLOR = Color.BLACK
        private val DEFAULT_GRID_COLOR = Color.WHITE.set(255f, 255f, 255f, 0.3f)
        private val DEFAULT_CHUNK_BORDER_COLOR = Color.WHITE.set(255f, 255f, 255f, 0.5f)

        private const val DEFAULT_GRID_LINE_WIDTH = 1f
        private const val DEFAULT_CHUNK_BORDER_LINE_WIDTH = 2f
    }

    public class Config(
        public val chunkSize: Int,
        public val gridColor: Color = DEFAULT_GRID_COLOR,
        public val backgroundColor: Color = DEFAULT_BACKGROUND_COLOR,
    )

    private val maxVerticesPerMesh = config.chunkSize * config.chunkSize * 4
    private val maxIndicesPerMesh = config.chunkSize * config.chunkSize * 6
    private val maxVerticesPerGridMesh = config.chunkSize * config.chunkSize

    private val squareChunks = LRUCache<SquareChunk>(MAX_CACHE_SIZE)
    private val pointChunks = LRUCache<PointChunk>(MAX_CACHE_SIZE)
    private val gridCache = LRUCache<ChunkGrid>(MAX_CACHE_SIZE)

    private lateinit var camera: OrthographicCamera
    private lateinit var uiCamera: OrthographicCamera

    private lateinit var pointShader: ShaderProgram
    private lateinit var squareShader: ShaderProgram
    private lateinit var lineShader: ShaderProgram
    private lateinit var squareChunkRenderer: DynamicChunkRenderer<SquareChunk>
    private lateinit var pointChunkRenderer: DynamicChunkRenderer<PointChunk>
    private lateinit var gridRenderer: ChunkGridRenderer

    private var height: Int = 0
    private var width: Int = 0

    private lateinit var fpsSpriteBatch: SpriteBatch
    private lateinit var fpsFont: BitmapFont

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        height = Gdx.graphics.height
        width = Gdx.graphics.width

        camera = OrthographicCamera()
        camera.setToOrtho(false, width.toFloat(), height.toFloat())
        camera.position.set(0f, 0f, 0f)

        uiCamera = OrthographicCamera()
        uiCamera.setToOrtho(false, height.toFloat(), width.toFloat())

        pointShader = loadShader(
            vertexPath = "shaders/point_vertex.glsl",
            fragmentPath = "shaders/point_fragment.glsl"
        )
        squareShader = loadShader(
            vertexPath = "shaders/square_vertex.glsl",
            fragmentPath = "shaders/square_fragment.glsl"
        )
        lineShader = loadShader(
            vertexPath = "shaders/line_vertex.glsl",
            fragmentPath = "shaders/line_fragment.glsl"
        )

        squareChunkRenderer = SquareChunkRenderer(spatialGrid, cellDataHolder, squareChunks)
        pointChunkRenderer = PointChunkRenderer(spatialGrid, cellDataHolder, pointChunks)
        gridRenderer = ChunkGridRenderer(
            DEFAULT_GRID_COLOR, DEFAULT_CHUNK_BORDER_COLOR,
            DEFAULT_GRID_LINE_WIDTH, DEFAULT_CHUNK_BORDER_LINE_WIDTH,
            gridCache
        )

        fpsSpriteBatch = SpriteBatch()
        fpsFont = BitmapFont()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
    }

    override fun render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        renderBackground()
        squareChunkRenderer.render(
            camera.position.x, camera.position.y, camera.zoom,
            config.chunkSize, CELL_SIZE,
            maxVerticesPerMesh, maxIndicesPerMesh,
            squareShader, camera.combined,
        )
        if (camera.zoom < 2f) {
            gridRenderer.render(
                camera.position.x, camera.position.y, camera.zoom,
                config.chunkSize, CELL_SIZE,
                maxVerticesPerGridMesh,
                lineShader, camera.combined
            )
        } else if (camera.zoom < 10f) {
            gridRenderer.renderBorder(
                camera.position.x, camera.position.y, camera.zoom,
                config.chunkSize, CELL_SIZE,
                maxVerticesPerGridMesh,
                lineShader, camera.combined
            )
        }

        uiCamera.update()
        renderFpsText()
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
        squareChunks.values.forEach { it.dispose() }
        pointChunks.values.forEach { it.dispose() }
        squareChunks.clear()
        pointChunks.clear()
        fpsSpriteBatch.dispose()
        fpsFont.dispose()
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

    private fun renderFpsText() {
        fpsSpriteBatch.setProjectionMatrix(uiCamera.combined)
        fpsSpriteBatch.begin()
        fpsFont.data.setScale(2f)
        val x = uiCamera.position.x - width * 0.5f + 25f
        val y = uiCamera.position.y + height * 0.5f - 25f
        fpsFont.draw(fpsSpriteBatch, "FPS: " + Gdx.graphics.framesPerSecond, x, y)
        fpsSpriteBatch.end()
    }

    private fun loadShader(vertexPath: String, fragmentPath: String): ShaderProgram = ShaderProgram(
        Gdx.files.classpath(vertexPath).readString(),
        Gdx.files.classpath(fragmentPath).readString()
    ).also {
        if (!it.isCompiled) {
            throw RuntimeException("Shader error: $it.log")
        }
    }

    private fun doesCellEqualPixel(): Boolean {
        val zoomX = (CELL_SIZE * width) / camera.viewportWidth
        val zoomY = (CELL_SIZE * height) / camera.viewportHeight
        return camera.zoom >= max(zoomY, zoomX)
    }


}