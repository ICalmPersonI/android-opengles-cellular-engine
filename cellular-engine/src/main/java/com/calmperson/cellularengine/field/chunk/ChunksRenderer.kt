package com.calmperson.cellularengine.field.chunk

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Mesh
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.VertexAttribute
import com.badlogic.gdx.graphics.VertexAttributes.Usage
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.calmperson.cellularengine.adapter.CoordinateAdapter
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.field.LRUCache
import kotlin.math.floor


internal sealed class ChunksRenderer(
    protected val context: Context,
) : CoordinateAdapter() {

    data class Context(
        val spatialGrid: DoubleBufferValueProvider<SpatialGrid>,
        val cellDataHolder: DoubleBufferValueProvider<CellDataHolder>,
        val maxVerticesPerMesh: Int,
        val maxIndicesPerMesh: Int,
        val camera: OrthographicCamera,
        val chunkSize: Int,
        val cellSize: Float
    )

    abstract fun render()

    protected fun setUniformMatrix(shader: ShaderProgram) = with(context) {
        shader.bind()
        shader.setUniformMatrix("u_projTrans", camera.combined)
    }

    protected fun calculateVisibleChunksRages(): Pair<IntRange, IntRange> = with(context) {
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

        return Pair(minChunkX..maxChunkX, minChunkY..maxChunkY)
    }

    class Detailed(
        context: Context,
        private val shader: ShaderProgram,
        private val chunks: LRUCache<SquareChunk>
    ) : ChunksRenderer(context) {

        override fun render() = with(context) {
            setUniformMatrix(shader)
            val (xAxisRange, yAxisRange) = calculateVisibleChunksRages()
            for (x in xAxisRange) {
                for (y in yAxisRange) {
                    val chunkKey = pack(x, y)
                    if (!spatialGrid.getCurrent().containsChunk(chunkKey)) continue
                    val data = spatialGrid.getCurrent().getChunk(chunkKey)

                    val chunk = chunks.getOrPut(chunkKey) {
                        val chunkMesh = Mesh(
                            false,
                            maxVerticesPerMesh, maxIndicesPerMesh,
                            VertexAttribute(Usage.Position, 3, "a_position"),
                            VertexAttribute(Usage.ColorPacked, 4, "a_color")
                        )
                        SquareChunk(chunkMesh, x, y, maxVerticesPerMesh, maxIndicesPerMesh, chunkSize)
                    }

                    chunk.updateMesh(data, cellDataHolder.getCurrent(), cellSize)
                    chunk.mesh.render(shader, GL20.GL_TRIANGLES)
                }
            }
        }
    }

    class Simple(
        context: Context,
        private val shader: ShaderProgram,
        private val chunks: LRUCache<PointChunk>
    ) : ChunksRenderer(context) {
        override fun render() = with(context) {
            setUniformMatrix(shader)
            val (xAxisRange, yAxisRange) = calculateVisibleChunksRages()
            for (x in xAxisRange) {
                for (y in yAxisRange) {
                    val chunkKey = pack(x, y)
                    if (!spatialGrid.getCurrent().containsChunk(chunkKey)) continue
                    val data = spatialGrid.getCurrent().getChunk(chunkKey)
                    val chunk = chunks.getOrPut(chunkKey) {
                        val chunkMesh = Mesh(
                            false, maxVerticesPerMesh, 0,
                            VertexAttribute(Usage.Position, 2, "a_position"),
                            VertexAttribute(Usage.ColorPacked, 4, "a_color")
                        )
                        PointChunk(chunkMesh, x, y, maxVerticesPerMesh, chunkSize)
                    }

                    chunk.updateMesh(data, cellDataHolder.getCurrent(), cellSize)
                    chunk.mesh.render(shader, GL20.GL_POINTS)
                }
            }
        }
    }

}