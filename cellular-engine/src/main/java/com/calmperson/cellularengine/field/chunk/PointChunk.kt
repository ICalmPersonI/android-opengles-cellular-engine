package com.calmperson.cellularengine.field.chunk

import com.badlogic.gdx.graphics.Mesh
import com.calmperson.cellularengine.adapter.CellDataAdapter
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder

class PointChunk(
    override val mesh: Mesh,
    val chunkX: Int,
    val chunkY: Int,
    val maxVerticesPerMesh: Int,
    val chunkSize: Int,
) : Chunk, CellDataAdapter() {

    override fun updateMesh(cells: BooleanArray, cellDataHolder: CellDataHolder, cellSize: Float) {
        val vertices = FloatArray(maxVerticesPerMesh * 3) // 2 pos + 1 color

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

            val vOffset = index * 3
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = color

        }

        mesh.setVertices(vertices)
    }
}