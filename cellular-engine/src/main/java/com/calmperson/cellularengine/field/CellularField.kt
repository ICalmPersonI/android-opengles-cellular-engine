package com.calmperson.cellularengine.field

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Mesh
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.VertexAttribute
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.badlogic.gdx.math.Vector3
import com.calmperson.cellularengine.Utils.toRgb
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.field.renderer.chunk.PointChunk
import com.calmperson.cellularengine.field.renderer.chunk.SquareChunk
import com.calmperson.cellularengine.field.renderer.grid.Grid
import com.calmperson.cellularengine.field.renderer.grid.GridRenderer
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.field.renderer.chunk.ChunkRender
import com.calmperson.cellularengine.field.renderer.chunk.PointChunkRenderer
import com.calmperson.cellularengine.field.renderer.chunk.ChunkRenderer
import com.calmperson.cellularengine.field.renderer.chunk.SquareChunkRenderer
import kotlin.math.max

public class CellularField(
    private val config: Config,
    private val spatialGrid: DoubleBufferValueProvider<SpatialGrid>,
    private val cellDataHolder: DoubleBufferValueProvider<CellDataHolder>
) : ApplicationAdapter() {

    public companion object {
        private val TAG = CellularField::class.simpleName

        private const val MAX_CACHE_SIZE = 512

        private const val CELL_SIZE = 20

        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 100f

        private const val GRID_CHUNK_SIZE = 10

        private val DEFAULT_BACKGROUND_COLOR = Color.BLACK
        private val DEFAULT_GRID_COLOR = Color.WHITE
    }

    public data class Config(
        val chunkSize: Int,
        val gridColor: Color = DEFAULT_GRID_COLOR,
        val backgroundColor: Color = DEFAULT_BACKGROUND_COLOR
    )

    private val maxVerticesPerMesh = config.chunkSize * config.chunkSize * 4
    private val maxIndicesPerMesh = config.chunkSize * config.chunkSize * 6

    private val squareChunks = LRUCache<SquareChunk>(MAX_CACHE_SIZE)
    private val pointChunks = LRUCache<PointChunk>(MAX_CACHE_SIZE)

    private lateinit var camera: OrthographicCamera

    private lateinit var pointShader: ShaderProgram
    private lateinit var squareShader: ShaderProgram
    private lateinit var gridShader: ShaderProgram

    private lateinit var chucksRenderer: ChunkRenderer
    private lateinit var gridRenderer: GridRenderer

    private lateinit var grid: Grid

    private var height: Int = 0
    private var width: Int = 0

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        height = Gdx.graphics.height
        width = Gdx.graphics.width

        camera = OrthographicCamera()
        camera.setToOrtho(false, width.toFloat(), height.toFloat())
        camera.position.set(0f, 0f, 0f)

        grid = Grid(
            Mesh(true, 10000, 0, VertexAttribute.Position()),
            Mesh(true, 10000 / 3, 0, VertexAttribute.Position()),
            GRID_CHUNK_SIZE,
            CELL_SIZE
        )

        pointShader = loadShader(
            vertexPath = "shaders/point_vertex.glsl",
            fragmentPath = "shaders/point_fragment.glsl"
        )
        squareShader = loadShader(
            vertexPath = "shaders/square_vertex.glsl",
            fragmentPath = "shaders/square_fragment.glsl"
        )
        gridShader = loadShader(
            vertexPath = "shaders/line_vertex.glsl",
            fragmentPath = "shaders/line_fragment.glsl"
        )

        updateRenderers()

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
    }

    override fun render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        renderBackground()
        chucksRenderer.render()
        gridRenderer.render(gridShader)
    }

    override fun resize(width: Int, height: Int) {
        this.width = width
        this.height = height
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }

    override fun dispose() {
        squareChunks.values.forEach { it.clear() }
        pointChunks.values.forEach { it.clear() }
        squareChunks.clear()
        pointChunks.clear()
        grid.clear()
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
        updateRenderers()
    }

    public fun onClick(screenX: Float, screenY: Float, action: (x: Float, y: Float) -> Unit) {
        val worldCoordinates = camera.unproject(Vector3(screenX, screenY, 0f))
        val x = worldCoordinates.x / CELL_SIZE
        val y = worldCoordinates.y / CELL_SIZE
        action(x, y)
    }

    public fun updateRenderers() {
        val chunksRendererContext = ChunkRender.Context(
            camera,
            spatialGrid,
            cellDataHolder,
            maxVerticesPerMesh,
            maxIndicesPerMesh,
            config.chunkSize,
            CELL_SIZE
        )
        chucksRenderer = when {
            doesCellEqualPixel() -> PointChunkRenderer(chunksRendererContext, pointChunks, pointShader)
            else -> SquareChunkRenderer(chunksRendererContext, squareChunks, squareShader)
        }

        val gridRenderedContext = GridRenderer.Context(
            camera, grid, config.gridColor, CELL_SIZE
        )
        gridRenderer = when {
            camera.zoom < GridRenderer.Full.MAX_CAMERA_ZOOM -> GridRenderer.Full(gridRenderedContext)
            camera.zoom < GridRenderer.OnlyBorders.MAX_CAMERA_ZOOM -> GridRenderer.OnlyBorders(gridRenderedContext)
            else -> GridRenderer.None(gridRenderedContext)
        }
    }

    private fun renderBackground() {
        val (r, g, b) = config.backgroundColor.toRgb()
        Gdx.gl.glClearColor(r, g, b, 1f)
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