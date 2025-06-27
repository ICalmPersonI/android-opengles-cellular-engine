package com.calmperson.cellularfield.field

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Mesh
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.VertexAttribute
import com.badlogic.gdx.graphics.VertexAttributes.Usage
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.calmperson.cellularfield.Utils.packCoordinates
import com.calmperson.cellularfield.Utils.toRgb
import com.calmperson.cellularfield.field.grid.Grid
import com.calmperson.cellularfield.field.grid.GridRenderer
import com.calmperson.cellularfield.spatialgrid.DoubleBuffer
import kotlin.math.floor

class CellularField(
    private val spatialGrid: DoubleBuffer, private val config: Config
) : ApplicationAdapter() {

    companion object {
        private val TAG = CellularField::class.simpleName

        private const val MAX_CACHE_SIZE = 512

        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 10f

        private const val CELL_SIZE = 20f

        private const val GRID_CHUNK_SIZE = 10

        private val DEFAULT_BACKGROUND_COLOR = Color.GOLD
        private val DEFAULT_GRID_COLOR = Color.WHITE
    }

    data class Config(
        val chunkSize: Int,
        val gridColor: Color = DEFAULT_GRID_COLOR,
        val backgroundColor: Color = DEFAULT_BACKGROUND_COLOR
    )

    private class LRUCache(private val maxSize: Int) : LinkedHashMap<Long, Chunk>(maxSize, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, Chunk>?): Boolean {
            if (size > maxSize) {
                eldest?.value?.mesh?.dispose()
                return true
            }
            return false
        }
    }

    private val chunkSize: Int = config.chunkSize
    
    private val maxVerticesPerMesh = chunkSize * chunkSize * 4
    private val maxIndicesPerMesh = chunkSize * chunkSize * 6

    private val chunks = LRUCache(MAX_CACHE_SIZE)

    private lateinit var cellShader: ShaderProgram
    private lateinit var gridShader: ShaderProgram
    private lateinit var grid: Grid

    lateinit var camera: OrthographicCamera

    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        camera = OrthographicCamera()
        camera.setToOrtho(false, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(0f, 0f, 0f)

        grid = Grid(
            mesh = Mesh(true, 10000, 0, VertexAttribute.Position()),
            border = Mesh(true, 10000 / 3, 0, VertexAttribute.Position()),
            chunkGridSize = GRID_CHUNK_SIZE
        )

        cellShader = ShaderProgram(
            Gdx.files.classpath("shaders/cell_vertex.glsl").readString(),
            Gdx.files.classpath("shaders/cell_fragment.glsl").readString()
        ).apply {
            if (!isCompiled) {
                throw RuntimeException("Shader error: $log")
            }
        }

        gridShader = ShaderProgram(
            Gdx.files.classpath("shaders/line_vertex.glsl").readString(),
            Gdx.files.classpath("shaders/line_fragment.glsl").readString()
        ).apply {
            if (!isCompiled) {
                throw RuntimeException("Shader error: $log")
            }
        }

        Gdx.gl.glEnable(GL20.GL_BLEND)
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA)
    }

    override fun render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        camera.update()
        renderBackground()
        renderGrid()
        renderChunks()
    }

    override fun resize(width: Int, height: Int) {
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }

    private fun renderBackground() {
        val (r, g, b) = config.backgroundColor.toRgb()
        Gdx.gl.glClearColor(r, g, b, 1f)
    }

    private fun renderGrid() {
        val context = GridRenderer.Context(camera, grid, gridShader, config.gridColor, CELL_SIZE)
        when {
            camera.zoom < GridRenderer.Full.MAX_CAMERA_ZOOM -> GridRenderer.Full(context)
            camera.zoom < GridRenderer.OnlyBorder.MAX_CAMERA_ZOOM -> GridRenderer.OnlyBorder(context)
            else -> GridRenderer.None(context)
        }.render()
    }

    private fun renderChunks() {
        cellShader.bind()
        cellShader.setUniformMatrix("u_projTrans", camera.combined)
        renderVisibleChunks()
    }

    private fun renderVisibleChunks() {
        val zoomedWidth = Gdx.graphics.width * camera.zoom
        val zoomedHeight = Gdx.graphics.height * camera.zoom
        val halfWidth = zoomedWidth * 0.5f
        val halfHeight = zoomedHeight * 0.5f

        val camLeft = (camera.position.x - halfWidth) / CELL_SIZE
        val camRight = (camera.position.x + halfWidth) / CELL_SIZE
        val camBottom = (camera.position.y - halfHeight) / CELL_SIZE
        val camTop = (camera.position.y + halfHeight) / CELL_SIZE

        val minChunkX = floor(camLeft / chunkSize).toInt()
        val maxChunkX = floor(camRight / chunkSize).toInt()
        val minChunkY = floor(camBottom / chunkSize).toInt()
        val maxChunkY = floor(camTop / chunkSize).toInt()

        for (x in minChunkX..maxChunkX) {
            for (y in minChunkY..maxChunkY) {
                val chunkHash = packCoordinates(x, y)
                val data = spatialGrid.grid.getChunk(chunkHash) ?: continue

                val chunk = chunks.getOrPut(chunkHash) {
                    val chunkMesh = Mesh(
                        false,
                        maxVerticesPerMesh, maxIndicesPerMesh,
                        VertexAttribute(Usage.Position, 3, "a_position"),
                        VertexAttribute(Usage.ColorPacked, 4, "a_color")
                    )
                    Chunk(chunkMesh, x, y, maxVerticesPerMesh, maxIndicesPerMesh, chunkSize)
                }

                chunk.updateMesh(data, CELL_SIZE)
                chunk.mesh.render(cellShader, GL20.GL_TRIANGLES)
            }
        }
    }

    override fun dispose() {
        chunks.values.forEach { it.mesh.dispose() }
        grid.mesh.dispose()
        grid.border.dispose()
        chunks.clear()
    }

    fun moveCamera(deltaX: Float, deltaY: Float) {
        camera.position.x += deltaX * camera.zoom
        camera.position.y -= deltaY * camera.zoom
    }

    fun setZoom(scaleFactor: Float) {
        camera.zoom = (camera.zoom * scaleFactor).coerceIn(MIN_ZOOM, MAX_ZOOM)
    }

}