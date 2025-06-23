package com.calmperson.presentation.cellularfield.core

import com.badlogic.gdx.graphics.Mesh
import com.calmperson.cellularfieldengine.CellState

internal class Chunk(
    val mesh: Mesh,
    val chunkX: Int,
    val chunkY: Int,
    val maxVerticesPerMesh: Int,
    val maxIndicesPerMesh: Int,
    val chunkSize: Int,
) {

    fun updateMesh(cells: Array<CellState?>, cellSize: Float) {
        val vertices = FloatArray(maxVerticesPerMesh * 3)
        val indices = ShortArray(maxIndicesPerMesh)
        var vertexCount = 0
        var indexCount = 0

        for (index in 0 until (chunkSize * chunkSize)) {
            val state = cells[index] ?: continue
            val localX = index % chunkSize
            val localY = index / chunkSize
            val worldX = (chunkX * chunkSize + localX) * cellSize
            val worldY = (chunkY * chunkSize + localY) * cellSize
            val vOffset = vertexCount * 12
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = 0f
            vertices[vOffset + 3] = worldX + cellSize; vertices[vOffset + 4] = worldY; vertices[vOffset + 5] = 0f
            vertices[vOffset + 6] = worldX + cellSize; vertices[vOffset + 7] = worldY + cellSize; vertices[vOffset + 8] = 0f
            vertices[vOffset + 9] = worldX; vertices[vOffset + 10] = worldY + cellSize; vertices[vOffset + 11] = 0f

            val iOffset = indexCount * 6
            val base = (vertexCount * 4).toShort()
            indices[iOffset] = base
            indices[iOffset + 1] = (base + 1).toShort()
            indices[iOffset + 2] = (base + 2).toShort()
            indices[iOffset + 3] = base
            indices[iOffset + 4] = (base + 2).toShort()
            indices[iOffset + 5] = (base + 3).toShort()

            vertexCount++
            indexCount++
        }
        mesh.setVertices(vertices, 0, vertexCount * 12)
        mesh.setIndices(indices, 0, indexCount * 6)
    }
}