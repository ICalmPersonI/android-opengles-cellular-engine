package com.calmperson.cellularengine.field.chunk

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
import com.calmperson.cellularengine.field.OrthographicCameraHelper.maxChunkX
import com.calmperson.cellularengine.field.OrthographicCameraHelper.maxChunkY
import com.calmperson.cellularengine.field.OrthographicCameraHelper.minChunkX
import com.calmperson.cellularengine.field.OrthographicCameraHelper.minChunkY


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

    class Detailed(
        context: Context,
        private val shader: ShaderProgram,
        private val chunks: LRUCache<SquareChunk>
    ) : ChunksRenderer(context) {

        override fun render() = with(context) {
            setUniformMatrix(shader)
            for (x in camera.minChunkX(cellSize, chunkSize)..camera.maxChunkX(cellSize, chunkSize)) {
                for (y in camera.minChunkY(cellSize, chunkSize)..camera.maxChunkY(cellSize, chunkSize)) {
                    val chunkKey = pack(x, y)
                    if (!spatialGrid.get().containsChunk(chunkKey)) continue
                    val data = spatialGrid.get().getChunk(chunkKey)

                    val chunk = chunks.getOrPut(chunkKey) {
                        val chunkMesh = Mesh(
                            false,
                            maxVerticesPerMesh, maxIndicesPerMesh,
                            VertexAttribute(Usage.Position, 3, "a_position"),
                            VertexAttribute(Usage.ColorPacked, 4, "a_color")
                        )
                        SquareChunk(chunkMesh, x, y, maxVerticesPerMesh, maxIndicesPerMesh, chunkSize)
                    }

                    chunk.updateMesh(data, cellDataHolder.get(), cellSize)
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
            for (x in camera.minChunkX(cellSize, chunkSize)..camera.maxChunkX(cellSize, chunkSize)) {
                for (y in camera.minChunkY(cellSize, chunkSize)..camera.maxChunkY(cellSize, chunkSize)) {
                    val chunkKey = pack(x, y)
                    if (!spatialGrid.get().containsChunk(chunkKey)) continue
                    val data = spatialGrid.get().getChunk(chunkKey)
                    val chunk = chunks.getOrPut(chunkKey) {
                        val chunkMesh = Mesh(
                            false, maxVerticesPerMesh, 0,
                            VertexAttribute(Usage.Position, 2, "a_position"),
                            VertexAttribute(Usage.ColorPacked, 4, "a_color")
                        )
                        PointChunk(chunkMesh, x, y, maxVerticesPerMesh, chunkSize)
                    }

                    chunk.updateMesh(data, cellDataHolder.get(), cellSize)
                    chunk.mesh.render(shader, GL20.GL_POINTS)
                }
            }
        }
    }

}