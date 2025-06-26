package com.calmperson.cellularfield.field

import com.badlogic.gdx.graphics.Mesh
import com.calmperson.cellularfield.spatialgrid.Cell

internal class Chunk(
    val mesh: Mesh,
    val chunkX: Int,
    val chunkY: Int,
    val maxVerticesPerMesh: Int,
    val maxIndicesPerMesh: Int,
    val chunkSize: Int,
) {

    fun updateMesh(cells: Array<Cell?>, cellSize: Float) {
        val vertices = FloatArray(maxVerticesPerMesh * 7) // x, y, z, color (4 + 3 = 7)
        val indices = ShortArray(maxIndicesPerMesh)

        val cellsCount = chunkSize * chunkSize
        for (index in 0 until cellsCount) {
            val cell = cells[index] ?: continue

            val localX = index % chunkSize
            val localY = index / chunkSize
            val worldX = (chunkX * chunkSize + localX) * cellSize
            val worldY = (chunkY * chunkSize + localY) * cellSize

            val vOffset = index * 16
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = 0f; vertices[vOffset + 3] = cell.color.toFloatBits()
            vertices[vOffset + 4] = worldX + cellSize; vertices[vOffset + 5] = worldY; vertices[vOffset + 6] = 0f; vertices[vOffset + 7] = cell.color.toFloatBits()
            vertices[vOffset + 8] = worldX + cellSize; vertices[vOffset + 9] = worldY + cellSize; vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = cell.color.toFloatBits()
            vertices[vOffset + 12] = worldX; vertices[vOffset + 13] = worldY + cellSize; vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = cell.color.toFloatBits()

            val base = (index * 4).toShort()
            val iOffset = index * 6
            indices[iOffset] = base
            indices[iOffset + 1] = (base + 1).toShort()
            indices[iOffset + 2] = (base + 2).toShort()

            indices[iOffset + 3] = base
            indices[iOffset + 4] = (base + 2).toShort()
            indices[iOffset + 5] = (base + 3).toShort()
        }

        mesh.setVertices(vertices, 0, cellsCount * 16)
        mesh.setIndices(indices, 0, cellsCount * 6)
    }
}