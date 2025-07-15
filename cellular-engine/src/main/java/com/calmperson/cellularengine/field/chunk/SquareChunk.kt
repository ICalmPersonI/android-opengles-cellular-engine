package com.calmperson.cellularengine.field.chunk

import com.badlogic.gdx.graphics.Mesh
import com.calmperson.cellularengine.adapter.CellDataAdapter
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder

class SquareChunk(
    override val mesh: Mesh,
    val chunkX: Int,
    val chunkY: Int,
    val maxVerticesPerMesh: Int,
    val maxIndicesPerMesh: Int,
    val chunkSize: Int,
) : Chunk, CellDataAdapter() {

    override fun updateMesh(cells: BooleanArray, cellDataHolder: CellDataHolder, cellSize: Float) {
        val vertices = FloatArray(maxVerticesPerMesh * 7) // x, y, z, color (4 + 3 = 7)
        val indices = ShortArray(maxIndicesPerMesh)

        val cellsCount = chunkSize * chunkSize
        for (index in 0 until cellsCount) {
            if (!cells[index]) continue

            val localX = index % chunkSize
            val localY = index / chunkSize

            //cell coords
            val x = chunkX * chunkSize + localX
            val y = chunkY * chunkSize + localY
            val cellData = cellDataHolder.get(x, y)

            val worldX = (chunkX * chunkSize + localX) * cellSize
            val worldY = (chunkY * chunkSize + localY) * cellSize

            val color = getColor(cellData).toFloatBits()

            val vOffset = index * 16
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = 0f; vertices[vOffset + 3] = color
            vertices[vOffset + 4] = worldX + cellSize; vertices[vOffset + 5] = worldY; vertices[vOffset + 6] = 0f; vertices[vOffset + 7] = color
            vertices[vOffset + 8] = worldX + cellSize; vertices[vOffset + 9] = worldY + cellSize; vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color
            vertices[vOffset + 12] = worldX; vertices[vOffset + 13] = worldY + cellSize; vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color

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