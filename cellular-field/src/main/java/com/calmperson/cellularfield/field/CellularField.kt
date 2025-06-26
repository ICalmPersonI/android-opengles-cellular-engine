package com.calmperson.cellularfield.field

import com.badlogic.gdx.Application
import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Mesh
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.VertexAttribute
import com.badlogic.gdx.graphics.VertexAttributes.Usage
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.calmperson.cellularfield.spatialgrid.DoubleBuffer
import kotlin.math.floor

class CellularField(
    private val spatialGrid: DoubleBuffer, config: Config
) : ApplicationAdapter() {

    companion object {
        private val TAG = CellularField::class.simpleName
        private const val MAX_CACHE_SIZE = 512
        private const val MIN_ZOOM = 0.1f
        private const val MAX_ZOOM = 10f
    }

    data class Config(val chunkSize: Int)

    private val chunkSize: Int = config.chunkSize
    
    private val maxVerticesPerMesh = chunkSize * chunkSize * 4
    private val maxIndicesPerMesh = chunkSize * chunkSize * 6

    private val chunks = LRUCache<Long, Chunk>(MAX_CACHE_SIZE)

    private lateinit var cellShader: ShaderProgram
    private lateinit var gridShader: ShaderProgram
    private lateinit var grid: Grid

    lateinit var camera: OrthographicCamera

    val cellSize = 20f


    override fun create() {
        Gdx.app.logLevel = Application.LOG_DEBUG

        camera = OrthographicCamera()
        camera.setToOrtho(false, Gdx.graphics.width.toFloat(), Gdx.graphics.height.toFloat())
        camera.position.set(0f, 0f, 0f)

        grid = Grid(
            grid = Mesh(true, 10000, 0, VertexAttribute.Position()),
            border = Mesh(true, 10000 / 3, 0, VertexAttribute.Position()),
            chunkGridSize = 10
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

    private class LRUCache<K, V>(private val maxSize: Int) : LinkedHashMap<K, V>(maxSize, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean {
            if (size > maxSize) {
                eldest?.value?.let {
                    if (it is Chunk) {
                        it.mesh.dispose()
                    }
                }
                return true
            }
            return false
        }
    }

    override fun render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        camera.update()

        renderGrid()
        renderChunks()
    }

    override fun resize(width: Int, height: Int) {
        camera.viewportWidth = width.toFloat()
        camera.viewportHeight = height.toFloat()
        camera.update()
    }

    private fun renderGrid() {
        if (camera.zoom <= 5f) {
            gridShader.bind()

            gridShader.setUniformMatrix("u_projTrans", camera.combined)

            if (camera.zoom <= 3f) {
                grid.updateGrid(camera, cellSize)
                gridShader.setUniformf("u_color", 1f, 1f, 1f, 0.2f)
                Gdx.gl.glLineWidth(1f)
                grid.grid.render(gridShader, GL20.GL_LINES)
            }

            grid.updateBorders(camera, cellSize)
            gridShader.setUniformf("u_color", 1f, 1f, 1f, 0.8f)
            Gdx.gl.glLineWidth(1f)
            grid.border.render(gridShader, GL20.GL_LINES)
        }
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

        val camLeft = (camera.position.x - halfWidth) / cellSize
        val camRight = (camera.position.x + halfWidth) / cellSize
        val camBottom = (camera.position.y - halfHeight) / cellSize
        val camTop = (camera.position.y + halfHeight) / cellSize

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

                chunk.updateMesh(data, cellSize)
                chunk.mesh.render(cellShader, GL20.GL_TRIANGLES)
            }
        }
    }

    override fun dispose() {
        chunks.values.forEach { it.mesh.dispose() }
        grid.grid.dispose()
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

    fun packCoordinates(x: Int, y: Int): Long {
        return (x.toLong() shl 32) or (y.toLong() and 0xFFFFFFFFL)
    }
}